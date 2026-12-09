package org.sagebionetworks.template.repo.agent;

/**
 * Makes sure the AWS account can invoke the Bedrock foundation models that the Synapse agents call
 * through the Converse API.
 * <p>
 * Bedrock enables a third-party model per AWS account through an AWS Marketplace agreement. Bedrock
 * creates that agreement on the first invocation only when the caller holds
 * {@code aws-marketplace:Subscribe}, which the repository and worker roles do not, so a stack that
 * switches to a model the account has never used fails at runtime with
 * {@code AccessDeniedException}. Creating the agreements at deploy time moves that failure to the
 * deploy.
 */
public interface BedrockModelAccessBuilder {

	/**
	 * For each configured model, create the foundation model agreement if the account does not have
	 * one, and wait until the agreement is available.
	 *
	 * @throws IllegalStateException if a model is not offered in the region, has no agreement offer,
	 *                               the agreement fails, or it is not available before the timeout
	 */
	void ensureModelAccess() throws InterruptedException;
}
