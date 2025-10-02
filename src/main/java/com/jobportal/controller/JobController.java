package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import com.jobportal.service.JobApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/jobs")
public class JobController {
    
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
    
    @GetMapping("/{id}/view")
    public String viewJob(@PathVariable Long id, Model model) {
        Optional<Job> jobOpt = jobService.findById(id);
        
        if (jobOpt.isEmpty()) {
            return "redirect:/jobs?error=Job not found";
        }
        
        Job job = jobOpt.get();
        User currentUser = getCurrentUser();
        
        model.addAttribute("job", job);
        model.addAttribute("pageTitle", job.getTitle());
        
        if (currentUser != null) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("canEdit", jobService.canUserEditJob(currentUser, job));
            
            if (currentUser.isWorker()) {
                boolean hasApplied = jobApplicationService.hasUserAppliedToJob(job, currentUser);
                model.addAttribute("hasApplied", hasApplied);
                model.addAttribute("canApply", !hasApplied && job.isActive() && !job.isExpired());
            }
        }
        
        return "jobs/view";
    }
    
    @GetMapping("/post")
    public String postJobForm(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isEmployer()) {
            return "redirect:/login";
        }
        
        model.addAttribute("job", new Job());
        model.addAttribute("jobTypes", Job.JobType.values());
        model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
        model.addAttribute("pageTitle", "Post a Job");
        
        return "jobs/post";
    }
    
    @PostMapping("/post")
    public String postJob(@Valid @ModelAttribute("job") Job job,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isEmployer()) {
            return "redirect:/login";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("jobTypes", Job.JobType.values());
            model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
            model.addAttribute("pageTitle", "Post a Job");
            return "jobs/post";
        }
        
        job.setUser(currentUser);
        if (job.getCompany() == null || job.getCompany().trim().isEmpty()) {
            job.setCompany(currentUser.getCompanyName());
        }
        
        try {
            Job savedJob = jobService.createJob(job);
            redirectAttributes.addFlashAttribute("successMessage", "Job posted successfully!");
            return "redirect:/jobs/" + savedJob.getId() + "/view";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to post job. Please try again.");
            model.addAttribute("jobTypes", Job.JobType.values());
            model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
            model.addAttribute("pageTitle", "Post a Job");
            return "jobs/post";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String editJobForm(@PathVariable Long id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isEmployer()) {
            return "redirect:/login";
        }
        
        Optional<Job> jobOpt = jobService.findById(id);
        if (jobOpt.isEmpty()) {
            return "redirect:/dashboard?error=Job not found";
        }
        
        Job job = jobOpt.get();
        if (!jobService.canUserEditJob(currentUser, job)) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        model.addAttribute("job", job);
        model.addAttribute("jobTypes", Job.JobType.values());
        model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
        model.addAttribute("jobStatuses", Job.JobStatus.values());
        model.addAttribute("pageTitle", "Edit Job");
        
        return "jobs/edit";
    }
    
    @PostMapping("/{id}/edit")
    public String editJob(@PathVariable Long id,
                         @Valid @ModelAttribute("job") Job job,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isEmployer()) {
            return "redirect:/login";
        }
        
        Optional<Job> existingJobOpt = jobService.findById(id);
        if (existingJobOpt.isEmpty()) {
            return "redirect:/dashboard?error=Job not found";
        }
        
        Job existingJob = existingJobOpt.get();
        if (!jobService.canUserEditJob(currentUser, existingJob)) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        if (result.hasErrors()) {
            job.setId(id);
            model.addAttribute("jobTypes", Job.JobType.values());
            model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
            model.addAttribute("jobStatuses", Job.JobStatus.values());
            model.addAttribute("pageTitle", "Edit Job");
            return "jobs/edit";
        }
        
        // Update existing job with new data
        existingJob.setTitle(job.getTitle());
        existingJob.setDescription(job.getDescription());
        existingJob.setCompany(job.getCompany());
        existingJob.setLocation(job.getLocation());
        existingJob.setJobType(job.getJobType());
        existingJob.setExperienceLevel(job.getExperienceLevel());
        existingJob.setSalary(job.getSalary());
        existingJob.setRequirements(job.getRequirements());
        existingJob.setBenefits(job.getBenefits());
        existingJob.setApplicationDeadline(job.getApplicationDeadline());
        existingJob.setStatus(job.getStatus());
        
        try {
            jobService.updateJob(existingJob);
            redirectAttributes.addFlashAttribute("successMessage", "Job updated successfully!");
            return "redirect:/jobs/" + id + "/view";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to update job. Please try again.");
            model.addAttribute("jobTypes", Job.JobType.values());
            model.addAttribute("experienceLevels", Job.ExperienceLevel.values());
            model.addAttribute("jobStatuses", Job.JobStatus.values());
            model.addAttribute("pageTitle", "Edit Job");
            return "jobs/edit";
        }
    }
    
    @GetMapping("/{id}/apply")
    public String applyJobForm(@PathVariable Long id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isWorker()) {
            return "redirect:/login";
        }
        
        Optional<Job> jobOpt = jobService.findById(id);
        if (jobOpt.isEmpty()) {
            return "redirect:/jobs?error=Job not found";
        }
        
        Job job = jobOpt.get();
        
        if (jobApplicationService.hasUserAppliedToJob(job, currentUser)) {
            return "redirect:/jobs/" + id + "/view?error=You have already applied for this job";
        }
        
        if (!job.isActive() || job.isExpired()) {
            return "redirect:/jobs/" + id + "/view?error=This job is no longer accepting applications";
        }
        
        model.addAttribute("job", job);
        model.addAttribute("application", new JobApplication());
        model.addAttribute("pageTitle", "Apply for " + job.getTitle());
        
        return "jobs/apply";
    }
    
    @PostMapping("/{id}/apply")
    public String applyJob(@PathVariable Long id,
                          @Valid @ModelAttribute("application") JobApplication application,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isWorker()) {
            return "redirect:/login";
        }
        
        Optional<Job> jobOpt = jobService.findById(id);
        if (jobOpt.isEmpty()) {
            return "redirect:/jobs?error=Job not found";
        }
        
        Job job = jobOpt.get();
        
        if (result.hasErrors()) {
            model.addAttribute("job", job);
            model.addAttribute("pageTitle", "Apply for " + job.getTitle());
            return "jobs/apply";
        }
        
        try {
            jobApplicationService.applyForJob(job, currentUser, application.getCoverLetter());
            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
            return "redirect:/jobs/" + id + "/view";
        } catch (Exception e) {
            model.addAttribute("job", job);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("pageTitle", "Apply for " + job.getTitle());
            return "jobs/apply";
        }
    }
    
    @GetMapping("/{id}/applications")
    public String viewJobApplications(@PathVariable Long id, Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null || !currentUser.isEmployer()) {
            return "redirect:/login";
        }
        
        Optional<Job> jobOpt = jobService.findById(id);
        if (jobOpt.isEmpty()) {
            return "redirect:/dashboard?error=Job not found";
        }
        
        Job job = jobOpt.get();
        if (!jobService.canUserEditJob(currentUser, job)) {
            return "redirect:/dashboard?error=Access denied";
        }
        
        List<JobApplication> applications = jobApplicationService.findApplicationsByJob(job);
        
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        model.addAttribute("applicationStatuses", JobApplication.ApplicationStatus.values());
        model.addAttribute("pageTitle", "Applications for " + job.getTitle());
        
        return "jobs/applications";
    }
}
