package org.sagebionetworks.template.repo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.sagebionetworks.template.Constants.ADMIN_RULE_ACTION;
import static org.sagebionetworks.template.Constants.BEANSTALK_INSTANCES_SUBNETS;
import static org.sagebionetworks.template.Constants.CLOUDWATCH_LOGS_DESCRIPTORS;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_CDN_DOMAIN_NAME;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL;
import static org.sagebionetworks.template.Constants.CTXT_KEY_EMAIL_IMAGES_BASE_URL;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DOCUSIGN_API_BASE_PATH;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH;
import static org.sagebionetworks.template.Constants.DATABASE_DESCRIPTORS;
import static org.sagebionetworks.template.Constants.DATABASE_SUBNETS;
import static org.sagebionetworks.template.Constants.DB_ENDPOINT_SUFFIX;
import static org.sagebionetworks.template.Constants.DELETION_POLICY;
import static org.sagebionetworks.template.Constants.EC2_INSTANCE_MEMORY;
import static org.sagebionetworks.template.Constants.EC2_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.ENVIRONMENT;
import static org.sagebionetworks.template.Constants.GLOBAL_RESOURCES_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.INSTANCE;
import static org.sagebionetworks.template.Constants.LOAD_BALANCER_ALARMS;
import static org.sagebionetworks.template.Constants.NOSNAPSHOT;
import static org.sagebionetworks.template.Constants.OAUTH_ENDPOINT;
import static org.sagebionetworks.template.Constants.OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT;
import static org.sagebionetworks.template.Constants.PARAMETER_MYSQL_PASSWORD;
import static org.sagebionetworks.template.Constants.PARAM_KEY_TIME_TO_LIVE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_MAX_INSTANCES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_MIN_INSTANCES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_NUMBER;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_SSL_ARN;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_VERSION;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DOCUSIGN_API_BASE_PATH;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_EC2_INSTANCE_MEMORY;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_EC2_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.DEFAULT_REPO_PROPERTIES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_CONTAINER_PORT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_CPU;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_CPU_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_MEMORY;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_IMAGE_PIPELINE_ARN;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OAUTH_ENDPOINT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_IOPS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_MULTI_AZ;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_STORAGE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPO_RDS_THROUGHPUT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ROUTE_53_HOSTED_ZONE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_STACK;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_INSTANCE_COUNT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_IOPS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_TABLES_RDS_THROUGHPUT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_VPC_SUBNET_COLOR;
import static org.sagebionetworks.template.Constants.RDS_ENGINE;
import static org.sagebionetworks.template.Constants.RDS_ENGINE_VERSION;
import static org.sagebionetworks.template.Constants.RDS_MINIMUM_SUBNET_COUNT;
import static org.sagebionetworks.template.Constants.REPO_BEANSTALK_NUMBER;
import static org.sagebionetworks.template.Constants.SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT;
import static org.sagebionetworks.template.Constants.SHARED_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.SHARED_RESOURCES_STACK_NAME;
import static org.sagebionetworks.template.Constants.STACK;
import static org.sagebionetworks.template.Constants.STACK_CMK_ALIAS;
import static org.sagebionetworks.template.Constants.TEMPLATE_BEANSTALK_ENVIRONMENT;
import static org.sagebionetworks.template.Constants.TEMPLATE_ECS_FARGATE_ENVIRONMENT;
import static org.sagebionetworks.template.Constants.VPC_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.VPC_SUBNET_COLOR;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.apache.logging.log4j.Logger;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sagebionetworks.template.CloudFormationClientWrapper;
import org.sagebionetworks.template.ConfigurationPropertyNotFound;
import org.sagebionetworks.template.Constants;
import org.sagebionetworks.template.PropertyUtils;
import org.sagebionetworks.template.CreateOrUpdateStackRequest;
import org.sagebionetworks.template.Ec2ClientWrapper;
import org.sagebionetworks.template.RdsClientWrapper;
import org.sagebionetworks.template.ImageBuilderClient;
import org.sagebionetworks.template.LoggerFactory;
import org.sagebionetworks.template.StackTagsProvider;
import org.sagebionetworks.template.TemplateGuiceModule;
import org.sagebionetworks.template.config.RepoConfiguration;
import org.sagebionetworks.template.config.TimeToLive;
import org.sagebionetworks.template.repo.agent.BedrockAgentContextProvider;
import org.sagebionetworks.template.repo.agent.BedrockGridAgentContextProvider;
import org.sagebionetworks.template.repo.beanstalk.ArtifactCopy;
import org.sagebionetworks.template.repo.beanstalk.ElasticBeanstalkSolutionStackNameProvider;
import org.sagebionetworks.template.repo.beanstalk.EnvironmentDescriptor;
import org.sagebionetworks.template.repo.beanstalk.EnvironmentType;
import org.sagebionetworks.template.repo.beanstalk.LoadBalancerAlarmsConfig;
import org.sagebionetworks.template.repo.beanstalk.SecretBuilder;
import org.sagebionetworks.template.repo.beanstalk.SourceBundle;
import org.sagebionetworks.template.repo.cloudwatchlogs.CloudwatchLogsVelocityContextProvider;
import org.sagebionetworks.template.repo.cloudwatchlogs.LogDescriptor;
import org.sagebionetworks.template.repo.cloudwatchlogs.LogType;
import org.sagebionetworks.template.repo.ecs.DockerImageBuilder;
import org.sagebionetworks.template.repo.ecs.EcsEnvironmentDescriptor;
import org.sagebionetworks.template.repo.grid.GridContextProvider;
import org.sagebionetworks.template.vpc.Color;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.cloudformation.model.Output;
import software.amazon.awssdk.services.cloudformation.model.Parameter;
import software.amazon.awssdk.services.cloudformation.model.Stack;
import software.amazon.awssdk.services.cloudformation.model.Tag;
import software.amazon.awssdk.services.elasticbeanstalk.ElasticBeanstalkClient;
import software.amazon.awssdk.services.elasticbeanstalk.model.ListPlatformVersionsRequest;
import software.amazon.awssdk.services.elasticbeanstalk.model.ListPlatformVersionsResponse;
import software.amazon.awssdk.services.elasticbeanstalk.model.PlatformFilter;
import software.amazon.awssdk.services.elasticbeanstalk.model.PlatformSummary;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@ExtendWith(MockitoExtension.class)
public class RepositoryTemplateBuilderImplTest {

	/**
	 * The subset of the color's private subnets that can host every DB instance class of the stack.
	 */
	private static final List<String> EXPECTED_DATABASE_SUBNETS = Arrays.asList("subnet1", "subnet4");

	/**
	 * The subnets are passed to the context as a single string, already quoted and comma separated so
	 * the template can substitute it as the elements of the DB subnet group's SubnetIds array.
	 */
	private static final String EXPECTED_DATABASE_SUBNETS_STRING = "\"subnet1\",\"subnet4\"";

	/**
	 * The classpath resource with the digests of the templates that buildAndDeploy() renders for a prod
	 * stack without deployment-specific per-type properties (see assertTemplatesMatchGolden).
	 */
	private static final String GOLDEN_TEMPLATE_DIGESTS = "/golden/template-digests.sha256";

	/**
	 * The system property that makes the golden tests write each rendered template under
	 * RENDERS_DIRECTORY, to diff a template change.
	 */
	private static final String WRITE_RENDERS_PROPERTY = "golden.writeRenders";

	private static final String RENDERS_DIRECTORY = "target/golden-renders";

	private static final String UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

	private static final String PORTAL_IMAGE_TAG = "production-release-615.0";
	private static final String PORTAL_IMAGE_URI = "123456.dkr.ecr.us-east-1.amazonaws.com/prod-synapse-portal:"
			+ PORTAL_IMAGE_TAG;

	@Mock
	private CloudFormationClientWrapper mockCloudFormationClientWrapper;
	@Mock
	private Ec2ClientWrapper mockEc2ClientWrapper;
	@Mock
	private RdsClientWrapper mockRdsClientWrapper;
	@Mock
	private ElasticBeanstalkClient mockBeanstalkClient;
	@Mock
	private ImageBuilderClient mockImageBuilderClient;
	@Mock
	private RepoConfiguration config;
	@Mock
	private LoggerFactory mockLoggerFactory;
	@Mock
	private Logger mockLogger;
	@Mock
	private ArtifactCopy mockArtifactCopy;
	@Mock
	private SecretBuilder mockSecretBuilder;
	@Mock
	private VelocityContextProvider mockContextProvider1;
	@Mock
	private VelocityContextProvider mockContextProvider2;
	@Mock
	private ElasticBeanstalkSolutionStackNameProvider mockElasticBeanstalkSolutionStackNameProvider;
	@Mock
	private StackTagsProvider mockStackTagsProvider;
	@Mock
	private CloudwatchLogsVelocityContextProvider mockCwlContextProvider;
	@Mock
	private TimeToLive mockTimeToLive;
	@Mock
	private S3Client mockS3Client;
	@Mock
	private DockerImageBuilder mockDockerImageBuilder;
	@Mock
	private LoadBalancerAlarmsConfig mockLoadBalancerAlarmsConfig;

	@Captor
	private ArgumentCaptor<CreateOrUpdateStackRequest> requestCaptor;

	private VelocityEngine velocityEngine;
	private RepositoryTemplateBuilderImpl builder;
	private RepositoryTemplateBuilderImpl builderSpy;

	private String stack;
	private String instance;
	private String vpcSubnetColor;
	private String imagePipelineArn;
	private String imageId;

	private List<LogDescriptor> logDescriptors;

	private Stack sharedResouces;
	private String databaseEndpointSuffix;

	private SourceBundle secretsSouce;
	private String keyAlias;

	private List<Tag> expectedTags;
	private String gridQueueRef;

	@BeforeEach
	public void before() throws InterruptedException {
		// use a real velocity engine
		velocityEngine = new TemplateGuiceModule().velocityEngineProvider();

		expectedTags = new LinkedList<>();
		Tag t = Tag.builder().key("aKey").value("aValue").build();
		expectedTags.add(t);

		when(mockLoggerFactory.getLogger(any())).thenReturn(mockLogger);

		gridQueueRef = "GridQueueRefQueue";

		builder = new RepositoryTemplateBuilderImpl(mockCloudFormationClientWrapper, velocityEngine, config,
				mockLoggerFactory, mockArtifactCopy, mockSecretBuilder,
				Sets.newHashSet(mockContextProvider1, mockContextProvider2,
						new BedrockAgentContextProvider(config, mockS3Client),
						new BedrockGridAgentContextProvider(config, mockS3Client),
						new GridContextProvider(gridQueueRef, config)),
				mockElasticBeanstalkSolutionStackNameProvider, mockStackTagsProvider, mockCwlContextProvider,
				mockEc2ClientWrapper, mockRdsClientWrapper, mockBeanstalkClient, mockImageBuilderClient, mockTimeToLive,
				mockDockerImageBuilder, mockLoadBalancerAlarmsConfig);

		builderSpy = Mockito.spy(builder);

		stack = "dev";
		instance = "101";
		vpcSubnetColor = Color.Green.name();
		imagePipelineArn = "arn:aws:imagebuilder:us-east-1:867686887310:image/cis-for-eb";
		imageId = "ami-0123456789";

		databaseEndpointSuffix = "something.amazon.com";
		sharedResouces = Stack.builder().build();
		Output dbOut = Output.builder().outputKey(stack + instance + OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT)
				.outputValue(stack + "-" + instance + "-db." + databaseEndpointSuffix).build();
		// TableDB output
		Output tableDBOutput1 = Output.builder()
				.outputKey(stack + instance + "Table0" + OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT)
				.outputValue(stack + "-" + instance + "-table-0." + databaseEndpointSuffix).build();
		Output tableDBOutput2 = Output.builder()
				.outputKey(stack + instance + "Table1" + OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT)
				.outputValue(stack + "-" + instance + "-table-1." + databaseEndpointSuffix).build();
		sharedResouces = Stack.builder().outputs(dbOut, tableDBOutput1, tableDBOutput2).build();

		secretsSouce = new SourceBundle("secretBucket", "secretKey");
		keyAlias = "alias/some/alias";

		// CloudwatchLogs
		logDescriptors = this.generateLogDescriptors();
	}

	/**
	 * The DB subnet group is built from the zones that offer every DB instance class, so every test
	 * that creates the shared context needs the RDS lookup stubbed.
	 */
	private void setupDatabaseSubnets() {
		when(mockRdsClientWrapper.getAvailableSubnetsForDBInstanceClasses(anyString(), anyString(), any(), any(),
				anyInt())).thenReturn(EXPECTED_DATABASE_SUBNETS);
	}

	private void configureStack(String inputStack) throws InterruptedException {
		stack = inputStack;

		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);

		databaseEndpointSuffix = "something.amazon.com";

