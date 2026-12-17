package org.sagebionetworks.template.repo;


import static org.sagebionetworks.template.Constants.ADMIN_RULE_ACTION;
import static org.sagebionetworks.template.Constants.BEANSTALK_INSTANCES_SUBNETS;
import static org.sagebionetworks.template.Constants.CLOUDWATCH_LOGS_DESCRIPTORS;
import static org.sagebionetworks.template.Constants.CLOUDWATCH_LOG_RETENTION_DAYS;
import static org.sagebionetworks.template.Constants.CTXT_ENABLE_ENHANCED_RDS_MONITORING;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_CDN_DOMAIN_NAME;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DOCUSIGN_API_BASE_PATH;
import static org.sagebionetworks.template.Constants.CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH;
import static org.sagebionetworks.template.Constants.CTXT_KEY_EMAIL_IMAGES_BASE_URL;
import static org.sagebionetworks.template.Constants.BEANSTALK_ENVIRONMENTS_PRESENT;
import static org.sagebionetworks.template.Constants.DATABASE_DESCRIPTORS;
import static org.sagebionetworks.template.Constants.DATABASE_SUBNETS;
import static org.sagebionetworks.template.Constants.DATA_CDN_DOMAIN_NAME_FMT;
import static org.sagebionetworks.template.Constants.DB_ENDPOINT_SUFFIX;
import static org.sagebionetworks.template.Constants.DELETION_POLICY;
import static org.sagebionetworks.template.Constants.EC2_INSTANCE_MEMORY;
import static org.sagebionetworks.template.Constants.EC2_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.ECS_ENVIRONMENTS_PRESENT;
import static org.sagebionetworks.template.Constants.EMAIL_IMAGES_URL_PATH;
import static org.sagebionetworks.template.Constants.ENVIRONMENT;
import static org.sagebionetworks.template.Constants.EXCEPTION_THROWER;
import static org.sagebionetworks.template.Constants.GLOBAL_RESOURCES_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.INSTANCE;
import static org.sagebionetworks.template.Constants.JSON_INDENT;
import static org.sagebionetworks.template.Constants.LOAD_BALANCER_ALARMS;
import static org.sagebionetworks.template.Constants.LOG_RETENTION_IN_DAYS;
import static org.sagebionetworks.template.Constants.MACHINE_TYPES;
import static org.sagebionetworks.template.Constants.NOSNAPSHOT;
import static org.sagebionetworks.template.Constants.OAUTH_ENDPOINT;
import static org.sagebionetworks.template.Constants.OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT;
import static org.sagebionetworks.template.Constants.PARAMETER_MYSQL_PASSWORD;
import static org.sagebionetworks.template.Constants.POOL_TYPES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_MAX_INSTANCES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_MIN_INSTANCES;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_NUMBER;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_SSL_ARN;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEANSTALK_VERSION;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DOCUSIGN_API_BASE_PATH;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_DEPLOYMENT_TARGET_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_EC2_INSTANCE_MEMORY;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_EC2_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_CONTAINER_PORT;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_CONTAINER_PORT_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_HEALTH_CHECK_URL_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_IMAGE_TAG_PORTAL;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_CPU_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_MEMORY_PER_TYPE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_CPU;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ECS_TASK_MEMORY;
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
import static org.sagebionetworks.template.Constants.REPO_BEANSTALK_NUMBER;
import static org.sagebionetworks.template.Constants.SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT;
import static org.sagebionetworks.template.Constants.SHARED_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.SHARED_RESOURCES_STACK_NAME;
import static org.sagebionetworks.template.Constants.SOLUTION_STACK_NAME;
import static org.sagebionetworks.template.Constants.STACK;
import static org.sagebionetworks.template.Constants.STACK_CMK_ALIAS;
import static org.sagebionetworks.template.Constants.STATIC_CONTENT_CDN_DOMAIN_NAME_FMT;
import static org.sagebionetworks.template.Constants.PREBUILT_IMAGE_CONTAINER_PORTS;
import static org.sagebionetworks.template.Constants.REPOSITORY_AND_WORKERS_DEPLOYMENT_TARGET;
import static org.sagebionetworks.template.Constants.TEMPLATE_BEANSTALK_ENVIRONMENT;
import static org.sagebionetworks.template.Constants.TEMPLATE_ECS_FARGATE_ENVIRONMENT;
import static org.sagebionetworks.template.Constants.TEMPLATE_SHARED_RESOURCES_MAIN_JSON_VTP;
import static org.sagebionetworks.template.Constants.VPC_EXPORT_PREFIX;
import static org.sagebionetworks.template.Constants.VPC_SUBNET_COLOR;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.apache.logging.log4j.Logger;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.json.JSONObject;
import org.sagebionetworks.template.CloudFormationClientWrapper;
import org.sagebionetworks.template.ConfigurationPropertyNotFound;
import org.sagebionetworks.template.Constants;
import org.sagebionetworks.template.CreateOrUpdateStackRequest;
import org.sagebionetworks.template.Ec2ClientWrapper;
import org.sagebionetworks.template.RdsClientWrapper;
import org.sagebionetworks.template.ImageBuilderClient;
import org.sagebionetworks.template.LoggerFactory;
import org.sagebionetworks.template.StackTagsProvider;
import org.sagebionetworks.template.config.RepoConfiguration;
import org.sagebionetworks.template.config.TimeToLive;
import org.sagebionetworks.template.repo.beanstalk.ArtifactCopy;
import org.sagebionetworks.template.repo.beanstalk.BeanstalkUtils;
import org.sagebionetworks.template.repo.beanstalk.ElasticBeanstalkSolutionStackNameProvider;
import org.sagebionetworks.template.repo.beanstalk.EnvironmentDescriptor;
import org.sagebionetworks.template.repo.beanstalk.EnvironmentType;
import org.sagebionetworks.template.repo.beanstalk.LoadBalancerAlarm;
import org.sagebionetworks.template.repo.beanstalk.LoadBalancerAlarmsConfig;
import org.sagebionetworks.template.repo.beanstalk.SecretBuilder;
import org.sagebionetworks.template.repo.beanstalk.SourceBundle;
import org.sagebionetworks.template.repo.beanstalk.ssl.TargetGroup;
import org.sagebionetworks.template.repo.cloudwatchlogs.CloudwatchLogsVelocityContextProvider;
import org.sagebionetworks.template.repo.ecs.DockerImageBuilder;
import org.sagebionetworks.template.repo.ecs.EcsEnvironmentDescriptor;

