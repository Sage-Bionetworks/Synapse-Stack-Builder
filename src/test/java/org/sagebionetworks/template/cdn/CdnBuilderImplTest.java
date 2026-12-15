package org.sagebionetworks.template.cdn;

import software.amazon.awssdk.services.cloudformation.model.Stack;
import software.amazon.awssdk.services.cloudformation.model.Tag;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.sagebionetworks.template.CloudFormationClientWrapper;
import org.sagebionetworks.template.CreateOrUpdateStackRequest;
import org.sagebionetworks.template.StackTagsProvider;
import org.sagebionetworks.template.config.RepoConfiguration;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CdnBuilderImplTest {

	@Mock
	private RepoConfiguration mockConfig;

	@Mock
	private CloudFormationClientWrapper mockCloudFormationClientWrapper;

	@Mock
	private StackTagsProvider mockStackTagsProvider;

	@Mock
	private VelocityEngine mockVelocityEngine;

	@Mock
	private Template mockTemplate;

	@Captor
	private ArgumentCaptor<CreateOrUpdateStackRequest> createOrUpdateStackRequestArgumentCaptor;

	@InjectMocks
	CdnBuilderImpl builder;

	@AfterEach
	void tearDown() {
	}

	@Test
	void testCreatePortalContext() {
		when(mockConfig.getProperty("org.sagebionetworks.beanstalk.ssl.arn.portal")).thenReturn("acmarn");
		when(mockConfig.getProperty("org.sagebionetworks.stack.instance.alias")).thenReturn("tst");
		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("prod");

		// call under test
		VelocityContext ctxt = builder.createContext(CdnBuilder.Type.PORTAL);

		assertEquals("acmarn", ctxt.get("AcmCertificateArn"));
		assertEquals("tst", ctxt.get("StackInstanceAlias"));
	}

	@Test
	void testCreateDataContext() {
		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("dev");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.public.key.encoded")).thenReturn("12345");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.certificate.arn")).thenReturn("arn:aws:acm:us-east-1:5678:certificate/1234");

		// call under test
		VelocityContext ctxt = builder.createContext(CdnBuilder.Type.DATA);

		assertEquals("arn:aws:acm:us-east-1:5678:certificate/1234", ctxt.get("AcmCertificateArn"));
		assertEquals("dev", ctxt.get("stack"));
		assertEquals("dev", ctxt.get("SubDomainName")); // subdomain matches stack for data CDN
		assertEquals("12345", ctxt.get("DataCdnPublicKey"));
	}

	// Verifies the static content CDN context for a non-prod stack uses the dev subdomain and the shared certificate ARN.
	@Test
	void testCreateStaticContentContextWithNonProdStack() {
		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("tst");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.certificate.arn")).thenReturn("arn:aws:acm:us-east-1:5678:certificate/1234");

		// call under test
		VelocityContext ctxt = builder.createContext(CdnBuilder.Type.STATIC_CONTENT);

		assertEquals("arn:aws:acm:us-east-1:5678:certificate/1234", ctxt.get("AcmCertificateArn"));
		assertEquals("dev", ctxt.get("SubDomainName"));
		assertEquals("tst", ctxt.get("stack"));
	}

	// Verifies the static content CDN context for the prod stack uses the prod subdomain and the shared certificate ARN.
	@Test
	void testCreateStaticContentContextWithProdStack() {
		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("prod");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.certificate.arn")).thenReturn("arn:aws:acm:us-east-1:5678:certificate/1234");

		// call under test
		VelocityContext ctxt = builder.createContext(CdnBuilder.Type.STATIC_CONTENT);

		assertEquals("arn:aws:acm:us-east-1:5678:certificate/1234", ctxt.get("AcmCertificateArn"));
		assertEquals("prod", ctxt.get("SubDomainName"));
		assertEquals("prod", ctxt.get("stack"));
	}

	@Test
	void testBuildCdnStack() throws Exception{
		when(mockVelocityEngine.getTemplate(any(String.class))).thenReturn(mockTemplate);
		doAnswer(new Answer<Void>() {
			@Override
			public Void answer(InvocationOnMock invocation) throws Throwable {
				StringWriter writer = (StringWriter) invocation.getArgument(1);
				writer.append("someYamlTemplate");
				return null;
			}
		}).when(mockTemplate).merge(any(), any());
		List<Tag> expectedTags = new ArrayList<>();
		Tag tag = Tag.builder().key("aKey").value("aValue").build();
		expectedTags.add(tag);
		Stack expectedStack = Stack.builder().stackName("cdn-tst-synapse").tags(expectedTags).build();
		when(mockStackTagsProvider.getStackTags(mockConfig)).thenReturn(expectedTags);

		when(mockCloudFormationClientWrapper.waitForStackToComplete(any(String.class))).thenReturn(Optional.of(expectedStack));
		when(mockCloudFormationClientWrapper.describeStack(any(String.class))).thenReturn(Optional.of(expectedStack));

		when(mockConfig.getProperty("org.sagebionetworks.beanstalk.ssl.arn.portal")).thenReturn("acmarn");
		when(mockConfig.getProperty("org.sagebionetworks.stack.instance.alias")).thenReturn("tst");
		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("prod");

		// call under test
		Optional<Stack> optStack = builder.buildCdnStack(CdnBuilder.Type.PORTAL);

		verify(mockVelocityEngine).getTemplate("templates/cdn/synapse_cdn.yaml.vtp");
		verify(mockCloudFormationClientWrapper).createOrUpdateStack(createOrUpdateStackRequestArgumentCaptor.capture());
		CreateOrUpdateStackRequest req = createOrUpdateStackRequestArgumentCaptor.getValue();
		assertEquals("cdn-tst-synapse", req.getStackName());
		assertEquals("someYamlTemplate", req.getTemplateBody());
		assertEquals(expectedTags, req.getTags());

		assertTrue(optStack.isPresent());
		assertEquals("cdn-tst-synapse", optStack.get().stackName());
		assertEquals(1, optStack.get().tags().size());
		assertEquals(tag, optStack.get().tags().get(0));

	}

	@Test
	void testBuildDataCdnStack() throws Exception{
		when(mockVelocityEngine.getTemplate(any(String.class))).thenReturn(mockTemplate);
		doAnswer(new Answer<Void>() {
			@Override
			public Void answer(InvocationOnMock invocation) throws Throwable {
				StringWriter writer = (StringWriter) invocation.getArgument(1);
				writer.append("someJsonTemplate");
				return null;
			}
		}).when(mockTemplate).merge(any(), any());
		List<Tag> expectedTags = new ArrayList<>();
		Tag tag = Tag.builder().key("aKey").value("aValue").build();
		expectedTags.add(tag);
		Stack expectedStack = Stack.builder().stackName("cdn-dev-data-synapse").tags(expectedTags).build();
		when(mockStackTagsProvider.getStackTags(mockConfig)).thenReturn(expectedTags);

		when(mockCloudFormationClientWrapper.waitForStackToComplete(any(String.class))).thenReturn(Optional.of(expectedStack));
		when(mockCloudFormationClientWrapper.describeStack(any(String.class))).thenReturn(Optional.of(expectedStack));

		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("dev");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.public.key.encoded")).thenReturn("12345");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.certificate.arn")).thenReturn("arn:aws:acm:us-east-1:5678:certificate/1234");

		// call under test
		Optional<Stack> optStack = builder.buildCdnStack(CdnBuilder.Type.DATA);

		verify(mockVelocityEngine).getTemplate("templates/cdn/synapse-data-cdn.json.vtp");
		verify(mockCloudFormationClientWrapper).createOrUpdateStack(createOrUpdateStackRequestArgumentCaptor.capture());
		CreateOrUpdateStackRequest req = createOrUpdateStackRequestArgumentCaptor.getValue();
		assertEquals("cdn-dev-data-synapse", req.getStackName());
		assertEquals("someJsonTemplate", req.getTemplateBody());
		assertEquals(expectedTags, req.getTags());

		assertTrue(optStack.isPresent());
		assertEquals("cdn-dev-data-synapse", optStack.get().stackName());
		assertEquals(1, optStack.get().tags().size());
		assertEquals(tag, optStack.get().tags().get(0));

	}

	// Verifies the static content CDN stack is built from its own template under the expected stack name.
	@Test
	void testBuildStaticContentCdnStack() throws Exception{
		when(mockVelocityEngine.getTemplate(any(String.class))).thenReturn(mockTemplate);
		doAnswer(new Answer<Void>() {
			@Override
			public Void answer(InvocationOnMock invocation) throws Throwable {
				StringWriter writer = (StringWriter) invocation.getArgument(1);
				writer.append("someJsonTemplate");
				return null;
			}
		}).when(mockTemplate).merge(any(), any());
		List<Tag> expectedTags = new ArrayList<>();
		Tag tag = Tag.builder().key("aKey").value("aValue").build();
		expectedTags.add(tag);
		Stack expectedStack = Stack.builder().stackName("cdn-tst-static-content-synapse").tags(expectedTags).build();
		when(mockStackTagsProvider.getStackTags(mockConfig)).thenReturn(expectedTags);

		when(mockCloudFormationClientWrapper.waitForStackToComplete(any(String.class))).thenReturn(Optional.of(expectedStack));
		when(mockCloudFormationClientWrapper.describeStack(any(String.class))).thenReturn(Optional.of(expectedStack));

		when(mockConfig.getProperty("org.sagebionetworks.stack")).thenReturn("tst");
		when(mockConfig.getProperty("org.sagebionetworks.cloudfront.certificate.arn")).thenReturn("arn:aws:acm:us-east-1:5678:certificate/1234");

		// call under test
		Optional<Stack> optStack = builder.buildCdnStack(CdnBuilder.Type.STATIC_CONTENT);

		verify(mockVelocityEngine).getTemplate("templates/cdn/synapse-static-content-cdn.json.vtp");
		verify(mockCloudFormationClientWrapper).createOrUpdateStack(createOrUpdateStackRequestArgumentCaptor.capture());
		CreateOrUpdateStackRequest req = createOrUpdateStackRequestArgumentCaptor.getValue();
		assertEquals("cdn-tst-static-content-synapse", req.getStackName());
		assertEquals("someJsonTemplate", req.getTemplateBody());
		assertEquals(expectedTags, req.getTags());

		assertTrue(optStack.isPresent());
		assertEquals("cdn-tst-static-content-synapse", optStack.get().stackName());
		assertEquals(1, optStack.get().tags().size());
		assertEquals(tag, optStack.get().tags().get(0));
	}
}