		sharedResouces = Stack.builder()
				.outputs(Output.builder().outputKey(stack + instance + OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT)
						.outputValue(stack + "-" + instance + "-db." + databaseEndpointSuffix).build())
				.build();
		when(mockCloudFormationClientWrapper.waitForStackToComplete(any(String.class)))
				.thenReturn(Optional.of(sharedResouces));

	}

	@Test
	public void testBuildAndDeployProd() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(15000);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");

		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		/////
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true");
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);
		setupValidBeanstalkConfig();
		setupDatabaseSubnets();
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		stack = "prod";
		configureStack(stack);
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE)).thenReturn("r6g.xlarge");
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE)).thenReturn("m6g.large");
		when(config.getIntegerProperty(PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT)).thenReturn(2);
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceTypes(eq(List.of("r6g.xlarge", "m6g.large")), any(),
				eq(2))).thenReturn(EXPECTED_SUBNETS);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		builder.buildAndDeploy();

		verify(mockCloudFormationClientWrapper, times(4)).createOrUpdateStack(requestCaptor.capture());
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("prod-101-shared-resources");
		// A completed stack does not guarantee the databases match the template (PLFM-9965).
		verify(mockRdsClientWrapper).validateMultiAZ("prod-101-db", true);
		verify(mockRdsClientWrapper).validateMultiAZ("prod-101-table-0", false);
		verify(mockRdsClientWrapper).validateMultiAZ("prod-101-table-1", false);

		List<CreateOrUpdateStackRequest> list = requestCaptor.getAllValues();
		CreateOrUpdateStackRequest request = list.get(0);
		assertEquals("prod-101-shared-resources", request.getStackName());
		assertEquals(expectedTags, request.getTags());
		assertEquals(true, request.getEnableTerminationProtection());
		assertNotNull(request.getParameters());
		String bodyJSONString = request.getTemplateBody();
		assertNotNull(bodyJSONString);

		JSONObject templateJson = new JSONObject(bodyJSONString);

		JSONObject resources = templateJson.getJSONObject("Resources");
		assertNotNull(resources);
		// database group
		validateResouceDatabaseSubnetGroup(resources, stack);
		// database instance
		validateResouceDatabaseInstance(resources, stack, "true");
		// tables database
		validateResouceTablesDatabase(resources, stack, "true");
		// WebAcl
		validateWebAcl(resources);

		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_SERVICES);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_WORKERS);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.PORTAL);

		// prod should have alarms.
		assertTrue(resources.has("prod101Table1RepositoryDBAlarmSwapUsage"));
		assertTrue(resources.has("prod101Table1RepositoryDBAlarmSwapUsage"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighWriteLatency"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighCPUUtilization"));
		assertTrue(resources.has("prod101Table1RepositoryDBLowFreeStorageSpace"));
		assertTrue(resources.has("prod101Table1RepositoryDBLowFreeableMemory"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighDiskQueueDepth"));
		assertEquals(50, resources.getJSONObject("prod101RepositoryDBHighDiskQueueDepth").getJSONObject("Properties").getInt("Threshold"));
		assertEquals(175, resources.getJSONObject("prod101Table1RepositoryDBHighDiskQueueDepth").getJSONObject("Properties").getInt("Threshold"));

		assertTrue(resources.has("prod101RepositoryDB"));
		JSONObject repoDB = (JSONObject) resources.get("prod101RepositoryDB");
		JSONObject dbProps = (JSONObject) repoDB.get("Properties");
		assertFalse(dbProps.has("DBSnapshotIdentifier"));
		assertTrue(dbProps.has("DBName"));
		assertFalse(dbProps.has("StorageThroughput"));

		assertTrue(resources.has("prod101Table0RepositoryDB"));
		JSONObject tableDB = (JSONObject) resources.get("prod101Table0RepositoryDB");
		JSONObject tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertEquals(15000, tDbProps.getInt("StorageThroughput"));

		assertTrue(resources.has("prod101Table1RepositoryDB"));
		tableDB = (JSONObject) resources.get("prod101Table1RepositoryDB");
		tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertEquals(15000, tDbProps.getInt("StorageThroughput"));

		assertFalse(resources.has("WebhookTestApi"));
		assertTrue(resources.has("SynapseSearchCollection"));
		assertTrue(resources.has("bedrockAgentRole"));
		assertTrue(resources.has("bedrockAgent"));
		assertTrue(resources.has("bedrockGridAgentRole"));
		assertTrue(resources.has("bedrockGridAgent"));

		assertTrue(resources.getJSONObject("bedrockAgentRole").toString()
				.contains("arn:aws:s3:::prod-configuration.sagebase.org/chat/openapi/101.json"));

		JSONObject bedrockAgentProps = resources.getJSONObject("bedrockAgent").getJSONObject("Properties");

		assertEquals("prod-101-agent", bedrockAgentProps.get("AgentName"));

		validateOpenApiSchema(bedrockAgentProps);

		assertTrue(resources.has("prod101CodeInterpreterExecutionRole"));
		assertTrue(resources.has("prod101CustomCodeInterpreter"));
		JSONObject codeInterpreterProps = resources.getJSONObject("prod101CustomCodeInterpreter")
				.getJSONObject("Properties");
		assertEquals("prod_101_code_interpreter", codeInterpreterProps.getString("Name"));
		assertEquals("SANDBOX", codeInterpreterProps.getJSONObject("NetworkConfiguration").getString("NetworkMode"));

		assertTrue(resources.has("prod101CurieMemory"));
		JSONObject curieMemory = resources.getJSONObject("prod101CurieMemory");
		assertEquals("AWS::BedrockAgentCore::Memory", curieMemory.getString("Type"));
		JSONObject curieMemoryProps = curieMemory.getJSONObject("Properties");
		assertEquals("prod_101_curie_memory", curieMemoryProps.getString("Name"));
		assertEquals(30, curieMemoryProps.getInt("EventExpiryDuration"));

		assertTrue(resources.getJSONObject("GridApiGatewaySQSRole").toString().contains(gridQueueRef));
		assertTrue(resources.getJSONObject("GridWebsocketApi").toString().contains("prod-101-grid-websocket"));

		assertEquals("prod",
				resources.getJSONObject("GridWebsocketStage").getJSONObject("Properties").get("StageName"));

		assertEquals("ENABLED", resources.getJSONObject("SynapseSearchCollection").getJSONObject("Properties")
				.getString("StandbyReplicas"));

		assertTrue(resources.getJSONObject("SynapseSearchCollectionNetworkPolicy").getJSONObject("Properties")
				.getJSONObject("Policy").toString(2).contains("\\\"AllowFromPublic\\\": false"));

		assertTrue(resources.getJSONObject("SynapseSearchCollectionDataAccessPolicy").getJSONObject("Properties")
				.getJSONObject("Policy").toString(2).contains("prod101SynapesRepoWorkersServiceRole"));

		assertTrue(resources.has("SynapseSearchIndexDomain"));
		JSONObject prodDomainProps = resources.getJSONObject("SynapseSearchIndexDomain").getJSONObject("Properties");
		assertEquals("prod-101-synidx", prodDomainProps.getString("DomainName"));
		assertEquals("OpenSearch_3.7", prodDomainProps.getString("EngineVersion"));
		JSONObject prodClusterConfig = prodDomainProps.getJSONObject("ClusterConfig");
		assertEquals(2, prodClusterConfig.getInt("InstanceCount"));
		assertEquals("r6g.xlarge.search", prodClusterConfig.getString("InstanceType"));
		assertTrue(prodClusterConfig.getBoolean("DedicatedMasterEnabled"));
		assertEquals("m6g.large.search", prodClusterConfig.getString("DedicatedMasterType"));
		assertEquals(3, prodClusterConfig.getInt("DedicatedMasterCount"));
		assertTrue(prodClusterConfig.getBoolean("ZoneAwarenessEnabled"));
		assertEquals(2, prodClusterConfig.getJSONObject("ZoneAwarenessConfig").getInt("AvailabilityZoneCount"));
		JSONArray prodSubnetIds = prodDomainProps.getJSONObject("VPCOptions").getJSONArray("SubnetIds");
		assertEquals(2, prodSubnetIds.length());
		assertEquals("subnet1", prodSubnetIds.getString(0));
		assertEquals("subnet2", prodSubnetIds.getString(1));
		assertEquals("Delete", resources.getJSONObject("SynapseSearchIndexDomain").getString("DeletionPolicy"));
		assertTrue(prodDomainProps.getJSONObject("SoftwareUpdateOptions").getBoolean("AutoSoftwareUpdateEnabled"));
		assertTrue(prodDomainProps.getJSONObject("AccessPolicies").toString()
				.contains("prod101SynapesRepoWorkersServiceRole"));
		assertTrue(resources.has("prod101SynapseSearchIndexSecurityGroup"));


		JSONObject prodEmbedRoleProps = resources.getJSONObject("SynapseSearchIndexBedrockEmbedRole")
				.getJSONObject("Properties");
		assertEquals("prod-101-synidx-bedrock-embed", prodEmbedRoleProps.getString("RoleName"));
		assertEquals("es.amazonaws.com", prodEmbedRoleProps.getJSONObject("AssumeRolePolicyDocument")
				.getJSONArray("Statement").getJSONObject(0).getJSONObject("Principal").getString("Service"));
		assertTrue(prodEmbedRoleProps.getJSONArray("Policies").toString()
				.contains("foundation-model/amazon.titan-embed-text-v2:0"));
		// The workers register the connector, so they may pass only the role it names.
		assertFalse(resources.getJSONObject("prod101SynapesRepoWorkersBedrockManagedPolicy").toString()
				.contains("PassRole"));
		String workersPolicy = resources.getJSONObject("prod101SynapesRepoWorkersServiceManagedPolicy").toString();
		assertTrue(workersPolicy.contains("\"Action\":\"iam:PassRole\""), workersPolicy);
		assertTrue(workersPolicy.contains(":role/prod-101-synidx-bedrock-embed\""), workersPolicy);
		JSONObject outputs = templateJson.getJSONObject("Outputs");
		assertEquals("[\"SynapseSearchIndexDomain\",\"DomainEndpoint\"]", outputs
				.getJSONObject("SynapseSearchIndexDomainEndpoint").getJSONObject("Value").get("Fn::GetAtt").toString());
	}

	void validateOpenApiSchema(JSONObject bedrockAgentProps) {

		JSONObject s3 = bedrockAgentProps.getJSONArray("ActionGroups").getJSONObject(1).getJSONObject("ApiSchema")
				.getJSONObject("S3");
		String openApiBucket = s3.getString("S3BucketName");
		assertEquals("prod-configuration.sagebase.org", openApiBucket);
		String openApiKey = s3.getString("S3ObjectKey");
		assertEquals("chat/openapi/101.json", s3.getString("S3ObjectKey"));
		verify(mockS3Client)
				.putObject((PutObjectRequest) argThat(req -> ((PutObjectRequest) req).bucket().equals(openApiBucket)
						&& ((PutObjectRequest) req).key().equals(openApiKey)), any(RequestBody.class));
	}

	@Test
	public void testBuildAndDeployProdNoMonitoring() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(-1);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");

		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("false");
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);
		setupValidBeanstalkConfig();
		setupDatabaseSubnets();
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		stack = "prod";
		configureStack(stack);
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE)).thenReturn("r6g.xlarge");
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE)).thenReturn("m6g.large");
		when(config.getIntegerProperty(PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT)).thenReturn(2);
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceTypes(eq(List.of("r6g.xlarge", "m6g.large")), any(),
				eq(2))).thenReturn(EXPECTED_SUBNETS);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		builder.buildAndDeploy();

		verify(mockCloudFormationClientWrapper, times(4)).createOrUpdateStack(requestCaptor.capture());
		List<CreateOrUpdateStackRequest> list = requestCaptor.getAllValues();
		CreateOrUpdateStackRequest request = list.get(0);
		assertEquals("prod-101-shared-resources", request.getStackName());
		assertEquals(expectedTags, request.getTags());
		assertEquals(true, request.getEnableTerminationProtection());
		assertNotNull(request.getParameters());
		String bodyJSONString = request.getTemplateBody();
		assertNotNull(bodyJSONString);
		JSONObject templateJson = new JSONObject(bodyJSONString);
		JSONObject resources = templateJson.getJSONObject("Resources");
		assertNotNull(resources);
		// database group
		validateResouceDatabaseSubnetGroup(resources, stack);
		// database instance
		validateResouceDatabaseInstance(resources, stack, "false");
		// tables database
		validateResouceTablesDatabase(resources, stack, "false");

		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_SERVICES);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_WORKERS);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.PORTAL);

		List<String> evironmentNames = Lists.newArrayList("repo-prod-101-0", "workers-prod-101-0", "portal-prod-101-0");
		// prod should have alarms.
		assertTrue(resources.has("prod101Table1RepositoryDBAlarmSwapUsage"));
		assertTrue(resources.has("prod101Table1RepositoryDBAlarmSwapUsage"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighWriteLatency"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighCPUUtilization"));
		assertTrue(resources.has("prod101Table1RepositoryDBLowFreeStorageSpace"));
		assertTrue(resources.has("prod101Table1RepositoryDBLowFreeableMemory"));
		assertTrue(resources.has("prod101Table1RepositoryDBHighDiskQueueDepth"));

		assertTrue(resources.has("prod101RepositoryDB"));
		JSONObject repoDB = (JSONObject) resources.get("prod101RepositoryDB");
		JSONObject dbProps = (JSONObject) repoDB.get("Properties");
		assertFalse(dbProps.has("DBSnapshotIdentifier"));
		assertTrue(dbProps.has("DBName"));
		assertFalse(dbProps.has("StorageThroughput"));

		assertTrue(resources.has("prod101Table0RepositoryDB"));
		JSONObject tableDB = (JSONObject) resources.get("prod101Table0RepositoryDB");
		JSONObject tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertFalse(dbProps.has("StorageThroughput"));

		assertTrue(resources.has("prod101Table1RepositoryDB"));
		tableDB = (JSONObject) resources.get("prod101Table1RepositoryDB");
		tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertFalse(dbProps.has("StorageThroughput"));
	}

	@Test
	public void testBuildAndDeployDev() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(
				Optional.of(Parameter.builder().parameterKey(PARAM_KEY_TIME_TO_LIVE).parameterValue("NONE").build()));

		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(15000);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");

		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true"); // does not matter if
																									// dev
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);
		setupValidBeanstalkConfig();
		setupDatabaseSubnets();
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		stack = "dev";
		configureStack(stack);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		builder.buildAndDeploy();

		verify(mockCloudFormationClientWrapper, times(4)).createOrUpdateStack(requestCaptor.capture());
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("dev-101-shared-resources");

		List<CreateOrUpdateStackRequest> list = requestCaptor.getAllValues();
		CreateOrUpdateStackRequest request = list.get(0);
		assertEquals("dev-101-shared-resources", request.getStackName());
		assertEquals(expectedTags, request.getTags());
		assertEquals(false, request.getEnableTerminationProtection());
		assertNotNull(request.getParameters());
		assertEquals(2, request.getParameters().length);
		assertEquals("NONE", request.getParameters()[1].parameterValue());
		String bodyJSONString = request.getTemplateBody();
		assertNotNull(bodyJSONString);
		JSONObject templateJson = new JSONObject(bodyJSONString);

		assertEquals("NONE", templateJson.getJSONObject("Parameters").getJSONObject("TimeToLive").get("Default"));

		JSONObject resources = templateJson.getJSONObject("Resources");

		assertNotNull(resources);

		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_SERVICES);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_WORKERS);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.PORTAL);

		// dev should not have alarms
		assertFalse(resources.has("dev101Table1RepositoryDBAlarmSwapUsage"));
		assertFalse(resources.has("dev101Table1RepositoryDBAlarmSwapUsage"));
		assertFalse(resources.has("devd101Table1RepositoryDBHighWriteLatency"));
		assertFalse(resources.has("dev101Table1RepositoryDBHighCPUUtilization"));
		assertFalse(resources.has("dev101Table1RepositoryDBLowFreeStorageSpace"));
		assertFalse(resources.has("dev101Table1RepositoryDBLowFreeableMemory"));
		assertFalse(resources.has("dev101Table1RepositoryDBHighDiskQueueDepth"));

		assertTrue(resources.has("dev101RepositoryDB"));
		JSONObject repoDB = (JSONObject) resources.get("dev101RepositoryDB");
		JSONObject dbProps = (JSONObject) repoDB.get("Properties");
		assertFalse(dbProps.has("DBSnapshotIdentifier"));
		assertTrue(dbProps.has("DBName"));
		assertFalse(dbProps.has("StorageThroughput"));
		validateResouceDatabaseInstance(resources, stack, "true");

		assertTrue(resources.has("dev101Table0RepositoryDB"));
		JSONObject tableDB = (JSONObject) resources.get("dev101Table0RepositoryDB");
		JSONObject tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertEquals(15000, tDbProps.getInt("StorageThroughput"));

		assertTrue(resources.has("dev101Table1RepositoryDB"));
		tableDB = (JSONObject) resources.get("dev101Table1RepositoryDB");
		tDbProps = (JSONObject) tableDB.get("Properties");
		assertFalse(tDbProps.has("DBSnapshotIdentifier"));
		assertTrue(tDbProps.has("DBName"));
		assertEquals(15000, tDbProps.getInt("StorageThroughput"));

		assertTrue(resources.has("WebhookTestApi"));
		assertTrue(resources.has("SynapseSearchCollection"));
		assertTrue(resources.has("bedrockAgentRole"));
		assertTrue(resources.has("bedrockAgent"));

		assertEquals("dev-101-agent",
				resources.getJSONObject("bedrockAgent").getJSONObject("Properties").get("AgentName"));

		assertEquals("DISABLED", resources.getJSONObject("SynapseSearchCollection").getJSONObject("Properties")
				.getString("StandbyReplicas"));

		assertTrue(resources.getJSONObject("SynapseSearchCollectionNetworkPolicy").getJSONObject("Properties")
				.getString("Policy").contains("\"AllowFromPublic\": true"));

		assertTrue(resources.getJSONObject("SynapseSearchCollectionDataAccessPolicy").getJSONObject("Properties")
				.getJSONObject("Policy").toString(2).contains("arn:aws:iam::${AWS::AccountId}:root"));

		assertTrue(resources.has("SynapseSearchIndexDomain"));
		JSONObject devDomainProps = resources.getJSONObject("SynapseSearchIndexDomain").getJSONObject("Properties");
		assertEquals("dev-101-synidx", devDomainProps.getString("DomainName"));
		assertEquals("OpenSearch_3.7", devDomainProps.getString("EngineVersion"));
		JSONObject devClusterConfig = devDomainProps.getJSONObject("ClusterConfig");
		assertEquals(1, devClusterConfig.getInt("InstanceCount"));
		assertEquals("t3.small.search", devClusterConfig.getString("InstanceType"));
		assertFalse(devClusterConfig.getBoolean("DedicatedMasterEnabled"));
		assertEquals(20, devDomainProps.getJSONObject("EBSOptions").getInt("VolumeSize"));
		assertFalse(devClusterConfig.getBoolean("ZoneAwarenessEnabled"));
		assertEquals("Delete", resources.getJSONObject("SynapseSearchIndexDomain").getString("DeletionPolicy"));
		assertTrue(devDomainProps.getJSONObject("SoftwareUpdateOptions").getBoolean("AutoSoftwareUpdateEnabled"));
		assertTrue(devDomainProps.getJSONObject("AccessPolicies").toString()
				.contains("arn:aws:iam::${AWS::AccountId}:root"));
		// Dev renders a public domain (no VPCOptions, gated by the IAM AccessPolicies),
		// so it
		// has no ENIs and the security group is not created.
		assertFalse(devDomainProps.has("VPCOptions"));
		assertFalse(resources.has("dev101SynapseSearchIndexSecurityGroup"));

		assertEquals("dev-101-synidx-bedrock-embed", resources.getJSONObject("SynapseSearchIndexBedrockEmbedRole")
				.getJSONObject("Properties").getString("RoleName"));

	}

	@Test
	public void testBuildAndDeployDevFromSnapshot() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(1000);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");

		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		setupValidBeanstalkConfig();
		setupDatabaseSubnets();
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn("repoSnapshotIdentifier");
		String[] tableSnaphotIdentifiers = { "table0SnapshotIdentifier", "table1SnapshotIdentifier" };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS))
				.thenReturn(tableSnaphotIdentifiers);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("false");
		stack = "dev";
		configureStack(stack);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		builder.buildAndDeploy();

		verify(mockCloudFormationClientWrapper, times(4)).createOrUpdateStack(requestCaptor.capture());
		List<CreateOrUpdateStackRequest> list = requestCaptor.getAllValues();
		CreateOrUpdateStackRequest request = list.get(0);
		assertEquals("dev-101-shared-resources", request.getStackName());
		assertEquals(expectedTags, request.getTags());
		assertEquals(false, request.getEnableTerminationProtection());
		assertNotNull(request.getParameters());
		String bodyJSONString = request.getTemplateBody();
		assertNotNull(bodyJSONString);
		JSONObject templateJson = new JSONObject(bodyJSONString);
		JSONObject resources = templateJson.getJSONObject("Resources");
		assertNotNull(resources);

		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_SERVICES);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.REPOSITORY_WORKERS);
		verify(mockCwlContextProvider).getLogDescriptors(EnvironmentType.PORTAL);

		// dev should not have alarms
		assertFalse(resources.has("dev101Table1RepositoryDBAlarmSwapUsage"));
		assertFalse(resources.has("dev101Table1RepositoryDBAlarmSwapUsage"));
		assertFalse(resources.has("devd101Table1RepositoryDBHighWriteLatency"));
		assertFalse(resources.has("dev101Table1RepositoryDBHighCPUUtilization"));
		assertFalse(resources.has("dev101Table1RepositoryDBLowFreeStorageSpace"));
		assertFalse(resources.has("dev101Table1RepositoryDBLowFreeableMemory"));
		assertFalse(resources.has("dev101Table1RepositoryDBHighDiskQueueDepth"));

		assertTrue(resources.has("dev101RepositoryDB"));
		JSONObject repoDB = (JSONObject) resources.get("dev101RepositoryDB");
		JSONObject dbProps = (JSONObject) repoDB.get("Properties");
		assertTrue(dbProps.has("DBSnapshotIdentifier"));
		assertFalse(dbProps.has("DBName"));

		assertTrue(resources.has("dev101Table0RepositoryDB"));
		JSONObject tableDB = (JSONObject) resources.get("dev101Table0RepositoryDB");
		JSONObject tDbProps = (JSONObject) tableDB.get("Properties");
		assertTrue(tDbProps.has("DBSnapshotIdentifier"));
		assertEquals("table0SnapshotIdentifier", tDbProps.get("DBSnapshotIdentifier"));
		assertFalse(tDbProps.has("DBName"));

		assertTrue(resources.has("dev101Table1RepositoryDB"));
		tableDB = (JSONObject) resources.get("dev101Table1RepositoryDB");
		tDbProps = (JSONObject) tableDB.get("Properties");
		assertTrue(tDbProps.has("DBSnapshotIdentifier"));
		assertEquals("table1SnapshotIdentifier", tDbProps.get("DBSnapshotIdentifier"));
		assertFalse(tDbProps.has("DBName"));
	}

	public void validateResouceDatabaseSubnetGroup(JSONObject resources, String stack) {
		JSONObject subnetGroup = resources.getJSONObject(stack + "101DBSubnetGroup");
		assertNotNull(subnetGroup);
		JSONObject properties = subnetGroup.getJSONObject("Properties");
		assertTrue(properties.has("SubnetIds"));
		/*
		 * Only the zones that offer every DB instance class, not the whole private subnet export.
		 * Including a zone that cannot host a class lets RDS silently drop a Multi-AZ standby
		 * (PLFM-9965).
		 */
		assertEquals(EXPECTED_DATABASE_SUBNETS, properties.getJSONArray("SubnetIds").toList());
	}

	/**
	 * Validate for the repo AWS::RDS::DBInstance.
	 * 
	 * @param resources
	 */
	public void validateResouceDatabaseInstance(JSONObject resources, String stack, String enableEnhancedMonitoring) {
		JSONObject instance = resources.getJSONObject(stack + "101RepositoryDB");
		assertNotNull(instance);
		DeletionPolicy expectedPolicy = Constants.isProd(stack) ? DeletionPolicy.Snapshot : DeletionPolicy.Delete;
		assertEquals(expectedPolicy.name(), instance.get("DeletionPolicy"));
		JSONObject properties = instance.getJSONObject("Properties");
		assertEquals("4", properties.get("AllocatedStorage"));
		assertEquals("8", properties.get("MaxAllocatedStorage"));
		assertEquals("db.t2.small", properties.get("DBInstanceClass"));
		assertEquals(Boolean.TRUE, properties.get("MultiAZ"));
		assertNotNull(properties.get("BackupRetentionPeriod"));
		validateEngineMatchesConstants(properties);
		validateEnhancedMonitoring(properties, enableEnhancedMonitoring);
	}

	/**
	 * The zones a DB instance class is offered in are looked up with Constants.RDS_ENGINE and
	 * Constants.RDS_ENGINE_VERSION, so those must agree with what the template deploys. "Engine" is an
	 * immutable CloudFormation property, so the template hardcodes it rather than being driven from the
	 * constants (PLFM-9965).
	 */
	public void validateEngineMatchesConstants(JSONObject properties) {
		assertEquals(RDS_ENGINE, properties.getString("Engine").toLowerCase());
		assertEquals(RDS_ENGINE_VERSION, properties.getString("EngineVersion"));
	}

	/**
	 * Validate tables for AWS::RDS::DBInstance
	 * 
	 * @param resources
	 */
	public void validateResouceTablesDatabase(JSONObject resources, String stack, String enableEnhancedMonitoring) {
		// zero
		JSONObject instance = resources.getJSONObject(stack + "101Table0RepositoryDB");
		DeletionPolicy expectedPolicy = Constants.isProd(stack) ? DeletionPolicy.Snapshot : DeletionPolicy.Delete;
		assertEquals(expectedPolicy.name(), instance.get("DeletionPolicy"));
		assertNotNull(instance);
		JSONObject properties = instance.getJSONObject("Properties");
		assertEquals("3", properties.get("AllocatedStorage"));
		assertEquals("6", properties.get("MaxAllocatedStorage"));
		assertEquals("db.t2.micro", properties.get("DBInstanceClass"));
		assertEquals(Boolean.FALSE, properties.get("MultiAZ"));
		assertEquals(stack + "-101-table-0", properties.get("DBInstanceIdentifier"));
		assertEquals(stack + "101", properties.get("DBName"));
		assertEquals(1, properties.get("BackupRetentionPeriod"));
		validateEngineMatchesConstants(properties);
		validateEnhancedMonitoring(properties, enableEnhancedMonitoring);
		// one
		instance = resources.getJSONObject(stack + "101Table1RepositoryDB");
		assertNotNull(instance);
		properties = instance.getJSONObject("Properties");
		assertEquals("3", properties.get("AllocatedStorage"));
		assertEquals("6", properties.get("MaxAllocatedStorage"));
		assertEquals("db.t2.micro", properties.get("DBInstanceClass"));
		assertEquals(Boolean.FALSE, properties.get("MultiAZ"));
		assertEquals(stack + "-101-table-1", properties.get("DBInstanceIdentifier"));
		assertEquals(stack + "101", properties.get("DBName"));
		validateEngineMatchesConstants(properties);
		validateEnhancedMonitoring(properties, enableEnhancedMonitoring);
	}

	private static void validatePortalThrottleRule(JSONObject rule, String expectedName, int expectedPriority,
			String expectedPath) {
		assertEquals(expectedName, rule.get("Name"));
		assertEquals(expectedPriority, rule.getInt("Priority"));
		JSONObject rateBased = rule.getJSONObject("Statement").getJSONObject("RateBasedStatement");
		assertEquals(500, rateBased.getInt("Limit"));
		assertEquals("IP", rateBased.getString("AggregateKeyType"));
		JSONObject byteMatch = rateBased.getJSONObject("ScopeDownStatement").getJSONObject("ByteMatchStatement");
		assertEquals(expectedPath, byteMatch.getString("SearchString"));
		assertEquals("EXACTLY", byteMatch.getString("PositionalConstraint"));
		assertEquals("{\"Count\":{}}", rule.getJSONObject("Action").toString());
	}

	public static void validateWebAcl(JSONObject resources) {
		JSONObject webAcl = resources.getJSONObject("prod101WebACL");
		JSONObject props = webAcl.getJSONObject("Properties");
		JSONArray rules = props.getJSONArray("Rules");
		assertEquals(15, rules.length());

		JSONObject adminRule = rules.getJSONObject(14);
		assertEquals("prod-101-Admin-Access-Rule", adminRule.get("Name"));
		assertEquals("{\"Block\":{}}", adminRule.getJSONObject("Action").toString());

		JSONObject geoRestrictionRule = rules.getJSONObject(0);
		assertEquals("prod-101-geo-restriction-rule", geoRestrictionRule.get("Name"));
		JSONArray geoOrStatements = geoRestrictionRule.getJSONObject("Statement").getJSONObject("OrStatement")
				.getJSONArray("Statements");
		assertEquals(2, geoOrStatements.length());
		assertTrue(geoOrStatements.getJSONObject(0).has("GeoMatchStatement"));
		JSONArray forwardedIpAndStatements = geoOrStatements.getJSONObject(1).getJSONObject("AndStatement")
				.getJSONArray("Statements");
		assertEquals("MATCH", forwardedIpAndStatements.getJSONObject(0).getJSONObject("GeoMatchStatement")
				.getJSONObject("ForwardedIPConfig").getString("FallbackBehavior"));
		JSONObject nonRoutableIpSetReference = forwardedIpAndStatements.getJSONObject(1).getJSONObject("NotStatement")
				.getJSONObject("Statement").getJSONObject("IPSetReferenceStatement");
		assertEquals("prod101NonRoutableIpSetIPV4",
				nonRoutableIpSetReference.getJSONObject("Arn").getJSONArray("Fn::GetAtt").getString(0));
		assertEquals("NO_MATCH", nonRoutableIpSetReference.getJSONObject("IPSetForwardedIPConfig")
				.getString("FallbackBehavior"));
		assertEquals("FIRST", nonRoutableIpSetReference.getJSONObject("IPSetForwardedIPConfig")
				.getString("Position"));

		JSONObject nonRoutableIpSet = resources.getJSONObject("prod101NonRoutableIpSetIPV4");
		assertEquals("AWS::WAFv2::IPSet", nonRoutableIpSet.get("Type"));
		JSONArray nonRoutableAddresses = nonRoutableIpSet.getJSONObject("Properties").getJSONArray("Addresses");
		assertEquals(4, nonRoutableAddresses.length());
		assertEquals("10.0.0.0/8", nonRoutableAddresses.getString(0));
		assertEquals("172.16.0.0/12", nonRoutableAddresses.getString(1));
		assertEquals("192.168.0.0/16", nonRoutableAddresses.getString(2));
		assertEquals("127.0.0.0/8", nonRoutableAddresses.getString(3));

		validatePortalThrottleRule(rules.getJSONObject(3), "prod-101-throttle-portal-log", 3, "/Portal/log");
		validatePortalThrottleRule(rules.getJSONObject(4), "prod-101-throttle-portal-csp-report", 4,
				"/Portal/csp-report");
		JSONObject sizeRestrictionsRule = rules.getJSONObject(5);
		assertEquals("prod-101-size-restrictions-rule", sizeRestrictionsRule.get("Name"));
		JSONObject statement = sizeRestrictionsRule.getJSONObject("Statement");
		JSONArray ruleSizeStatements = statement.getJSONObject("OrStatement").getJSONArray("Statements");
		JSONObject uriSizeRule = ruleSizeStatements.getJSONObject(2);
		assertEquals(1024, uriSizeRule.getJSONObject("SizeConstraintStatement").get("Size"));

		JSONObject webACLLoggingConfig = resources.getJSONObject("prod101WebAclLoggingConfiguration");
		JSONObject webACLCfgProps = webACLLoggingConfig.getJSONObject("Properties");
		JSONArray logDestConfigs = webACLCfgProps.getJSONArray("LogDestinationConfigs");
		assertEquals(1, logDestConfigs.length());
		JSONObject config = logDestConfigs.getJSONObject(0);
		String configVal = config.getString("Fn::ImportValue");
		assertEquals("us-east-1-synapse-prod-global-resources-WebAclCloudWatchLogGroupArn", configVal);
	}

	public void validateEnhancedMonitoring(JSONObject props, String enableEnhancedMonitoring) {
		assertTrue(props.has("EnablePerformanceInsights"));
		assertEquals(Boolean.parseBoolean(enableEnhancedMonitoring), props.get("EnablePerformanceInsights"));
		if ("true".equals(enableEnhancedMonitoring)) {
			assertTrue(props.has("MonitoringInterval"));
			assertTrue(props.has("MonitoringRoleArn"));
		} else {
			assertFalse(props.has("MonitoringInterval"));
			assertFalse(props.has("MonitoringRoleArn"));
		}
	}

	@Test
	public void testGetParamters() {

		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.empty());

		// call under test
		Parameter[] params = builder.createSharedParameters();
		assertNotNull(params);
		assertEquals(1, params.length);
		Parameter param = params[0];
		assertEquals(PARAMETER_MYSQL_PASSWORD, param.parameterKey());
		assertEquals("somePassword", param.parameterValue());

		verify(mockTimeToLive).createTimeToLiveParameter();
	}

	@Test
	public void testGetParamtersWithTimeToLive() {

		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(
				Optional.of(Parameter.builder().parameterKey(PARAM_KEY_TIME_TO_LIVE).parameterValue("NONE").build()));

		// call under test
		Parameter[] params = builder.createSharedParameters();
		assertNotNull(params);
		assertEquals(2, params.length);
		Parameter param = params[0];
		assertEquals(PARAMETER_MYSQL_PASSWORD, param.parameterKey());
		assertEquals("somePassword", param.parameterValue());

		param = params[1];
		assertEquals(PARAM_KEY_TIME_TO_LIVE, param.parameterKey());
		assertEquals("NONE", param.parameterValue());

		verify(mockTimeToLive).createTimeToLiveParameter();
	}

	@Test
	public void testcreateSharedResourcesStackName() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);

		// call under test
		String name = builder.createSharedResourcesStackName();
		assertEquals("dev-101-shared-resources", name);
	}

	@Test
	public void testCreateContextInvalidSnapshotState() {

		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		assertThrows(IllegalArgumentException.class, () -> {
			// call under test
			builder.createSharedContext(Collections.emptyList());
		});
	}

	@Test
	public void testCreateContext() {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.gp3.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(1000);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true");
//		
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn("subnet1, subnet2, subnet4");
		setupDatabaseSubnets();

		// call under test
		VelocityContext context = builder.createSharedContext(Collections.emptyList());

		assertNotNull(context);
		assertEquals("dev", context.get(STACK));
		assertEquals("101", context.get(INSTANCE));
		assertEquals("Green", context.get(VPC_SUBNET_COLOR));
		assertEquals("dev-101-shared-resources", context.get(SHARED_RESOURCES_STACK_NAME));
		assertEquals("us-east-1-synapse-dev-vpc-2", context.get(VPC_EXPORT_PREFIX));

		assertEquals("Count:{}", context.get(ADMIN_RULE_ACTION));
		assertEquals("Delete", context.get(DELETION_POLICY));

		DatabaseDescriptor[] descriptors = (DatabaseDescriptor[]) context.get(DATABASE_DESCRIPTORS);
		assertNotNull(descriptors);
		assertEquals(3, descriptors.length);
		// repo database
		DatabaseDescriptor desc = descriptors[0];
		assertEquals(4, desc.getAllocatedStorage());
		assertEquals(8, desc.getMaxAllocatedStorage());
		assertEquals("dev101", desc.getDbName());
		assertEquals("db.t2.small", desc.getInstanceClass());
		assertEquals("dev-101-db", desc.getInstanceIdentifier());
		assertEquals("dev101RepositoryDB", desc.getResourceName());
		assertEquals(DatabaseStorageType.standard.name(), desc.getDbStorageType());
		assertEquals(-1, desc.getDbIops());
		assertEquals(-1, desc.getDbThroughput());

		// table zero
		desc = descriptors[1];
		assertEquals(3, desc.getAllocatedStorage());
		assertEquals(6, desc.getMaxAllocatedStorage());
		assertEquals("dev101", desc.getDbName());
		assertEquals("db.t2.micro", desc.getInstanceClass());
		assertEquals("dev-101-table-0", desc.getInstanceIdentifier());
		assertEquals("dev101Table0RepositoryDB", desc.getResourceName());
		assertEquals(DatabaseStorageType.gp3.name(), desc.getDbStorageType());
		assertEquals(1000, desc.getDbIops());
		assertEquals(1000, desc.getDbThroughput());
		// table one
		desc = descriptors[2];
		assertEquals(3, desc.getAllocatedStorage());
		assertEquals(6, desc.getMaxAllocatedStorage());
		assertEquals("dev101", desc.getDbName());
		assertEquals("db.t2.micro", desc.getInstanceClass());
		assertEquals("dev-101-table-1", desc.getInstanceIdentifier());
		assertEquals("dev101Table1RepositoryDB", desc.getResourceName());
		assertEquals(DatabaseStorageType.gp3.name(), desc.getDbStorageType());
		assertEquals(1000, desc.getDbIops());
		assertEquals(1000, desc.getDbThroughput());

		// the subnet group is limited to the zones that offer both DB instance classes (PLFM-9965)
		assertEquals(EXPECTED_DATABASE_SUBNETS_STRING, context.get(DATABASE_SUBNETS));
		verify(mockRdsClientWrapper).getAvailableSubnetsForDBInstanceClasses(RDS_ENGINE, RDS_ENGINE_VERSION,
				List.of("db.t2.small", "db.t2.micro"), List.of("subnet1", "subnet2", "subnet4"),
				RDS_MINIMUM_SUBNET_COUNT);

		verify(mockContextProvider1).addToContext(context);
		verify(mockContextProvider2).addToContext(context);
	}

	@Test
	public void testCreateContextProd() {
		stack = "prod";
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE)).thenReturn("r6g.xlarge");
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE)).thenReturn("m6g.large");
		when(config.getIntegerProperty(PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT)).thenReturn(2);
		List<String> openSearchSubnets = Arrays.asList("subnet-1a", "subnet-1c");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", openSearchSubnets));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceTypes(eq(List.of("r6g.xlarge", "m6g.large")), any(),
				eq(2))).thenReturn(openSearchSubnets);
		setupDatabaseSubnets();

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(1000);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true");

		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);

		// call under test
		VelocityContext context = builder.createSharedContext(Collections.emptyList());

		assertNotNull(context);
		assertEquals("prod", context.get(STACK));
		assertEquals("101", context.get(INSTANCE));
		assertEquals("Green", context.get(VPC_SUBNET_COLOR));
		assertEquals("prod-101-shared-resources", context.get(SHARED_RESOURCES_STACK_NAME));
		assertEquals("us-east-1-synapse-prod-vpc-2", context.get(VPC_EXPORT_PREFIX));

		assertEquals("Block:{}", context.get(ADMIN_RULE_ACTION));
		assertEquals("Retain", context.get(DELETION_POLICY));
		assertEquals("r6g.xlarge", context.get(Constants.OPENSEARCH_INSTANCE_TYPE));
		assertEquals("m6g.large", context.get(Constants.OPENSEARCH_MASTER_INSTANCE_TYPE));
		assertEquals(2, context.get(Constants.OPENSEARCH_AVAILABILITY_ZONE_COUNT));
		assertEquals(openSearchSubnets, context.get(Constants.OPENSEARCH_SUBNETS));
		assertEquals(EXPECTED_DATABASE_SUBNETS_STRING, context.get(DATABASE_SUBNETS));
	}

	@Test
	public void testCreateEnvironments() {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName())).thenReturn(0);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName())).thenReturn(1);
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName())).thenReturn(2);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		List<EnvironmentDescriptor> descriptors = builder.createEnvironments(secretsSouce);
		assertNotNull(descriptors);
		assertEquals(3, descriptors.size());
		// repo
		EnvironmentDescriptor desc = descriptors.get(0);
		assertEquals("repo", desc.getType());
		assertEquals("repo-dev-101-0", desc.getName());
		assertEquals("RepoDev1010", desc.getRefName());
		assertEquals("url-repo", desc.getHealthCheckUrl());
		assertEquals(1, desc.getMinInstances());
		assertEquals(2, desc.getMaxInstances());
		assertEquals("version-repo", desc.getVersionLabel());
		SourceBundle bundle = desc.getSourceBundle();
		assertNotNull(bundle);
		assertEquals("bucket", bundle.getBucket());
		assertEquals("key-one", bundle.getKey());
		assertEquals("synapes.org", desc.getHostedZone());
		assertEquals("repo-dev-101-0-synapes-org", desc.getCnamePrefix());
		assertEquals("the:ssl:arn", desc.getSslCertificateARN());
		assertEquals("SynapesRepoWorkersInstanceProfile", desc.getInstanceProfileSuffix());
		// secrets should be passed to reop
		assertEquals(secretsSouce, desc.getSecretsSource());
		assertEquals(imageId, desc.getImageId());

		// workers
		desc = descriptors.get(1);
		assertEquals("workers", desc.getType());
		assertEquals("workers-dev-101-0", desc.getName());
		assertEquals("WorkersDev1010", desc.getRefName());
		assertEquals("url-workers", desc.getHealthCheckUrl());
		assertEquals(1, desc.getMinInstances());
		assertEquals(2, desc.getMaxInstances());
		bundle = desc.getSourceBundle();
		assertNotNull(bundle);
		assertEquals("bucket", bundle.getBucket());
		assertEquals("key-one", bundle.getKey());
		assertEquals("SynapesRepoWorkersInstanceProfile", desc.getInstanceProfileSuffix());
		// secrets should be passed to workers
		assertEquals(secretsSouce, desc.getSecretsSource());
		assertEquals(imageId, desc.getImageId());

		// portal
		desc = descriptors.get(2);
		assertEquals("portal", desc.getType());
		assertEquals("portal-dev-101-0", desc.getName());
		assertEquals("PortalDev1010", desc.getRefName());
		assertEquals("url-portal", desc.getHealthCheckUrl());
		assertEquals(1, desc.getMinInstances());
		assertEquals(2, desc.getMaxInstances());
		bundle = desc.getSourceBundle();
		assertNotNull(bundle);
		assertEquals("bucket", bundle.getBucket());
		assertEquals("key-one", bundle.getKey());
		assertEquals("SynapesPortalInstanceProfile", desc.getInstanceProfileSuffix());
		// empty secrets should be passed to portal
		assertEquals(null, desc.getSecretsSource());
		assertEquals(imageId, desc.getImageId());
	}

	@Test
	public void testCreateEnvironments__missingPropertiesForEnvironment() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName())).thenReturn(0);
			when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(null);

			if (EnvironmentType.REPOSITORY_WORKERS.equals(type)) {
				// do not include the "workers" environment by making the config throw an
				// exception
				when(config.getProperty(
						PROPERTY_KEY_BEANSTALK_VERSION + EnvironmentType.REPOSITORY_WORKERS.getShortName()))
						.thenThrow(new ConfigurationPropertyNotFound("test.key"));
			} else {
				when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
				when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
						.thenReturn("url-" + type.getShortName());
				when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName()))
						.thenReturn(1);
				when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName()))
						.thenReturn(2);
				when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName()))
						.thenReturn("the:ssl:arn");
				when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName()))
						.thenReturn("synapes.org");
			}
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		// method under test
		List<EnvironmentDescriptor> descriptors = builder.createEnvironments(secretsSouce);

		verify(mockLogger).warn(anyString());
		assertEquals(2, descriptors.size());
		Set<String> createEnvironmentTypes = descriptors.stream().map(EnvironmentDescriptor::getType)
				.collect(Collectors.toSet());
		assertEquals(Sets.newHashSet("repo", "portal"), createEnvironmentTypes);
	}

	@Test
	public void testCreateEnvironmentContext() {

		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");
		when(config.getIntegerProperty(PROPERTY_KEY_EC2_INSTANCE_MEMORY)).thenReturn(2048);
		when(config
				.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()))
				.thenReturn(0);

		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