import com.google.inject.Inject;

import software.amazon.awssdk.services.cloudformation.model.Capability;
import software.amazon.awssdk.services.cloudformation.model.Output;
import software.amazon.awssdk.services.cloudformation.model.Parameter;
import software.amazon.awssdk.services.cloudformation.model.Stack;
import software.amazon.awssdk.services.cloudformation.model.Tag;
import software.amazon.awssdk.services.elasticbeanstalk.ElasticBeanstalkClient;
import software.amazon.awssdk.services.elasticbeanstalk.model.ListPlatformVersionsRequest;
import software.amazon.awssdk.services.elasticbeanstalk.model.ListPlatformVersionsResponse;
import software.amazon.awssdk.services.elasticbeanstalk.model.PlatformSummary;

public class RepositoryTemplateBuilderImpl implements RepositoryTemplateBuilder {
	public static final List<String> MACHINE_TYPE_LIST = List.of("Workers", "Repository");
	public static final List<String> POOL_TYPE_LIST = List.of("Idgen", "Main", "Migration", "Tables");
	// DiskQueueDepth alarm thresholds, based on observed prod usage.
	public static final int REPO_DB_DISK_QUEUE_DEPTH_THRESHOLD = 50;
	public static final int TABLES_DB_DISK_QUEUE_DEPTH_THRESHOLD = 175;

	private final CloudFormationClientWrapper cloudFormationClientWrapper;
	private final Ec2ClientWrapper ec2ClientWrapper;
	private final RdsClientWrapper rdsClientWrapper;
	private final VelocityEngine velocityEngine;
	private final RepoConfiguration config;
	private final Logger logger;
	private final ArtifactCopy artifactCopy;
	private final SecretBuilder secretBuilder;
	private final Set<VelocityContextProvider> contextProviders;
	private final ElasticBeanstalkSolutionStackNameProvider elasticBeanstalkSolutionStackNameProvider;
	private final StackTagsProvider stackTagsProvider;
	private final CloudwatchLogsVelocityContextProvider cwlContextProvider;
	private final ElasticBeanstalkClient beanstalkClient;
	private final ImageBuilderClient imageBuilderClient;
	private final TimeToLive timeToLive;
	private final DockerImageBuilder dockerImageBuilder;
	private final LoadBalancerAlarmsConfig loadBalancerAlarmsConfig;

	@Inject
	public RepositoryTemplateBuilderImpl(CloudFormationClientWrapper cloudFormationClientWrapper, VelocityEngine velocityEngine,
                                         RepoConfiguration configuration, LoggerFactory loggerFactory, ArtifactCopy artifactCopy,
                                         SecretBuilder secretBuilder, Set<VelocityContextProvider> contextProviders,
                                         ElasticBeanstalkSolutionStackNameProvider elasticBeanstalkDefaultAMIEncrypter,
                                         StackTagsProvider stackTagsProvider, CloudwatchLogsVelocityContextProvider cloudwatchLogsVelocityContextProvider,
                                         Ec2ClientWrapper ec2ClientWrapper, RdsClientWrapper rdsClientWrapper,
                                         ElasticBeanstalkClient beanstalkClient, ImageBuilderClient imageBuilderClient, TimeToLive ttl,
                                         DockerImageBuilder dockerImageBuilder, LoadBalancerAlarmsConfig loadBalancerAlarmsConfig) {
		super();
		this.cloudFormationClientWrapper = cloudFormationClientWrapper;
		this.ec2ClientWrapper = ec2ClientWrapper;
		this.rdsClientWrapper = rdsClientWrapper;
		this.velocityEngine = velocityEngine;
		this.config = configuration;
		this.logger = loggerFactory.getLogger(RepositoryTemplateBuilderImpl.class);
		this.artifactCopy = artifactCopy;
		this.secretBuilder = secretBuilder;
		this.contextProviders = contextProviders;
		this.elasticBeanstalkSolutionStackNameProvider = elasticBeanstalkDefaultAMIEncrypter;
		this.stackTagsProvider = stackTagsProvider;
		this.cwlContextProvider = cloudwatchLogsVelocityContextProvider;
		this.beanstalkClient = beanstalkClient;
		this.imageBuilderClient = imageBuilderClient;
		this.timeToLive = ttl;
		this.dockerImageBuilder = dockerImageBuilder;
		this.loadBalancerAlarmsConfig = loadBalancerAlarmsConfig;
	}

