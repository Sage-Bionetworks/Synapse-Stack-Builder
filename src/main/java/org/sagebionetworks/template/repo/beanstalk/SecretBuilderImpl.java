package org.sagebionetworks.template.repo.beanstalk;

import static org.sagebionetworks.template.Constants.PROPERTY_KEY_ID_GENERATOR_DATABASE_PASSWORD;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_REPOSITORY_DATABASE_PASSWORD;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_SECRETS_PER_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_SECRET_KEYS_CSV;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_STACK;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.StringJoiner;

import org.apache.commons.codec.binary.Hex;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.interfaces.ECPrivateKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.sagebionetworks.template.config.Configuration;

import com.google.inject.Inject;
import org.sagebionetworks.template.config.RepoConfiguration;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.model.EncryptRequest;
import software.amazon.awssdk.services.kms.model.EncryptResponse;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;
import software.amazon.awssdk.services.secretsmanager.model.PutSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.ResourceNotFoundException;

public class SecretBuilderImpl implements SecretBuilder {
	
	public static final String AUTO_GENERATED_DO_NOT_MODIFY = "Auto-generated.  Do not modify";
	private static final String DOT = "\\.";
	private static final String SAGEBIONETWORKS = "sagebionetworks";
	private static final String ORG = "org";
	public static final String UTF_8 = "UTF-8";
	public static final String OIDC_SIGNATURE_RSA_PRIVATE_KEYS = "org.sagebionetworks.oidc.signature.rsa.private.keys";
	public static final String DOCKER_AUTHORIZATION_PRIVATE_KEY = "org.sagebionetworks.docker.authorization.private.key";
	public static final String DOCKER_AUTHORIZATION_CERTIFICATE = "org.sagebionetworks.docker.authorization.certificate";
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final BouncyCastleProvider BOUNCY_CASTLE = new BouncyCastleProvider();
	
	Configuration config;
	SecretsManagerClient secretManager;
	KmsClient keyManager;
	S3Client s3Client;

	@Inject
	public SecretBuilderImpl(RepoConfiguration config, SecretsManagerClient secretManager, KmsClient keyManager, S3Client s3Client) {
		super();
		this.config = config;
		this.secretManager = secretManager;
		this.keyManager = keyManager;
		this.s3Client = s3Client;
	}

	@Override
	public SourceBundle createSecrets() {
		// Load the secret names
		String[] secretNames = config.getCommaSeparatedProperty(PROPERTY_KEY_SECRET_KEYS_CSV);
		List<String> instanceSecretKeys = getInstanceSecretKeys();
		Properties secrets = new Properties();
		for (int i = 0; i < secretNames.length; i++) {
			String secretKey = secretNames[i];
			String secretCipher = instanceSecretKeys.contains(secretKey)
					? encrypt(getInstanceSecretValue(secretKey))
					: createSecret(secretKey);
			secrets.put(secretKey, secretCipher);
		}
		return uploadSecretsToS3(secrets);
	}

