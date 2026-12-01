package com.hostel.controller;

import com.hostel.service.DashboardService;
import com.hostel.service.FeeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Login page, dashboard and "access denied" page.
 */
@Controller
public class HomeController {

    private final DashboardService dashboardService;
    private final FeeService feeService;

    public HomeController(DashboardService dashboardService, FeeService feeService) {
        this.dashboardService = dashboardService;
        this.feeService = feeService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("overdueFees", feeService.overdueFees());
        return "dashboard";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}
