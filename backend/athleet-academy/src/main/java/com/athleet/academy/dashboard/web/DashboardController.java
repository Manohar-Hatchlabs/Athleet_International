package com.athleet.academy.dashboard.web;

import com.athleet.academy.assessment.dto.ReportDtos.Performance;
import com.athleet.academy.assessment.service.PerformanceService;
import com.athleet.academy.dashboard.dto.DashboardDtos.GeneralDashboard;
import com.athleet.academy.dashboard.service.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orgs/{orgId}/dashboard")
public class DashboardController {

    private final DashboardService dashboard;
    private final PerformanceService performance;

    public DashboardController(DashboardService dashboard, PerformanceService performance) {
        this.dashboard = dashboard;
        this.performance = performance;
    }

    @GetMapping("/general")
    public GeneralDashboard general(@PathVariable UUID orgId,
                                    @RequestParam(defaultValue = "false") boolean includeAffiliates) {
        return dashboard.general(orgId, includeAffiliates);
    }

    /** Assessment figures for a period; both dates are optional. */
    @GetMapping("/performance")
    public Performance performance(
            @PathVariable UUID orgId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return performance.performance(orgId, from, to);
    }
}
