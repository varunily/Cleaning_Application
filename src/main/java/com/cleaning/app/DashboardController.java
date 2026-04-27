package com.cleaning.app;

import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@Validated
public class DashboardController {
    private final CleaningService cleaningService;
    private final UploadService uploadService;
    private final NotificationService notificationService;

    public DashboardController(
            CleaningService cleaningService,
            UploadService uploadService,
            NotificationService notificationService
    ) {
        this.cleaningService = cleaningService;
        this.uploadService = uploadService;
        this.notificationService = notificationService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("tasks", cleaningService.currentWeekTasks());
        model.addAttribute("housemates", cleaningService.housemates());
        model.addAttribute("completionPercent", cleaningService.completionPercent());
        model.addAttribute("notifications", notificationService.recent());
        return "dashboard";
    }

    @PostMapping("/tasks/{taskId}/finish")
    public String finishTask(
            @PathVariable long taskId,
            @RequestParam @NotBlank String performedWork,
            @RequestParam(required = false) MultipartFile photo,
            RedirectAttributes redirectAttributes
    ) throws IOException {
        String photoPath = uploadService.store(photo);
        cleaningService.finishTask(taskId, performedWork, photoPath);
        redirectAttributes.addFlashAttribute("success", "Task finished and everyone has been notified.");
        return "redirect:/";
    }

    @PostMapping("/weekly-notifications")
    public String notifyThisWeek(RedirectAttributes redirectAttributes) {
        cleaningService.assignThisWeekAndNotify();
        redirectAttributes.addFlashAttribute("success", "Weekly SMS assignments sent to all housemates.");
        return "redirect:/";
    }

    @PostMapping("/housemates/{housemateId}")
    public String updateHousemate(
            @PathVariable long housemateId,
            @RequestParam @NotBlank String name,
            @RequestParam @NotBlank String phone,
            RedirectAttributes redirectAttributes
    ) {
        cleaningService.updateHousemate(housemateId, name, phone);
        redirectAttributes.addFlashAttribute("success", "Housemate profile updated. Future task SMS will use the new phone number.");
        return "redirect:/";
    }
}
