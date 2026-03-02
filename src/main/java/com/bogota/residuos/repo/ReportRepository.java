package com.bogota.residuos.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bogota.residuos.model.Report;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByReportedByUsernameOrderByCreatedAtDesc(String username);
}
