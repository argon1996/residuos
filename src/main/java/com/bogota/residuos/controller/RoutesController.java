package com.bogota.residuos.controller;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bogota.residuos.model.DisposalPoint;
import com.bogota.residuos.repo.DisposalPointRepository;

@Controller
public class RoutesController {
    private final DisposalPointRepository pointRepository;

    public RoutesController(DisposalPointRepository pointRepository) {
        this.pointRepository = pointRepository;
    }

    @GetMapping("/routes")
    public String routes(Model model) {
        List<DisposalPoint> points = pointRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(DisposalPoint::getName))
                .toList();
        model.addAttribute("points", points);
        model.addAttribute("pageTitle", "Rutas y horarios");
        return "routes";
    }
}