package org.sagebionetworks.template.repo.beanstalk;

import java.util.List;

/**
 * Abstraction for creating secrets used to launch a stack.
 *
 */
public interface SecretBuilder {

	/**
	 * Build all of the secretes used to launch repo/workers.
	 * 
	 * @return
	 */
	public SourceBundle createSecrets();

	/**
	 * Get the alias of the master key.
	 * 
	 * @return
	 */
	String getCMKAlias();

	/**
	 * Get the plaintext repository database password.
	 * 
	 * @return
	 */
	public String getRepositoryDatabasePassword();

	/**
	 * Get the plaintext ID generator database password.
	 * @return
	 */
	public String getIdGeneratorPassword();

	/**
	 * The keys of the secrets whose values are generated for this instance alone, stored in the Secrets
	 * Manager secrets the shared-resources stack creates for them.
	 * 
	 * @return Empty unless the stack is configured with per-instance secrets.
	 */
	List<String> getInstanceSecretKeys();
}
