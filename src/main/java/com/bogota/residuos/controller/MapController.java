package com.bogota.residuos.controller;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bogota.residuos.model.DisposalPoint;
import com.bogota.residuos.model.Report;
import com.bogota.residuos.model.ReportStatus;
import com.bogota.residuos.repo.DisposalPointRepository;
import com.bogota.residuos.repo.ReportRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Controller
public class MapController {
    private final DisposalPointRepository pointRepository;
    private final ReportRepository reportRepository;
    private final ObjectMapper objectMapper;

    public MapController(DisposalPointRepository pointRepository, ReportRepository reportRepository,
                         ObjectMapper objectMapper) {
        this.pointRepository = pointRepository;
        this.reportRepository = reportRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"/map", "/points"})
    public String map(Model model) throws JsonProcessingException {
        List<DisposalPoint> points = pointRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(DisposalPoint::getName))
                .toList();

        List<Map<String, Object>> pointsPayload = points.stream()
                .map(point -> Map.<String, Object>of(
                        "id", point.getId(),
                        "name", point.getName(),
                        "address", point.getAddress(),
                        "route", point.getRouteInfo(),
                        "schedule", point.getScheduleInfo(),
                        "lat", point.getLatitude(),
                        "lng", point.getLongitude()
                ))
                .collect(Collectors.toList());

        EnumMap<ReportStatus, Long> counts = new EnumMap<>(ReportStatus.class);
        for (ReportStatus status : ReportStatus.values()) {
            counts.put(status, 0L);
        }
        for (Report report : reportRepository.findAll()) {
            ReportStatus status = report.getStatus() == null ? ReportStatus.RECIBIDO : report.getStatus();
            counts.put(status, counts.get(status) + 1);
        }

        model.addAttribute("points", points);
        model.addAttribute("pointsPayload", pointsPayload);
        model.addAttribute("pointsJson", objectMapper.writeValueAsString(pointsPayload));
        model.addAttribute("activeCount", counts.get(ReportStatus.RECIBIDO));
        model.addAttribute("reviewCount", counts.get(ReportStatus.REVISION));
        model.addAttribute("resolvedCount", counts.get(ReportStatus.CERRADO));
        model.addAttribute("pageTitle", "Puntos autorizados para recoleccion de residuos");
        return "map";
    }
}
