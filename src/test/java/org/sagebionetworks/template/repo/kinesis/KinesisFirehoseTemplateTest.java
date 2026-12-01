package org.sagebionetworks.template.repo.kinesis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.sagebionetworks.template.Constants.EXCEPTION_THROWER;
import static org.sagebionetworks.template.Constants.GLOBAL_RESOURCES_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.INSTANCE;
import static org.sagebionetworks.template.Constants.MACHINE_TYPES;
import static org.sagebionetworks.template.Constants.POOL_TYPES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_STACK;
import static org.sagebionetworks.template.Constants.STACK;

import java.io.StringWriter;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sagebionetworks.template.TemplateGuiceModule;
import org.sagebionetworks.template.config.RepoConfiguration;
import org.sagebionetworks.template.repo.VelocityExceptionThrower;
import org.sagebionetworks.template.repo.kinesis.firehose.KinesisFirehoseConfig;
import org.sagebionetworks.template.repo.kinesis.firehose.KinesisFirehoseStreamDescriptor;
import org.sagebionetworks.template.repo.kinesis.firehose.KinesisFirehoseVelocityContextProvider;

/**
 * Renders the kinesis firehose streams and the cloudwatch alarms with the real stream configuration. The
 * {@link KinesisFirehoseVelocityContextProvider} is mocked in RepositoryTemplateBuilderImplTest, so the firehose
 * resources are only rendered here.
 */
@ExtendWith(MockitoExtension.class)
public class KinesisFirehoseTemplateTest {

	private static final String INSTANCE_VALUE = "101";
	private static final String EXPORT_PREFIX = "us-east-1-synapse-prod-global-resources";

	private static final String TEMPLATE = "{\"Dummy\":{}"
			+ "#parse(\"templates/repo/kinesis-log-streams.json.vpt\")"
			+ "#parse(\"templates/repo/cloudwatch-alarms-template.json.vpt\")"
			+ "}";

	@Mock
	private RepoConfiguration mockRepoConfig;

	private VelocityEngine velocityEngine;

	private KinesisFirehoseConfig firehoseConfig;

	@BeforeEach
	public void before() throws Exception {
		TemplateGuiceModule module = new TemplateGuiceModule();
		velocityEngine = module.velocityEngineProvider();
		// The context provider modifies the descriptors, load a fresh copy for each test
		firehoseConfig = module.kinesisConfigProvider();
	}

	@Test
	public void testProdStreamsLogErrors() {
		JSONObject resources = render("prod");

		Set<KinesisFirehoseStreamDescriptor> streams = deployedStreams("prod");
		assertFalse(streams.isEmpty());

		for (KinesisFirehoseStreamDescriptor stream : streams) {
			JSONObject s3Config = resources.getJSONObject(stream.getName() + "KinesisStream").getJSONObject("Properties")
					.getJSONObject("ExtendedS3DestinationConfiguration");

			assertLoggingOptions(s3Config.getJSONObject("CloudWatchLoggingOptions"), "KinesisFirehoseDestinationDeliveryLogStream");

			if (s3Config.has("S3BackupConfiguration")) {
				assertLoggingOptions(s3Config.getJSONObject("S3BackupConfiguration").getJSONObject("CloudWatchLoggingOptions"),
						"KinesisFirehoseBackupDeliveryLogStream");
			}
		}
	}

	@Test
	public void testProdParquetStreamsLogBackupErrors() {
		JSONObject resources = render("prod");

		// fileDownloads is a PARQUET stream with the backup enabled
		JSONObject backupConfig = resources.getJSONObject("fileDownloadsKinesisStream").getJSONObject("Properties")
				.getJSONObject("ExtendedS3DestinationConfiguration").getJSONObject("S3BackupConfiguration");

		assertLoggingOptions(backupConfig.getJSONObject("CloudWatchLoggingOptions"), "KinesisFirehoseBackupDeliveryLogStream");
	}

