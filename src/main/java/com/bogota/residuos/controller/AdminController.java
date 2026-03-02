package com.bogota.residuos.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.bogota.residuos.dto.PointForm;
import com.bogota.residuos.model.DisposalPoint;
import com.bogota.residuos.model.Report;
import com.bogota.residuos.repo.DisposalPointRepository;
import com.bogota.residuos.repo.ReportRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final ReportRepository reportRepository;
    private final DisposalPointRepository pointRepository;

    public AdminController(ReportRepository reportRepository, DisposalPointRepository pointRepository) {
        this.reportRepository = reportRepository;
        this.pointRepository = pointRepository;
    }

    @GetMapping
    public String adminRoot() {
        return "redirect:/admin/reports";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        List<Report> reports = reportRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        model.addAttribute("reports", reports);
        model.addAttribute("pageTitle", "Administracion");
        return "admin-reports";
    }

    @PostMapping("/reports/{id}/delete")
    public String deleteReport(@PathVariable Long id) {
        reportRepository.deleteById(id);
        return "redirect:/admin/reports";
    }

    @GetMapping("/points")
    public String points(Model model) {
        loadPoints(model);
        if (!model.containsAttribute("pointForm")) {
            model.addAttribute("pointForm", new PointForm());
        }
        model.addAttribute("pageTitle", "Puntos autorizados");
        return "admin-points";
    }

    @PostMapping("/points")
    public String createPoint(@Valid PointForm pointForm, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            loadPoints(model);
            model.addAttribute("pointForm", pointForm);
            model.addAttribute("pageTitle", "Puntos autorizados");
            return "admin-points";
        }

        DisposalPoint point = new DisposalPoint();
        point.setName(pointForm.getName());
        point.setAddress(pointForm.getAddress());
        point.setDescription(pointForm.getDescription());
        point.setRouteInfo(pointForm.getRouteInfo());
        point.setScheduleInfo(pointForm.getScheduleInfo());
        point.setLatitude(pointForm.getLatitude());
        point.setLongitude(pointForm.getLongitude());

        pointRepository.save(point);
        return "redirect:/admin/points";
    }

    @PostMapping("/points/{id}/delete")
    public String deletePoint(@PathVariable Long id) {
        pointRepository.deleteById(id);
        return "redirect:/admin/points";
    }

    @GetMapping("/points/{id}/edit")
    public String editPoint(@PathVariable Long id, Model model) {
        DisposalPoint point = pointRepository.findById(id).orElseThrow();
        PointForm form = new PointForm();
        form.setName(point.getName());
        form.setAddress(point.getAddress());
        form.setDescription(point.getDescription());
        form.setRouteInfo(point.getRouteInfo());
        form.setScheduleInfo(point.getScheduleInfo());
        form.setLatitude(point.getLatitude());
        form.setLongitude(point.getLongitude());
        model.addAttribute("pointForm", form);
        model.addAttribute("pointId", id);
        model.addAttribute("pageTitle", "Editar punto autorizado");
        return "admin-point-edit";
    }

    @PostMapping("/points/{id}")
    public String updatePoint(@PathVariable Long id, @Valid PointForm pointForm,
                              BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pointId", id);
            model.addAttribute("pageTitle", "Editar punto autorizado");
            return "admin-point-edit";
        }
        DisposalPoint point = pointRepository.findById(id).orElseThrow();
        point.setName(pointForm.getName());
        point.setAddress(pointForm.getAddress());
        point.setDescription(pointForm.getDescription());
        point.setRouteInfo(pointForm.getRouteInfo());
        point.setScheduleInfo(pointForm.getScheduleInfo());
        point.setLatitude(pointForm.getLatitude());
        point.setLongitude(pointForm.getLongitude());
        pointRepository.save(point);
        return "redirect:/admin/points";
    }

    private void loadPoints(Model model) {
        List<DisposalPoint> points = pointRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(DisposalPoint::getName))
                .toList();
        model.addAttribute("points", points);
    }
}
