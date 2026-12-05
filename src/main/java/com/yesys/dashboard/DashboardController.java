package com.yesys.dashboard;

import com.yesys.comm.CommUtil;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DashboardController {
    private final DashboardService service;
    public DashboardController() { this(new DashboardService()); }
    DashboardController(DashboardService service) { this.service = service; }

    @GetMapping("/dashboard/general")
    public String general(HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        if (user == null) return "redirect:/login";
        requireManager(user);
        return ("m".equals(user.getContextSubPath()) ? "m" : "w") + "/dashboard/general";
    }

    @GetMapping(value = "/dashboard/general/data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DashboardData> data(HttpServletRequest request) {
        UserDTO user = CommUtil.getLoginUser(request);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        requireManager(user);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.load());
    }

    private static void requireManager(UserDTO user) {
        if (!"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }
}