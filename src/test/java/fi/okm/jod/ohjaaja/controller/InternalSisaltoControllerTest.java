/*
 * Copyright (c) 2026 The Finnish Ministry of Education and Culture, The Finnish
 * The Ministry of Economic Affairs and Employment, The Finnish National Agency of
 * Education (Opetushallitus) and The Finnish Development and Administration centre
 * for ELY Centres and TE Offices (KEHA).
 *
 * Licensed under the EUPL-1.2-or-later.
 */

package fi.okm.jod.ohjaaja.controller;

import static org.hamcrest.Matchers.oneOf;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fi.okm.jod.ohjaaja.config.ProdInternalApiSecurityConfig;
import fi.okm.jod.ohjaaja.entity.SisaltoTyyppi;
import fi.okm.jod.ohjaaja.errorhandler.ErrorInfoFactory;
import fi.okm.jod.ohjaaja.service.SisaltoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@WebMvcTest(InternalSisaltoController.class)
@Import({ErrorInfoFactory.class, ProdInternalApiSecurityConfig.class})
@TestPropertySource(properties = "jod.ohjaaja.internal-api.oauth2-scope=test")
class InternalSisaltoControllerTest {

  private static final String UUTINEN = "{\"tyyppi\": \"UUTINEN\"}";

  @MockitoBean private SisaltoService service;
  @Autowired private MockMvc mockMvc;

  @Test
  void shouldSetSisaltoTyyppi() throws Exception {
    mockMvc
        .perform(putSisalto("uutinen-1", UUTINEN).with(scope("SCOPE_test")))
        .andExpect(status().isNoContent());

    verify(service).setSisaltoTyyppi("uutinen-1", SisaltoTyyppi.UUTINEN);
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"tyyppi\": null}", "{\"tyyppi\": \"NEWS\"}", ""})
  void shouldRejectInvalidBody(String body) throws Exception {
    mockMvc
        .perform(putSisalto("uutinen-1", body).with(scope("SCOPE_test")))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void shouldRejectTooLongErc() throws Exception {
    mockMvc
        .perform(putSisalto("a".repeat(256), UUTINEN).with(scope("SCOPE_test")))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void shouldRejectRequestWithoutToken() throws Exception {
    mockMvc.perform(putSisalto("uutinen-1", UUTINEN)).andExpect(status().is(oneOf(401, 403)));

    verifyNoInteractions(service);
  }

  @Test
  void shouldRejectRequestWithWrongScope() throws Exception {
    mockMvc
        .perform(putSisalto("uutinen-1", UUTINEN).with(scope("SCOPE_other")))
        .andExpect(status().isForbidden());

    verifyNoInteractions(service);
  }

  private static MockHttpServletRequestBuilder putSisalto(String erc, String body) {
    return put("/internal-api/sisallot/{erc}", erc)
        .contentType(MediaType.APPLICATION_JSON)
        .content(body);
  }

  private static RequestPostProcessor scope(String authority) {
    return jwt().authorities(new SimpleGrantedAuthority(authority));
  }
}
