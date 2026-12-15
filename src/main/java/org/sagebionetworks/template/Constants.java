package org.sagebionetworks.template;

import java.util.Collection;
import java.util.List;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public class Constants {

	/**
	 * Suffix for the configuration S3 bucket.
	 */
	public static final String CONFIGURATION_BUCKET_TEMPLATE = "%1$s-configuration.sagebase.org";

	public static final String DEFAULT_REPO_PROPERTIES = "templates/repo/repo-defaults.properties";
	public static final String SNS_AND_SQS_CONFIG_FILE = "templates/repo/sns-and-sqs-config.json";
	public static final String APPCONFIG_CONFIG_FILE = "templates/repo/appconfig-config.json";
	public static final String KINESIS_CONFIG_FILE = "templates/repo/kinesis-log-streams.json";
	public static final String CLOUDWATCH_LOGS_CONFIG_FILE = "templates/repo/cloudwatch-logs-config.json";
	public static final String S3_CONFIG_FILE = "templates/s3/s3-buckets-config.json";
	public static final String LOAD_BALANCER_ALARM_CONFIG_FILE = "templates/repo/elasticbeanstalk-alarms-config.json";
	public static final String ATHENA_QUERIES_CONFIG_FILE = "templates/repo/athena-queries-config.json";

	public static final String DATAWAREHOUSE_CONFIG_FILE = "templates/datawarehouse/datawarehouse-config.json";
	/**
	 * A VPC peering role ARN must start with this prefix.
	 */
	public static final String PEERING_ROLE_ARN_PREFIX = "arn:aws:iam::745159704268:role";

	/**
	 * The unique name assigned to the Synapse VPC stack.
	 */
	public static final String VPC_STACK_NAME_FORMAT = "synapse-%1$s-vpc-2";
	public static final String VPC_PUBLIC_SUBNETS_STACKNAME_FORMAT = "synapse-%1$s-vpc-2-public-subnets";
	public static final String VPC_PRIVATE_SUBNET_STACKNAME_FORMAT = "synapse-%1$s-vpc-2-private-subnets-%2$s";

	/**
	 * Name assigned to Synapse Global Resources stack
	 */
	public static final String GLOBAL_RESOURCES_STACK_NAME_FORMAT = "synapse-%1$s-global-resources";

	// CloudFormation Parameter names.
	// VPC
	public static final String PARAMETER_VPN_CIDR_NEW = "VpnCidrNew";
	// repo
	public static final String PARAMETER_MYSQL_PASSWORD = "MySQLDatabaseMasterPassword";
	
	// input property keys
	// vpc
	public static final String PROPERTY_KEY_VPC_VPN_CIDR_NEW = "org.sagebionetworks.vpc.vpn.cidr.new";
	public static final String PROPERTY_KEY_VPC_AVAILABILITY_ZONES = "org.sagebionetworks.vpc.availability.zones";
	public static final String PROPERTY_KEY_VPC_SUBNET_PREFIX = "org.sagebionetworks.vpc.subnet.prefix";
	public static final String PROPERTY_KEY_VPC_COLORS = "org.sagebionetworks.vpc.colors.csv";
	public static final String PROPERTY_KEY_VPC_ENDPOINTS_COLOR = "org.sagebionetworks.vpc.endpoints.color";
	public static final String PROPERTY_KEY_VPC_ENDPOINTS_AZ = "org.sagebionetworks.vpc.endpoints.availability.zones";
	public static final String PROPERTY_KEY_VPC_PEERING_ACCEPT_ROLE_ARN = "org.sagebionetworks.vpc.peering.accept.role.arn";
	public static final String PROPERTY_KEY_OPS_VPC_EXPORT_PREFIX = "org.sagebionetworks.vpc.ops.export.prefix";
	
	// repo
	public static final String PROPERTY_KEY_STACK = "org.sagebionetworks.stack";
	public static final String PROPERTY_KEY_INSTANCE = "org.sagebionetworks.instance";
	public static final String PROPERTY_KEY_IMAGE_PIPELINE_ARN = "org.sagebionetworks.imagebuilder.pipeline.arn";
	public static final String PROPERTY_KEY_IMAGE_CENTRAL_ROLE_ARN = "org.sagebionetworks.iam.imagecentral.role.arn";

	// CDNs
	//	aliases for a stack are: prod, staging, tst (i.e. used to identify corresponding instances of a stack)
	public static final String PROPERTY_KEY_STACK_INSTANCE_ALIAS = "org.sagebionetworks.stack.instance.alias";

	public static final String PROPERTY_KEY_VPC_SUBNET_COLOR = "org.sagebionetworks.vpc.subnet.color";
	public static final String PROPERTY_KEY_REPO_RDS_MULTI_AZ = "org.sagebionetworks.repo.rds.multi.az";
	public static final String PROPERTY_KEY_REPO_RDS_INSTANCE_CLASS = "org.sagebionetworks.repo.rds.instance.class";
	public static final String PROPERTY_KEY_REPO_RDS_STORAGE_TYPE = "org.sagebionetworks.repo.rds.storage.type";
	public static final String PROPERTY_KEY_REPO_RDS_IOPS = "org.sagebionetworks.repo.rds.iops";
	public static final String PROPERTY_KEY_REPO_RDS_THROUGHPUT = "org.sagebionetworks.repo.rds.throughput";
	public static final String PROPERTY_KEY_TABLES_RDS_STORAGE_TYPE = "org.sagebionetworks.tables.rds.storage.type";
	public static final String PROPERTY_KEY_TABLES_RDS_IOPS = "org.sagebionetworks.tables.rds.iops";
	public static final String PROPERTY_KEY_TABLES_RDS_THROUGHPUT = "org.sagebionetworks.tables.rds.throughput";
	public static final String PROPERTY_KEY_REPO_RDS_ALLOCATED_STORAGE = "org.sagebionetworks.repo.rds.allocated.storage";
	public static final String PROPERTY_KEY_REPO_RDS_MAX_ALLOCATED_STORAGE = "org.sagebionetworks.repo.rds.max.allocated.storage";
	public static final String PROPERTY_KEY_TABLES_INSTANCE_COUNT = "org.sagebionetworks.tables.rds.instance.count";
	public static final String PROPERTY_KEY_TABLES_RDS_INSTANCE_CLASS = "org.sagebionetworks.tables.rds.instance.class";
	public static final String PROPERTY_KEY_TABLES_RDS_ALLOCATED_STORAGE = "org.sagebionetworks.tables.rds.allocated.storage";
	public static final String PROPERTY_KEY_TABLES_RDS_MAX_ALLOCATED_STORAGE = "org.sagebionetworks.tables.rds.max.allocated.storage";
	public static final String PROPERTY_KEY_BEANSTALK_MAX_INSTANCES = "org.sagebionetworks.beanstalk.max.instances.";
	public static final String PROPERTY_KEY_BEANSTALK_MIN_INSTANCES = "org.sagebionetworks.beanstalk.min.instances.";
	public static final String PROPERTY_KEY_BEANSTALK_HEALTH_CHECK_URL = "org.sagebionetworks.beanstalk.health.check.url.";
	public static final String PROPERTY_KEY_BEANSTALK_VERSION = "org.sagebionetworks.beanstalk.version.";
	public static final String PROPERTY_KEY_BEANSTALK_NUMBER = "org.sagebionetworks.beanstalk.number.";
	public static final String PROPERTY_KEY_BEANSTALK_SSL_ARN = "org.sagebionetworks.beanstalk.ssl.arn.";
	public static final String PROPERTY_KEY_DOCS_SSL_ARN = "org.sagebionetworks.docs.ssl.arn";
	public static final String PROPERTY_KEY_ROUTE_53_HOSTED_ZONE = "org.sagebionetworks.route.53.hosted.zone.";
	public static final String PROPERTY_KEY_SECRET_KEYS_CSV = "org.sagebionetworks.secret.keys.csv";
	public static final String PROPERTY_KEY_REPOSITORY_DATABASE_PASSWORD = "org.sagebionetworks.repository.database.password";
	public static final String PROPERTY_KEY_ID_GENERATOR_DATABASE_PASSWORD = "org.sagebionetworks.id.generator.database.password";
	public static final String PROPERTY_KEY_ID_GENERATOR_HOSTED_ZONE_ID = "org.sagebionetworks.id.generator.hosted.zone.id";
	public static final String PROPERTY_KEY_EC2_INSTANCE_TYPE = "org.sagebionetworks.beanstalk.instance.type";
	public static final String PROPERTY_KEY_EC2_INSTANCE_MEMORY = "org.sagebionetworks.beanstalk.instance.memory";
	public static final String PROPERTY_KEY_OPENSEARCH_INSTANCE_TYPE = "org.sagebionetworks.opensearch.instance.type";
	public static final String PROPERTY_KEY_OPENSEARCH_MASTER_INSTANCE_TYPE = "org.sagebionetworks.opensearch.master.instance.type";
	public static final String PROPERTY_KEY_OPENSEARCH_AVAILABILITY_ZONE_COUNT = "org.sagebionetworks.opensearch.availability.zone.count";
	public static final String PROPERTY_KEY_TIME_TO_LIVE_HOURS = "org.sagebionetworks.repo.time.to.live.hours";

	public static final String PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_PREFIX = "org.sagebionetworks.beanstalk.image.version.";
	public static final String PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_JAVA = PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_PREFIX + "java";
	public static final String PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_TOMCAT = PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_PREFIX + "tomcat";
	public static final String PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_AMAZONLINUX = PROPERTY_KEY_ELASTICBEANSTALK_IMAGE_VERSION_PREFIX + "amazonlinux";

	public static final String PROPERTY_KEY_OAUTH_ENDPOINT = "org.sagebionetworks.oauth.authorization.endpoint";

	public static final String PROPERTY_KEY_RDS_REPO_SNAPSHOT_IDENTIFIER = "org.sagebionetworks.repo.snapshot.identifier";
	public static final String PROPERTY_KEY_RDS_TABLES_SNAPSHOT_IDENTIFIERS = "org.sagebionetworks.tables.snapshot.identifiers";
	public static final String PROPERTY_KEY_LAMBDA_VIRUS_SCANNER_ARTIFACT_URL = "org.sagebionetworks.lambda.virusscanner.artifactUrl";
	public static final String PROPERTY_KEY_LAMBDA_ARTIFACT_BUCKET = "org.sagebionetworks.lambda.artifact.bucket";

	public static final String PROPERTY_KEY_LAMBDA_MARKDOWNIT_ARTIFACT_URL = "org.sagebionetworks.lambda.markdownit.artifactUrl";
	public static final String PROPERTY_KEY_LAMBDA_MARKDOWN_IT_SUBDOMAIN = "org.sagebionetworks.lambda.markdownit.subdomain";
	public static final String PROPERTY_KEY_LAMBDA_MARKDOWNIT_VERSION = "org.sagebionetworks.lambda.markdownit.version";
	public static final String PROPERTY_KEY_LAMBDA_MARKDOWNIT_CERTIFICATE_ARN = "org.sagebionetworks.lambda.markdownit.cerificatearn";

	public static final String NOSNAPSHOT = "NOSNAPSHOT"; // value to indicate a snapshot is not used to init a stack

	public static final String PROPERTY_KEY_ENABLE_RDS_ENHANCED_MONITORING = "org.sagebionetworks.enable.rds.enhanced.monitoring";
	
	// A comma separated list of record names the defines both NLB and their associated elastic IP addresses.
	public static final String PROPERTY_KEY_NLB_RECORDS_CSV = "org.sagebionetworks.nlb.record.csv";
	// number of availability zones per network load balancer
	public static final String PROPERTY_KEY_IP_ADDRESS_POOL_NUMBER_AZ_PER_NLB = "org.sagebionetworks.ip.address.pool.number.az.per.nlb";
	
	// A comma separated list of DNS records to each stack.
	public static final String PROPERTY_KEY_BIND_RECORD_TO_STACK = "org.sagebionetworks.bind.record.to.stack.csv";
	
	public static final String PARAM_KEY_TIME_TO_LIVE = "TimeToLive";

	// Public key for verifying signed URL signature for a CloudFront Distribution
	public static final String PROPERTY_KEY_DATA_CDN_PUBLIC_KEY = "org.sagebionetworks.cloudfront.public.key.encoded";

	// ARN for the SSL Certificate for CloudFront
	public static final String PROPERTY_KEY_DATA_CDN_CERTIFICATE_ARN = "org.sagebionetworks.cloudfront.certificate.arn";

	public static final String PROPERTY_KEY_DATA_CDN_PRIVATE_KEY_ID = "org.sagebionetworks.cloudfront.private.key.id";
	public static final String DATA_CDN_DOMAIN_NAME_FMT = "data.%s.sagebase.org";

	// Domain of the CDN serving Synapse's static content, keyed by stack
	public static final String STATIC_CONTENT_CDN_DOMAIN_NAME_FMT = "static.%s.sagebase.org";

	// Folder of the static content bucket holding the images embedded in Synapse emails
	public static final String EMAIL_IMAGES_URL_PATH = "/email-images";

	// Etl jobs needs database name to create separate stack
	public static final String PROPERTY_KEY_DATAWAREHOUSE_GLUE_DATABASE_NAME = "org.sagebionetworks.synapse.datawarehouse.glue.database.name";

	// tag values
	public static final String TAG_VALUE_DEPARTMENT = "Platform";

	public static final String TAG_VALUE_PROJECT = "Synapse";
	public static final String TAG_VALUE_OWNER_EMAIL = "platform@sagebase.org";
	public static final String TAG_VALUE_STACK_ARMOR = "install-stack-armor-agent";
	// tag keys
	public static final String TAG_KEY_DEPARTMENT = "Department";
	public static final String TAG_KEY_PROJECT = "Project";
	public static final String TAG_KEY_OWNER_EMAIL = "OwnerEmail";
	public static final String TAG_KEY_EXECUTE_SCRIPT = "execute-script";
	
	// Note: These are also defined in repo-defaults.properties as secrets to be retrieved
	// from Secrets Manager
	public static final String SAGEBIO_COGNITO_APP_CLIENT_ID = "org.sagebionetworks.oauth2.sagebio.client.id";
	public static final String SAGEBIO_COGNITO_APP_CLIENT_SECRET = "org.sagebionetworks.oauth2.sagebio.client.secret";
	public static final String SAGEBIO_COGNITO_APP_DISCOVERY_DOCUMENT = "org.sagebionetworks.oauth2.sagebio.discoveryDocument";

	// DocuSign base path URLs passed through to the running application
	public static final String PROPERTY_KEY_DOCUSIGN_API_BASE_PATH = "org.sagebionetworks.docusign.api.base.path";
	public static final String PROPERTY_KEY_DOCUSIGN_OAUTH_BASE_PATH = "org.sagebionetworks.docusign.oauth.base.path";

	// templates
	public static final String TEMPLATES_VPC_MAIN_VPC_JSON_VTP = "templates/vpc/main-vpc.json.vtp";
	public static final String TEMPLATES_VPC_PUBLIC_SUBNETS_JSON_VTP = "templates/vpc/public-subnets-resources.json.vtp";
	public static final String TEMPLATES_VPC_PRIVATE_SUBNET_JSON_VTP = "templates/vpc/private-subnet-resources.json.vtp";
	public static final String TEMPLATE_SHARED_RESOURCES_MAIN_JSON_VTP = "templates/repo/main-repo-shared-resources-template.json.vpt";
	public static final String TEMPLATE_BEANSTALK_ENVIRONMENT = "templates/repo/elasticbeanstalk-template.json.vpt";
	public static final String TEMPLATE_ID_GENERATOR = "templates/repo/id-generator-template.json.vpt";
	public static final String TEMPLATE_GLOBAL_RESOURCES = "templates/global/global-template.json.vpt";
	public static final String TEMPLATE_S3_VIRUS_SCANNER = "templates/s3/s3-virus-scanner-template.json.vpt";
	public static final String TEMPLATE_DATAWAREHOUSE = "templates/datawarehouse/datawarehouse-template.json.vpt";
	public static final String TEMPLATE_S3_BUCKET_POLICY = "templates/s3/s3-bucket-policy.json.vpt";

	public static final String TEMPLATE_MARKDOWNIT_API_VTP = "templates/markdownit/synapse-markdownit-lambda-infra.json.vtp";

	public static final int JSON_INDENT = 5;

	/*
	 * The subnet mask used to create subnet. A subnet mask of 21 will allocate a
	 * subnet with 2,048 address. Note: The subnet mask will be the suffix of each
	 * subnet CIDR.
	 */
	public static final int VPC_SUBNET_NETWORK_MASK = 24;

	/*
	 * The network mask used to create color group. A mask of 21 will allocate a
	 * group with 2048 address. Note: The mask will be the suffix for the color
	 * group CIDR.
	 */
	public static final int VPC_COLOR_GROUP_NETWORK_MASK = 21;

	public static final String VPC_CIDR_SUFFIX = ".0.0/16";

	public static final String VPC_PRIVATE_SUBNETS_STACK_PRIVATE_SUBNETS_OUPUT_KEY = "PrivateSubnets";

	/*
	 * The engine and version of every RDS instance we deploy. These MUST match the "Engine" and
	 * "EngineVersion" of the DB instances in repo/main-repo-shared-resources-template.json.vpt and
	 * repo/id-generator-template.json.vpt: they are used to ask RDS which availability zones offer a
	 * given DB instance class. The templates are not driven from these values because "Engine" is an
	 * immutable CloudFormation property, so changing the rendered string would force a replacement of
	 * the database. RepositoryTemplateBuilderImplTest asserts the rendered templates still agree.
	 */
	public static final String RDS_ENGINE = "mysql";
	public static final String RDS_ENGINE_VERSION = "8.4.8";

	/**
	 * An RDS DB subnet group must span at least two availability zones, so a stack cannot be deployed
	 * unless at least this many of the color's private subnets can host every DB instance class.
	 */
	public static final int RDS_MINIMUM_SUBNET_COUNT = 2;

	/**
	 * The instance class of the ID generator database. Unlike the repository databases this is not
	 * configurable, but it still needs to be known to determine which availability zones can host it.
	 */
	public static final String ID_GENERATOR_DB_INSTANCE_CLASS = "db.m6g.large";

	// context keys
	public static final String SUBNETS = "subnets";
	public static final String OPENSEARCH_SUBNETS = "openSearchSubnets";
	public static final String OPENSEARCH_INSTANCE_TYPE = "openSearchInstanceType";
	public static final String OPENSEARCH_MASTER_INSTANCE_TYPE = "openSearchMasterInstanceType";
	public static final String OPENSEARCH_AVAILABILITY_ZONE_COUNT = "openSearchAvailabilityZoneCount";
	public static final String VPC_CIDR = "vpcCidr";
	public static final String VPC_SUBNET_COLOR = "subnetGroupColor";
	public static final String STACK = "stack";
	public static final String INSTANCE = "instance";
	public static final String SHARED_RESOURCES_STACK_NAME = "sharedRresourcesStackName";
	public static final String VPC_EXPORT_PREFIX = "vpcExportPrefix";
	public static final String SHARED_EXPORT_PREFIX = "sharedExportPrefix";
	public static final String GLOBAL_RESOURCES_EXPORT_PREFIX = "globalResourcesExportPrefix";
	public static final String PEER_ROLE_ARN = "peerRoleArn";
	public static final String AVAILABILITY_ZONES = "availabilityZones";
	public static final String DATABASE_DESCRIPTORS = "databaseDescriptors";
	public static final String DATABASE_SUBNETS = "databaseSubnets";
	public static final String DB_INSTANCE_CLASS = "dbInstanceClass";
	public static final String ENVIRONMENT = "environment";
	public static final String DB_ENDPOINT_SUFFIX = "dbEndpointSuffix";
	public static final String REPO_BEANSTALK_NUMBER = "repoBeanstalkNumber";
	public static final String STACK_CMK_ALIAS = "stackCMKAlias";
	public static final String DATABASE_IDENTIFIER = "databaseIdentifier";
	public static final String EXCEPTION_THROWER = "exceptionThrower";
	public static final String VPC_STACKNAME = "vpcStackName";
	public static final String PRIVATE_SUBNET_IDX = "privateSubnetIdx";
	public static final String HOSTED_ZONE = "hostedZone";
	public static final String VPC_ENDPOINTS_COLOR = "vpcEndpointsColor";
	public static final String VPC_ENDPOINTS_AZ = "vpcEndpointsAz";
	public static final String IDENTITY_ARN = "identityArn";
	public static final String OPS_VPC_EXPORT_PREFIX = "opsVpcExportPrefix";

	public static final String CAPABILITY_NAMED_IAM = "CAPABILITY_NAMED_IAM";
	public static final String OUTPUT_NAME_SUFFIX_REPOSITORY_DB_ENDPOINT = "RepositoryDBEndpoint";
	
	public static final String DELETION_POLICY = "deletionPolicy";
	public static final String ADMIN_RULE_ACTION = "adminRuleAction";

	public static final String SNS_TOPIC_DESCRIPTORS = "snsTopicDescriptors";
	public static final String SQS_QUEUE_DESCRIPTORS = "sqsQueueDescriptors";
	public static final String APPCONFIG_CONFIGURATIONS = "appConfigConfigurations";

	public static final String SOLUTION_STACK_NAME = "solutionStackName";

	public static final String GLUE_DATABASE_NAME = "glueDatabaseName";
	public static final String KINESIS_FIREHOSE_STREAM_DESCRIPTORS = "kinesisFirehoseStreams";
	public static final String KINESIS_FIREHOSE_BUCKETS = "kinesisBuckets";

	public static final String CLOUDWATCH_LOGS_DESCRIPTORS = "logDescriptors";

	// Centralized retention for ALL CloudWatch LogGroups in this repo (security audit).
	// Builders that construct a VelocityContext for a template containing a LogGroup
	// must context.put(CLOUDWATCH_LOG_RETENTION_DAYS, LOG_RETENTION_IN_DAYS).
	public static final int LOG_RETENTION_IN_DAYS = 180;
	public static final String CLOUDWATCH_LOG_RETENTION_DAYS = "cloudwatchLogRetentionInDays";
	
	public static final String ATHENA_QUERY_DESCRIPTORS = "athenaQueryDescriptors";
	public static final String ATHENA_QUERY_DATA_BUCKETS = "athenaQueryDataBuckets";
	public static final String ETL_DESCRIPTORS = "etlJobDescriptors";
	public static final String LOAD_BALANCER_ALARMS = "loadBalancerAlarms";

	public static final String OAUTH_ENDPOINT = "oauthEndpoint";

	public static final String SES_SYNAPSE_DOMAIN = "synapse.org";
	public static final String GLOBAL_CFSTACK_OUTPUT_KEY_SES_COMPLAINT_TOPIC = "SesSynapseOrgComplaintTopic";
	public static final String GLOBAL_CFSTACK_OUTPUT_KEY_SES_BOUNCE_TOPIC = "SesSynapseOrgBounceTopic";
	public static final String GLOBAL_CFSTACK_OUTPUT_KEY_ROUTE53_QUERY_LOG_GROUP_ARN = "Route53QueryLogGroupArn";

	public static final String EC2_INSTANCE_TYPE = "Ec2InstanceType";
	public static final String EC2_INSTANCE_MEMORY = "Ec2InstanceMemory";
	public static final String BEANSTALK_INSTANCES_SUBNETS = "BeanstalkInstancesSubnets";

	// CDNs context keys
	public static final String CTXT_KEY_ACM_CERT_ARN = "AcmCertificateArn";
	public static final String CTXT_KEY_SUBDOMAIN_NAME = "SubDomainName";
	public static final String CTXT_KEY_DOMAIN_NAME = "DomainName";
	public static final String CTXT_KEY_PUBLIC_KEY = "DataCdnPublicKey";
	public static final String CTXT_KEY_PUBLIC_KEY_HASH = "PublicKeyHash";
	public static final String CTXT_KEY_DATA_CDN_PRIVATE_KEY_ID = "dataCdnPrivateKeyId";
	public static final String CTXT_KEY_DATA_CDN_DOMAIN_NAME = "dataCdnDomainName";
	public static final String CTXT_KEY_EMAIL_IMAGES_BASE_URL = "emailImagesBaseUrl";

	public static final String CTXT_ENABLE_ENHANCED_RDS_MONITORING = "EnableRdsEnhancedMonitoring";

	public static final String CTXT_KEY_DATA_DISCOVERY_DOCUMENT_URL = "DiscoveryDocumentUrl";
	public static final String CTXT_KEY_DOCUSIGN_API_BASE_PATH = "docusignApiBasePath";
	public static final String CTXT_KEY_DOCUSIGN_OAUTH_BASE_PATH = "docusignOauthBasePath";
	public static final String COGNITO_USER_POOL_CF_OUTPUT_NAME = "CognitoUserPoolId";
	public static final String COGNITO_USER_POOL_CLIENT_CF_OUTPUT_NAME = "CognitoUserPoolClientId";

	// The secrets manager ids for the key/secret pair for the admin auth
	public static final String SECRETS_ADMIN_KEY_ID = "org.sagebionetworks.admin.auth.key";
	public static final String SECRETS_ADMIN_SECRET_ID = "org.sagebionetworks.admin.auth.secret";

	public static final String PROPERTY_KEY_CLIENT_ENDPOINT_PREFIX = "org.sagebionetworks.jobs.endpoint";
	public static final String PROPERTY_KEY_ADMIN_JOBS_TIMEOUT = "org.sagebionetworks.jobs.timeout";
	public static final String PROPERTY_KEY_ADMIN_JOBS_CHECK_INTERVAL = "org.sagebionetworks.jobs.checkInterval";
	
	// docs deployment
	public static final String DOCS_STACK_INSTANCE_JSON_FILE = "instance.json";
	public static final String PROPERTY_KEY_DOCS_DEPLOYMENT_FLAG = "org.sagebionetworks.docs.deploy";
	public static final String PROPERTY_KEY_DOCS_SOURCE_BUCKET = "org.sagebionetworks.docs.source";
	public static final String PROPERTY_KEY_DOCS_DESTINATION_BUCKET = "org.sagebionetworks.docs.destination";

	// Optional inputs that isolate a stack (used by previews); unset keeps every stack as it is.
	public static final String PROPERTY_KEY_BEANSTALK_EXTRA_PROPERTIES = "org.sagebionetworks.beanstalk.extra.properties";
	public static final String PROPERTY_KEY_BEANSTALK_LB_INGRESS_SECURITY_GROUP = "org.sagebionetworks.beanstalk.lb.ingress.security.group";
	public static final String PROPERTY_KEY_BEANSTALK_LB_INGRESS_CODEBUILD_SECURITY_GROUP = "org.sagebionetworks.beanstalk.lb.ingress.codebuild.security.group";
	public static final String PROPERTY_KEY_PREVIEW_FEATURES = "org.sagebionetworks.preview.features";
	public static final String PROPERTY_KEY_SECRETS_PER_INSTANCE = "org.sagebionetworks.secrets.per.instance";
	public static final String PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV = "org.sagebionetworks.secret.keys.per.instance.csv";
	public static final String LB_INGRESS_SECURITY_GROUP = "loadBalancerIngressSecurityGroup";
	public static final String LB_INGRESS_CODEBUILD_SECURITY_GROUP = "loadBalancerIngressCodeBuildSecurityGroup";
	public static final String INSTANCE_SECRET_KEYS = "instanceSecretKeys";
	public static final String FEATURE_OPENSEARCH = "opensearch";
	public static final String FEATURE_BEDROCK = "bedrock";
	public static final String FEATURE_GRID = "grid";
	public static final String OPENSEARCH_ENABLED = "openSearchEnabled";
	public static final String BEDROCK_ENABLED = "bedrockEnabled";
	public static final String GRID_ENABLED = "gridEnabled";

	// ECS Fargate deployment properties
	public static final String PROPERTY_KEY_DEPLOYMENT_BEANSTALK_OR_ECS = "org.sagebionetworks.deployment.target";
	public static final String PROPERTY_KEY_ECS_TASK_CPU = "org.sagebionetworks.ecs.task.cpu";
	public static final String PROPERTY_KEY_ECS_TASK_MEMORY = "org.sagebionetworks.ecs.task.memory";
	public static final String PROPERTY_KEY_ECS_CONTAINER_PORT = "org.sagebionetworks.ecs.container.port";

	// ECS template
	public static final String TEMPLATE_ECS_FARGATE_ENVIRONMENT = "templates/repo/ecs-fargate-template.json.vpt";

	// ECS context keys
	public static final double ECS_JVM_MEMORY_FRACTION = 0.50;
	public static final String DEPLOYMENT_TARGET = "deploymentTarget";

	public static final String MACHINE_TYPES = "machineTypes";
	public static final String POOL_TYPES = "poolTypes";


	/**
	 * Create a camel case name from dash-separated-name. Given 'foo-bar' will
	 * return 'FooBar'
	 * 
	 * @param name
	 * @param separator
	 * @return
	 */
	public static final String createCamelCaseName(String name, String separator) {
		String[] split = name.split(separator);
		StringBuilder builder = new StringBuilder();
		for (String part : split) {
			builder.append(part.substring(0, 1).toUpperCase());
			builder.append(part.substring(1).toLowerCase());
		}
		return builder.toString();
	}

	public static List<String> createCamelCaseName(Collection<String> collection, String separator){
		return collection.stream().map(str -> createCamelCaseName(str, separator)).collect(Collectors.toList());
	}

	/**
	 * Create the prefix used for all of the VPC stack exports;
	 * 
	 * @return
	 */
	public static String createVpcExportPrefix(String stack) {
		StringJoiner joiner = new StringJoiner("-");
		joiner.add("us-east-1-synapse");
		joiner.add(stack);
		joiner.add("vpc");
		joiner.add("2");
		return joiner.toString();
	}

	public static String createGlobalResourcesExportPrefix(String stack) {
		StringJoiner joiner = new StringJoiner("-");
		joiner.add("us-east-1");
		joiner.add(String.format(GLOBAL_RESOURCES_STACK_NAME_FORMAT, stack));
		return joiner.toString();
	}

	public static String createVpcPrivateSubnetsStackName(String stack, String color) {
		StringJoiner joiner = new StringJoiner("-");
		joiner.add("synapse");
		joiner.add(stack);
		joiner.add("vpc-2");
		joiner.add("private-subnets");
		joiner.add(color);
		return joiner.toString();
	}

	public static final String PROD_STACK_NAME = "prod";
	public static final String DEV_STACK_NAME = "dev";

	/**
	 * Is the given stack prod?
	 * @param stack
	 * @return
	 */
	public static boolean isProd(String stack) {
		return PROD_STACK_NAME.equalsIgnoreCase(stack);
	}

}
