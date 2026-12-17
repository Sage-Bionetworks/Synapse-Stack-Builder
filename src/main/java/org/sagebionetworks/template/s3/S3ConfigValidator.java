package org.sagebionetworks.template.s3;

import java.util.HashSet;
import java.util.Set;

import org.sagebionetworks.util.ValidateArgument;

import software.amazon.awssdk.services.s3.model.Event;
import software.amazon.awssdk.services.s3.model.StorageClass;

public class S3ConfigValidator {
	
	private S3Config config;
	
	public S3ConfigValidator(S3Config config) {
		this.config = config;
	}
	
	public S3Config validate() {
		S3InventoryConfig inventoryBucket = config.getInventoryConfig();
	
		// Makes sure the inventory bucket is defined in the list
		if (inventoryBucket != null ) {
			ValidateArgument.required(inventoryBucket.getBucket(), "The invetory bucket is required.");
			config.getBuckets()
				.stream()
				.filter(bucket -> bucket.getName().equals(inventoryBucket.getBucket()))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("An inventory bucket is defined but was not in the list of buckets."));
		} 
		// If no inventory bucket is defined make sure that not bucket in the list requires an inventory
		else {
			config.getBuckets()
				.stream()
				.filter(bucket -> bucket.isInventoryEnabled())
				.findAny()
				.ifPresent(bucket -> {
					throw new IllegalArgumentException("The bucket " + bucket.getName() + " has the inventoryEnabled but no inventoryBucket was defined.");
				});
		}
		
		config.getBuckets().stream().forEach(bucket -> {
			validateStorageClassTransitions(bucket);
			validateIntArchiveConfiguration(bucket);
			validateTagExpirationConfiguration(bucket);
			validateNotificationsConfiguration(bucket);
			validateCorsRules(bucket);
		});
		
		if (config.getVirusScannerConfig() != null) {
			validateVirusScannerConfig(config.getVirusScannerConfig());
		}
		
		return config;
	}
	
	private void validateStorageClassTransitions(S3BucketDescriptor bucket) {
		if (bucket.getStorageClassTransitions() == null || bucket.getStorageClassTransitions().isEmpty()) {
			return;
		}
		
		Set<StorageClass> classes = new HashSet<>();
		
		for (S3BucketClassTransition transition : bucket.getStorageClassTransitions()) {
			ValidateArgument.required(transition.getStorageClass(), "The storageClass for the transition in bucket " + bucket.getName());
			ValidateArgument.requirement(transition.getDays() != null && transition.getDays() > 0, "The days value must be greater than 0 for transition in bucket " + bucket.getName());
			ValidateArgument.requirement(classes.add(transition.getStorageClass()), "Duplicate storageClass transition found for bucket " + bucket.getName() + ": " + transition);
		}
	}
	
	private static final Set<String> CORS_METHODS = Set.of("GET", "PUT", "POST", "DELETE", "HEAD");

	private void validateCorsRules(S3BucketDescriptor bucket) {
		if (bucket.getCorsRules() == null) {
			return;
		}

		// S3 rejects an empty CORS configuration, and removing a bucket's CORS is not something the builder does.
		ValidateArgument.requiredNotEmpty(bucket.getCorsRules(), "The corsRules of bucket " + bucket.getName());

		for (S3CorsRule rule : bucket.getCorsRules()) {
			ValidateArgument.requiredNotEmpty(rule.getAllowedOrigins(), "The allowedOrigins of a CORS rule in bucket " + bucket.getName());
			ValidateArgument.requiredNotEmpty(rule.getAllowedMethods(), "The allowedMethods of a CORS rule in bucket " + bucket.getName());
			for (String method : rule.getAllowedMethods()) {
				ValidateArgument.requirement(CORS_METHODS.contains(method),
						"Unsupported CORS method " + method + " in bucket " + bucket.getName() + ", expected one of " + CORS_METHODS);
			}
			ValidateArgument.requirement(rule.getMaxAgeSeconds() == null || rule.getMaxAgeSeconds() >= 0,
					"The maxAgeSeconds of a CORS rule in bucket " + bucket.getName() + " must not be negative");
		}
	}

	private void validateTagExpirationConfiguration(S3BucketDescriptor bucket) {
		if (bucket.getTagExpirationConfiguration() == null) {
			return;
		}

		S3TagExpirationConfiguration config = bucket.getTagExpirationConfiguration();

		// The tag is what limits the rule to the objects Synapse condemned. Without it the rule would
		// expire every object in the bucket, so it is required rather than defaulted.
		ValidateArgument.required(config.getTagFilter(), "The tagFilter for the tag expiration in bucket " + bucket.getName());
		ValidateArgument.requiredNotBlank(config.getTagFilter().getName(),
				"The tagFilter name for the tag expiration in bucket " + bucket.getName());
		ValidateArgument.requiredNotBlank(config.getTagFilter().getValue(),
				"The tagFilter value for the tag expiration in bucket " + bucket.getName());
		ValidateArgument.requirement(config.getDays() != null && config.getDays() > 0,
				"The days value must be greater than 0 for the tag expiration in bucket " + bucket.getName());
	}

	private void validateIntArchiveConfiguration(S3BucketDescriptor bucket) {
		if (bucket.getIntArchiveConfiguration() == null) {
			return;
		}
		
		S3IntArchiveConfiguration config = bucket.getIntArchiveConfiguration();
		
		ValidateArgument.requirement(config.getArchiveAccessDays() == null || config.getArchiveAccessDays() >= 90, "The minimum number of days for INT archive access is 90 days.");
		ValidateArgument.requirement(config.getDeepArchiveAccessDays() == null || config.getDeepArchiveAccessDays() >= 180, "The minimum number of days for INT deep archive access is 180 days.");
		ValidateArgument.requirement(config.getArchiveAccessDays() != null || config.getDeepArchiveAccessDays() != null, "At least one of archive or deep archive number of days should be specified.");

	}
	
	private void validateNotificationsConfiguration(S3BucketDescriptor bucket) {
		if (bucket.getNotificationsConfiguration() == null) {
			return;
		}
		
		S3NotificationsConfiguration config = bucket.getNotificationsConfiguration();
		
		ValidateArgument.requiredNotBlank(config.getTopic(), "The topic");
		ValidateArgument.requiredNotEmpty(config.getEvents(), "The events");
		
		config.getEvents().forEach(event -> {
			// Unlike v1, v2 does not throw for an unknown value, it maps it to null or UNKNOWN_TO_SDK_VERSION
			Event parsedEvent = Event.fromValue(event);

			if (parsedEvent == null || Event.UNKNOWN_TO_SDK_VERSION == parsedEvent) {
				throw new IllegalArgumentException("Unsupported event type: " + event);
			}
		});
	}
	
	private void validateVirusScannerConfig(S3VirusScannerConfig config) {
		ValidateArgument.requiredNotBlank(config.getLambdaArtifactBucket(), "The artifact bucket");
		ValidateArgument.requiredNotBlank(config.getNotificationEmail(), "The notification email");
	}
	
}
