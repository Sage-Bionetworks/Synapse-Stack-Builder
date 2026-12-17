package org.sagebionetworks.template.repo.ecs;

import org.sagebionetworks.template.repo.beanstalk.EnvironmentType;

/**
 * Provides the Docker images of ECS Fargate environments. Either builds one from the WAR in
 * Artifactory (Corretto + Tomcat + WAR + a self-signed TLS certificate) and pushes it to ECR, or
 * resolves an image that was pushed to ECR before the deployment.
 */
public interface DockerImageBuilder {

	/**
	 * Build and push a Docker image for the given environment type.
	 *
	 * @param environment the environment type (repo, workers, portal)
	 * @param version the application version
	 * @param number the environment number
	 * @param stack the stack name (e.g., "dev", "prod")
	 * @param instance the stack instance (e.g., "101")
	 * @return the Docker image URI (e.g., 123456789.dkr.ecr.us-east-1.amazonaws.com/synapse-repo:dev-101-v582-3)
	 */
	String buildAndPushImage(EnvironmentType environment, String version, int number, String stack, String instance);

	/**
	 * Resolve an image that was pushed to the environment type's ECR repository before the deployment.
	 *
	 * @param environment the environment type (repo, workers, portal)
	 * @param stack the stack name (e.g., "dev", "prod")
	 * @param imageTag the tag of the pushed image
	 * @return the Docker image URI (e.g., 123456789.dkr.ecr.us-east-1.amazonaws.com/prod-synapse-portal:release-615.0)
	 * @throws IllegalArgumentException if the tag is not a valid Docker tag or ECR has no image with it
	 */
	String getPrebuiltImageUri(EnvironmentType environment, String stack, String imageTag);
}
