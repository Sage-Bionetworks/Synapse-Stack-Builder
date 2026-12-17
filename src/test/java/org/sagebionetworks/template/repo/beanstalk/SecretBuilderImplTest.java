package org.sagebionetworks.template.repo.beanstalk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_SECRETS_PER_INSTANCE;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_SECRET_KEYS_CSV;
import static org.sagebionetworks.template.Constants.PROPERTY_KEY_STACK;

import java.io.ByteArrayInputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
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

@RunWith(MockitoJUnitRunner.class)
public class SecretBuilderImplTest {
	
	@Mock
	RepoConfiguration mockConfig;
	@Mock
	SecretsManagerClient mockSecretManager;
	@Mock
	KmsClient mockKeyManager;
	@Mock
	S3Client mockS3Client;

	@Captor
	ArgumentCaptor<GetSecretValueRequest> secretRequestCaptor;
	@Captor
	ArgumentCaptor<EncryptRequest> encryptRequestCaptor;
	@Captor
	ArgumentCaptor<PutObjectRequest> putObjectRequsetCaptor;
	@Captor
	ArgumentCaptor<RequestBody> requestBodyCaptor;
	
	String stack;
	String instance;
	SecretBuilderImpl builder;
	
	String key;
	String secretString;
	String encryptedSecretValue;
	ByteBuffer secretBuffer;
	
	String s3Bucket;
	String expectedS3Key;
	
