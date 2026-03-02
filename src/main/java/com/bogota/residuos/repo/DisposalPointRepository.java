package com.bogota.residuos.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bogota.residuos.model.DisposalPoint;

public interface DisposalPointRepository extends JpaRepository<DisposalPoint, Long> {
}
