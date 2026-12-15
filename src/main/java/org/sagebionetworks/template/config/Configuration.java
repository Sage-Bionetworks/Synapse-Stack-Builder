package org.sagebionetworks.template.config;

import java.util.Optional;

public interface Configuration {

	/**
	 * Initialize the configuration using the provided defaults property file.
	 * 
	 * @param defaultFilePath path to a property file on the classpath.
	 */
	void initializeWithDefaults(String defaultFilePath);

	/**
	 * Get a property value for a key.
	 * 
	 * @param key
	 * @return
	 */
	String getProperty(String key);

	/**
	 * Get a property value for a key that does not need to be set.
	 * 
	 * @param key
	 * @return The value, or empty when the property is not set.
	 */
	Optional<String> getOptionalProperty(String key);

	/**
	 * For properties that are comma separated lists of values, get the values as
	 * String[] array.
	 * 
	 * @param key
	 * @return
	 */
	String[] getCommaSeparatedProperty(String key);

	/**
	 * Get a value as an integer.
	 * 
	 * @param key
	 * @return
	 */
	int getIntegerProperty(String key);

	/**
	 * Get a value as a boolean.
	 * 
	 * @param key
	 * @return
	 */
	boolean getBooleanProperty(String key);

	/**
	 * Get the S3 bucket used for configuration.
	 * 
	 * @return
	 */
	String getConfigurationBucket();

}
