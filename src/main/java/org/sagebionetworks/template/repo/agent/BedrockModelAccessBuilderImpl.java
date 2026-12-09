package org.sagebionetworks.template.repo.agent;

import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS;

import org.apache.logging.log4j.Logger;
import org.sagebionetworks.template.LoggerFactory;
import org.sagebionetworks.template.ThreadProvider;
import org.sagebionetworks.template.config.RepoConfiguration;

import com.google.inject.Inject;

import software.amazon.awssdk.services.bedrock.BedrockClient;
import software.amazon.awssdk.services.bedrock.model.AgreementStatus;
import software.amazon.awssdk.services.bedrock.model.CreateFoundationModelAgreementRequest;
import software.amazon.awssdk.services.bedrock.model.GetFoundationModelAvailabilityRequest;
import software.amazon.awssdk.services.bedrock.model.GetFoundationModelAvailabilityResponse;
import software.amazon.awssdk.services.bedrock.model.ListFoundationModelAgreementOffersRequest;
import software.amazon.awssdk.services.bedrock.model.RegionAvailability;
import software.amazon.awssdk.services.bedrock.model.Offer;
import software.amazon.awssdk.services.bedrock.model.OfferType;

public class BedrockModelAccessBuilderImpl implements BedrockModelAccessBuilder {

	static final long SLEEP_MS = 10_000;
	/**
	 * AWS documents that a new Marketplace subscription can take up to 15 minutes to finish.
	 */
	static final long TIMEOUT_MS = 20 * 60 * 1000;

	private final Logger logger;
	private final RepoConfiguration config;
	private final ThreadProvider threadProvider;
	private final BedrockClient bedrockClient;

	@Inject
	public BedrockModelAccessBuilderImpl(LoggerFactory loggerFactory, RepoConfiguration config, ThreadProvider threadProvider,
			BedrockClient bedrockClient) {
		this.logger = loggerFactory.getLogger(BedrockModelAccessBuilderImpl.class);
		this.config = config;
		this.threadProvider = threadProvider;
		this.bedrockClient = bedrockClient;
	}

	@Override
	public void ensureModelAccess() throws InterruptedException {
		for (String modelId : config.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)) {
			ensureModelAccess(modelId.trim());
		}
	}

	void ensureModelAccess(String modelId) throws InterruptedException {
		GetFoundationModelAvailabilityResponse availability = getAvailability(modelId);
		if (availability.regionAvailability() != RegionAvailability.AVAILABLE) {
			throw new IllegalStateException("Bedrock model " + modelId + " is not available in this region: " + availability.regionAvailability());
		}
		AgreementStatus status = availability.agreementAvailability().status();
		if (status == AgreementStatus.AVAILABLE) {
			logger.info("Bedrock model " + modelId + " agreement is available.");
			return;
		}
		if (status == AgreementStatus.NOT_AVAILABLE || status == AgreementStatus.ERROR) {
			createAgreement(modelId);
		}
		waitForAgreement(modelId);
	}

	void createAgreement(String modelId) {
		String offerToken = bedrockClient
				.listFoundationModelAgreementOffers(ListFoundationModelAgreementOffersRequest.builder().modelId(modelId).offerType(OfferType.PUBLIC).build())
				.offers().stream()
				.findFirst()
				.map(Offer::offerToken)
				.orElseThrow(() -> new IllegalStateException("Bedrock model " + modelId + " has no public agreement offer."));
		logger.info("Creating the Bedrock foundation model agreement for " + modelId + "...");
		bedrockClient.createFoundationModelAgreement(CreateFoundationModelAgreementRequest.builder().modelId(modelId).offerToken(offerToken).build());
	}

	void waitForAgreement(String modelId) throws InterruptedException {
		long start = threadProvider.currentTimeMillis();
		while (true) {
			GetFoundationModelAvailabilityResponse availability = getAvailability(modelId);
			AgreementStatus status = availability.agreementAvailability().status();
			if (status == AgreementStatus.AVAILABLE) {
				logger.info("Bedrock model " + modelId + " agreement is available.");
				return;
			}
			if (status == AgreementStatus.ERROR) {
				throw new IllegalStateException("The Bedrock foundation model agreement for " + modelId + " failed: "
						+ availability.agreementAvailability().errorMessage());
			}
			if (threadProvider.currentTimeMillis() - start > TIMEOUT_MS) {
				throw new IllegalStateException("Timed out waiting for the Bedrock foundation model agreement for " + modelId
						+ " to become available (last status: " + status + ").");
			}
			logger.info("Waiting for the Bedrock foundation model agreement for " + modelId + " (status: " + status + ")...");
			threadProvider.sleep(SLEEP_MS);
		}
	}

	private GetFoundationModelAvailabilityResponse getAvailability(String modelId) {
		return bedrockClient.getFoundationModelAvailability(GetFoundationModelAvailabilityRequest.builder().modelId(modelId).build());
	}
}
