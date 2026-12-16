/*
 * Copyright (c) 2026 The Finnish Ministry of Education and Culture, The Finnish
 * The Ministry of Economic Affairs and Employment, The Finnish National Agency of
 * Education (Opetushallitus) and The Finnish Development and Administration centre
 * for ELY Centres and TE Offices (KEHA).
 *
 * Licensed under the EUPL-1.2-or-later.
 */

package fi.okm.jod.ohjaaja.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CallbackPathTest {

  @ParameterizedTest
  @CsvSource({
    "/ohjaaja/fi/a%20b, /ohjaaja/fi/a%20b",
    "/ohjaaja/fi/työ, /ohjaaja/fi/ty%C3%B6",
    "/ohjaaja/fi/%2E%2e/sv, /ohjaaja/sv",
  })
  void shouldReturnNormalizedEncodedPath(URI callback, String expected) {
    assertThat(CallbackPath.of(callback, "/ohjaaja")).isEqualTo(expected);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/other",
        "/ohjaaja-other/fi",
        "/ohjaaja/../other",
        "/ohjaaja/%2e%2E/other",
        "yksilo/fi",
        "mailto:user@evil.example",
      })
  void shouldRejectCallbackOutsideBasePath(URI callback) {
    assertThat(CallbackPath.of(callback, "/ohjaaja")).isNull();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "/../other",
        "fi",
        "http%3A%2F%2Fevil.example",
      })
  void shouldRejectCallbackOutsideRoot_whenBasePathIsEmpty(URI callback) {
    assertThat(CallbackPath.of(callback, "")).isNull();
  }

  @Test
  void shouldNotDecodePathIntoAnotherHost() {
    assertThat(CallbackPath.of(URI.create("/%2Fevil.example"), "")).isEqualTo("/%2Fevil.example");
  }
}