	@Before
	public void before() {
		stack = "dev";
		instance = "299";
		 key = "org.sagebionetworks.some.key";
		 
		when(mockConfig.getProperty(PROPERTY_KEY_STACK)).thenReturn(stack);
		when(mockConfig.getProperty(PROPERTY_KEY_INSTANCE)).thenReturn(instance);
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_SECRET_KEYS_CSV)).thenReturn(new String[] {key});
		
		
		builder = new SecretBuilderImpl(mockConfig, mockSecretManager, mockKeyManager, mockS3Client);
		
		secretString = "super secret";
		when(mockSecretManager.getSecretValue(any(GetSecretValueRequest.class))).thenReturn(GetSecretValueResponse.builder().secretString(secretString).build());
		encryptedSecretValue = "pretend this is encrypted";
		secretBuffer = SecretBuilderImpl.stringToByteBuffer(encryptedSecretValue);
		when(mockKeyManager.encrypt(any(EncryptRequest.class))).thenReturn(EncryptResponse.builder().ciphertextBlob(SdkBytes.fromByteBuffer(secretBuffer)).build());
		
		s3Bucket = "the-bucket";
		when(mockConfig.getConfigurationBucket()).thenReturn(s3Bucket);
		expectedS3Key = "Stack/dev-299-secrets.properties";
	}
	
	@Test
	public void testStringToByteBuffer() throws UnsupportedEncodingException {
		String value = "value";
		// call under test
		ByteBuffer buffer = SecretBuilderImpl.stringToByteBuffer(value);
		// call under test
		String base64 = SecretBuilderImpl.base64Encode(buffer);
		String result = base64Decode(base64);
		assertEquals(value, result);
	}
	
	@Test
	public void testCreateParameterName() {
		// call under test
		String paraName = SecretBuilderImpl.createParameterName(key);
		assertEquals("SomeKey", paraName);
	}
	
	@Test
	public void testGetMasterSecretKey() {
		// call under test
		String masterKey = builder.getMasterSecretKey(key);
		assertEquals("dev.org.sagebionetworks.some.key", masterKey);
	}
	
	@Test
	public void testGetCMKAlias() {
		// call under test
		String alias = builder.getCMKAlias();
		assertEquals("alias/synapse/dev/299/cmk", alias);
	}
	
	@Test
	public void testGetSecretValue() {
		// call under test
		String result = builder.getSecretValue(key);
		assertEquals(secretString, result);
		verify(mockSecretManager).getSecretValue(secretRequestCaptor.capture());
		assertEquals("dev.org.sagebionetworks.some.key", secretRequestCaptor.getValue().secretId());
	}
	
	@Test
	public void testCreateSecret() {
		// Call under test
		String cipher = builder.createSecret(key);
		assertNotNull(cipher);
		assertEquals(encryptedSecretValue, base64Decode(cipher));
		verify(mockKeyManager).encrypt(encryptRequestCaptor.capture());
		assertEquals("alias/synapse/dev/299/cmk", encryptRequestCaptor.getValue().keyId());
		assertEquals(secretString, encryptRequestCaptor.getValue().plaintext().asUtf8String());
	}
	
	@Test
	public void testCreateSecretS3Key() {
		// Call under test
		String key = builder.createSecretS3Key();
		assertEquals(expectedS3Key, key);
	}
	
	@Test
	public void testUploadSecretsToS3() {
		Properties toUpload = new Properties();
		toUpload.put("keyOne", "cipherOne");
		byte[] propertyBytes = SecretBuilderImpl.getPropertiesBytes(toUpload);
		// call under test
		SourceBundle bundle = builder.uploadSecretsToS3(toUpload);
		assertNotNull(bundle);
		assertEquals(s3Bucket, bundle.getBucket());
		assertEquals(expectedS3Key, bundle.getKey());
		verify(mockS3Client).putObject(putObjectRequsetCaptor.capture(), requestBodyCaptor.capture());
		PutObjectRequest request = putObjectRequsetCaptor.getValue();
		assertNotNull(request);
		assertEquals(s3Bucket, request.bucket());
		assertEquals(expectedS3Key, request.key());
		RequestBody requestBody = requestBodyCaptor.getValue();
		assertNotNull(requestBody);
		assertEquals(propertyBytes.length, requestBody.optionalContentLength().orElse(-1L).longValue());
	}
	
	@Test
	public void testCreateSecrets() {
		// Call under test
		SourceBundle bundle = builder.createSecrets();
		assertNotNull(bundle);
		assertEquals(s3Bucket, bundle.getBucket());
		assertEquals(expectedS3Key, bundle.getKey());
	}
	
	@Test
	public void testGetInstanceSecretKeysWithPerInstanceUnset() {
		when(mockConfig.getOptionalProperty(PROPERTY_KEY_SECRETS_PER_INSTANCE)).thenReturn(Optional.empty());
		// call under test
		List<String> keys = builder.getInstanceSecretKeys();
		assertEquals(List.of(), keys);
		verify(mockConfig, never()).getCommaSeparatedProperty(PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV);
	}

	@Test
	public void testGetInstanceSecretKeysWithPerInstanceFalse() {
		when(mockConfig.getOptionalProperty(PROPERTY_KEY_SECRETS_PER_INSTANCE)).thenReturn(Optional.of("false"));
		// call under test
		List<String> keys = builder.getInstanceSecretKeys();
		assertEquals(List.of(), keys);
		verify(mockConfig, never()).getCommaSeparatedProperty(PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV);
	}

	@Test
	public void testGetInstanceSecretKeysWithPerInstanceTrue() {
		when(mockConfig.getOptionalProperty(PROPERTY_KEY_SECRETS_PER_INSTANCE)).thenReturn(Optional.of("true"));
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV))
				.thenReturn(new String[] { key, "org.sagebionetworks.other.key" });
		// call under test
		List<String> keys = builder.getInstanceSecretKeys();
		assertEquals(List.of(key, "org.sagebionetworks.other.key"), keys);
	}

	@Test
	public void testGetInstanceSecretId() {
		// call under test
		String secretId = builder.getInstanceSecretId(key);
		assertEquals("dev.299.org.sagebionetworks.some.key", secretId);
	}

	@Test
	public void testCreateSecretsWithPerInstanceSecrets() {
		String instanceKey = "org.sagebionetworks.instance.key";
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_SECRET_KEYS_CSV)).thenReturn(new String[] { key, instanceKey });
		when(mockConfig.getOptionalProperty(PROPERTY_KEY_SECRETS_PER_INSTANCE)).thenReturn(Optional.of("true"));
		when(mockConfig.getCommaSeparatedProperty(PROPERTY_KEY_INSTANCE_SECRET_KEYS_CSV)).thenReturn(new String[] { instanceKey });
		when(mockSecretManager.getSecretValue(GetSecretValueRequest.builder().secretId("dev.299." + instanceKey).build()))
				.thenReturn(GetSecretValueResponse.builder().secretString("instance secret").build());
		// call under test
		SourceBundle bundle = builder.createSecrets();
		assertEquals(new SourceBundle(s3Bucket, expectedS3Key), bundle);
		verify(mockSecretManager, times(2)).getSecretValue(secretRequestCaptor.capture());
		assertEquals(List.of("dev." + key, "dev.299." + instanceKey),
				secretRequestCaptor.getAllValues().stream().map(GetSecretValueRequest::secretId).collect(Collectors.toList()));
		verify(mockKeyManager, times(2)).encrypt(encryptRequestCaptor.capture());
		assertEquals(List.of(secretString, "instance secret"), encryptRequestCaptor.getAllValues().stream()
				.map(r -> r.plaintext().asUtf8String()).collect(Collectors.toList()));
		verify(mockSecretManager, never()).putSecretValue(any(PutSecretValueRequest.class));
	}

	@Test
	public void testGetInstanceSecretValueWithValue() {
		// call under test
		String value = builder.getInstanceSecretValue(key);
		assertEquals(secretString, value);
		verify(mockSecretManager).getSecretValue(GetSecretValueRequest.builder().secretId("dev.299." + key).build());
		verify(mockSecretManager, never()).putSecretValue(any(PutSecretValueRequest.class));
	}

	@Test
	public void testGetInstanceSecretValueWithNoValueYet() {
		when(mockSecretManager.getSecretValue(any(GetSecretValueRequest.class)))
				.thenThrow(ResourceNotFoundException.builder().message("no value for AWSCURRENT").build());
		// call under test
		String value = builder.getInstanceSecretValue(key);
		assertTrue(value, value.matches("[0-9a-f]{64}"));
		verify(mockSecretManager)
				.putSecretValue(PutSecretValueRequest.builder().secretId("dev.299." + key).secretString(value).build());
	}

	@Test
	public void testGenerateInstanceSecretValueWithRandomValue() {
		// call under test
		String first = builder.generateInstanceSecretValue(key);
		String second = builder.generateInstanceSecretValue(key);
		assertTrue(first, first.matches("[0-9a-f]{64}"));
		assertNotEquals(first, second);
	}

	@Test
	public void testGenerateInstanceSecretValueWithOidcKey() throws Exception {
		// call under test
		String value = builder.generateInstanceSecretValue(SecretBuilderImpl.OIDC_SIGNATURE_RSA_PRIVATE_KEYS);
		RSAPrivateKey privateKey = (RSAPrivateKey) KeyFactory.getInstance("RSA")
				.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(value)));
		assertEquals(2048, privateKey.getModulus().bitLength());
	}

	@Test
	public void testGenerateInstanceSecretValueWithDockerPrivateKey() throws Exception {
		// call under test
		String value = builder.generateInstanceSecretValue(SecretBuilderImpl.DOCKER_AUTHORIZATION_PRIVATE_KEY);
		ECPrivateKey privateKey = (ECPrivateKey) KeyFactory.getInstance("EC")
				.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(value)));
		assertEquals(256, privateKey.getParams().getCurve().getField().getFieldSize());
	}

	@Test
	public void testGenerateInstanceSecretValueWithDockerCertificate() throws Exception {
		String privateKeyValue = SecretBuilderImpl.generateBase64PrivateKey("EC", 256);
		when(mockSecretManager.getSecretValue(GetSecretValueRequest.builder()
				.secretId("dev.299." + SecretBuilderImpl.DOCKER_AUTHORIZATION_PRIVATE_KEY).build()))
				.thenReturn(GetSecretValueResponse.builder().secretString(privateKeyValue).build());
		// call under test
		String value = builder.generateInstanceSecretValue(SecretBuilderImpl.DOCKER_AUTHORIZATION_CERTIFICATE);
		X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509")
				.generateCertificate(new ByteArrayInputStream(Base64.getDecoder().decode(value)));
		PrivateKey privateKey = KeyFactory.getInstance("EC")
				.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyValue)));
		byte[] data = "signed by the stored private key".getBytes(StandardCharsets.UTF_8);
		Signature signer = Signature.getInstance("SHA256withECDSA");
		signer.initSign(privateKey);
		signer.update(data);
		byte[] signature = signer.sign();
		Signature verifier = Signature.getInstance("SHA256withECDSA");
		verifier.initVerify(certificate.getPublicKey());
		verifier.update(data);
		assertTrue(verifier.verify(signature));
		certificate.verify(certificate.getPublicKey());
		verify(mockSecretManager, never()).putSecretValue(any(PutSecretValueRequest.class));
	}

	/**
	 * Convert a byte buffer to a string.
	 * @param byteBuffer
	 * @return
	 */
	public static String byteBufferToString(ByteBuffer byteBuffer) {
		byte[] bytes = new byte[byteBuffer.remaining()];
		byteBuffer.get(bytes);
		try {
			return new String(bytes, "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Helper to base 64 decode a string.
	 * @param encoded
	 * @return
	 */
	public static String base64Decode(String encoded) {
		try {
			return new String(Base64.getDecoder().decode(encoded.getBytes("UTF-8")), "UTF-8");
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		}
	}
}
