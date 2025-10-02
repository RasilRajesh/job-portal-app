package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import com.jobportal.service.JobApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobApplicationService jobApplicationService;
    
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            return userService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }
    
    @GetMapping
    public String dashboard(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", currentUser);
        model.addAttribute("pageTitle", "Dashboard");
        
        if (currentUser.isEmployer()) {
            return employerDashboard(model, currentUser);
        } else {
            return workerDashboard(model, currentUser);
        }
    }
    
    private String employerDashboard(Model model, User employer) {
        List<Job> postedJobs = jobService.findJobsByUser(employer);
        List<JobApplication> recentApplications = jobApplicationService.findApplicationsByEmployer(employer);
        
        Long activeJobsCount = jobService.countActiveJobsByUser(employer);
        Long pendingApplicationsCount = jobApplicationService.countPendingApplicationsByEmployer(employer);
        
        // Get recent applications (limit to 10)
        if (recentApplications.size() > 10) {
            recentApplications = recentApplications.subList(0, 10);
        }
        
        model.addAttribute("postedJobs", postedJobs);
        model.addAttribute("recentApplications", recentApplications);
        model.addAttribute("activeJobsCount", activeJobsCount);
        model.addAttribute("pendingApplicationsCount", pendingApplicationsCount);
        model.addAttribute("totalApplicationsCount", (long) jobApplicationService.findApplicationsByEmployer(employer).size());
        
        return "dashboard/employer";
    }
    
    private String workerDashboard(Model model, User worker) {
        List<JobApplication> myApplications = jobApplicationService.findApplicationsByApplicant(worker);
        List<Job> recentJobs = jobService.getRecentJobs(10);
        
        Long pendingApplicationsCount = jobApplicationService.countPendingApplicationsByApplicant(worker);
        Long acceptedApplicationsCount = jobApplicationService.countApplicationsByApplicantAndStatus(
            worker, JobApplication.ApplicationStatus.ACCEPTED);
        Long rejectedApplicationsCount = jobApplicationService.countApplicationsByApplicantAndStatus(
            worker, JobApplication.ApplicationStatus.REJECTED);
        
        model.addAttribute("myApplications", myApplications);
        model.addAttribute("recentJobs", recentJobs);
        model.addAttribute("pendingApplicationsCount", pendingApplicationsCount);
        model.addAttribute("acceptedApplicationsCount", acceptedApplicationsCount);
        model.addAttribute("rejectedApplicationsCount", rejectedApplicationsCount);
        model.addAttribute("totalApplicationsCount", (long) myApplications.size());
        
        return "dashboard/worker";
    }
    
    @GetMapping("/jobs")
    public String myJobs(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        if (currentUser.isEmployer()) {
            List<Job> myJobs = jobService.findJobsByUser(currentUser);
            model.addAttribute("jobs", myJobs);
            model.addAttribute("pageTitle", "My Posted Jobs");
            return "dashboard/my-jobs";
        } else {
            return "redirect:/dashboard";
        }
    }
    
    @GetMapping("/applications")
    public String myApplications(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        if (currentUser.isWorker()) {
            List<JobApplication> myApplications = jobApplicationService.findApplicationsByApplicant(currentUser);
            model.addAttribute("applications", myApplications);
            model.addAttribute("pageTitle", "My Applications");
            return "dashboard/my-applications";
        } else if (currentUser.isEmployer()) {
            List<JobApplication> receivedApplications = jobApplicationService.findApplicationsByEmployer(currentUser);
            model.addAttribute("applications", receivedApplications);
            model.addAttribute("pageTitle", "Received Applications");
            return "dashboard/received-applications";
        }
        
        return "redirect:/dashboard";
    }
}
