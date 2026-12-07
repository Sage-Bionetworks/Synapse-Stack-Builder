package org.sagebionetworks.template.s3;

import java.util.List;
import java.util.Objects;

/**
 * A CORS rule for a bucket, as in S3's CORSRule. Declaring any rule on a bucket makes the builder own the bucket's
 * whole CORS configuration (see {@link S3BucketDescriptor#getCorsRules()}).
 */
public class S3CorsRule {

	private String id;
	private List<String> allowedOrigins;
	private List<String> allowedMethods;
	private List<String> allowedHeaders;
	private Integer maxAgeSeconds;

	public String getId() {
		return id;
	}

	public S3CorsRule withId(String id) {
		this.id = id;
		return this;
	}

	public List<String> getAllowedOrigins() {
		return allowedOrigins;
	}

	public S3CorsRule withAllowedOrigins(List<String> allowedOrigins) {
		this.allowedOrigins = allowedOrigins;
		return this;
	}

	/**
	 * One or more of GET, PUT, POST, DELETE and HEAD.
	 */
	public List<String> getAllowedMethods() {
		return allowedMethods;
	}

	public S3CorsRule withAllowedMethods(List<String> allowedMethods) {
		this.allowedMethods = allowedMethods;
		return this;
	}

	public List<String> getAllowedHeaders() {
		return allowedHeaders;
	}

	public S3CorsRule withAllowedHeaders(List<String> allowedHeaders) {
		this.allowedHeaders = allowedHeaders;
		return this;
	}

	public Integer getMaxAgeSeconds() {
		return maxAgeSeconds;
	}

	public S3CorsRule withMaxAgeSeconds(Integer maxAgeSeconds) {
		this.maxAgeSeconds = maxAgeSeconds;
		return this;
	}

	@Override
	public int hashCode() {
		return Objects.hash(allowedHeaders, allowedMethods, allowedOrigins, id, maxAgeSeconds);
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
		S3CorsRule other = (S3CorsRule) obj;
		return Objects.equals(allowedHeaders, other.allowedHeaders) && Objects.equals(allowedMethods, other.allowedMethods)
				&& Objects.equals(allowedOrigins, other.allowedOrigins) && Objects.equals(id, other.id)
				&& Objects.equals(maxAgeSeconds, other.maxAgeSeconds);
	}

	@Override
	public String toString() {
		return "S3CorsRule [id=" + id + ", allowedOrigins=" + allowedOrigins + ", allowedMethods=" + allowedMethods
				+ ", allowedHeaders=" + allowedHeaders + ", maxAgeSeconds=" + maxAgeSeconds + "]";
	}

}