//		
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("latest");
		// This will make the call to getActualBeanstalkLinuxPlatform() return 3.4.7
		PlatformSummary expectedSummary = PlatformSummary.builder().platformVersion("3.4.7").build();
		List<PlatformSummary> expectedSummaries = Arrays.asList(expectedSummary);
		ListPlatformVersionsResponse expectedLpvr = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(any(ListPlatformVersionsRequest.class))).thenReturn(expectedLpvr);
		when(config.getProperty("org.sagebionetworks.cloudfront.private.key.id")).thenReturn("dataCdnPrivateKeyId");
		when(config.getProperty("org.sagebionetworks.oauth2.sagebio.discoveryDocument"))
				.thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");

		EnvironmentDescriptor environment = new EnvironmentDescriptor().withType(EnvironmentType.REPOSITORY_SERVICES);

		// call under test
		VelocityContext context = builder.createEnvironmentContext(sharedResouces, environment);

		assertNotNull(context);
		assertEquals("dev", context.get(STACK));
		assertEquals("101", context.get(INSTANCE));
		assertEquals("Green", context.get(VPC_SUBNET_COLOR));
		assertEquals("us-east-1-synapse-dev-vpc-2", context.get(VPC_EXPORT_PREFIX));
		assertEquals("us-east-1-dev-101-shared-resources", context.get(SHARED_EXPORT_PREFIX));
		assertEquals(environment, context.get(ENVIRONMENT));
		assertEquals(0, context.get(REPO_BEANSTALK_NUMBER));
		assertEquals(keyAlias, context.get(STACK_CMK_ALIAS));
		assertEquals(databaseEndpointSuffix, context.get(DB_ENDPOINT_SUFFIX));
		assertEquals("t2.medium", context.get(EC2_INSTANCE_TYPE));
		assertEquals(2048, context.get(EC2_INSTANCE_MEMORY));
		assertEquals(String.join(",", EXPECTED_SUBNETS), context.get(BEANSTALK_INSTANCES_SUBNETS));
		assertEquals("data.dev.sagebase.org", context.get(CTXT_KEY_DATA_CDN_DOMAIN_NAME));
		assertEquals("https://static.dev.sagebase.org/email-images", context.get(CTXT_KEY_EMAIL_IMAGES_BASE_URL));
		assertEquals("dataCdnPrivateKeyId", context.get(CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID));
		assertEquals("discoveryDocumentUrl", context.get(CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL));
		assertEquals("docusignApiBasePath", context.get(CTXT_KEY_DOCUSIGN_API_BASE_PATH));
		assertEquals("docusignOauthBasePath", context.get(CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH));
	}

	@Test
	public void testExtractDatabaseSuffix() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);

		// call under test
		String suffix = builder.extractDatabaseSuffix(sharedResouces);

		assertEquals(databaseEndpointSuffix, suffix);
	}

	private List<LogDescriptor> generateLogDescriptors() {
		List<LogDescriptor> descriptors = new LinkedList<>();
		for (LogType t : LogType.values()) {
			LogDescriptor d = new LogDescriptor();
			d.setLogType(t);
			d.setLogPath("/var/log/mypath.log");
			d.setDateFormat("YYYY-MM-DD");
			d.setDeletionPolicy(DeletionPolicy.Retain);
			descriptors.add(d);
		}
		return descriptors;
	}

	@Test
	public void testValidateConfigPlatformNotFound() {

		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("4.5.6");
		String expectedPlatformName = "Tomcat 9.0 with Corretto 11 running on 64bit Amazon Linux 2023";
		PlatformFilter expectedFilter = PlatformFilter.builder().type("PlatformName").operator("=")
				.values(expectedPlatformName).build();
		ListPlatformVersionsRequest expectedRequest = ListPlatformVersionsRequest.builder().filters(expectedFilter)
				.build();

		// No platform found with that name
		List<PlatformSummary> expectedSummaries = new LinkedList<>();
		ListPlatformVersionsResponse expectedResult = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(expectedRequest)).thenReturn(expectedResult);

		assertThrows(IllegalArgumentException.class, () -> {
			// call under test
			builder.getActualBeanstalkAmazonLinuxPlatform();
		});

	}

	@Test
	public void testGetActualBeanstalkBeanstalkPlatformOverrideNotLatest() {
		// we explicitly request 3.4.6, which is not the latest version, expected is
		// 3.4.6 and log msg
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("3.4.6");
		String expectedPlatformName = "Tomcat 9.0 with Corretto 11 running on 64bit Amazon Linux 2023";
		PlatformFilter expectedFilter = PlatformFilter.builder().type("PlatformName").operator("=")
				.values(expectedPlatformName).build();
		ListPlatformVersionsRequest expectedRequest = ListPlatformVersionsRequest.builder().filters(expectedFilter)
				.build();
		List<PlatformSummary> expectedSummaries = new LinkedList<>();
		expectedSummaries.add(PlatformSummary.builder().platformVersion("3.4.6").build());
		expectedSummaries.add(PlatformSummary.builder().platformVersion("3.4.7").build());
		ListPlatformVersionsResponse expectedResult = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(expectedRequest)).thenReturn(expectedResult);

		// call under test
		String actualVersion = builder.getActualBeanstalkAmazonLinuxPlatform();
		assertEquals("3.4.6", actualVersion);
		verify(mockLogger).info(anyString());
	}

	@Test
	public void testGetActualBeanstalkBeanstalkPlatformOverrideLatest() {
		// we explicitely request 3.4.6, which is the latest version, expected is 3.4.6
		// and do not log msg
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("3.4.6");
		String expectedPlatformName = "Tomcat 9.0 with Corretto 11 running on 64bit Amazon Linux 2023";
		PlatformFilter expectedFilter = PlatformFilter.builder().type("PlatformName").operator("=")
				.values(expectedPlatformName).build();
		ListPlatformVersionsRequest expectedRequest = ListPlatformVersionsRequest.builder().filters(expectedFilter)
				.build();
		List<PlatformSummary> expectedSummaries = new LinkedList<>();
		expectedSummaries.add(PlatformSummary.builder().platformVersion("3.4.5").build());
		expectedSummaries.add(PlatformSummary.builder().platformVersion("3.4.6").build());
		ListPlatformVersionsResponse expectedResult = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(expectedRequest)).thenReturn(expectedResult);

		// call under test
		String actualVersion = builder.getActualBeanstalkAmazonLinuxPlatform();
		assertEquals("3.4.6", actualVersion);
		verify(mockLogger, never()).info(anyString());
	}

	@Test
	public void testGetActualBeanstalkBeanstalkPlatformLatest() {
		// we request latest, expected is 3.4.6 and do not log msg
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("latest");
		String expectedPlatformName = "Tomcat 9.0 with Corretto 11 running on 64bit Amazon Linux 2023";
		PlatformFilter expectedFilter = PlatformFilter.builder().type("PlatformName").operator("=")
				.values(expectedPlatformName).build();
		ListPlatformVersionsRequest expectedRequest = ListPlatformVersionsRequest.builder().filters(expectedFilter)
				.build();
		List<PlatformSummary> expectedSummaries = new LinkedList<>();
		PlatformSummary summary = PlatformSummary.builder().platformVersion("3.4.5").build();
		expectedSummaries.add(summary);
		summary = PlatformSummary.builder().platformVersion("3.4.6").build();
		expectedSummaries.add(summary);
		ListPlatformVersionsResponse expectedResult = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(expectedRequest)).thenReturn(expectedResult);

		// call under test
		String actualVersion = builder.getActualBeanstalkAmazonLinuxPlatform();
		assertEquals("3.4.6", actualVersion);
		verify(mockLogger, never()).info(anyString());
	}

	@Test
	public void testValidateConfig() {
		setupValidBeanstalkConfig();
		// call under test
		builder.getActualBeanstalkAmazonLinuxPlatform();
	}

	@Test
	public void testCreateDatabaseDescriptorsWithProd() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn("prod");
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(1);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.gp3.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(1000);

		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);

		// call under test
		DatabaseDescriptor[] results = builder.createDatabaseDescriptors();
		DatabaseDescriptor[] expected = new DatabaseDescriptor[] {
				// repo
				new DatabaseDescriptor().withAllocatedStorage(4).withBackupRetentionPeriodDays(7).withDbIops(-1)
						.withDbThroughput(-1).withDbName("prod101")
						.withDbStorageType(DatabaseStorageType.standard.name()).withInstanceClass("db.t2.small")
						.withInstanceIdentifier("prod-101-db").withMaxAllocatedStorage(8).withMultiAZ(true)
						.withResourceName("prod101RepositoryDB").withSnapshotIdentifier(null)
						.withDeletionPolicy(DeletionPolicy.Snapshot)
						.withDiskQueueDepthThreshold(50),
				// tables
				new DatabaseDescriptor().withAllocatedStorage(3).withBackupRetentionPeriodDays(1).withDbIops(1000)
						.withDbThroughput(1000).withDbName("prod101").withDbStorageType(DatabaseStorageType.gp3.name())
						.withInstanceClass("db.t2.micro").withInstanceIdentifier("prod-101-table-0")
						.withMaxAllocatedStorage(6).withMultiAZ(false).withResourceName("prod101Table0RepositoryDB")
						.withSnapshotIdentifier(null).withDeletionPolicy(DeletionPolicy.Snapshot)
						.withDiskQueueDepthThreshold(175) };
		assertEquals(2, results.length);
		assertEquals(expected[0], results[0]);
		assertEquals(expected[1], results[1]);
	}

	@Test
	public void testCreateDatabaseDescriptorsWithDev() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn("dev");
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(1);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.gp3.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(1000);

		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);

		// call under test
		DatabaseDescriptor[] results = builder.createDatabaseDescriptors();
		DatabaseDescriptor[] expected = new DatabaseDescriptor[] {
				// repo
				new DatabaseDescriptor().withAllocatedStorage(4).withBackupRetentionPeriodDays(7).withDbIops(-1)
						.withDbThroughput(-1).withDbName("dev101")
						.withDbStorageType(DatabaseStorageType.standard.name()).withInstanceClass("db.t2.small")
						.withInstanceIdentifier("dev-101-db").withMaxAllocatedStorage(8).withMultiAZ(true)
						.withResourceName("dev101RepositoryDB").withSnapshotIdentifier(null)
						.withDeletionPolicy(DeletionPolicy.Delete)
						.withDiskQueueDepthThreshold(50),
				// tables
				new DatabaseDescriptor().withAllocatedStorage(3).withBackupRetentionPeriodDays(0).withDbIops(1000)
						.withDbThroughput(1000).withDbName("dev101").withDbStorageType(DatabaseStorageType.gp3.name())
						.withInstanceClass("db.t2.micro").withInstanceIdentifier("dev-101-table-0")
						.withMaxAllocatedStorage(6).withMultiAZ(false).withResourceName("dev101Table0RepositoryDB")
						.withSnapshotIdentifier(null).withDeletionPolicy(DeletionPolicy.Delete)
						.withDiskQueueDepthThreshold(175) };
		assertEquals(2, results.length);
		assertEquals(expected[0], results[0]);
		assertEquals(expected[1], results[1]);
	}

	/**
	 * The subnet group is shared by every database of the stack, so the zones must be resolved from the
	 * distinct set of DB instance classes (PLFM-9965).
	 */
	@Test
	public void testGetDatabaseSubnets() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn("subnet1, subnet2, subnet4");
		setupDatabaseSubnets();
		// the two table databases share an instance class, which must not be looked up twice
		DatabaseDescriptor[] descriptors = new DatabaseDescriptor[] {
				new DatabaseDescriptor().withInstanceClass("db.t2.small"),
				new DatabaseDescriptor().withInstanceClass("db.t2.micro"),
				new DatabaseDescriptor().withInstanceClass("db.t2.micro") };

		// call under test
		String subnets = builder.getDatabaseSubnets(descriptors);

		assertEquals(EXPECTED_DATABASE_SUBNETS_STRING, subnets);
		verify(mockRdsClientWrapper).getAvailableSubnetsForDBInstanceClasses(RDS_ENGINE, RDS_ENGINE_VERSION,
				List.of("db.t2.small", "db.t2.micro"), List.of("subnet1", "subnet2", "subnet4"),
				RDS_MINIMUM_SUBNET_COUNT);
	}

	/**
	 * A completed stack does not guarantee the databases match the template, so every descriptor is
	 * checked against the deployed instance (PLFM-9965).
	 */
	@Test
	public void testValidateDatabases() {
		DatabaseDescriptor[] descriptors = new DatabaseDescriptor[] {
				new DatabaseDescriptor().withInstanceIdentifier("dev-101-db").withMultiAZ(true),
				new DatabaseDescriptor().withInstanceIdentifier("dev-101-table-0").withMultiAZ(false) };

		// call under test
		builder.validateDatabases(descriptors);

		verify(mockRdsClientWrapper).validateMultiAZ("dev-101-db", true);
		verify(mockRdsClientWrapper).validateMultiAZ("dev-101-table-0", false);
	}

	@Test
	public void testBuildEnvironmentsWithoutTTL() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.empty());

		EnvironmentDescriptor e1 = new EnvironmentDescriptor().withName("repo");
		EnvironmentDescriptor e2 = new EnvironmentDescriptor().withName("portal");
		doReturn(List.of(e1, e2)).when(builderSpy).createEnvironments(any());

		VelocityContext mockContext = Mockito.mock(VelocityContext.class);
		doReturn(mockContext).when(builderSpy).createEnvironmentContext(any(), any());

		doNothing().when(builderSpy).buildAndDeployStack(any(), any(), any(), any());

		// call under test
		builderSpy.buildEnvironments(sharedResouces, Collections.emptyList());

		verify(mockSecretBuilder).createSecrets();
		verify(mockTimeToLive).createTimeToLiveParameter();
		verify(builderSpy).createEnvironments(secretsSouce);
		verify(builderSpy, times(2)).buildAndDeployStack(any(), any(), any(), any());
		verify(builderSpy).buildAndDeployStack(mockContext, e1.getName(), TEMPLATE_BEANSTALK_ENVIRONMENT, null);
		verify(builderSpy).buildAndDeployStack(mockContext, e2.getName(), TEMPLATE_BEANSTALK_ENVIRONMENT, null);
	}

	@Test
	public void testBuildEnvironmentsWithTTL() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		Parameter ttl = Parameter.builder().parameterKey("ttl").parameterValue("value").build();
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.of(ttl));

		EnvironmentDescriptor e1 = new EnvironmentDescriptor().withName("repo");
		EnvironmentDescriptor e2 = new EnvironmentDescriptor().withName("portal");
		doReturn(List.of(e1, e2)).when(builderSpy).createEnvironments(any());

		VelocityContext mockContext = Mockito.mock(VelocityContext.class);
		doReturn(mockContext).when(builderSpy).createEnvironmentContext(any(), any());

		doNothing().when(builderSpy).buildAndDeployStack(any(), any(), any(), any());

		// call under test
		builderSpy.buildEnvironments(sharedResouces, Collections.emptyList());

		verify(mockSecretBuilder).createSecrets();
		verify(mockTimeToLive).createTimeToLiveParameter();
		verify(builderSpy).createEnvironments(secretsSouce);
		verify(builderSpy, times(2)).buildAndDeployStack(any(), any(), any(), any());
		verify(builderSpy).buildAndDeployStack(mockContext, e1.getName(), TEMPLATE_BEANSTALK_ENVIRONMENT, ttl);
		verify(builderSpy).buildAndDeployStack(mockContext, e2.getName(), TEMPLATE_BEANSTALK_ENVIRONMENT, ttl);
	}

	@Test
	public void testCreateEcsEnvironments() {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("ECS_FARGATE");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_CPU)).thenReturn(1024);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_MEMORY)).thenReturn(4096);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_CONTAINER_PORT)).thenReturn(8443);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName())).thenReturn(0);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName())).thenReturn(1);
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName())).thenReturn(2);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		// call under test
		List<EcsEnvironmentDescriptor> descriptors = builder.createEcsEnvironments();
		assertNotNull(descriptors);
		assertEquals(3, descriptors.size());
		// repo
		EcsEnvironmentDescriptor desc = descriptors.get(0);
		assertEquals("repo", desc.getType());
		assertEquals("repo-dev-101-0", desc.getName());
		assertEquals("RepoDev1010", desc.getRefName());
		assertEquals("url-repo", desc.getHealthCheckUrl());
		assertEquals(1, desc.getMinTasks());
		assertEquals(2, desc.getMaxTasks());
		assertEquals(1024, desc.getCpu());
		assertEquals(4096, desc.getMemory());
		assertEquals(8443, desc.getContainerPort());
		assertEquals("synapes.org", desc.getHostedZone());
		assertEquals("the:ssl:arn", desc.getSslCertificateARN());
		// buildEcsEnvironments builds the image from this version
		assertEquals("version-repo", desc.getVersion());
		assertFalse(desc.isPrebuiltImage());
		assertNull(desc.getDockerImageUri());

		// workers
		desc = descriptors.get(1);
		assertEquals("workers", desc.getType());
		assertEquals("workers-dev-101-0", desc.getName());
		assertEquals("WorkersDev1010", desc.getRefName());
		assertEquals("url-workers", desc.getHealthCheckUrl());
		assertEquals("version-workers", desc.getVersion());

		// portal
		desc = descriptors.get(2);
		assertEquals("portal", desc.getType());
		assertEquals("portal-dev-101-0", desc.getName());
		assertEquals("PortalDev1010", desc.getRefName());
		assertEquals("url-portal", desc.getHealthCheckUrl());
		assertEquals("version-portal", desc.getVersion());
		// The configuration alone describes the environments
		verify(mockDockerImageBuilder, never()).buildAndPushImage(any(), any(), anyInt(), any(), any());
	}

	@Test
	public void testCreateEcsEnvironmentContext() {

		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config
				.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()))
				.thenReturn(0);

		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(config.getProperty("org.sagebionetworks.cloudfront.private.key.id")).thenReturn("dataCdnPrivateKeyId");
		when(config.getProperty("org.sagebionetworks.oauth2.sagebio.discoveryDocument"))
				.thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockLoadBalancerAlarmsConfig.getOrDefault(any(), any())).thenReturn(java.util.Collections.emptyList());

		EcsEnvironmentDescriptor environment = new EcsEnvironmentDescriptor()
				.withType(EnvironmentType.REPOSITORY_SERVICES).withName("repo-dev-101-0").withRefName("RepoDev1010")
				.withNumber(0).withCpu(1024).withMemory(4096).withContainerPort(8443);

		// call under test
		VelocityContext context = builder.createEcsEnvironmentContext(sharedResouces, environment);

		assertNotNull(context);
		assertEquals("dev", context.get(STACK));
		assertEquals("101", context.get(INSTANCE));
		assertEquals("Green", context.get(VPC_SUBNET_COLOR));
		assertEquals("us-east-1-synapse-dev-vpc-2", context.get(VPC_EXPORT_PREFIX));
		assertEquals("us-east-1-dev-101-shared-resources", context.get(SHARED_EXPORT_PREFIX));
		assertEquals("us-east-1-synapse-dev-global-resources", context.get(GLOBAL_RESOURCES_EXPORT_PREFIX));
		assertEquals(environment, context.get(ENVIRONMENT));
		assertEquals(0, context.get(REPO_BEANSTALK_NUMBER));
		assertEquals(keyAlias, context.get(STACK_CMK_ALIAS));
		assertEquals(databaseEndpointSuffix, context.get(DB_ENDPOINT_SUFFIX));
		assertEquals("https://oauthendpoint", context.get(OAUTH_ENDPOINT));
		assertEquals("data.dev.sagebase.org", context.get(CTXT_KEY_DATA_CDN_DOMAIN_NAME));
		assertEquals("https://static.dev.sagebase.org/email-images", context.get(CTXT_KEY_EMAIL_IMAGES_BASE_URL));
		assertEquals("dataCdnPrivateKeyId", context.get(CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID));
		assertEquals("discoveryDocumentUrl", context.get(CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL));
		assertEquals("docusignApiBasePath", context.get(CTXT_KEY_DOCUSIGN_API_BASE_PATH));
		assertEquals("docusignOauthBasePath", context.get(CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH));
		assertEquals(EXPECTED_SUBNETS, context.get("ecsSubnetsList"));
		assertNotNull(context.get("targetGroup"));
		assertNotNull(context.get(CLOUDWATCH_LOGS_DESCRIPTORS));
		assertNotNull(context.get(LOAD_BALANCER_ALARMS));
	}

	@Test
	public void testBuildEcsEnvironmentsWithoutTTL() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("ECS_FARGATE");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.empty());

		EcsEnvironmentDescriptor e1 = new EcsEnvironmentDescriptor().withName("repo")
				.withType(EnvironmentType.REPOSITORY_SERVICES).withVersion("version-repo");
		EcsEnvironmentDescriptor e2 = new EcsEnvironmentDescriptor().withName("portal").withType(EnvironmentType.PORTAL)
				.withPrebuiltImageTag(PORTAL_IMAGE_TAG).withDockerImageUri(PORTAL_IMAGE_URI);
		String repoImageUri = "123456.dkr.ecr.us-east-1.amazonaws.com/dev-synapse-repo:dev-101-version-repo-0";
		when(mockDockerImageBuilder.buildAndPushImage(EnvironmentType.REPOSITORY_SERVICES, "version-repo", 0, stack,
				instance)).thenReturn(repoImageUri);

		VelocityContext mockContext = Mockito.mock(VelocityContext.class);
		doReturn(mockContext).when(builderSpy).createEcsEnvironmentContext(any(), any());

		doNothing().when(builderSpy).buildAndDeployStack(any(), any(), any(), any());
		when(mockCloudFormationClientWrapper.waitForStackToComplete(anyString()))
				.thenReturn(Optional.of(sharedResouces));

		// call under test
		builderSpy.buildEnvironments(sharedResouces, List.of(e1, e2));

		verify(mockSecretBuilder).createSecrets();
		verify(mockTimeToLive).createTimeToLiveParameter();
		// The WAR-built image is built here; the prebuilt one was resolved before the shared stack
		assertEquals(repoImageUri, e1.getDockerImageUri());
		assertEquals(PORTAL_IMAGE_URI, e2.getDockerImageUri());
		verify(mockDockerImageBuilder).buildAndPushImage(any(), any(), anyInt(), any(), any());
		// secrets go to repo/workers only
		assertEquals(secretsSouce, e1.getSecretsSource());
		assertNull(e2.getSecretsSource());
		verify(builderSpy, times(2)).buildAndDeployStack(any(), any(), any(), any());
		verify(builderSpy).buildAndDeployStack(mockContext, e1.getName(), TEMPLATE_ECS_FARGATE_ENVIRONMENT, null);
		verify(builderSpy).buildAndDeployStack(mockContext, e2.getName(), TEMPLATE_ECS_FARGATE_ENVIRONMENT, null);
		// ECS waits for stacks to complete
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("repo");
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("portal");
	}

	@Test
	public void testBuildEcsEnvironmentsWithTTL() throws InterruptedException {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("ECS_FARGATE");
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		Parameter ttl = Parameter.builder().parameterKey("ttl").parameterValue("value").build();
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.of(ttl));

		EcsEnvironmentDescriptor e1 = new EcsEnvironmentDescriptor().withName("repo")
				.withType(EnvironmentType.REPOSITORY_SERVICES).withVersion("version-repo");
		EcsEnvironmentDescriptor e2 = new EcsEnvironmentDescriptor().withName("portal").withType(EnvironmentType.PORTAL)
				.withPrebuiltImageTag(PORTAL_IMAGE_TAG);

		VelocityContext mockContext = Mockito.mock(VelocityContext.class);
		doReturn(mockContext).when(builderSpy).createEcsEnvironmentContext(any(), any());

		doNothing().when(builderSpy).buildAndDeployStack(any(), any(), any(), any());
		when(mockCloudFormationClientWrapper.waitForStackToComplete(anyString()))
				.thenReturn(Optional.of(sharedResouces));

		// call under test
		builderSpy.buildEnvironments(sharedResouces, List.of(e1, e2));

		verify(mockSecretBuilder).createSecrets();
		verify(mockTimeToLive).createTimeToLiveParameter();
		verify(builderSpy, times(2)).buildAndDeployStack(any(), any(), any(), any());
		verify(builderSpy).buildAndDeployStack(mockContext, e1.getName(), TEMPLATE_ECS_FARGATE_ENVIRONMENT, ttl);
		verify(builderSpy).buildAndDeployStack(mockContext, e2.getName(), TEMPLATE_ECS_FARGATE_ENVIRONMENT, ttl);
		// ECS waits for stacks to complete
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("repo");
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("portal");
	}

	private void setupValidBeanstalkConfig() {
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA)).thenReturn("11");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT)).thenReturn("9.0");
		when(config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX)).thenReturn("3.4.7");
		String expectedPlatformName = "Tomcat 9.0 with Corretto 11 running on 64bit Amazon Linux 2023";
		PlatformFilter expectedFilter = PlatformFilter.builder().type("PlatformName").operator("=")
				.values(expectedPlatformName).build();
		ListPlatformVersionsRequest expectedRequest = ListPlatformVersionsRequest.builder().filters(expectedFilter)
				.build();
		List<PlatformSummary> expectedSummaries = new LinkedList<>();
		PlatformSummary summary = PlatformSummary.builder().platformVersion("3.4.7").build();
		expectedSummaries.add(summary);
		ListPlatformVersionsResponse expectedResult = ListPlatformVersionsResponse.builder()
				.platformSummaryList(expectedSummaries).build();
		when(mockBeanstalkClient.listPlatformVersions(expectedRequest)).thenReturn(expectedResult);
	}

	@Test
	public void testBuildEcsEnvironmentTemplateWithEmailImagesBaseUrl() throws Exception {

		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("ECS_FARGATE");
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_CPU)).thenReturn(1024);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_MEMORY)).thenReturn(4096);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_CONTAINER_PORT)).thenReturn(8443);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName())).thenReturn(0);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName())).thenReturn(1);
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName())).thenReturn(2);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config
				.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()))
				.thenReturn(0);

		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(config.getProperty("org.sagebionetworks.cloudfront.private.key.id")).thenReturn("dataCdnPrivateKeyId");
		when(config.getProperty("org.sagebionetworks.oauth2.sagebio.discoveryDocument"))
				.thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockLoadBalancerAlarmsConfig.getOrDefault(any(), any())).thenReturn(java.util.Collections.emptyList());

		EcsEnvironmentDescriptor environment = builder.createEcsEnvironments().get(0)
				.withDockerImageUri("123456.dkr.ecr.us-east-1.amazonaws.com/dev-synapse-repo:dev-101-version-repo-0")
				.withSecretsSource(secretsSouce);
		VelocityContext context = builder.createEcsEnvironmentContext(sharedResouces, environment);
		StringWriter writer = new StringWriter();

		// call under test
		velocityEngine.getTemplate(TEMPLATE_ECS_FARGATE_ENVIRONMENT).merge(context, writer);

		String template = writer.toString();
		assertTrue(template.contains("\"Name\": \"org.sagebionetworks.email.images.base.url\""));
		assertTrue(template.contains("\"Value\": \"https://static.dev.sagebase.org/email-images\""));
	}

	@Test
	public void testBuildAndDeployDevWithEmailImagesBaseUrl() throws Exception {


		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(
				Optional.of(Parameter.builder().parameterKey(PARAM_KEY_TIME_TO_LIVE).parameterValue("NONE").build()));

		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(15000);
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);

		for (EnvironmentType type : EnvironmentType.values()) {
			String version = "version-" + type.getShortName();
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName())).thenReturn(version);
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");

		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");

		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);

		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true"); // does not matter if
																									// dev
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		String[] noSnapshots = new String[] { NOSNAPSHOT };
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS)).thenReturn(noSnapshots);
		setupValidBeanstalkConfig();
		setupDatabaseSubnets();
		List<String> EXPECTED_SUBNETS = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString()))
				.thenReturn(String.join(",", EXPECTED_SUBNETS));
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any())).thenReturn(EXPECTED_SUBNETS);
		stack = "dev";
		configureStack(stack);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);

		// call under test
		builder.buildAndDeploy();

		verify(mockCloudFormationClientWrapper, times(4)).createOrUpdateStack(requestCaptor.capture());
		Map<String, String> templatesByStackName = requestCaptor.getAllValues().stream()
				.collect(Collectors.toMap(CreateOrUpdateStackRequest::getStackName, CreateOrUpdateStackRequest::getTemplateBody));
		String optionName = "\"OptionName\": \"org.sagebionetworks.email.images.base.url\"";
		String optionValue = "\"Value\": \"https://static.dev.sagebase.org/email-images\"";
		for (String stackName : List.of("repo-dev-101-0", "workers-dev-101-0")) {
			assertTrue(templatesByStackName.get(stackName).contains(optionName), stackName);
			assertTrue(templatesByStackName.get(stackName).contains(optionValue), stackName);
		}
		// The portal does not send emails so it is not given the setting
		assertFalse(templatesByStackName.get("portal-dev-101-0").contains(optionName));
	}

	/**
	 * Stubs everything buildAndDeploy() reads for a prod stack that builds repo, workers and portal
	 * with the given global deployment target. Combine with setupBeanstalkEnvironments() and/or
	 * setupEcsEnvironments() for the targets the environments resolve to.
	 */
	private void setupBuildAndDeployProd(DeploymentTarget globalTarget) throws InterruptedException {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn(globalTarget.name());
		when(mockStackTagsProvider.getStackTags(config)).thenReturn(expectedTags);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(mockSecretBuilder.getRepositoryDatabasePassword()).thenReturn("somePassword");

		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE)).thenReturn(4);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(8);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS)).thenReturn("db.t2.small");
		when(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ)).thenReturn(true);
		when(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.standard.name());
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS)).thenReturn(-1);
		when(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT)).thenReturn(-1);

		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE)).thenReturn(3);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE)).thenReturn(6);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT)).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).thenReturn("db.t2.micro");
		when(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE)).thenReturn(DatabaseStorageType.io1.name());
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS)).thenReturn(1000);
		when(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT)).thenReturn(15000);

		for (EnvironmentType type : EnvironmentType.values()) {
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName())).thenReturn(0);
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName())).thenReturn(0);
			when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName())).thenReturn(0);
			// A prebuilt image reads neither its WAR version nor, when it has an ECS health check URL, this one.
			lenient().when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName()))
					.thenReturn("version-" + type.getShortName());
			lenient().when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName()))
					.thenReturn("url-" + type.getShortName());
			when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName())).thenReturn("the:ssl:arn");
			when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName())).thenReturn("synapes.org");
		}

		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);
		when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);
		when(config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING)).thenReturn("true");
		when(config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER)).thenReturn(NOSNAPSHOT);
		when(config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS))
				.thenReturn(new String[] { NOSNAPSHOT });
		setupDatabaseSubnets();
		List<String> subnets = Arrays.asList("subnet1", "subnet2", "subnet4");
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString())).thenReturn(String.join(",", subnets));
		configureStack("prod");
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE)).thenReturn("r6g.xlarge");
		when(config.getProperty(PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE)).thenReturn("m6g.large");
		when(config.getIntegerProperty(PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT)).thenReturn(2);
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceTypes(eq(List.of("r6g.xlarge", "m6g.large")), any(),
				eq(2))).thenReturn(subnets);
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("CdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
	}

	private void setupBeanstalkEnvironments() {
		when(config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN)).thenReturn(imagePipelineArn);
		when(mockImageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn)).thenReturn(imageId);
		when(mockArtifactCopy.copyArtifactIfNeeded(any(), any(), anyInt()))
				.thenReturn(new SourceBundle("bucket", "key-one"));
		when(config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE)).thenReturn("t2.medium");
		when(config.getIntegerProperty(PROPERTY_KEY_EC2_INSTANCE_MEMORY)).thenReturn(0);
		when(mockElasticBeanstalkSolutionStackNameProvider.getSolutionStackName(anyString(), anyString(), anyString()))
				.thenReturn("fake stack");
		setupValidBeanstalkConfig();
		when(mockEc2ClientWrapper.getAvailableSubnetsForInstanceType(anyString(), any()))
				.thenReturn(Arrays.asList("subnet1", "subnet2", "subnet4"));
	}

	/**
	 * Stubs the global ECS sizing, the load balancer alarms and an image build for ECS environments
	 * that run a WAR-built image.
	 */
	private void setupWarBuiltEcsEnvironments() {
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_CPU)).thenReturn(8192);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_MEMORY)).thenReturn(24576);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_CONTAINER_PORT)).thenReturn(443);
		when(mockLoadBalancerAlarmsConfig.getOrDefault(any(), any())).thenReturn(Collections.emptyList());
		when(mockDockerImageBuilder.buildAndPushImage(any(), any(), anyInt(), any(), any()))
				.thenAnswer(invocation -> "123456.dkr.ecr.us-east-1.amazonaws.com/prod-synapse-"
						+ invocation.<EnvironmentType>getArgument(0).getShortName() + ":prod-101-"
						+ invocation.getArgument(1) + "-" + invocation.getArgument(2));
	}

	/**
	 * Stubs every optional property (Configuration.getOptionalProperty) at once, so that properties
	 * read before or after the ones a test sets cannot trip strict stubbing.
	 */
	private void stubOptionalProperties(Map<String, String> properties) {
		when(config.getOptionalProperty(anyString()))
				.thenAnswer(invocation -> Optional.ofNullable(properties.get(invocation.<String>getArgument(0))));
	}

	/**
	 * The properties of repo-defaults.properties, which every deployment starts from.
	 */
	private static Map<String, String> shippedDefaults() {
		return Maps.fromProperties(PropertyUtils.loadPropertiesFromClasspath(DEFAULT_REPO_PROPERTIES));
	}

	/**
	 * The shipped defaults plus what a deployment sets to run the portal on ECS from a prebuilt image.
	 * The property names are spelled out because operators pass them to Stack-Builder.
	 */
	private static Map<String, String> prebuiltPortalProperties() {
		Map<String, String> properties = new HashMap<>(shippedDefaults());
		properties.put("org.sagebionetworks.deployment.target.portal", "ECS_FARGATE");
		properties.put("org.sagebionetworks.ecs.image.tag.portal", PORTAL_IMAGE_TAG);
		return properties;
	}

	private static Map<String, String> readGoldenDigests(String scenario) throws IOException {
		Map<String, String> digests = new TreeMap<>();
		try (InputStream in = RepositoryTemplateBuilderImplTest.class.getResourceAsStream(GOLDEN_TEMPLATE_DIGESTS)) {
			for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
				String[] digestAndName = line.split("\\s+");
				if (digestAndName[1].startsWith(scenario + "/")) {
					digests.put(digestAndName[1], digestAndName[0]);
				}
			}
		}
		return digests;
	}

	/**
	 * The SHA-256 digest of a template, after masking the UUID that BedrockGridAgentContextProvider
	 * puts in the shared template on every render. With the system property WRITE_RENDERS_PROPERTY set
	 * to true, the masked template is also written to RENDERS_DIRECTORY/fileName.
	 */
	private static String digestTemplate(String fileName, String templateBody) throws Exception {
		byte[] template = templateBody.replaceAll(UUID_PATTERN, "UUID").getBytes(StandardCharsets.UTF_8);
		if (Boolean.getBoolean(WRITE_RENDERS_PROPERTY)) {
			Path render = Paths.get(RENDERS_DIRECTORY, fileName);
			Files.createDirectories(render.getParent());
			Files.write(render, template);
		}
		byte[] digest = MessageDigest.getInstance("SHA-256").digest(template);
		return String.format("%064x", new BigInteger(1, digest));
	}

	private Map<String, String> captureTemplatesByStackName(int expectedStackCount) {
		verify(mockCloudFormationClientWrapper, times(expectedStackCount)).createOrUpdateStack(requestCaptor.capture());
		return requestCaptor.getAllValues().stream().collect(
				Collectors.toMap(CreateOrUpdateStackRequest::getStackName, CreateOrUpdateStackRequest::getTemplateBody));
	}

	/**
	 * Each template sent to CloudFormation must have the digest recorded under scenario/stack.json in
	 * GOLDEN_TEMPLATE_DIGESTS.
	 * <p>
	 * To change a pinned template on purpose, run
	 * {@code mvn test -Dtest=RepositoryTemplateBuilderImplTest -Dgolden.writeRenders=true} on the base
	 * branch and on the change, and diff the two target/golden-renders directories. The reviewer of the
	 * change must see that diff of the rendered JSON, because the digest file shows only new hashes.
	 * Then record the change's digests with
	 * {@code (cd target/golden-renders && sha256sum beanstalk/*.json ecs/*.json)}.
	 */
	private void assertTemplatesMatchGolden(String scenario, int expectedStackCount) throws Exception {
		Map<String, String> actualDigests = new TreeMap<>();
		for (Map.Entry<String, String> template : captureTemplatesByStackName(expectedStackCount).entrySet()) {
			String fileName = scenario + "/" + template.getKey() + ".json";
			actualDigests.put(fileName, digestTemplate(fileName, template.getValue()));
		}
		assertEquals(readGoldenDigests(scenario), actualDigests, "A rendered template differs from its golden digest;"
				+ " run with -D" + WRITE_RENDERS_PROPERTY + "=true to write the renders to " + RENDERS_DIRECTORY);
	}

	/**
	 * A prod stack on Beanstalk with the shipped defaults and no deployment-specific per-type
	 * property renders the pinned templates.
	 */
	@Test
	public void testBuildAndDeployBeanstalkMatchesGolden() throws Exception {
		setupBuildAndDeployProd(DeploymentTarget.BEANSTALK);
		setupBeanstalkEnvironments();
		stubOptionalProperties(shippedDefaults());

		// call under test
		builder.buildAndDeploy();

		assertTemplatesMatchGolden("beanstalk", 4);
	}

	/**
	 * A prod stack on ECS with WAR-built images, the shipped defaults and no deployment-specific
	 * per-type property renders the pinned templates.
	 */
	@Test
	public void testBuildAndDeployEcsMatchesGolden() throws Exception {
		setupBuildAndDeployProd(DeploymentTarget.ECS_FARGATE);
		setupWarBuiltEcsEnvironments();
		stubOptionalProperties(shippedDefaults());

		// call under test
		builder.buildAndDeploy();

		assertTemplatesMatchGolden("ecs", 4);
	}

	@Test
	public void testGetDeploymentTargetDefaultsToGlobal() {
		for (DeploymentTarget globalTarget : DeploymentTarget.values()) {
			when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn(globalTarget.name());
			for (EnvironmentType type : EnvironmentType.values()) {
				// call under test
				assertEquals(globalTarget, builder.getDeploymentTarget(type), type.name());
			}
		}
	}

	@Test
	public void testGetDeploymentTargetPerType() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		stubOptionalProperties(Map.of("org.sagebionetworks.deployment.target.portal", "ECS_FARGATE"));

		// call under test
		assertEquals(DeploymentTarget.ECS_FARGATE, builder.getDeploymentTarget(EnvironmentType.PORTAL));
		assertEquals(DeploymentTarget.BEANSTALK, builder.getDeploymentTarget(EnvironmentType.REPOSITORY_SERVICES));
		assertEquals(DeploymentTarget.BEANSTALK, builder.getDeploymentTarget(EnvironmentType.REPOSITORY_WORKERS));
		assertEquals(DeploymentTarget.BEANSTALK, builder.getRepositoryAndWorkersDeploymentTarget());
		assertTrue(builder.isAnyEnvironmentDeployedTo(DeploymentTarget.BEANSTALK));
		assertTrue(builder.isAnyEnvironmentDeployedTo(DeploymentTarget.ECS_FARGATE));
	}

	@Test
	public void testGetRepositoryAndWorkersDeploymentTargetMismatch() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		stubOptionalProperties(Map.of("org.sagebionetworks.deployment.target.workers", "ECS_FARGATE"));

		IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
			// call under test
			builder.getRepositoryAndWorkersDeploymentTarget();
		});
		assertEquals("repo and workers share an IAM role, so they must use the same deployment target, but repo uses"
				+ " BEANSTALK and workers uses ECS_FARGATE", exception.getMessage());
	}

	@Test
	public void testGetPerTypeProperty() {
		when(config.getProperty(PROPERTY_KEY_ECS_TASK_CPU)).thenReturn("8192");
		stubOptionalProperties(Map.of("org.sagebionetworks.ecs.task.cpu.portal", "1024"));

		// call under test
		assertEquals("1024",
				builder.getPerTypeProperty(PROPERTY_KEY_ECS_TASK_CPU_PER_TYPE, EnvironmentType.PORTAL, PROPERTY_KEY_ECS_TASK_CPU));
		assertEquals("8192", builder.getPerTypeProperty(PROPERTY_KEY_ECS_TASK_CPU_PER_TYPE,
				EnvironmentType.REPOSITORY_SERVICES, PROPERTY_KEY_ECS_TASK_CPU));
	}

	@Test
	public void testGetPrebuiltImageTagPortalOnly() {
		stubOptionalProperties(Map.of("org.sagebionetworks.ecs.image.tag.repo", "repo-tag",
				"org.sagebionetworks.ecs.image.tag.workers", "workers-tag", "org.sagebionetworks.ecs.image.tag.portal",
				PORTAL_IMAGE_TAG));

		// call under test
		assertEquals(Optional.of(PORTAL_IMAGE_TAG), builder.getPrebuiltImageTag(EnvironmentType.PORTAL));
		// The prebuilt-image contract is the portal's image, so repo and workers never read a tag
		assertEquals(Optional.empty(), builder.getPrebuiltImageTag(EnvironmentType.REPOSITORY_SERVICES));
		assertEquals(Optional.empty(), builder.getPrebuiltImageTag(EnvironmentType.REPOSITORY_WORKERS));
	}

	@Test
	public void testGetPrebuiltImageContainerPorts() {
		List<EcsEnvironmentDescriptor> environments = List.of(
				new EcsEnvironmentDescriptor().withType(EnvironmentType.REPOSITORY_SERVICES).withContainerPort(443),
				new EcsEnvironmentDescriptor().withType(EnvironmentType.PORTAL).withPrebuiltImageTag(PORTAL_IMAGE_TAG)
						.withContainerPort(3000));

		// call under test
		assertEquals(Set.of(3000), RepositoryTemplateBuilderImpl.getPrebuiltImageContainerPorts(environments));
		assertEquals(Collections.emptySet(),
				RepositoryTemplateBuilderImpl.getPrebuiltImageContainerPorts(environments.subList(0, 1)));
	}

	/**
	 * Stubs the per-environment properties createEcsEnvironments reads for the portal.
	 */
	private void setupPortalEnvironment() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + "portal")).thenReturn(0);
		when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + "portal")).thenReturn(1);
		when(config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + "portal")).thenReturn(2);
		when(config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + "portal")).thenReturn("the:ssl:arn");
		when(config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + "portal")).thenReturn("synapes.org");
	}

	@Test
	public void testCreateEcsEnvironmentsPrebuiltPortal() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		stubOptionalProperties(prebuiltPortalProperties());
		setupPortalEnvironment();

		// call under test
		List<EcsEnvironmentDescriptor> descriptors = builder.createEcsEnvironments();

		// repo and workers stay on Beanstalk
		assertEquals(1, descriptors.size());
		EcsEnvironmentDescriptor desc = descriptors.get(0);
		assertEquals("portal", desc.getType());
		assertEquals("portal-dev-101-0", desc.getName());
		assertEquals("PortalDev1010", desc.getRefName());
		assertTrue(desc.isPrebuiltImage());
		assertEquals(PORTAL_IMAGE_TAG, desc.getPrebuiltImageTag());
		assertEquals("HTTP", desc.getContainerProtocol());
		// The portal values of repo-defaults.properties
		assertEquals("/healthz", desc.getHealthCheckUrl());
		assertEquals(1024, desc.getCpu());
		assertEquals(2048, desc.getMemory());
		assertEquals(3000, desc.getContainerPort());
		assertEquals(1, desc.getMinTasks());
		assertEquals(2, desc.getMaxTasks());
		assertEquals("the:ssl:arn", desc.getSslCertificateARN());
		assertEquals("synapes.org", desc.getHostedZone());
		// A prebuilt image needs no WAR version, and resolvePrebuiltImages sets its URI
		assertNull(desc.getVersion());
		assertNull(desc.getDockerImageUri());
		verify(config, never()).getProperty(PROPERTY_KEY_BEANSTALK_VERSION + "portal");
		verifyZeroInteractions(mockDockerImageBuilder);
	}

	@Test
	public void testCreateEcsEnvironmentsPrebuiltHealthCheckFallsBackToBeanstalkUrl() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		Map<String, String> properties = prebuiltPortalProperties();
		properties.remove("org.sagebionetworks.ecs.health.check.url.portal");
		stubOptionalProperties(properties);
		setupPortalEnvironment();
		when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + "portal")).thenReturn("/");

		// call under test
		List<EcsEnvironmentDescriptor> descriptors = builder.createEcsEnvironments();

		assertEquals("/", descriptors.get(0).getHealthCheckUrl());
	}

	@Test
	public void testCreateEcsEnvironmentsWarBuiltPortalUsesGlobalSizing() {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		Map<String, String> properties = prebuiltPortalProperties();
		properties.remove("org.sagebionetworks.ecs.image.tag.portal");
		stubOptionalProperties(properties);
		setupPortalEnvironment();
		when(config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + "portal")).thenReturn("version-portal");
		when(config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + "portal")).thenReturn("url-portal");
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_CPU)).thenReturn(8192);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_MEMORY)).thenReturn(24576);
		when(config.getIntegerProperty(PROPERTY_KEY_ECS_CONTAINER_PORT)).thenReturn(443);

		// call under test
		List<EcsEnvironmentDescriptor> descriptors = builder.createEcsEnvironments();

		assertEquals(1, descriptors.size());
		EcsEnvironmentDescriptor desc = descriptors.get(0);
		assertFalse(desc.isPrebuiltImage());
		assertEquals("HTTPS", desc.getContainerProtocol());
		assertEquals("version-portal", desc.getVersion());
		// The image build bakes the global port and heap into a WAR-built image, so the portal keys don't apply
		assertEquals("url-portal", desc.getHealthCheckUrl());
		assertEquals(8192, desc.getCpu());
		assertEquals(24576, desc.getMemory());
		assertEquals(443, desc.getContainerPort());
	}

	@Test
	public void testResolvePrebuiltImages() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(mockDockerImageBuilder.getPrebuiltImageUri(EnvironmentType.PORTAL, stack, PORTAL_IMAGE_TAG))
				.thenReturn(PORTAL_IMAGE_URI);
		EcsEnvironmentDescriptor repo = new EcsEnvironmentDescriptor().withType(EnvironmentType.REPOSITORY_SERVICES)
				.withVersion("version-repo");
		EcsEnvironmentDescriptor portal = new EcsEnvironmentDescriptor().withType(EnvironmentType.PORTAL)
				.withPrebuiltImageTag(PORTAL_IMAGE_TAG);

		// call under test
		builder.resolvePrebuiltImages(List.of(repo, portal));

		assertEquals(PORTAL_IMAGE_URI, portal.getDockerImageUri());
		// buildEcsEnvironments builds the WAR-built image later
		assertNull(repo.getDockerImageUri());
		verify(mockDockerImageBuilder).getPrebuiltImageUri(any(), any(), any());
	}

	@Test
	public void testBuildAndDeployMissingPrebuiltImageDeploysNothing() throws Exception {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		stubOptionalProperties(prebuiltPortalProperties());
		setupPortalEnvironment();
		IllegalArgumentException missingImage = new IllegalArgumentException("missing");
		when(mockDockerImageBuilder.getPrebuiltImageUri(EnvironmentType.PORTAL, stack, PORTAL_IMAGE_TAG))
				.thenThrow(missingImage);

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			// call under test
			builder.buildAndDeploy();
		});

		assertSame(missingImage, exception);
		verify(mockCloudFormationClientWrapper, never()).createOrUpdateStack(any());
	}

	@Test
	public void testCreateEcsEnvironmentContextPrebuiltImage() {
		when(config.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(config.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR)).thenReturn(vpcSubnetColor);
		when(config.getProperty((PROPERTY_KEY_OAUTH_ENDPOINT))).thenReturn("https://oauthendpoint");
		when(config
				.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()))
				.thenReturn(0);
		when(mockSecretBuilder.getCMKAlias()).thenReturn(keyAlias);
		when(mockCloudFormationClientWrapper.getOutput(anyString(), anyString())).thenReturn("subnet1,subnet2");
		when(config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID)).thenReturn("dataCdnPrivateKeyId");
		when(config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT)).thenReturn("discoveryDocumentUrl");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH)).thenReturn("docusignApiBasePath");
		when(config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH)).thenReturn("docusignOauthBasePath");
		when(mockLoadBalancerAlarmsConfig.getOrDefault(any(), any())).thenReturn(Collections.emptyList());
		// The portal has Tomcat log descriptors, which only its WAR-built image writes
		lenient().when(mockCwlContextProvider.getLogDescriptors(any(EnvironmentType.class))).thenReturn(logDescriptors);

		EcsEnvironmentDescriptor environment = new EcsEnvironmentDescriptor().withType(EnvironmentType.PORTAL)
				.withName("portal-dev-101-0").withRefName("PortalDev1010").withNumber(0)
				.withPrebuiltImageTag(PORTAL_IMAGE_TAG);

		// call under test
		VelocityContext context = builder.createEcsEnvironmentContext(sharedResouces, environment);

		// No log sidecars: a prebuilt image logs to stdout
		assertEquals(Collections.emptyList(), context.get(CLOUDWATCH_LOGS_DESCRIPTORS));
	}

	@Test
	public void testBuildEnvironmentsMixedTargets() throws InterruptedException {
		when(config.getProperty(Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS)).thenReturn("BEANSTALK");
		stubOptionalProperties(prebuiltPortalProperties());
		when(mockSecretBuilder.createSecrets()).thenReturn(secretsSouce);
		when(mockTimeToLive.createTimeToLiveParameter()).thenReturn(Optional.empty());

		EnvironmentDescriptor repo = new EnvironmentDescriptor().withName("repo");
		EnvironmentDescriptor workers = new EnvironmentDescriptor().withName("workers");
		doReturn(List.of(repo, workers)).when(builderSpy).createEnvironments(any());
		EcsEnvironmentDescriptor portal = new EcsEnvironmentDescriptor().withName("portal")
				.withType(EnvironmentType.PORTAL).withPrebuiltImageTag(PORTAL_IMAGE_TAG).withDockerImageUri(PORTAL_IMAGE_URI);

		VelocityContext mockContext = Mockito.mock(VelocityContext.class);
		doReturn(mockContext).when(builderSpy).createEnvironmentContext(any(), any());
		doReturn(mockContext).when(builderSpy).createEcsEnvironmentContext(any(), any());
		doNothing().when(builderSpy).buildAndDeployStack(any(), any(), any(), any());
		when(mockCloudFormationClientWrapper.waitForStackToComplete(anyString()))
				.thenReturn(Optional.of(sharedResouces));

		// call under test
		List<String> names = builderSpy.buildEnvironments(sharedResouces, List.of(portal));

		assertEquals(List.of("repo", "workers", "portal"), names);
		verify(builderSpy).buildAndDeployStack(mockContext, "repo", TEMPLATE_BEANSTALK_ENVIRONMENT, null);
		verify(builderSpy).buildAndDeployStack(mockContext, "workers", TEMPLATE_BEANSTALK_ENVIRONMENT, null);
		verify(builderSpy).buildAndDeployStack(mockContext, "portal", TEMPLATE_ECS_FARGATE_ENVIRONMENT, null);
		// Only the ECS path waits for its stacks
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("portal");
		verify(mockCloudFormationClientWrapper, never()).waitForStackToComplete("repo");
		verify(mockCloudFormationClientWrapper, never()).waitForStackToComplete("workers");
	}

	/**
	 * Stubs buildAndDeploy() for prod with repo and workers on Beanstalk and the portal on ECS from a
	 * prebuilt image, configured by the given properties.
	 */
	private void setupPrebuiltPortalWithBeanstalkRepoAndWorkers(Map<String, String> properties)
			throws InterruptedException {
		setupBuildAndDeployProd(DeploymentTarget.BEANSTALK);
		setupBeanstalkEnvironments();
		stubOptionalProperties(properties);
		when(mockDockerImageBuilder.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", PORTAL_IMAGE_TAG))
				.thenReturn(PORTAL_IMAGE_URI);
		when(mockLoadBalancerAlarmsConfig.getOrDefault(any(), any())).thenReturn(Collections.emptyList());
	}

	private static JSONObject getSharedResource(Map<String, String> templates, String resourceName) {
		return new JSONObject(templates.get("prod-101-shared-resources")).getJSONObject("Resources")
				.getJSONObject(resourceName);
	}

	private static int countRulesForPort(JSONArray rules, String port) {
		int count = 0;
		for (int i = 0; i < rules.length(); i++) {
			JSONObject rule = rules.getJSONObject(i);
			if (port.equals(rule.getString("FromPort")) && port.equals(rule.getString("ToPort"))) {
				count++;
			}
		}
		return count;
	}

	/**
	 * The rules the shared template already has for 443 cover a prebuilt image on that port; a second
	 * rule for the same port would fail the stack.
	 */
	@Test
	public void testBuildAndDeployPrebuiltPortalOnPort443AddsNoRule() throws Exception {
		Map<String, String> properties = prebuiltPortalProperties();
		properties.put("org.sagebionetworks.ecs.container.port.portal", "443");
		setupPrebuiltPortalWithBeanstalkRepoAndWorkers(properties);

		// call under test
		builder.buildAndDeploy();

		Map<String, String> templates = captureTemplatesByStackName(4);
		JSONObject serviceGroup = getSharedResource(templates, "prod101ServiceSecurityGroup").getJSONObject("Properties");
		assertEquals(1, countRulesForPort(serviceGroup.getJSONArray("SecurityGroupIngress"), "443"));
		JSONObject loadBalancerGroup = getSharedResource(templates, "prod101LoadBalancerSecurityGroup")
				.getJSONObject("Properties");
		assertEquals(1, countRulesForPort(loadBalancerGroup.getJSONArray("SecurityGroupEgress"), "443"));
	}

	/**
	 * The portal's ECS task role serves internet traffic, so it holds only what the Node server needs:
	 * AppConfig reads, plus what ECS Exec needs to open a session and log it to the portal's log
	 * groups. It gets no secrets, so the CMK does not exempt it.
	 */
	@Test
	public void testBuildAndDeployEcsPortalTaskRoleIsLeastPrivilege() throws Exception {
		setupBuildAndDeployProd(DeploymentTarget.ECS_FARGATE);
		setupWarBuiltEcsEnvironments();
		stubOptionalProperties(shippedDefaults());

		// call under test
		builder.buildAndDeploy();

		Map<String, String> templates = captureTemplatesByStackName(4);
		JSONObject role = getSharedResource(templates, "prod101SynapesPortalEcsTaskRole").getJSONObject("Properties");
		assertFalse(role.has("ManagedPolicyArns"));
		JSONArray policies = role.getJSONArray("Policies");
		assertEquals(2, policies.length());
		JSONObject appConfigStatement = policies.getJSONObject(0).getJSONObject("PolicyDocument").getJSONArray("Statement")
				.getJSONObject(0);
		assertEquals("prod-101-portal-ecs-appconfig-policy", policies.getJSONObject(0).getString("PolicyName"));
		assertEquals(new JSONArray(List.of("appconfig:StartConfigurationSession", "appconfig:GetLatestConfiguration"))
				.toString(), appConfigStatement.getJSONArray("Action").toString());
		JSONObject execPolicy = policies.getJSONObject(1);
		assertEquals("prod-101-portal-ecs-exec-policy", execPolicy.getString("PolicyName"));
		JSONArray execStatements = execPolicy.getJSONObject("PolicyDocument").getJSONArray("Statement");
		assertEquals(3, execStatements.length());
		assertEquals(new JSONArray(List.of("logs:DescribeLogGroups")).toString(),
				execStatements.getJSONObject(1).getJSONArray("Action").toString());
		assertEquals("*", execStatements.getJSONObject(1).getString("Resource"));
		JSONObject sessionLogging = execStatements.getJSONObject(2);
		assertEquals(new JSONArray(List.of("logs:CreateLogStream", "logs:DescribeLogStreams", "logs:PutLogEvents"))
				.toString(), sessionLogging.getJSONArray("Action").toString());
		String logGroupPrefix = "/ecs/portal-prod-101-";
		assertEquals("arn:aws:logs:${AWS::Region}:${AWS::AccountId}:log-group:" + logGroupPrefix + "*:*",
				sessionLogging.getJSONObject("Resource").getString("Fn::Sub"));
		// The resource covers the log group the portal's container logs to
		String portalLogGroup = new JSONObject(templates.get("portal-prod-101-0")).getJSONObject("Resources")
				.getJSONObject("PortalProd1010LogGroup").getJSONObject("Properties").getString("LogGroupName");
		assertTrue(portalLogGroup.startsWith(logGroupPrefix), portalLogGroup);
		JSONObject keyPolicy = getSharedResource(templates, "prod101CMK").getJSONObject("Properties")
				.getJSONObject("KeyPolicy");
		assertTrue(keyPolicy.toString().contains("prod101SynapesRepoWorkersEcsTaskRole"));
		assertFalse(keyPolicy.toString().contains("prod101SynapesPortalEcsTaskRole"));
	}

	/**
	 * Repo and workers on Beanstalk with the portal on ECS from a prebuilt image: the shared stack holds
	 * the resources of both targets, repo and workers render exactly as without the portal properties,
	 * and the portal reaches its container over plain HTTP.
	 */
	@Test
	public void testBuildAndDeployPrebuiltPortalWithBeanstalkRepoAndWorkers() throws Exception {
		setupPrebuiltPortalWithBeanstalkRepoAndWorkers(prebuiltPortalProperties());

		// call under test
		builder.buildAndDeploy();

		Map<String, String> templates = captureTemplatesByStackName(4);
		// The image is checked before the first stack is deployed
		InOrder inOrder = inOrder(mockDockerImageBuilder, mockCloudFormationClientWrapper);
		inOrder.verify(mockDockerImageBuilder).getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", PORTAL_IMAGE_TAG);
		inOrder.verify(mockCloudFormationClientWrapper).createOrUpdateStack(any());
		verify(mockCloudFormationClientWrapper).waitForStackToComplete("portal-prod-101-0");
		verify(mockCloudFormationClientWrapper, never()).waitForStackToComplete("repo-prod-101-0");
		verify(mockDockerImageBuilder, never()).buildAndPushImage(any(), any(), anyInt(), any(), any());

		Map<String, String> goldenDigests = readGoldenDigests("beanstalk");
		for (String stackName : List.of("repo-prod-101-0", "workers-prod-101-0")) {
			String fileName = "beanstalk/" + stackName + ".json";
			assertEquals(goldenDigests.get(fileName), digestTemplate("mixed/" + stackName + ".json", templates.get(stackName)),
					stackName);
		}

		JSONObject portal = new JSONObject(templates.get("portal-prod-101-0"));
		JSONObject portalResources = portal.getJSONObject("Resources");
		JSONObject targetGroup = portalResources.getJSONObject("PortalProd1010TargetGroup").getJSONObject("Properties");
		assertEquals("HTTP", targetGroup.getString("Protocol"));
		assertEquals("HTTP", targetGroup.getString("HealthCheckProtocol"));
		assertEquals(3000, targetGroup.getInt("Port"));
		assertEquals("3000", targetGroup.getString("HealthCheckPort"));
		assertEquals("/healthz", targetGroup.getString("HealthCheckPath"));

		JSONObject taskDefinition = portalResources.getJSONObject("PortalProd1010TaskDefinition")
				.getJSONObject("Properties");
		assertEquals("1024", taskDefinition.getString("Cpu"));
		assertEquals("2048", taskDefinition.getString("Memory"));
		assertFalse(taskDefinition.has("EphemeralStorage"));
		assertFalse(taskDefinition.has("Volumes"));
		// No log sidecars
		JSONArray containers = taskDefinition.getJSONArray("ContainerDefinitions");
		assertEquals(1, containers.length());
		JSONObject container = containers.getJSONObject(0);
		assertEquals(PORTAL_IMAGE_URI, container.getString("Image"));
		// The image has no curl; the target group health check covers the container
		assertFalse(container.has("HealthCheck"));
		assertFalse(container.has("MountPoints"));
		assertEquals(3000, container.getJSONArray("PortMappings").getJSONObject(0).getInt("ContainerPort"));
		JSONObject logOptions = container.getJSONObject("LogConfiguration").getJSONObject("Options");
		assertFalse(logOptions.has("awslogs-multiline-pattern"));
		Map<String, String> environment = new HashMap<>();
		JSONArray environmentArray = container.getJSONArray("Environment");
		for (int i = 0; i < environmentArray.length(); i++) {
			JSONObject variable = environmentArray.getJSONObject(i);
			environment.put(variable.getString("Name"), variable.getString("Value"));
		}
		assertEquals("prod", environment.get("SYNAPSE_STACK"));
		assertEquals("101", environment.get("SYNAPSE_STACK_INSTANCE"));
		assertEquals("3000", environment.get("PORT"));
		assertEquals("1", environment.get("TRUSTED_PROXY_COUNT"));
		// The portal gets no repo/workers settings or secrets
		assertFalse(environment.containsKey("org.sagebionetworks.secrets.bucket"));
		assertEquals(120, portalResources.getJSONObject("PortalProd1010Service").getJSONObject("Properties")
				.getInt("HealthCheckGracePeriodSeconds"));
		// The NLB binding imports the ALB by this export name
		assertEquals("portal-prod-101-0-alb-arn", portal.getJSONObject("Outputs").getJSONObject("PortalProd1010AlbArn")
				.getJSONObject("Export").getJSONObject("Name").getJSONArray("Fn::Join").getJSONArray(1).getString(1));

		JSONObject shared = new JSONObject(templates.get("prod-101-shared-resources"));
		JSONObject sharedResources = shared.getJSONObject("Resources");
		assertTrue(sharedResources.has("prod101Application"));
		assertTrue(sharedResources.has("prod101EcsCluster"));
		assertTrue(sharedResources.has("prod101SynapesPortalEcsTaskRole"));
		assertTrue(sharedResources.has("prod101SynapesEcsTaskExecutionRole"));
		JSONObject sharedOutputs = shared.getJSONObject("Outputs");
		assertTrue(sharedOutputs.has("BeanstalkApplicationId"));
		assertTrue(sharedOutputs.has("EcsClusterArn"));
		assertTrue(sharedOutputs.has("PortalEcsTaskRoleArn"));
		// The CMK still grants the Beanstalk repo/workers role
		assertEquals(new JSONArray(List.of("prod101SynapesRepoWorkersServiceRole")).toString(),
				sharedResources.getJSONObject("prod101CMK").getJSONArray("DependsOn").toString());

		JSONObject serviceIngress = findRuleForPort(sharedResources.getJSONObject("prod101ServiceSecurityGroup")
				.getJSONObject("Properties").getJSONArray("SecurityGroupIngress"), "3000");
		assertEquals(new JSONArray(List.of("prod101LoadBalancerSecurityGroup", "GroupId")).toString(),
				serviceIngress.getJSONObject("SourceSecurityGroupId").getJSONArray("Fn::GetAtt").toString());
		JSONObject loadBalancerEgress = findRuleForPort(sharedResources.getJSONObject("prod101LoadBalancerSecurityGroup")
				.getJSONObject("Properties").getJSONArray("SecurityGroupEgress"), "3000");
		assertEquals("us-east-1-synapse-prod-vpc-2-private-subnets-Green-CIDR",
				loadBalancerEgress.getJSONObject("CidrIp").getString("Fn::ImportValue"));
	}

	private static JSONObject findRuleForPort(JSONArray rules, String port) {
		for (int i = 0; i < rules.length(); i++) {
			JSONObject rule = rules.getJSONObject(i);
			if (port.equals(rule.getString("FromPort")) && port.equals(rule.getString("ToPort"))) {
				return rule;
			}
		}
		throw new AssertionError("No security group rule for port " + port + " in " + rules);
	}
}
