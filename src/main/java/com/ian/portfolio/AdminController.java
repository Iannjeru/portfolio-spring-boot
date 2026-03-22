package com.ian.portfolio;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final AuditLogService auditLogService;
    private final ProjectService projectService;

    public AdminController(UserService userService,
                           AuditLogService auditLogService,
                           ProjectService projectService) {
        this.userService = userService;
        this.auditLogService = auditLogService;
        this.projectService = projectService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("projectCount",
            projectService.getAllProjects().size());

        List<AuditLog> logs = (date != null)
            ? auditLogService.getLogsByDate(date)
            : auditLogService.getAllLogs();

        model.addAttribute("logs", logs);
        model.addAttribute("selectedDate", date);
        model.addAttribute("totalLogs",
            auditLogService.getAllLogs().size());
        return "admin-dashboard";
    }

    @PostMapping("/reset-password/{userId}")
    public String resetPassword(@PathVariable Long userId,
                                @RequestParam String newPassword,
                                Authentication auth) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return "redirect:/admin/dashboard?error=empty-password";
        }
        User user = userService.getAllUsers().stream()
            .filter(u -> u.getId().equals(userId))
            .findFirst().orElseThrow();
        userService.resetPassword(userId, newPassword);
        auditLogService.log(auth.getName(), "PASSWORD RESET",
            "Reset password for: " + user.getUsername());
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/update-role/{userId}")
    public String updateRole(@PathVariable Long userId,
                             @RequestParam String role,
                             Authentication auth) {
        User user = userService.getAllUsers().stream()
            .filter(u -> u.getId().equals(userId))
            .findFirst().orElseThrow();
        userService.updateUserRole(userId, role);
        auditLogService.log(auth.getName(), "ROLE CHANGE",
            "Changed role of " + user.getUsername() + " to " + role);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/update-status/{userId}")
    public String updateStatus(@PathVariable Long userId,
                               @RequestParam String status,
                               Authentication auth) {
        User user = userService.getAllUsers().stream()
            .filter(u -> u.getId().equals(userId))
            .findFirst().orElseThrow();
        userService.updateUserStatus(userId, status);
        auditLogService.log(auth.getName(), "STATUS CHANGE",
            "Changed status of " + user.getUsername() + " to " + status);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/clear-logs")
    public String clearLogs(Authentication auth) {
        auditLogService.log(auth.getName(), "CLEAR LOGS",
            "Admin cleared all audit logs");
        auditLogService.clearAllLogs();
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/delete-project/{id}")
    public String deleteProject(@PathVariable Long id,
                                Authentication auth) {
        projectService.deleteProject(id);
        auditLogService.log(auth.getName(), "DELETE PROJECT",
            "Deleted project with id: " + id);
        return "redirect:/projects";
    }
}