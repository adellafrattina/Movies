package io.adellafrattina.auth.adapters.out.security;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

import io.adellafrattina.testutils.Tags;

@Tag(Tags.AUTH)
@Tag(Tags.QUICK)
class BCryptPasswordEncoderTest {

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Test
	void encodeRawString() {

		// SETUP
		final String raw = "1234";

		// EXECUTE
		final String encoded = passwordEncoder.encode(raw);

		// VERIFY
		assertThat(encoded).isNotEqualTo(raw);
	}

	@Test
	void rawStringMatchesEncodedString() {

		// SETUP
		final String raw = "1234";
		final String encoded = passwordEncoder.encode(raw);

		// EXECUTE
		final boolean matches = passwordEncoder.matches(raw, encoded);

		// VERIFY
		assertThat(matches).isTrue();
	}

	@Test
	void rawStringDoesNotMatchEncodedString() {

		// SETUP
		final String raw = "1234";
		final String encoded = passwordEncoder.encode(raw);

		// EXECUTE
		final boolean matches = passwordEncoder.matches("5678", encoded);

		// VERIFY
		assertThat(matches).isFalse();
	}
}