	public String getActualBeanstalkAmazonLinuxPlatform() {
		final String LATEST = "latest";	// default is to request latest version
		// Check AWS Beanstalk current platform vs what we have in config
		String javaVersion = config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA);
		String tomcatVersion = config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT);
		String requestedPlatformVersion = config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX);
		ListPlatformVersionsRequest lpvReq = BeanstalkUtils.buildListPlatformVersionsRequest(javaVersion, tomcatVersion, null);
		ListPlatformVersionsResponse lpvRes = this.beanstalkClient.listPlatformVersions(lpvReq);
		List<PlatformSummary> summaries = lpvRes.platformSummaryList();
		String latestPlatformVersion = BeanstalkUtils.getLatestPlatformVersion(summaries);
		String actualVersion = requestedPlatformVersion;
		if (LATEST.equals(requestedPlatformVersion)) {
			actualVersion = latestPlatformVersion;
		} else {
			if (! latestPlatformVersion.equals(actualVersion)) { // The version specified is not the latest, log
				logger.info(String.format("The latest platform version is %s. Please update the default configuration.", latestPlatformVersion));
			}
		}
		return actualVersion;
	}

	@Override
	public void buildAndDeploy() throws InterruptedException {
		// The ECS environments are described, and their prebuilt images checked, before any repository
		// stack is deployed, so a missing image fails before the shared or environment stacks change.
		List<EcsEnvironmentDescriptor> ecsEnvironments = createEcsEnvironments();
		resolvePrebuiltImages(ecsEnvironments);

		// Create the context from the input
		VelocityContext context = createSharedContext(ecsEnvironments);

		Parameter[] sharedParameters = createSharedParameters();
		// Create the shared-resource stack
		String sharedResourceStackName = createSharedResourcesStackName();

		buildAndDeployStack(context, sharedResourceStackName, TEMPLATE_SHARED_RESOURCES_MAIN_JSON_VTP, sharedParameters);
		// Wait for the shared resources to complete
		Stack sharedStackResults = cloudFormationClientWrapper.waitForStackToComplete(sharedResourceStackName).orElseThrow(()->new IllegalStateException("Stack does not exist: "+sharedResourceStackName));

		// A completed stack does not guarantee the databases match the template, so check them.
		validateDatabases((DatabaseDescriptor[]) context.get(DATABASE_DESCRIPTORS));

		// Build each bean stalk environment.
		List<String> environmentNames = buildEnvironments(sharedStackResults, ecsEnvironments);
	}
	
	/**
	 * Build all of the environments. Each environment type deploys to its own target (see
	 * getDeploymentTarget), so one stack can mix Beanstalk and ECS environments.
	 * @param sharedStackResults
	 * @param ecsEnvironments the ECS environments from createEcsEnvironments, with their prebuilt images resolved
	 */
	public List<String> buildEnvironments(Stack sharedStackResults, List<EcsEnvironmentDescriptor> ecsEnvironments)
			throws InterruptedException {
		// Create the repo/worker secrets
		SourceBundle secretsSource = secretBuilder.createSecrets();

		List<String> environmentNames = new LinkedList<>();
		if (isAnyEnvironmentDeployedTo(DeploymentTarget.BEANSTALK)) {
			environmentNames.addAll(buildBeanstalkEnvironments(sharedStackResults, secretsSource));
		}
		if (!ecsEnvironments.isEmpty()) {
			environmentNames.addAll(buildEcsEnvironments(sharedStackResults, ecsEnvironments, secretsSource));
		}
		return environmentNames;
	}

	/**
	 * The deployment target of an environment type: its own
	 * {@link Constants#PROPERTY_KEY_DEPLOYMENT_TARGET_PER_TYPE} property, or else the global
	 * {@link Constants#PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS}.
	 */
	DeploymentTarget getDeploymentTarget(EnvironmentType type) {
		return DeploymentTarget.valueOf(
				getPerTypeProperty(PROPERTY_KEY_DEPLOYMENT_TARGET_PER_TYPE, type, PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS));
	}

	boolean isAnyEnvironmentDeployedTo(DeploymentTarget target) {
		return Arrays.stream(EnvironmentType.values()).anyMatch(type -> getDeploymentTarget(type) == target);
	}

	/**
	 * The deployment target of repo and workers, which must agree: both run as the one IAM role that the
	 * shared stack grants access to the CMK, the temporary credentials role and OpenSearch.
	 */
	DeploymentTarget getRepositoryAndWorkersDeploymentTarget() {
		DeploymentTarget repositoryTarget = getDeploymentTarget(EnvironmentType.REPOSITORY_SERVICES);
		DeploymentTarget workersTarget = getDeploymentTarget(EnvironmentType.REPOSITORY_WORKERS);
		if (repositoryTarget != workersTarget) {
			throw new IllegalStateException("repo and workers share an IAM role, so they must use the same deployment target, but repo uses "
					+ repositoryTarget + " and workers uses " + workersTarget);
		}
		return repositoryTarget;
	}

	/**
	 * The environment type's own property (perTypeKey + short name), or else the fallback property.
	 */
	String getPerTypeProperty(String perTypeKey, EnvironmentType type, String fallbackKey) {
		return config.getOptionalProperty(perTypeKey + type.getShortName())
				.orElseGet(() -> config.getProperty(fallbackKey));
	}

	/**
	 * Build Beanstalk environments (existing behavior).
	 */
	List<String> buildBeanstalkEnvironments(Stack sharedStackResults, SourceBundle secrets) {
		Parameter ttl = timeToLive.createTimeToLiveParameter().orElse(null);

		List<String> environmentNames = new LinkedList<>();
		for (EnvironmentDescriptor environment : createEnvironments(secrets)) {
			VelocityContext context = createEnvironmentContext(sharedStackResults, environment);
			environmentNames.add(environment.getName());
			buildAndDeployStack(context, environment.getName(), TEMPLATE_BEANSTALK_ENVIRONMENT, ttl);
		}
		return environmentNames;
	}

	/**
	 * Build ECS Fargate environments and wait for all to complete.
	 */
	List<String> buildEcsEnvironments(Stack sharedStackResults, List<EcsEnvironmentDescriptor> environments,
			SourceBundle secrets) throws InterruptedException {
		Parameter ttl = timeToLive.createTimeToLiveParameter().orElse(null);
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);

		// Every image is pushed before the first stack is submitted
		for (EcsEnvironmentDescriptor environment : environments) {
			EnvironmentType type = environment.getEnvironmentType();
			environment.withSecretsSource(type.shouldIncludeSecrets() ? secrets : null);
			if (!environment.isPrebuiltImage()) {
				environment.withDockerImageUri(dockerImageBuilder.buildAndPushImage(type, environment.getVersion(),
						environment.getNumber(), stack, instance));
			}
		}

		List<String> environmentNames = new LinkedList<>();
		// Submit all environment stacks
		for (EcsEnvironmentDescriptor environment : environments) {
			VelocityContext context = createEcsEnvironmentContext(sharedStackResults, environment);
			environmentNames.add(environment.getName());
			buildAndDeployStack(context, environment.getName(), TEMPLATE_ECS_FARGATE_ENVIRONMENT, ttl);
		}
		// Wait for all environment stacks to complete
		for (String stackName : environmentNames) {
			cloudFormationClientWrapper.waitForStackToComplete(stackName)
					.orElseThrow(() -> new IllegalStateException("Stack does not exist: " + stackName));
		}
		return environmentNames;
	}

	/**
	 * Describe the repo, workers, and portal environments whose target is ECS_FARGATE, from the
	 * configuration alone. resolvePrebuiltImages then sets the image of a prebuilt-image environment,
	 * and buildEcsEnvironments builds the others' images and adds the secrets.
	 */
	public List<EcsEnvironmentDescriptor> createEcsEnvironments() {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);

		List<EcsEnvironmentDescriptor> descriptors = new LinkedList<>();
		for (EnvironmentType type : EnvironmentType.values()) {
			if (getDeploymentTarget(type) != DeploymentTarget.ECS_FARGATE) {
				continue;
			}
			try {
				int number = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName());
				String name = new StringJoiner("-").add(type.getShortName()).add(stack).add(instance).add("" + number)
						.toString();
				String refName = Constants.createCamelCaseName(name, "-");
				int minTasks = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName());
				int maxTasks = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName());
				String sslCertificateARN = config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName());
				String hostedZone = config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName());

				EcsEnvironmentDescriptor descriptor = new EcsEnvironmentDescriptor()
						.withName(name).withRefName(refName).withNumber(number)
						.withType(type)
						.withMinTasks(minTasks).withMaxTasks(maxTasks)
						.withSslCertificateARN(sslCertificateARN)
						.withHostedZone(hostedZone);
				Optional<String> prebuiltImageTag = getPrebuiltImageTag(type);
				if (prebuiltImageTag.isPresent()) {
					describePrebuiltImage(descriptor, prebuiltImageTag.get());
				} else {
					describeWarBuiltImage(descriptor);
				}
				descriptors.add(descriptor);
			} catch (ConfigurationPropertyNotFound e) {
				logger.warn("The ECS Environment " + type + " was not created because " + e.getMissingKey() + " was not found");
			}
		}
		return descriptors;
	}

	/**
	 * Only the portal has a prebuilt image: the template's prebuilt-image branch is the contract of the
	 * React web client's Node server.
	 */
	Optional<String> getPrebuiltImageTag(EnvironmentType type) {
		return EnvironmentType.PORTAL.equals(type) ? config.getOptionalProperty(PROPERTY_KEY_ECS_IMAGE_TAG_PORTAL)
				: Optional.empty();
	}

	/**
	 * An image pushed to ECR before the deployment. Unlike a WAR-built image, its port and sizing are
	 * not baked in by DockerImageBuilder, so they can be set per environment type.
	 */
	private void describePrebuiltImage(EcsEnvironmentDescriptor descriptor, String imageTag) {
		EnvironmentType type = descriptor.getEnvironmentType();
		String healthCheckUrl = getPerTypeProperty(PROPERTY_KEY_ECS_HEALTH_CHECK_URL_PER_TYPE, type,
				PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName());
		int cpu = Integer.parseInt(getPerTypeProperty(PROPERTY_KEY_ECS_TASK_CPU_PER_TYPE, type, PROPERTY_KEY_ECS_TASK_CPU));
		int memory = Integer
				.parseInt(getPerTypeProperty(PROPERTY_KEY_ECS_TASK_MEMORY_PER_TYPE, type, PROPERTY_KEY_ECS_TASK_MEMORY));
		int containerPort = Integer
				.parseInt(getPerTypeProperty(PROPERTY_KEY_ECS_CONTAINER_PORT_PER_TYPE, type, PROPERTY_KEY_ECS_CONTAINER_PORT));
		descriptor.withPrebuiltImageTag(imageTag)
				.withHealthCheckUrl(healthCheckUrl)
				.withCpu(cpu).withMemory(memory).withContainerPort(containerPort);
	}

	/**
	 * An image that buildEcsEnvironments builds from the WAR of the environment's version.
	 * DockerImageBuilder bakes the global container port and a JVM heap sized from the global task
	 * memory into it, so the task uses the global ECS settings.
	 */
	private void describeWarBuiltImage(EcsEnvironmentDescriptor descriptor) {
		EnvironmentType type = descriptor.getEnvironmentType();
		String version = config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName());
		String healthCheckUrl = config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName());
		int cpu = config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_CPU);
		int memory = config.getIntegerProperty(PROPERTY_KEY_ECS_TASK_MEMORY);
		int containerPort = config.getIntegerProperty(PROPERTY_KEY_ECS_CONTAINER_PORT);
		descriptor.withVersion(version)
				.withHealthCheckUrl(healthCheckUrl)
				.withCpu(cpu).withMemory(memory).withContainerPort(containerPort);
	}

	/**
	 * Set the image of each prebuilt-image environment, failing when ECR has no image with its tag.
	 */
	void resolvePrebuiltImages(List<EcsEnvironmentDescriptor> environments) {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		for (EcsEnvironmentDescriptor environment : environments) {
			if (environment.isPrebuiltImage()) {
				environment.withDockerImageUri(dockerImageBuilder.getPrebuiltImageUri(environment.getEnvironmentType(),
						stack, environment.getPrebuiltImageTag()));
			}
		}
	}

	/**
	 * The container ports of the prebuilt-image environments, which the shared security groups open
	 * from the load balancers.
	 */
	static Set<Integer> getPrebuiltImageContainerPorts(List<EcsEnvironmentDescriptor> ecsEnvironments) {
		return ecsEnvironments.stream().filter(EcsEnvironmentDescriptor::isPrebuiltImage)
				.map(EcsEnvironmentDescriptor::getContainerPort).collect(Collectors.toCollection(TreeSet::new));
	}

	/**
	 * Create the Velocity context for an ECS Fargate environment.
	 */
	VelocityContext createEcsEnvironmentContext(Stack sharedStackResults, EcsEnvironmentDescriptor environment) {
		VelocityContext context = new VelocityContext();
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);
		context.put(STACK, stack);
		context.put(INSTANCE, instance);
		context.put(VPC_SUBNET_COLOR, config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
		context.put(GLOBAL_RESOURCES_EXPORT_PREFIX, Constants.createGlobalResourcesExportPrefix(stack));
		context.put(VPC_EXPORT_PREFIX, Constants.createVpcExportPrefix(stack));
		context.put(SHARED_EXPORT_PREFIX, createSharedExportPrefix());
		context.put(REPO_BEANSTALK_NUMBER, config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()));
		context.put(DB_ENDPOINT_SUFFIX, extractDatabaseSuffix(sharedStackResults));
		context.put(ENVIRONMENT, environment);
		context.put(STACK_CMK_ALIAS, secretBuilder.getCMKAlias());

		// oauth
		context.put(OAUTH_ENDPOINT, config.getProperty(PROPERTY_KEY_OAUTH_ENDPOINT));

		// Data CDN props
		String cdnPrivateKeyId = config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID);
		context.put(CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID, cdnPrivateKeyId);
		context.put(CTXT_KEY_DATA_CDN_DOMAIN_NAME, String.format(DATA_CDN_DOMAIN_NAME_FMT, stack));
		context.put(CTXT_KEY_EMAIL_IMAGES_BASE_URL, "https://" + String.format(STATIC_CONTENT_CDN_DOMAIN_NAME_FMT, stack) + EMAIL_IMAGES_URL_PATH);
		context.put(CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL, config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT));

		// DocuSign base paths
		context.put(CTXT_KEY_DOCUSIGN_API_BASE_PATH, config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH));
		context.put(CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH, config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH));

		// Subnets for ECS tasks and ALB
		List<String> vpcSubnets = getPrivateSubnets(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
		context.put("ecsSubnetsList", vpcSubnets);

		// Target group for ALB ARN export (must match the naming used by dns-record-to-stack-mapping)
		int number = environment.getNumber();
		TargetGroup targetGroup = new TargetGroup(environment.getEnvironmentType(), stack, instance, number);
		context.put("targetGroup", targetGroup);

		// CloudWatch log descriptors for sidecar containers, which tail Tomcat's log files. A prebuilt
		// image logs to stdout only.
		EnvironmentType envType = environment.getEnvironmentType();
		context.put(CLOUDWATCH_LOGS_DESCRIPTORS,
				environment.isPrebuiltImage() ? Collections.emptyList() : cwlContextProvider.getLogDescriptors(envType));
		context.put(CLOUDWATCH_LOG_RETENTION_DAYS, LOG_RETENTION_IN_DAYS);

		// Load balancer alarms
		java.util.List<LoadBalancerAlarm> alarms = loadBalancerAlarmsConfig.getOrDefault(envType, java.util.Collections.emptyList());
		context.put(LOAD_BALANCER_ALARMS, alarms);

		return context;
	}
	

	/**
	 * Create the context used for each environment
	 * @param sharedStackResults
	 * @param environment 
	 * 
	 * @return
	 */
	VelocityContext createEnvironmentContext(Stack sharedStackResults, EnvironmentDescriptor environment) {
		VelocityContext context = new VelocityContext();
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		context.put(STACK, stack);
		context.put(INSTANCE, config.getProperty(PROPERTY_KEY_INSTANCE));
		context.put(VPC_SUBNET_COLOR, config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
		context.put(GLOBAL_RESOURCES_EXPORT_PREFIX, Constants.createGlobalResourcesExportPrefix(stack));
		context.put(VPC_EXPORT_PREFIX, Constants.createVpcExportPrefix(stack));
		context.put(SHARED_EXPORT_PREFIX, createSharedExportPrefix());
		context.put(REPO_BEANSTALK_NUMBER, config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + EnvironmentType.REPOSITORY_SERVICES.getShortName()));
		// Extract the database suffix
		context.put(DB_ENDPOINT_SUFFIX, extractDatabaseSuffix(sharedStackResults));
		context.put(ENVIRONMENT, environment);
		context.put(STACK_CMK_ALIAS, secretBuilder.getCMKAlias());

		//use encrypted copies of the default elasticbeanstalk AMI
		String javaVersion = config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA);
		String tomcatVersion = config.getProperty(PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT);
		String linuxVersion = getActualBeanstalkAmazonLinuxPlatform();
		String solutionStackName = elasticBeanstalkSolutionStackNameProvider.getSolutionStackName(tomcatVersion, javaVersion, linuxVersion);
		context.put(SOLUTION_STACK_NAME, solutionStackName);

		// oauth
		context.put(OAUTH_ENDPOINT, config.getProperty(PROPERTY_KEY_OAUTH_ENDPOINT));

		// CloudwatchLogs
		context.put(CLOUDWATCH_LOGS_DESCRIPTORS, cwlContextProvider.getLogDescriptors(EnvironmentType.valueOfPrefix(environment.getType())));
		context.put(CLOUDWATCH_LOG_RETENTION_DAYS, LOG_RETENTION_IN_DAYS);

		// EC2 instance type and memory
		String ec2InstanceType = config.getProperty(PROPERTY_KEY_EC2_INSTANCE_TYPE);
		context.put(EC2_INSTANCE_TYPE, ec2InstanceType);
		context.put(EC2_INSTANCE_MEMORY, config.getIntegerProperty(PROPERTY_KEY_EC2_INSTANCE_MEMORY));
		
		// Determine Beanstalk subnets for instances
		List<String> vpcSubnets = getPrivateSubnets(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
		List<String> beanstalkSubnets = ec2ClientWrapper.getAvailableSubnetsForInstanceType(ec2InstanceType, vpcSubnets);
		String beanstalkSubnetsAsString = String.join(",", beanstalkSubnets);
		context.put(BEANSTALK_INSTANCES_SUBNETS, beanstalkSubnetsAsString);

		// Data CDN props (
		String cdnPrivateKeyId = config.getProperty(PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID);
		context.put(CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID, cdnPrivateKeyId);
		context.put(CTXT_KEY_DATA_CDN_DOMAIN_NAME, String.format(DATA_CDN_DOMAIN_NAME_FMT, stack));
		context.put(CTXT_KEY_EMAIL_IMAGES_BASE_URL, "https://" + String.format(STATIC_CONTENT_CDN_DOMAIN_NAME_FMT, stack) + EMAIL_IMAGES_URL_PATH);

		context.put(CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL, config.getProperty(SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT));

		// DocuSign base paths
		context.put(CTXT_KEY_DOCUSIGN_API_BASE_PATH, config.getProperty(PROPERTY_KEY_DOCUSIGN_API_BASE_PATH));
		context.put(CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH, config.getProperty(PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH));

		return context;
	}

	/**
	 * Build and deploy a stack using the provided context and template.
	 * 
	 * @param context
	 * @param stackName
	 * @param templatePath
	 */
	void buildAndDeployStack(VelocityContext context, String stackName, String templatePath, Parameter... parameters) {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		boolean enableTerminationProtection = ("prod".equals(stack)); // enable on prod stack
		List<Tag> stackTags = stackTagsProvider.getStackTags(config);

		// Merge the context with the template
		Template template = this.velocityEngine.getTemplate(templatePath);
		StringWriter stringWriter = new StringWriter();
		template.merge(context, stringWriter);
		// Parse the resulting template
		String resultJSON = stringWriter.toString();
		JSONObject templateJson = new JSONObject(resultJSON);
		// Format the JSON
		resultJSON = templateJson.toString(JSON_INDENT);
		this.logger.info("Template for stack: " + stackName);
		this.logger.info(resultJSON);
		// create or update the template
		this.cloudFormationClientWrapper.createOrUpdateStack(new CreateOrUpdateStackRequest()
				.withStackName(stackName)
				.withTemplateBody(resultJSON)
				.withParameters(parameters)
				.withCapabilities(Capability.CAPABILITY_NAMED_IAM)
				.withTags(stackTags)
				.withEnableTerminationProtection(enableTerminationProtection));
	}

	/**
	 * Create the template context.
	 * 
	 * @param ecsEnvironments the ECS environments from createEcsEnvironments
	 * @return
	 */
	VelocityContext createSharedContext(List<EcsEnvironmentDescriptor> ecsEnvironments) {
		VelocityContext context = new VelocityContext();
		
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		
		context.put(STACK, stack);
		context.put(INSTANCE, config.getProperty(PROPERTY_KEY_INSTANCE));
		context.put(MACHINE_TYPES, MACHINE_TYPE_LIST);
		context.put(POOL_TYPES, POOL_TYPE_LIST);
		context.put(VPC_SUBNET_COLOR, config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
		context.put(SHARED_RESOURCES_STACK_NAME, createSharedResourcesStackName());
		context.put(GLOBAL_RESOURCES_EXPORT_PREFIX, Constants.createGlobalResourcesExportPrefix(stack));
		context.put(VPC_EXPORT_PREFIX, Constants.createVpcExportPrefix(stack));
		context.put(SHARED_EXPORT_PREFIX, createSharedExportPrefix());
		context.put(EXCEPTION_THROWER, new VelocityExceptionThrower());
		context.put(CTXT_ENABLE_ENHANCED_RDS_MONITORING, config.getProperty(PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING));
		
		context.put(ADMIN_RULE_ACTION, Constants.isProd(stack) ? "Block:{}" : "Count:{}");
		context.put(DELETION_POLICY, Constants.isProd(stack) ? DeletionPolicy.Retain.name() : DeletionPolicy.Delete.name());
		
		// Create the descriptors for all of the database.
		DatabaseDescriptor[] databaseDescriptors = createDatabaseDescriptors();
		context.put(DATABASE_DESCRIPTORS, databaseDescriptors);
		context.put(DATABASE_SUBNETS, getDatabaseSubnets(databaseDescriptors));

		context.put(CLOUDWATCH_LOG_RETENTION_DAYS, LOG_RETENTION_IN_DAYS);

		for(VelocityContextProvider provider : contextProviders){
			provider.addToContext(context);
		}
		
		RegularExpressions.bindRegexToContext(context);

		// The shared resources of each deployment target in use. The repo/workers target alone picks the
		// IAM role that the CMK, temporary credentials and OpenSearch grant access to.
		context.put(REPOSITORY_AND_WORKERS_DEPLOYMENT_TARGET, getRepositoryAndWorkersDeploymentTarget().name());
		context.put(BEANSTALK_ENVIRONMENTS_PRESENT, isAnyEnvironmentDeployedTo(DeploymentTarget.BEANSTALK));
		context.put(ECS_ENVIRONMENTS_PRESENT, isAnyEnvironmentDeployedTo(DeploymentTarget.ECS_FARGATE));
		context.put(PREBUILT_IMAGE_CONTAINER_PORTS, getPrebuiltImageContainerPorts(ecsEnvironments));

		// The prod OpenSearch domain is VPC-attached and pinned to specific data and dedicated
		// master instance types, which are not offered in every AZ. Resolve the color's private
		// subnets and keep only those in AZs that offer both types, so the domain is never placed
		// in an AZ that cannot host one of its node types.
		if (Constants.isProd(stack)) {
			String openSearchInstanceType = config.getProperty(PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE);
			String openSearchMasterInstanceType = config.getProperty(PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE);
			int openSearchAvailabilityZoneCount = config.getIntegerProperty(PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT);
			context.put(Constants.OPENSEARCH_INSTANCE_TYPE, openSearchInstanceType);
			context.put(Constants.OPENSEARCH_MASTER_INSTANCE_TYPE, openSearchMasterInstanceType);
			context.put(Constants.OPENSEARCH_AVAILABILITY_ZONE_COUNT, openSearchAvailabilityZoneCount);
			List<String> vpcSubnets = getPrivateSubnets(config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR));
			List<String> availableSubnets = ec2ClientWrapper.getAvailableSubnetsForInstanceTypes(
					List.of(openSearchInstanceType, openSearchMasterInstanceType), vpcSubnets, openSearchAvailabilityZoneCount);
			context.put(Constants.OPENSEARCH_SUBNETS, availableSubnets.subList(0, openSearchAvailabilityZoneCount));
		}

		return context;
	}

	/**
	 * The private subnets that the shared DB subnet group may use, resolved from the distinct instance
	 * classes of every database of this stack.
	 *
	 * @see VpcSubnetUtils#getDatabaseSubnets(CloudFormationClientWrapper, RdsClientWrapper, String,
	 *      String, List)
	 */
	String getDatabaseSubnets(DatabaseDescriptor[] databaseDescriptors) {
		List<String> instanceClasses = Arrays.stream(databaseDescriptors).map(DatabaseDescriptor::getInstanceClass)
				.distinct().collect(Collectors.toList());
		return VpcSubnetUtils.getDatabaseSubnets(cloudFormationClientWrapper, rdsClientWrapper,
				config.getProperty(PROPERTY_KEY_STACK), config.getProperty(PROPERTY_KEY_VPC_SUBNET_COLOR),
				instanceClasses);
	}

	/**
	 * Verify each database was actually deployed with the requested Multi-AZ setting.
	 * <p>
	 * RDS can accept a Multi-AZ change and then silently drop it, which leaves a successfully deployed
	 * stack whose real state does not match its template and which no later update will correct, since
	 * the template value never changes again (PLFM-9965).
	 */
	void validateDatabases(DatabaseDescriptor[] databaseDescriptors) {
		for (DatabaseDescriptor descriptor : databaseDescriptors) {
			rdsClientWrapper.validateMultiAZ(descriptor.getInstanceIdentifier(), descriptor.isMultiAZ());
		}
	}

	/**
	 * Create a descriptor for each database to be created.
	 *
	 * @return
	 */
	public DatabaseDescriptor[] createDatabaseDescriptors() {
		int numberOfTablesDatabase = config.getIntegerProperty(PROPERTY_KEY_TABLES_INSTANCE_COUNT);
		// one repository database and multiple tables database.
		DatabaseDescriptor[] results = new DatabaseDescriptor[numberOfTablesDatabase + 1];

		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);

		// Describe the repository database.
		DatabaseDescriptor repoDbDescriptor = new DatabaseDescriptor().withResourceName(stack + instance + "RepositoryDB")
				.withAllocatedStorage(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE))
				.withMaxAllocatedStorage(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE))
				.withInstanceIdentifier(stack + "-" + instance + "-db").withDbName(stack + instance)
				.withInstanceClass(config.getProperty(PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS))
				.withDbStorageType(config.getProperty(PROPERTY_KEY_REPO_RDS_STORAGE_TYPE))
				.withDbIops(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_IOPS))
				.withDbThroughput(config.getIntegerProperty(PROPERTY_KEY_REPO_RDS_THROUGHPUT))
				.withMultiAZ(config.getBooleanProperty(PROPERTY_KEY_REPO_RDS_MULTI_AZ))
				// 0 indicates no automated backups will be created.
				.withBackupRetentionPeriodDays(7)
				.withDeletionPolicy(Constants.isProd(stack)? DeletionPolicy.Snapshot: DeletionPolicy.Delete)
				.withDiskQueueDepthThreshold(REPO_DB_DISK_QUEUE_DEPTH_THRESHOLD);
		

		String repoSnapshotIdentifier = config.getProperty(PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER);
		boolean useSnapshotForRepoDB = ! NOSNAPSHOT.equals(repoSnapshotIdentifier);
		if (useSnapshotForRepoDB) {
			repoDbDescriptor = repoDbDescriptor.withSnapshotIdentifier(repoSnapshotIdentifier);
		}
		results[0] = repoDbDescriptor;

		String[] repoTableSnapshotIdentifiers = config.getCommaSeparatedProperty(PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS);
		boolean useSnapshotsForTablesDbs = !(repoTableSnapshotIdentifiers.length == 1 && NOSNAPSHOT.equals(repoTableSnapshotIdentifiers[0]));
		if (useSnapshotForRepoDB != useSnapshotsForTablesDbs) {
			throw new IllegalStateException("The repo database is set to use a snapshot but the tables database are not set to use snapshots, or vice-versa");
		}

		// Describe each table database
		for (int i = 0; i < numberOfTablesDatabase; i++) {
			DatabaseDescriptor tableDbDescriptor = new DatabaseDescriptor()
				.withResourceName(stack + instance + "Table" + i + "RepositoryDB")
				.withAllocatedStorage(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE))
				.withMaxAllocatedStorage(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE))
				.withInstanceIdentifier(stack + "-" + instance + "-table-" + i).withDbName(stack + instance)
				.withDbStorageType(config.getProperty(PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE))
				.withDbIops(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_IOPS))
				.withDbThroughput(config.getIntegerProperty(PROPERTY_KEY_TABLES_RDS_THROUGHPUT))
				.withInstanceClass(config.getProperty(PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS)).withMultiAZ(false)
				// 0 indicates no automated backups will be created.
				.withBackupRetentionPeriodDays(Constants.isProd(stack)? 1 : 0)
				.withDeletionPolicy(Constants.isProd(stack)? DeletionPolicy.Snapshot: DeletionPolicy.Delete)
				.withDiskQueueDepthThreshold(TABLES_DB_DISK_QUEUE_DEPTH_THRESHOLD);
			if (useSnapshotForRepoDB) {
				String snapshotIdentifier = repoTableSnapshotIdentifiers[i];
				tableDbDescriptor = tableDbDescriptor.withSnapshotIdentifier(snapshotIdentifier);
			}
			results[i+1] = tableDbDescriptor;
		}
		return results;
	}

	/**
	 * Create an Environment descriptor for repo, workers, and portal if they are defined and their
	 * target is BEANSTALK.
	 * @param secrets 
	 * 
	 * @return
	 */
	public List<EnvironmentDescriptor> createEnvironments(SourceBundle secrets) {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);
		List<EnvironmentDescriptor> environmentDescriptors = new LinkedList<>();
		// create each type.
		for (EnvironmentType type : EnvironmentType.values()) {
			if (getDeploymentTarget(type) != DeploymentTarget.BEANSTALK) {
				continue;
			}
			try {
				int number = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_NUMBER + type.getShortName());
				String name = new StringJoiner("-").add(type.getShortName()).add(stack).add(instance).add("" + number)
						.toString();
				String refName = Constants.createCamelCaseName(name, "-");
				String version = config.getProperty(PROPERTY_KEY_BEANSTALK_VERSION + type.getShortName());
				String healthCheckUrl = config.getProperty(PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL + type.getShortName());
				int minInstances = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MIN_INSTANCES + type.getShortName());
				int maxInstances = config.getIntegerProperty(PROPERTY_KEY_BEANSTALK_MAX_INSTANCES + type.getShortName());
				String sslCertificateARN = config.getProperty(PROPERTY_KEY_BEANSTALK_SSL_ARN + type.getShortName());
				String hostedZone = config.getProperty(PROPERTY_KEY_ROUTE_53_HOSTED_ZONE + type.getShortName());
				String cnamePrefix = name + "-" + hostedZone.replaceAll("\\.", "-");
				String imageId=null;
				try {
					String imagePipelineArn = config.getProperty(PROPERTY_KEY_IMAGE_PIPELINE_ARN);
					imageId = imageBuilderClient.getLatestImageIdForImagePipelineArn(imagePipelineArn);
				} catch (ConfigurationPropertyNotFound e)  {
					imageId=null; // if no image pipeline is specified, just use the default image
				}

				// Environment secrets
				SourceBundle environmentSecrets = type.shouldIncludeSecrets() ? secrets : null;

				// Copy the version from artifactory to S3.
				SourceBundle bundle = artifactCopy.copyArtifactIfNeeded(type, version, number);
				environmentDescriptors.add(new EnvironmentDescriptor().withName(name).withRefName(refName).withNumber(number)
						.withHealthCheckUrl(healthCheckUrl).withSourceBundle(bundle).withType(type)
						.withMinInstances(minInstances).withMaxInstances(maxInstances)
						.withVersionLabel(version)
						.withSslCertificateARN(sslCertificateARN)
						.withHostedZone(hostedZone)
						.withCnamePrefix(cnamePrefix)
						.withSecretsSource(environmentSecrets)
						.withImageId(imageId));
			} catch (ConfigurationPropertyNotFound e){
				//The necessary properties to build up the Environment was not fully defined so we choose not to create a stack for it.
				logger.warn("The Environment " + type + " was not created because " + e.getMissingKey() + " was not found");
			}
		}
		return environmentDescriptors;
	}

	/**
	 * Create the parameters to be passed to the template at runtime.
	 * 
	 * @return
	 */
	Parameter[] createSharedParameters() {
		List<Parameter> params = new ArrayList<>(2);
		String passwordValue = secretBuilder.getRepositoryDatabasePassword();
		Parameter databasePassword = Parameter.builder()
				.parameterKey(PARAMETER_MYSQL_PASSWORD)
				.parameterValue(passwordValue)
				.build();
		params.add(databasePassword);
		timeToLive.createTimeToLiveParameter().ifPresent(ttl -> {
			params.add(ttl);
		});
		return params.toArray(new Parameter[params.size()]);
	}

	/**
	 * Create the name of the stack from the input.
	 * 
	 * @return
	 */
	String createSharedResourcesStackName() {
		StringJoiner joiner = new StringJoiner("-");
		joiner.add(config.getProperty(PROPERTY_KEY_STACK));
		joiner.add(config.getProperty(PROPERTY_KEY_INSTANCE));
		joiner.add("shared-resources");
		return joiner.toString();
	}

	/**
	 * Create the prefix used for all of the VPC stack exports;
	 * 
	 * @return
	 */
	String createSharedExportPrefix() {
		StringJoiner joiner = new StringJoiner("-");
		joiner.add("us-east-1");
		joiner.add(createSharedResourcesStackName());
		return joiner.toString();
	}
	
	/**
	 * Extract the database end point suffix from the shared resources output.
	 * @param sharedResources
	 * @return
	 */
	String extractDatabaseSuffix(Stack sharedResources) {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);
		String outputName = stack+instance+OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT;
		// find the database end point suffix
		for(Output output: sharedResources.outputs()) {
			if(outputName.equals(output.outputKey())){
				String[] split = output.outputValue().split(stack+"-"+instance+"-db.");
				return split[1];
			}
		}
		throw new RuntimeException("Failed to find shared resources output: "+outputName);
	}

	/***
	 * Return the private subnet ids for a color
	 * @param color
	 * @return
	 */
	List<String> getPrivateSubnets(String color) {
		return VpcSubnetUtils.getPrivateSubnets(cloudFormationClientWrapper,
				config.getProperty(PROPERTY_KEY_STACK), color);
	}

}
