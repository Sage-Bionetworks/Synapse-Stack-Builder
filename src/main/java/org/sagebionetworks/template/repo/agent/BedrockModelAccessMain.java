package org.sagebionetworks.template.repo.agent;

import org.sagebionetworks.template.TemplateGuiceModule;

import com.google.inject.Guice;
import com.google.inject.Injector;

/**
 * Creates the Bedrock foundation model agreements for the agent models in the current AWS account,
 * without building any stack. {@link org.sagebionetworks.template.repo.RepositoryBuilderMain} runs the
 * same step before it deploys.
 */
public class BedrockModelAccessMain {

	public static void main(String[] args) throws InterruptedException {
		Injector injector = Guice.createInjector(new TemplateGuiceModule());
		injector.getInstance(BedrockModelAccessBuilder.class).ensureModelAccess();
	}
}
