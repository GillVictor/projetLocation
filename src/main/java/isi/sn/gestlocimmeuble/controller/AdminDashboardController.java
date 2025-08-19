package isi.sn.gestlocimmeuble.controller;

import isi.sn.gestlocimmeuble.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            Model model) {

        if (start == null || end == null) {
            LocalDate first = LocalDate.now().withDayOfMonth(1);
            LocalDate next  = first.plusMonths(1);
            if (start == null) start = first;
            if (end   == null) end   = next;
        }

        DashboardService.Stats s = dashboardService.stats(start, end);
        model.addAttribute("s", s);
        return "admin/dashboard";
    }

}
