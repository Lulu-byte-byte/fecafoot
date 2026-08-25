package com.mbemnova.fecafoot.repository;

import com.mbemnova.fecafoot.entity.Stade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StadeRepository extends JpaRepository<Stade, Long> {
}
