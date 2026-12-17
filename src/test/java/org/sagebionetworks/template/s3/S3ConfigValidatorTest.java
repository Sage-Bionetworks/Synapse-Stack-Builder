package org.sagebionetworks.template.s3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.sagebionetworks.template.Constants;
import org.sagebionetworks.template.TemplateUtils;

import software.amazon.awssdk.services.s3.model.StorageClass;

@ExtendWith(MockitoExtension.class)
public class S3ConfigValidatorTest {

	@Mock
	private S3Config mockConfig;

	@InjectMocks
	private S3ConfigValidator validator;

	@Test
	public void testValidate() {
		S3InventoryConfig inventoryConfig = new S3InventoryConfig();
		inventoryConfig.setBucket("inventory");

		S3BucketDescriptor inventoryBucket = new S3BucketDescriptor();
		inventoryBucket.setName(inventoryConfig.getBucket());

		S3BucketDescriptor anotherBucket = new S3BucketDescriptor();
		anotherBucket.setName("antoherBucket");
		anotherBucket.setInventoryEnabled(true);

		when(mockConfig.getInventoryConfig()).thenReturn(inventoryConfig);
		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(inventoryBucket, anotherBucket));

		// Call under test
		validator.validate();
	}

	@Test
	public void testValidateWithNoInventoryDefinedAndInventoryEnabled() {
		S3InventoryConfig inventoryConfig = null;

		S3BucketDescriptor anotherBucket = new S3BucketDescriptor();
		anotherBucket.setName("antoherBucket");
		
		// The inventory is enabled for this bucket, but not inventory bucket was defined
		anotherBucket.setInventoryEnabled(true);

		when(mockConfig.getInventoryConfig()).thenReturn(inventoryConfig);
		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(anotherBucket));

		String errorMessage = assertThrows(IllegalArgumentException.class, () -> {
			// Call under test
			validator.validate();
		}).getMessage();

		assertEquals("The bucket antoherBucket has the inventoryEnabled but no inventoryBucket was defined.", errorMessage);
	}
	
	@Test
	public void testValidateWithInventoryDefinedAndNoBucket() {
		// The inventory bucket is defined, but it's not defined in the list of buckets
		S3InventoryConfig inventoryConfig = new S3InventoryConfig();
		inventoryConfig.setBucket("inventory");

		S3BucketDescriptor anotherBucket = new S3BucketDescriptor();
		anotherBucket.setName("antoherBucket");
		anotherBucket.setInventoryEnabled(true);

		when(mockConfig.getInventoryConfig()).thenReturn(inventoryConfig);
		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(anotherBucket));

		String errorMessage = assertThrows(IllegalArgumentException.class, () -> {
			// Call under test
			validator.validate();
		}).getMessage();

		assertEquals("An inventory bucket is defined but was not in the list of buckets.", errorMessage);
	}
	
	@Test
	public void testValidateWithEmptyStorageClassTransitions() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Collections.emptyList());

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		// Call under test
		validator.validate();
	}
	
	@Test
	public void testValidateWithStorageClassTransition() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Collections.singletonList(
				new S3BucketClassTransition()
					.withStorageClass(StorageClass.INTELLIGENT_TIERING)
					.withDays(30)
		));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		// Call under test
		validator.validate();
	}
	
	@Test
	public void testValidateWithDuplicateStorageClassTransition() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Arrays.asList(
				new S3BucketClassTransition()
					.withStorageClass(StorageClass.INTELLIGENT_TIERING)
					.withDays(30),
				new S3BucketClassTransition()
					.withStorageClass(StorageClass.INTELLIGENT_TIERING)
					.withDays(10)
		));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			// Call under test
			validator.validate();
		});
		
		assertEquals("Duplicate storageClass transition found for bucket bucket: S3BucketClassTransition [storageClass=INTELLIGENT_TIERING, days=10]", ex.getMessage());
	}
	
	@Test
	public void testValidateWithStorageClassTransitionAndNoStorageClass() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Arrays.asList(
				new S3BucketClassTransition()
					.withStorageClass(null)
					.withDays(30)
		));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			// Call under test
			validator.validate();
		});
		
		assertEquals("The storageClass for the transition in bucket bucket is required.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithStorageClassTransitionAndNoDays() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Arrays.asList(
				new S3BucketClassTransition()
					.withStorageClass(StorageClass.INTELLIGENT_TIERING)
					.withDays(null)
		));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			// Call under test
			validator.validate();
		});
		
		assertEquals("The days value must be greater than 0 for transition in bucket bucket", ex.getMessage());
	}
	
	@Test
	public void testValidateWithStorageClassTransitionAndDaysLessThanOne() {
		
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setStorageClassTransitions(Arrays.asList(
				new S3BucketClassTransition()
					.withStorageClass(StorageClass.INTELLIGENT_TIERING)
					.withDays(0)
		));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			// Call under test
			validator.validate();
		});
		
		assertEquals("The days value must be greater than 0 for transition in bucket bucket", ex.getMessage());
	}
	
	@Test
	public void testValidateWithIntArchiveConfiguration() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setIntArchiveConfiguration(new S3IntArchiveConfiguration()
				.withArchiveAccessDays(90)
				.withDeepArchiveAccessDays(180)
				.withTagFilter(new S3TagFilter().withName("tag").withValue("test"))
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		validator.validate();
	}
	
	@Test
	public void testValidateWithTagExpirationConfiguration() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setTagExpirationConfiguration(new S3TagExpirationConfiguration()
				.withTagFilter(new S3TagFilter().withName("synapse-status").withValue("archive"))
				.withDays(1)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		validator.validate();
	}

	// Without a tag the rule would expire every object in the bucket, so the tag may not be omitted.
	@Test
	public void testValidateWithTagExpirationConfigurationWithNoTagFilter() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setTagExpirationConfiguration(new S3TagExpirationConfiguration().withDays(1));

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The tagFilter for the tag expiration in bucket bucket is required.", ex.getMessage());
	}

	@Test
	public void testValidateWithTagExpirationConfigurationWithNoDays() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setTagExpirationConfiguration(new S3TagExpirationConfiguration()
				.withTagFilter(new S3TagFilter().withName("synapse-status").withValue("archive"))
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The days value must be greater than 0 for the tag expiration in bucket bucket", ex.getMessage());
	}

	@Test
	public void testValidateWithTagExpirationConfigurationWithZeroDays() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setTagExpirationConfiguration(new S3TagExpirationConfiguration()
				.withTagFilter(new S3TagFilter().withName("synapse-status").withValue("archive"))
				.withDays(0)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The days value must be greater than 0 for the tag expiration in bucket bucket", ex.getMessage());
	}

	@Test
	public void testValidateWithIntArchiveConfigurationWithArchiveMinDays() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setIntArchiveConfiguration(new S3IntArchiveConfiguration()
				.withArchiveAccessDays(60)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("The minimum number of days for INT archive access is 90 days.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithIntArchiveConfigurationWithDeepArchiveMinDays() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setIntArchiveConfiguration(new S3IntArchiveConfiguration()
				.withDeepArchiveAccessDays(80)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("The minimum number of days for INT deep archive access is 180 days.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithIntArchiveConfigurationWithMissingTier() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();

		bucket.setName("bucket");
		bucket.setIntArchiveConfiguration(new S3IntArchiveConfiguration());

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("At least one of archive or deep archive number of days should be specified.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithNotificationConfiguration() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		
		String topic = "topic";
		Set<String> events = new HashSet<>(Arrays.asList("s3:ObjectRestore:Completed", "s3:ObjectRestore:Post"));
		
		bucket.setName("bucket");
		bucket.setNotificationsConfiguration(new S3NotificationsConfiguration()
				.withTopic(topic)
				.WithEvents(events)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		validator.validate();
	}
	
	@Test
	public void testValidateWithNotificationConfigurationAndNoTopic() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		
		String topic = "";
		Set<String> events = new HashSet<>(Arrays.asList("s3:ObjectRestore:Completed", "s3:ObjectRestore:Post"));
		
		bucket.setName("bucket");
		bucket.setNotificationsConfiguration(new S3NotificationsConfiguration()
				.withTopic(topic)
				.WithEvents(events)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("The topic is required and must not be the empty string.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithNotificationConfigurationAndNoEvent() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		
		String topic = "topic";
		Set<String> events = Collections.emptySet();
		
		bucket.setName("bucket");
		bucket.setNotificationsConfiguration(new S3NotificationsConfiguration()
				.withTopic(topic)
				.WithEvents(events)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("The events is required and must not be empty.", ex.getMessage());
	}
	
	@Test
	public void testValidateWithNotificationConfigurationAndWrongEvent() {
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		
		String topic = "topic";
		Set<String> events = Collections.singleton("someOtherEvent");
		
		bucket.setName("bucket");
		bucket.setNotificationsConfiguration(new S3NotificationsConfiguration()
				.withTopic(topic)
				.WithEvents(events)
		);

		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {			
			validator.validate();
		});
		
		assertEquals("Unsupported event type: someOtherEvent", ex.getMessage());
	}
	
	@Test
	public void testValidateWithVirusScannerConfiguration() {
		S3VirusScannerConfig virusScannerConfig = new S3VirusScannerConfig();
		
		virusScannerConfig.setLambdaArtifactBucket("some-bucket");
		virusScannerConfig.setNotificationEmail("notificationEmail");
		
		when(mockConfig.getVirusScannerConfig()).thenReturn(virusScannerConfig);
		
		validator.validate();
		
	}
	
	@Test
	public void testValidateWithVirusScannerConfigurationWithNullBucket() {
		S3VirusScannerConfig virusScannerConfig = new S3VirusScannerConfig();
	
		virusScannerConfig.setLambdaArtifactBucket(null);
		virusScannerConfig.setNotificationEmail("notificationEmail");
		
		when(mockConfig.getVirusScannerConfig()).thenReturn(virusScannerConfig);
		
		assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});
		
	}
		
	@Test
	public void testValidateWithVirusScannerConfigurationWithNullEmail() {
		S3VirusScannerConfig virusScannerConfig = new S3VirusScannerConfig();
		
		virusScannerConfig.setLambdaArtifactBucket("some-bucket");
		virusScannerConfig.setNotificationEmail(null);
		
		when(mockConfig.getVirusScannerConfig()).thenReturn(virusScannerConfig);
		
		assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});
		
	}

	private S3CorsRule corsRule() {
		return new S3CorsRule().withAllowedOrigins(List.of("*")).withAllowedMethods(List.of("GET", "HEAD"))
				.withAllowedHeaders(List.of("*")).withMaxAgeSeconds(300);
	}

	private S3BucketDescriptor bucketWithCors(List<S3CorsRule> rules) {
		S3BucketDescriptor bucket = new S3BucketDescriptor();
		bucket.setName("bucket");
		bucket.setCorsRules(rules);
		when(mockConfig.getBuckets()).thenReturn(Arrays.asList(bucket));
		return bucket;
	}

	@Test
	public void testValidateWithCorsRules() {
		bucketWithCors(List.of(corsRule()));

		validator.validate();
	}

	@Test
	public void testValidateWithEmptyCorsRules() {
		bucketWithCors(Collections.emptyList());

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The corsRules of bucket bucket is required and must not be empty.", ex.getMessage());
	}

	@Test
	public void testValidateWithCorsRuleWithNoOrigins() {
		bucketWithCors(List.of(corsRule().withAllowedOrigins(null)));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The allowedOrigins of a CORS rule in bucket bucket is required and must not be empty.", ex.getMessage());
	}

	@Test
	public void testValidateWithCorsRuleWithNoMethods() {
		bucketWithCors(List.of(corsRule().withAllowedMethods(Collections.emptyList())));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The allowedMethods of a CORS rule in bucket bucket is required and must not be empty.", ex.getMessage());
	}

	@Test
	public void testValidateWithCorsRuleWithUnsupportedMethod() {
		bucketWithCors(List.of(corsRule().withAllowedMethods(List.of("GET", "get"))));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertTrue(ex.getMessage().startsWith("Unsupported CORS method get in bucket bucket, expected one of "), ex.getMessage());
	}

	@Test
	public void testValidateWithCorsRuleWithNegativeMaxAge() {
		bucketWithCors(List.of(corsRule().withMaxAgeSeconds(-1)));

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
			validator.validate();
		});

		assertEquals("The maxAgeSeconds of a CORS rule in bucket bucket must not be negative", ex.getMessage());
	}

	// The shipped config declares CORS only on the grid patch bucket; every other bucket keeps the CORS it has.
	@Test
	public void testValidateShippedConfigCorsRules() throws Exception {
		S3Config config = TemplateUtils.loadFromJsonFile(Constants.S3_CONFIG_FILE, S3Config.class);

		new S3ConfigValidator(config).validate();

		Map<String, List<S3CorsRule>> corsByBucket = new HashMap<>();
		for (S3BucketDescriptor bucket : config.getBuckets()) {
			if (bucket.getCorsRules() != null) {
				corsByBucket.put(bucket.getName(), bucket.getCorsRules());
			}
		}

		assertEquals(Map.of("${stack}.grid.patch.sagebase.org", List.of(new S3CorsRule().withId("grid-patch-browser-download")
				.withAllowedOrigins(List.of("*")).withAllowedMethods(List.of("GET", "HEAD")).withAllowedHeaders(List.of("*"))
				.withMaxAgeSeconds(300))), corsByBucket);
	}
}