	@Test
	public void testErrorLogGroup() {
		JSONObject resources = render("prod");

		JSONObject logGroup = resources.getJSONObject("KinesisFirehoseErrorLogGroup");
		assertEquals("AWS::Logs::LogGroup", logGroup.getString("Type"));
		assertEquals("/aws/kinesisfirehose/prod-101", logGroup.getJSONObject("Properties").getString("LogGroupName"));
		assertEquals(365, logGroup.getJSONObject("Properties").getInt("RetentionInDays"));

		assertLogStream(resources.getJSONObject("KinesisFirehoseDestinationDeliveryLogStream"), "DestinationDelivery");
		assertLogStream(resources.getJSONObject("KinesisFirehoseBackupDeliveryLogStream"), "BackupDelivery");
	}

	@Test
	public void testRoleCanWriteErrorLogs() {
		JSONObject resources = render("prod");

		JSONArray policies = resources.getJSONObject("KinesisFirehoseLogRole").getJSONObject("Properties").getJSONArray("Policies");

		JSONObject statement = null;

		for (int i = 0; i < policies.length(); i++) {
			JSONObject policy = policies.getJSONObject(i);
			if ("kinesisWriteErrorLogsPolicy".equals(policy.getString("PolicyName"))) {
				statement = policy.getJSONObject("PolicyDocument").getJSONArray("Statement").getJSONObject(0);
			}
		}

		assertEquals("Allow", statement.getString("Effect"));
		assertEquals("logs:PutLogEvents", statement.getJSONArray("Action").getString(0));
		assertEquals("KinesisFirehoseErrorLogGroup",
				statement.getJSONArray("Resource").getJSONObject(0).getJSONArray("Fn::GetAtt").getString(0));
	}

	@Test
	public void testProdDeliveryToS3Alarms() {
		JSONObject resources = render("prod");

		Set<KinesisFirehoseStreamDescriptor> streams = deployedStreams("prod");

		for (KinesisFirehoseStreamDescriptor stream : streams) {
			JSONObject alarm = resources.getJSONObject("prod101" + stream.getName() + "FirehoseDeliveryToS3FailureAlarm");
			assertEquals("AWS::CloudWatch::Alarm", alarm.getString("Type"));

			JSONObject properties = alarm.getJSONObject("Properties");
			assertEquals("AWS/Firehose", properties.getString("Namespace"));
			assertEquals("DeliveryToS3.Success", properties.getString("MetricName"));
			assertEquals("Minimum", properties.getString("Statistic"));
			assertEquals("LessThanThreshold", properties.getString("ComparisonOperator"));
			assertEquals(1, properties.getInt("Threshold"));
			assertEquals("notBreaching", properties.getString("TreatMissingData"));
			assertNotificationTopic(properties);

			JSONArray dimensions = properties.getJSONArray("Dimensions");
			assertEquals(1, dimensions.length());
			assertEquals("DeliveryStreamName", dimensions.getJSONObject(0).getString("Name"));
			assertEquals("prod101" + stream.getName(), dimensions.getJSONObject(0).getString("Value"));
		}

		// The dev only stream is not deployed on prod
		assertFalse(resources.has("prod101testStreamFirehoseDeliveryToS3FailureAlarm"));
		assertEquals(streams.size(), countResourcesEndingWith(resources, "FirehoseDeliveryToS3FailureAlarm"));
	}

	@Test
	public void testProdDeliveryFailureAlarm() {
		JSONObject resources = render("prod");

		JSONObject properties = resources.getJSONObject("prod101KinesisFirehoseDeliveryFailureAlarm").getJSONObject("Properties");

		// Must match the metric published by Synapse in AwsKinesisFirehoseBatchClientImpl
		assertEquals("Kinesis Firehose - 101", properties.getString("Namespace"));
		assertEquals("DeliveryFailure", properties.getString("MetricName"));
		assertEquals("Sum", properties.getString("Statistic"));
		assertEquals("GreaterThanOrEqualToThreshold", properties.getString("ComparisonOperator"));
		assertEquals(1, properties.getInt("Threshold"));
		assertEquals("notBreaching", properties.getString("TreatMissingData"));
		// Without dimensions a single alarm covers all the streams
		assertFalse(properties.has("Dimensions"));
		assertNotificationTopic(properties);
	}

