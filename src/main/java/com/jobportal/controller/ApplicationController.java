package com.jobportal.controller;

import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import com.jobportal.service.JobApplicationService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/applications")
public class ApplicationController {
    
    @Autowired
    private JobApplicationService jobApplicationService;
    
    @Autowired
    private UserService userService;
    
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            return userService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }
    
    @GetMapping("/{id}")
    public String viewApplication(@PathVariable Long id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Optional<JobApplication> applicationOpt = jobApplicationService.findById(id);
        if (applicationOpt.isEmpty()) {
            return "redirect:/dashboard?error=Application not found";
        }
        
        JobApplication application = applicationOpt.get();
        
        if (!jobApplicationService.canUserAccessApplication(currentUser, application)) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        model.addAttribute("application", application);
        model.addAttribute("canUpdateStatus", jobApplicationService.canUserUpdateApplicationStatus(currentUser, application));
        model.addAttribute("applicationStatuses", JobApplication.ApplicationStatus.values());
        model.addAttribute("pageTitle", "Application Details");
        
        return "applications/view";
    }
    
    @PostMapping("/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id,
                                         @RequestParam("status") String status,
                                         @RequestParam(value = "employerNotes", required = false) String employerNotes,
                                         RedirectAttributes redirectAttributes) {
        
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Optional<JobApplication> applicationOpt = jobApplicationService.findById(id);
        if (applicationOpt.isEmpty()) {
            return "redirect:/dashboard?error=Application not found";
        }
        
        JobApplication application = applicationOpt.get();
        
        if (!jobApplicationService.canUserUpdateApplicationStatus(currentUser, application)) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        try {
            JobApplication.ApplicationStatus newStatus = JobApplication.ApplicationStatus.valueOf(status);
            jobApplicationService.updateApplicationStatus(id, newStatus, employerNotes);
            redirectAttributes.addFlashAttribute("successMessage", "Application status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update application status: " + e.getMessage());
        }
        
        return "redirect:/applications/" + id;
    }
    
    @PostMapping("/{id}/withdraw")
    public String withdrawApplication(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Optional<JobApplication> applicationOpt = jobApplicationService.findById(id);
        if (applicationOpt.isEmpty()) {
            return "redirect:/dashboard?error=Application not found";
        }
        
        JobApplication application = applicationOpt.get();
        
        // Only the applicant can withdraw their own application
        if (!application.getApplicant().getId().equals(currentUser.getId())) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        // Can only withdraw if application is still pending
        if (!application.isPending()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You can only withdraw pending applications!");
            return "redirect:/applications/" + id;
        }
        
        try {
            jobApplicationService.updateApplicationStatus(id, JobApplication.ApplicationStatus.WITHDRAWN, null);
            redirectAttributes.addFlashAttribute("successMessage", "Application withdrawn successfully!");
            return "redirect:/dashboard/applications";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to withdraw application: " + e.getMessage());
            return "redirect:/applications/" + id;
        }
    }
}
