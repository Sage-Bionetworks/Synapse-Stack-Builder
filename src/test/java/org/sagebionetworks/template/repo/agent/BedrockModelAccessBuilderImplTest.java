package org.sagebionetworks.template.repo.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS;

import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sagebionetworks.template.LoggerFactory;
import org.sagebionetworks.template.ThreadProvider;
import org.sagebionetworks.template.config.RepoConfiguration;

import software.amazon.awssdk.services.bedrock.BedrockClient;
import software.amazon.awssdk.services.bedrock.model.AgreementAvailability;
import software.amazon.awssdk.services.bedrock.model.AgreementStatus;
import software.amazon.awssdk.services.bedrock.model.CreateFoundationModelAgreementRequest;
import software.amazon.awssdk.services.bedrock.model.GetFoundationModelAvailabilityRequest;
import software.amazon.awssdk.services.bedrock.model.GetFoundationModelAvailabilityResponse;
import software.amazon.awssdk.services.bedrock.model.ListFoundationModelAgreementOffersRequest;
import software.amazon.awssdk.services.bedrock.model.ListFoundationModelAgreementOffersResponse;
import software.amazon.awssdk.services.bedrock.model.RegionAvailability;
import software.amazon.awssdk.services.bedrock.model.Offer;
import software.amazon.awssdk.services.bedrock.model.OfferType;

@ExtendWith(MockitoExtension.class)
public class BedrockModelAccessBuilderImplTest {

	private static final String SONNET = "anthropic.claude-sonnet-5-5";
	private static final String HAIKU = "anthropic.claude-haiku-5-5";

	@Mock
	private LoggerFactory mockLoggerFactory;
	@Mock
	private Logger mockLogger;
	@Mock
	private RepoConfiguration mockConfig;
	@Mock
	private ThreadProvider mockThreadProvider;
	@Mock
	private BedrockClient mockBedrockClient;

	private BedrockModelAccessBuilderImpl builder;

	@BeforeEach
	public void before() {
		when(mockLoggerFactory.getLogger(any())).thenReturn(mockLogger);
		builder = new BedrockModelAccessBuilderImpl(mockLoggerFactory, mockConfig, mockThreadProvider, mockBedrockClient);
	}

	private static GetFoundationModelAvailabilityRequest availabilityRequest(String modelId) {
		return GetFoundationModelAvailabilityRequest.builder().modelId(modelId).build();
	}

	private static GetFoundationModelAvailabilityResponse availability(String modelId, AgreementStatus status) {
		return GetFoundationModelAvailabilityResponse.builder()
				.modelId(modelId)
				.regionAvailability(RegionAvailability.AVAILABLE)
				.agreementAvailability(AgreementAvailability.builder().status(status).errorMessage(status == AgreementStatus.ERROR ? "boom" : null).build())
				.build();
	}

	private void stubOffer(String modelId, String token) {
		when(mockBedrockClient.listFoundationModelAgreementOffers(
				ListFoundationModelAgreementOffersRequest.builder().modelId(modelId).offerType(OfferType.PUBLIC).build()))
				.thenReturn(ListFoundationModelAgreementOffersResponse.builder().modelId(modelId)
						.offers(Offer.builder().offerId("offer-1").offerToken(token).build()).build());
	}

	@Test
	public void testEnsureModelAccessWithAllAvailable() throws InterruptedException {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { HAIKU, " " + SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(HAIKU))).thenReturn(availability(HAIKU, AgreementStatus.AVAILABLE));
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(availability(SONNET, AgreementStatus.AVAILABLE));

		// call under test
		builder.ensureModelAccess();

		verify(mockBedrockClient).getFoundationModelAvailability(availabilityRequest(HAIKU));
		verify(mockBedrockClient).getFoundationModelAvailability(availabilityRequest(SONNET));
		verifyNoMoreInteractions(mockBedrockClient);
		verify(mockThreadProvider, never()).sleep(any(Long.class));
	}

	@Test
	public void testEnsureModelAccessWithNotAvailable() throws InterruptedException {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(
				availability(SONNET, AgreementStatus.NOT_AVAILABLE),
				availability(SONNET, AgreementStatus.PENDING),
				availability(SONNET, AgreementStatus.AVAILABLE));
		stubOffer(SONNET, "token-1");

		// call under test
		builder.ensureModelAccess();

		verify(mockBedrockClient).createFoundationModelAgreement(
				CreateFoundationModelAgreementRequest.builder().modelId(SONNET).offerToken("token-1").build());
		verify(mockThreadProvider).sleep(BedrockModelAccessBuilderImpl.SLEEP_MS);
	}

	@Test
	public void testEnsureModelAccessWithPending() throws InterruptedException {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(
				availability(SONNET, AgreementStatus.PENDING),
				availability(SONNET, AgreementStatus.AVAILABLE));

		// call under test
		builder.ensureModelAccess();

		verify(mockBedrockClient, never()).createFoundationModelAgreement(any(CreateFoundationModelAgreementRequest.class));
	}

	@Test
	public void testEnsureModelAccessWithAgreementError() {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(
				availability(SONNET, AgreementStatus.NOT_AVAILABLE),
				availability(SONNET, AgreementStatus.ERROR));
		stubOffer(SONNET, "token-1");

		String message = assertThrows(IllegalStateException.class, () -> {
			// call under test
			builder.ensureModelAccess();
		}).getMessage();

		assertEquals("The Bedrock foundation model agreement for " + SONNET + " failed: boom", message);
	}

	@Test
	public void testEnsureModelAccessWithNoOffer() {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(availability(SONNET, AgreementStatus.NOT_AVAILABLE));
		when(mockBedrockClient.listFoundationModelAgreementOffers(any(ListFoundationModelAgreementOffersRequest.class)))
				.thenReturn(ListFoundationModelAgreementOffersResponse.builder().modelId(SONNET).build());

		String message = assertThrows(IllegalStateException.class, () -> {
			// call under test
			builder.ensureModelAccess();
		}).getMessage();

		assertEquals("Bedrock model " + SONNET + " has no public agreement offer.", message);
	}

	@Test
	public void testEnsureModelAccessWithRegionNotAvailable() {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(
				GetFoundationModelAvailabilityResponse.builder().modelId(SONNET).regionAvailability(RegionAvailability.NOT_AVAILABLE).build());

		String message = assertThrows(IllegalStateException.class, () -> {
			// call under test
			builder.ensureModelAccess();
		}).getMessage();

		assertEquals("Bedrock model " + SONNET + " is not available in this region: NOT_AVAILABLE", message);
	}

	@Test
	public void testEnsureModelAccessWithTimeout() throws InterruptedException {
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_BEDROCK_AGENT_MODEL_IDS)).thenReturn(new String[] { SONNET });
		when(mockBedrockClient.getFoundationModelAvailability(availabilityRequest(SONNET))).thenReturn(availability(SONNET, AgreementStatus.PENDING));
		when(mockThreadProvider.currentTimeMillis()).thenReturn(0L, 0L, BedrockModelAccessBuilderImpl.TIMEOUT_MS + 1);

		String message = assertThrows(IllegalStateException.class, () -> {
			// call under test
			builder.ensureModelAccess();
		}).getMessage();

		assertEquals("Timed out waiting for the Bedrock foundation model agreement for " + SONNET
				+ " to become available (last status: PENDING).", message);
		verify(mockThreadProvider).sleep(BedrockModelAccessBuilderImpl.SLEEP_MS);
	}
}
