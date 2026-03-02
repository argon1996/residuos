package com.bogota.residuos.controller;

import java.io.IOException;
import java.security.Principal;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.bogota.residuos.dto.ReportForm;
import com.bogota.residuos.model.AppUser;
import com.bogota.residuos.model.Report;
import com.bogota.residuos.repo.AppUserRepository;
import com.bogota.residuos.repo.ReportRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private final ReportRepository reportRepository;
    private final AppUserRepository appUserRepository;

    public ReportController(ReportRepository reportRepository, AppUserRepository appUserRepository) {
        this.reportRepository = reportRepository;
        this.appUserRepository = appUserRepository;
    }

    @GetMapping
    public String listReports(Model model) {
        model.addAttribute("reports", reportRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("pageTitle", "Reportes ciudadanos");
        return "reports";
    }

    @GetMapping("/new")
    public String newReport(Model model) {
        if (!model.containsAttribute("reportForm")) {
            model.addAttribute("reportForm", new ReportForm());
        }
        model.addAttribute("pageTitle", "Reportar a la Policia Nacional");
        return "report-new";
    }

    @PostMapping
    public String createReport(@Valid ReportForm reportForm, BindingResult bindingResult,
                               Principal principal, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("reportForm", reportForm);
            model.addAttribute("pageTitle", "Reportar a la Policia Nacional");
            return "report-new";
        }

        AppUser user = appUserRepository.findByUsername(principal.getName())
                .orElseThrow();

        Report report = new Report();
        report.setTitle(reportForm.getTitle());
        report.setDescription(reportForm.getDescription());
        report.setLocation(reportForm.getLocation());
        report.setReportedBy(user);

        if (reportForm.getPhoto() != null && !reportForm.getPhoto().isEmpty()) {
            try {
                report.setPhoto(reportForm.getPhoto().getBytes());
                report.setPhotoContentType(reportForm.getPhoto().getContentType());
            } catch (IOException e) {
                bindingResult.reject("photo", "No se pudo leer la foto.");
                model.addAttribute("reportForm", reportForm);
                model.addAttribute("pageTitle", "Reportar a la Policia Nacional");
                return "report-new";
            }
        }

        reportRepository.save(report);
        return "redirect:/reports/thanks";
    }

    @GetMapping("/thanks")
    public String thanks(Model model) {
        model.addAttribute("pageTitle", "Reporte enviado");
        return "report-thanks";
    }

    @GetMapping("/mine")
    public String myReports(Principal principal, Model model) {
        model.addAttribute("reports", reportRepository.findByReportedByUsernameOrderByCreatedAtDesc(principal.getName()));
        model.addAttribute("pageTitle", "Mis reportes");
        return "reports-mine";
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> reportImage(@PathVariable Long id) {
        return reportRepository.findById(id)
                .filter(report -> report.getPhoto() != null)
                .map(report -> {
                    MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
                    if (report.getPhotoContentType() != null && !report.getPhotoContentType().isBlank()) {
                        mediaType = MediaType.parseMediaType(report.getPhotoContentType());
                    }
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                            .body(report.getPhoto());
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}