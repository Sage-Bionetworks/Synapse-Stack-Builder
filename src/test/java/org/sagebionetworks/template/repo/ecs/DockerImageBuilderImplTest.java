package org.sagebionetworks.template.repo.ecs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.logging.log4j.Logger;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sagebionetworks.template.LoggerFactory;
import org.sagebionetworks.template.config.RepoConfiguration;
import org.sagebionetworks.template.repo.beanstalk.EnvironmentType;
import org.sagebionetworks.template.repo.beanstalk.ssl.CertificateBuilder;
import org.sagebionetworks.template.utils.ArtifactDownload;

@ExtendWith(MockitoExtension.class)
public class DockerImageBuilderImplTest {

	private static final String ACCOUNT_ID = "123456";
	private static final String IMAGE_TAG = "production-release-615.0";
	private static final String IMAGE_URI = ACCOUNT_ID + ".dkr.ecr.us-east-1.amazonaws.com/prod-synapse-portal:"
			+ IMAGE_TAG;
	private static final String[] DESCRIBE_IMAGES_COMMAND = { "aws", "ecr", "describe-images", "--region", "us-east-1",
			"--repository-name", "prod-synapse-portal", "--image-ids", "imageTag=" + IMAGE_TAG };

	@Mock
	private ArtifactDownload mockDownloader;
	@Mock
	private CertificateBuilder mockCertificateBuilder;
	@Mock
	private VelocityEngine mockVelocityEngine;
	@Mock
	private RepoConfiguration mockConfig;
	@Mock
	private LoggerFactory mockLoggerFactory;
	@Mock
	private Logger mockLogger;

	private DockerImageBuilderImpl builderSpy;

	@BeforeEach
	public void before() {
		when(mockLoggerFactory.getLogger(any())).thenReturn(mockLogger);
		// The spy keeps the real URI logic while the AWS CLI calls are stubbed.
		builderSpy = Mockito.spy(new DockerImageBuilderImpl(mockDownloader, mockCertificateBuilder, mockVelocityEngine,
				mockConfig, mockLoggerFactory));
	}

	@Test
	public void testGetPrebuiltImageUri() {
		doReturn(ACCOUNT_ID).when(builderSpy).getAwsAccountId();
		doNothing().when(builderSpy).executeCommand(DESCRIBE_IMAGES_COMMAND);

		// call under test
		String imageUri = builderSpy.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", IMAGE_TAG);

		assertEquals(IMAGE_URI, imageUri);
		verify(builderSpy).executeCommand(DESCRIBE_IMAGES_COMMAND);
		verify(mockDownloader, never()).downloadFile(any());
	}

	@Test
	public void testGetPrebuiltImageUriMissingFromEcr() {
		doReturn(ACCOUNT_ID).when(builderSpy).getAwsAccountId();
		RuntimeException commandFailure = new RuntimeException("Command failed with exit code 254");
		doThrow(commandFailure).when(builderSpy).executeCommand(DESCRIBE_IMAGES_COMMAND);

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			// call under test
			builderSpy.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", IMAGE_TAG);
		});

		assertTrue(exception.getMessage().contains(IMAGE_URI), exception.getMessage());
		assertSame(commandFailure, exception.getCause());
	}

	@Test
	public void testGetPrebuiltImageUriInvalidTag() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			// call under test
			builderSpy.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", "release; rm -rf /");
		});

		assertEquals("Not a valid Docker image tag: 'release; rm -rf /'", exception.getMessage());
		// The tag never reaches a shell
		verify(builderSpy, never()).getAwsAccountId();
		verify(builderSpy, never()).executeCommand(any());
	}

	/**
	 * The tag reaches {@code sh -c}, so only Docker's tag grammar passes: a word character first, then
	 * at most 127 word characters, dots and dashes.
	 */
	@Test
	public void testGetPrebuiltImageUriRejectsTagsOutsideTheGrammar() {
		for (String tag : List.of("$(id)", "`id`", "a|b", "a&b", "a;b", "a b", "a\nb", "a/b", "a:b", "a'b", ".x", "-x",
				"", "a".repeat(129))) {
			assertThrows(IllegalArgumentException.class, () -> {
				// call under test
				builderSpy.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", tag);
			}, tag);
		}
		verify(builderSpy, never()).getAwsAccountId();
		verify(builderSpy, never()).executeCommand(any());
	}

	@Test
	public void testGetPrebuiltImageUriAcceptsTagsInTheGrammar() {
		doReturn(ACCOUNT_ID).when(builderSpy).getAwsAccountId();
		doNothing().when(builderSpy).executeCommand(any());
		for (String tag : List.of("a".repeat(128), "_x", "1.2.3", "v1_2-3.4")) {
			// call under test
			String imageUri = builderSpy.getPrebuiltImageUri(EnvironmentType.PORTAL, "prod", tag);

			assertEquals(ACCOUNT_ID + ".dkr.ecr.us-east-1.amazonaws.com/prod-synapse-portal:" + tag, imageUri);
		}
	}
}
