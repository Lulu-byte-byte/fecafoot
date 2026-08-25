package com.mbemnova.fecafoot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Active l'auditing JPA, qui permet le remplissage automatique des champs
 * annotes @CreatedDate et @LastModifiedDate sur les entites Stade, Equipe et Match.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