	/**
	 * Upload the given secret properties to S3.
	 * @param secrets
	 * @return
	 */
	SourceBundle uploadSecretsToS3(Properties secrets) {
			String bucket = config.getConfigurationBucket();
			String key = createSecretS3Key();
			byte[] bytes = getPropertiesBytes(secrets);
			s3Client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).build(),
					RequestBody.fromBytes(bytes));
			return new SourceBundle(bucket, key);
	}
	
	/**
	 * Get the UTF-8 bytes of the given Properties.
	 * @param props
	 * @return
	 */
	public static byte[] getPropertiesBytes(Properties props) {
		try {
			// write the properties to a string
			StringWriter writer = new StringWriter();
			props.store(writer, AUTO_GENERATED_DO_NOT_MODIFY);
			// UTF-8 bytes will be uploaded to S3.
			return writer.toString().getBytes(UTF_8);
		} catch (Exception e) {
			throw new RuntimeException(e);
		} 
	}
	
	public String createSecretS3Key() {
		StringBuilder builder = new StringBuilder();
		builder.append("Stack/");
		builder.append(config.getProperty(PROPERTY_KEY_STACK));
		builder.append("-");
		builder.append(config.getProperty(PROPERTY_KEY_INSTANCE));
		builder.append("-secrets.properties");
		return builder.toString();
	}

	/**
	 * A secret is created by getting the plaintext value from the SecretManager and
	 * then encrypting the value using the stack's CMK.
	 * 
	 * @param key to get value from secrets manager
	 * @return
	 */
	String createSecret(String key) {
		return encrypt(getSecretValue(key));
	}

	/**
	 * Encrypt the given value using the stack's CMK.
	 * 
	 * @param plaintextValue
	 * @return The base 64 encoded cipher.
	 */
	String encrypt(String plaintextValue) {
		byte[] plaintextBytes = plaintextValue.getBytes(StandardCharsets.UTF_8);
		// Encrypt the value using the stack's key
		EncryptResponse encryptResult = keyManager.encrypt(
				EncryptRequest.builder()
						.plaintext(SdkBytes.fromByteArray(plaintextBytes))
						.keyId(getCMKAlias())
						.build());
		String encryptedValue = base64Encode(encryptResult.ciphertextBlob().asByteBuffer());
		return encryptedValue;
	}

	/**
	 * Get plaintext value for the given secret.
	 * 
	 * @param key
	 * @return
	 */
	String getSecretValue(String key) {
		String masterKey = getMasterSecretKey(key);
		// Fetch the master plaintext value for this keys
		GetSecretValueResponse secretResult = secretManager.getSecretValue(GetSecretValueRequest.builder().secretId(masterKey).build());
		String plaintextValue = secretResult.secretString();
		if(plaintextValue == null) {
			throw new IllegalArgumentException("Secret string is null for: "+masterKey);
		}
		return plaintextValue;
	}

	/**
	 * The master secret key is '<stack>.key'
	 * 
	 * @param key
	 * @return
	 */
	String getMasterSecretKey(String key) {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		StringJoiner joiner = new StringJoiner(".");
		joiner.add(stack);
		joiner.add(key);
		return joiner.toString();
	}
	
	/**
	 * The Customer Master Key alias is 'synapse/<stack>/<instance>/cmk'
	 * 
	 * @return
	 */
	@Override
	public String getCMKAlias() {
		String stack = config.getProperty(PROPERTY_KEY_STACK);
		String instance = config.getProperty(PROPERTY_KEY_INSTANCE);
		StringJoiner joiner = new StringJoiner("/");
		joiner.add("alias/synapse");
		joiner.add(stack);
		joiner.add(instance);
		joiner.add("cmk");
		return joiner.toString();
	}
	
	/**
	 * Convert a string to ByteBuffer.
	 * 
	 * @param source
	 * @return
	 */
	public static ByteBuffer stringToByteBuffer(String source) {
		try {
			return ByteBuffer.wrap(source.getBytes(UTF_8));
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * Base 64 encode the bytes from the given buffer.
	 * 
	 * 
	 * @param buffer
	 * @return
	 */
	public static String base64Encode(ByteBuffer buffer) {
		// read the remaining bytes from the buffer
		byte[] bytes = new byte[buffer.remaining()];
		buffer.get(bytes);
		try {
			return new String(Base64.getEncoder().encode(bytes), UTF_8);
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Create a parameter name from a property key
	 * @param key
	 * @return
	 */
	public static String createParameterName(String key) {
		String[] split = key.split(DOT);
		StringBuilder builder = new StringBuilder();
		for(String part: split) {
			if(!ORG.equals(part) && !SAGEBIONETWORKS.equals(part)) {
				builder.append(part.substring(0, 1).toUpperCase());
				builder.append(part.substring(1));
			}
		}
		return builder.toString();
	}

	@Override
	public String getRepositoryDatabasePassword() {
		return getSecretValue(PROPERTY_KEY_REPOSITORY_DATABASE_PASSWORD);
	}

	@Override
	public String getIdGeneratorPassword() {
		return getSecretValue(PROPERTY_KEY_ID_GENERATOR_DATABASE_PASSWORD);
	}

	@Override
	public List<String> getInstanceSecretKeys() {
		boolean perInstance = config.getOptionalProperty(PROPERTY_KEY_SECRETS_PER_INSTANCE).map(Boolean::parseBoolean)
				.orElse(false);
		return perInstance ? List.of(config.getCommaSeparatedProperty(PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV)) : List.of();
	}

	/**
	 * The instance secret is '<stack>.<instance>.key'
	 * 
	 * @param key
	 * @return
	 */
	public String getInstanceSecretId(String key) {
		StringJoiner joiner = new StringJoiner(".");
		joiner.add(config.getProperty(PROPERTY_KEY_STACK));
		joiner.add(config.getProperty(PROPERTY_KEY_INSTANCE));
		joiner.add(key);
		return joiner.toString();
	}

	/**
	 * Get the plaintext value of a secret that belongs to this instance alone, generating it on first use.
	 * 
	 * @param key
	 * @return
	 */
	String getInstanceSecretValue(String key) {
		String secretId = getInstanceSecretId(key);
		try {
			return secretManager.getSecretValue(GetSecretValueRequest.builder().secretId(secretId).build()).secretString();
		} catch (ResourceNotFoundException e) {
			// The shared-resources stack creates the secret without a value, so the first build of the instance fills it.
			String value = generateInstanceSecretValue(key);
			secretManager.putSecretValue(PutSecretValueRequest.builder().secretId(secretId).secretString(value).build());
			return value;
		}
	}

	/**
	 * Generate a new value in the format Synapse reads for the given secret.
	 * 
	 * @param key
	 * @return
	 */
	String generateInstanceSecretValue(String key) {
		try {
			switch (key) {
			case OIDC_SIGNATURE_RSA_PRIVATE_KEYS:
				return generateBase64PrivateKey("RSA", 2048);
			case DOCKER_AUTHORIZATION_PRIVATE_KEY:
				// Docker authorization tokens are signed with ES256.
				return generateBase64PrivateKey("EC", 256);
			case DOCKER_AUTHORIZATION_CERTIFICATE:
				return createSelfSignedCertificate(getInstanceSecretValue(DOCKER_AUTHORIZATION_PRIVATE_KEY));
			default:
				// Hex, so the value is safe in SQL, HTTP headers and properties files.
				byte[] bytes = new byte[32];
				RANDOM.nextBytes(bytes);
				return Hex.encodeHexString(bytes);
			}
		} catch (GeneralSecurityException | OperatorCreationException | IOException e) {
			throw new IllegalStateException("Failed to generate " + key, e);
		}
	}

	/**
	 * @return The base 64 encoded PKCS #8 private key of a new key pair.
	 */
	static String generateBase64PrivateKey(String algorithm, int keySize) throws GeneralSecurityException {
		KeyPairGenerator generator = KeyPairGenerator.getInstance(algorithm);
		generator.initialize(keySize, RANDOM);
		return Base64.getEncoder().encodeToString(generator.generateKeyPair().getPrivate().getEncoded());
	}

	/**
	 * @param base64PrivateKey A base 64 encoded PKCS #8 EC private key.
	 * @return The base 64 encoded X.509 certificate of the key's public key, signed by the key.
	 */
	static String createSelfSignedCertificate(String base64PrivateKey)
			throws GeneralSecurityException, OperatorCreationException, IOException {
		KeyFactory keyFactory = KeyFactory.getInstance("EC", BOUNCY_CASTLE);
		ECPrivateKey privateKey = (ECPrivateKey) keyFactory
				.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64PrivateKey)));
		// Only the private key is stored, so derive its public key: Q = d * G.
		ECParameterSpec curve = privateKey.getParameters();
		PublicKey publicKey = keyFactory.generatePublic(new ECPublicKeySpec(curve.getG().multiply(privateKey.getD()), curve));
		X500Name subject = new X500Name("CN=Synapse Docker Authorization");
		Instant now = Instant.now();
		byte[] certificate = new JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(now.toEpochMilli()), Date.from(now),
				Date.from(now.plus(Duration.ofDays(365))), subject, publicKey)
				.build(new JcaContentSignerBuilder("SHA256withECDSA").setProvider(BOUNCY_CASTLE).build(privateKey))
				.getEncoded();
		return Base64.getEncoder().encodeToString(certificate);
	}

}
