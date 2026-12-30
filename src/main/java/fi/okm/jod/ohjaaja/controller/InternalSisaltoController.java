/*
 * Copyright (c) 2026 The Finnish Ministry of Education and Culture, The Finnish
 * The Ministry of Economic Affairs and Employment, The Finnish National Agency of
 * Education (Opetushallitus) and The Finnish Development and Administration centre
 * for ELY Centres and TE Offices (KEHA).
 *
 * Licensed under the EUPL-1.2-or-later.
 */

package fi.okm.jod.ohjaaja.controller;

import fi.okm.jod.ohjaaja.dto.SisaltoTyyppiDto;
import fi.okm.jod.ohjaaja.service.SisaltoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Called by the CMS whenever content is published or published content is edited. */
@RestController
@RequestMapping("/internal-api/sisallot")
@RequiredArgsConstructor
@Tag(name = "internal/sisallot")
public class InternalSisaltoController {

  private final SisaltoService service;

  @PutMapping("/{erc}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void setSisaltoTyyppi(
      @PathVariable @Size(max = 255) String erc, @Valid @RequestBody SisaltoTyyppiDto dto) {
    service.setSisaltoTyyppi(erc, dto.tyyppi());
  }
}
