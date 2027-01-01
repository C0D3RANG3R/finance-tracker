package com.example.finance.dashboard;

import com.example.finance.common.CurrentUser;
import java.time.YearMonth;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/dashboard")
    public DashboardResponse summary(@AuthenticationPrincipal Jwt jwt, @RequestParam YearMonth month) {
        return service.summary(CurrentUser.id(jwt), month);
    }
}