	@Test
	public void testDevStreamsLogErrorsWithoutAlarms() {
		JSONObject resources = render("dev");

		Set<KinesisFirehoseStreamDescriptor> streams = deployedStreams("dev");

		// The dev only stream is deployed on dev
		assertTrue(streams.stream().anyMatch(KinesisFirehoseStreamDescriptor::isDevOnly));

		for (KinesisFirehoseStreamDescriptor stream : streams) {
			JSONObject s3Config = resources.getJSONObject(stream.getName() + "KinesisStream").getJSONObject("Properties")
					.getJSONObject("ExtendedS3DestinationConfiguration");
			assertLoggingOptions(s3Config.getJSONObject("CloudWatchLoggingOptions"), "KinesisFirehoseDestinationDeliveryLogStream");
		}

		assertEquals("/aws/kinesisfirehose/dev-101",
				resources.getJSONObject("KinesisFirehoseErrorLogGroup").getJSONObject("Properties").getString("LogGroupName"));

		assertEquals(0, countResourcesEndingWith(resources, "FirehoseDeliveryToS3FailureAlarm"));
		assertFalse(resources.has("dev101KinesisFirehoseDeliveryFailureAlarm"));
	}

	private JSONObject render(String stack) {
		when(mockRepoConfig.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(mockRepoConfig.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(INSTANCE_VALUE);

		VelocityContext context = new VelocityContext();
		context.put(STACK, stack);
		context.put(INSTANCE, INSTANCE_VALUE);
		context.put(GLOBAL_RESOURCES_EXPORT_PREFIX, EXPORT_PREFIX);
		context.put(EXCEPTION_THROWER, new VelocityExceptionThrower());
		context.put(MACHINE_TYPES, Collections.emptyList());
		context.put(POOL_TYPES, Collections.emptyList());

		new KinesisFirehoseVelocityContextProvider(firehoseConfig, mockRepoConfig).addToContext(context);

		StringWriter writer = new StringWriter();
		velocityEngine.evaluate(context, writer, "KinesisFirehoseTemplateTest", TEMPLATE);

		// Fails if the rendered template is not valid JSON (e.g. a missing comma)
		return new JSONObject(writer.toString());
	}

	private Set<KinesisFirehoseStreamDescriptor> deployedStreams(String stack) {
		return firehoseConfig.getStreamDescriptors().stream()
				.filter(stream -> !"prod".equals(stack) || !stream.isDevOnly())
				.collect(Collectors.toSet());
	}

	private static void assertLoggingOptions(JSONObject loggingOptions, String logStreamResource) {
		assertTrue(loggingOptions.getBoolean("Enabled"));
		assertEquals("KinesisFirehoseErrorLogGroup", loggingOptions.getJSONObject("LogGroupName").getString("Ref"));
		assertEquals(logStreamResource, loggingOptions.getJSONObject("LogStreamName").getString("Ref"));
	}

	private static void assertLogStream(JSONObject logStream, String expectedName) {
		assertEquals("AWS::Logs::LogStream", logStream.getString("Type"));
		assertEquals("KinesisFirehoseErrorLogGroup", logStream.getJSONObject("Properties").getJSONObject("LogGroupName").getString("Ref"));
		assertEquals(expectedName, logStream.getJSONObject("Properties").getString("LogStreamName"));
	}

	private static void assertNotificationTopic(JSONObject alarmProperties) {
		assertEquals(EXPORT_PREFIX + "-NotificationTopic",
				alarmProperties.getJSONArray("AlarmActions").getJSONObject(0).getString("Fn::ImportValue"));
	}

	private static long countResourcesEndingWith(JSONObject resources, String suffix) {
		return resources.keySet().stream().filter(key -> key.endsWith(suffix)).count();
	}

}
