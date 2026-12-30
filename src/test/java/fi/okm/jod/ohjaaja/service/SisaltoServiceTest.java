/*
 * Copyright (c) 2026 The Finnish Ministry of Education and Culture, The Finnish
 * The Ministry of Economic Affairs and Employment, The Finnish National Agency of
 * Education (Opetushallitus) and The Finnish Development and Administration centre
 * for ELY Centres and TE Offices (KEHA).
 *
 * Licensed under the EUPL-1.2-or-later.
 */

package fi.okm.jod.ohjaaja.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fi.okm.jod.ohjaaja.entity.SisaltoTyyppi;
import fi.okm.jod.ohjaaja.repository.SisaltoRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@Import(SisaltoService.class)
class SisaltoServiceTest extends AbstractServiceTest {

  @Autowired private SisaltoService service;
  @Autowired private SisaltoRepository sisallot;

  @Test
  void shouldAddSisalto() {
    service.setSisaltoTyyppi("uutinen", SisaltoTyyppi.UUTINEN);

    assertEquals(
        SisaltoTyyppi.UUTINEN, sisallot.findById("uutinen").orElseThrow().getSisaltotyyppi());
  }

  @Test
  void shouldReplaceTyyppiAndPaivitetty() {
    // With SQL, as the repository always stores the current time
    var old = Instant.now().minus(Duration.ofDays(1));
    entityManager
        .getEntityManager()
        .createNativeQuery(
            "INSERT INTO sisalto (erc, sisaltotyyppi, paivitetty) VALUES ('uutinen', 'ARTIKKELI', :old)")
        .setParameter("old", old)
        .executeUpdate();

    service.setSisaltoTyyppi("uutinen", SisaltoTyyppi.UUTINEN);

    var sisalto = sisallot.findById("uutinen").orElseThrow();
    assertEquals(SisaltoTyyppi.UUTINEN, sisalto.getSisaltotyyppi());
    assertTrue(sisalto.getPaivitetty().isAfter(old.plus(Duration.ofHours(1))));
  }
}
