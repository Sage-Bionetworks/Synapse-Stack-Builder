package org.sagebionetworks.template.s3;

import java.util.List;
import java.util.Objects;

public class S3BucketDescriptor {

	/**
	 * The name of the bucket
	 */
	private String name;

	/**
	 * True if the an inventory configuration should be enabled for the bucket using the inventory bucket as destination
	 */
	private boolean inventoryEnabled = false;

	/**
	 * If set will setup a retention life cycle rule for the specified number of days
	 */
	private Integer retentionDays;
	
	/**
	 * True if the bucket should be created only in dev
	 */
	private boolean devOnly = false;
	
	/**
	 * Optional list of storage class transition rules
	 */
	private List<S3BucketClassTransition> storageClassTransitions;
	
	/**
	 * Optional intelligent tiering archive configuration
	 */
	private S3IntArchiveConfiguration intArchiveConfiguration;
	
	/**
	 * Optional configuration to permanently delete the objects carrying a given tag
	 */
	private S3TagExpirationConfiguration tagExpirationConfiguration;

	/**
	 * Optional configuration bit to setup notifications to an sns topic
	 */
	private S3NotificationsConfiguration notificationsConfiguration;
	
	/**
	 * True if the uploads to the bucket should be 
	 */
	private boolean virusScanEnabled = false;

	/**
	 * Optional CORS rules. When set, the builder makes the bucket's CORS configuration exactly these rules, replacing
	 * any others. When null, the builder leaves the bucket's CORS configuration as it is, so CORS set by Synapse at
	 * runtime or by hand is kept.
	 */
	private List<S3CorsRule> corsRules;

	public S3BucketDescriptor() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isInventoryEnabled() {
		return inventoryEnabled;
	}

	public void setInventoryEnabled(boolean inventoryEnabled) {
		this.inventoryEnabled = inventoryEnabled;
	}

	public Integer getRetentionDays() {
		return retentionDays;
	}

	public void setRetentionDays(Integer retentionDays) {
		this.retentionDays = retentionDays;
	}
	
	public boolean isDevOnly() {
		return devOnly;
	}
	
	public void setDevOnly(boolean devOnly) {
		this.devOnly = devOnly;
	}
	
	public boolean isVirusScanEnabled() {
		return virusScanEnabled;
	}
	
	public void setVirusScanEnabled(boolean virusScanEnabled) {
		this.virusScanEnabled = virusScanEnabled;
	}
	
	public List<S3BucketClassTransition> getStorageClassTransitions() {
		return storageClassTransitions;
	}
	
	public void setStorageClassTransitions(List<S3BucketClassTransition> storageClassTransitions) {
		this.storageClassTransitions = storageClassTransitions;
	}
	
	public S3IntArchiveConfiguration getIntArchiveConfiguration() {
		return intArchiveConfiguration;
	}
	
	public void setIntArchiveConfiguration(S3IntArchiveConfiguration intArchiveConfiguration) {
		this.intArchiveConfiguration = intArchiveConfiguration;
	}
	
	public S3TagExpirationConfiguration getTagExpirationConfiguration() {
		return tagExpirationConfiguration;
	}

	public void setTagExpirationConfiguration(S3TagExpirationConfiguration tagExpirationConfiguration) {
		this.tagExpirationConfiguration = tagExpirationConfiguration;
	}

	public S3NotificationsConfiguration getNotificationsConfiguration() {
		return notificationsConfiguration;
	}
	
	public void setNotificationsConfiguration(S3NotificationsConfiguration notificationsConfiguration) {
		this.notificationsConfiguration = notificationsConfiguration;
	}

	public List<S3CorsRule> getCorsRules() {
		return corsRules;
	}

	public void setCorsRules(List<S3CorsRule> corsRules) {
		this.corsRules = corsRules;
	}

	@Override
	public int hashCode() {
		return Objects.hash(corsRules, devOnly, intArchiveConfiguration, inventoryEnabled, name, notificationsConfiguration, retentionDays,
				storageClassTransitions, tagExpirationConfiguration, virusScanEnabled);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		S3BucketDescriptor other = (S3BucketDescriptor) obj;
		return Objects.equals(corsRules, other.corsRules) && devOnly == other.devOnly && Objects.equals(intArchiveConfiguration, other.intArchiveConfiguration)
				&& inventoryEnabled == other.inventoryEnabled && Objects.equals(name, other.name)
				&& Objects.equals(notificationsConfiguration, other.notificationsConfiguration)
				&& Objects.equals(retentionDays, other.retentionDays)
				&& Objects.equals(storageClassTransitions, other.storageClassTransitions)
				&& Objects.equals(tagExpirationConfiguration, other.tagExpirationConfiguration)
				&& virusScanEnabled == other.virusScanEnabled;
	}

	@Override
	public String toString() {
		return "S3BucketDescriptor [name=" + name + ", inventoryEnabled=" + inventoryEnabled + ", retentionDays=" + retentionDays
				+ ", devOnly=" + devOnly + ", storageClassTransitions=" + storageClassTransitions + ", intArchiveConfiguration="
				+ intArchiveConfiguration + ", tagExpirationConfiguration=" + tagExpirationConfiguration
				+ ", notificationsConfiguration=" + notificationsConfiguration + ", virusScanEnabled="
				+ virusScanEnabled + ", corsRules=" + corsRules + "]";
	}

}
