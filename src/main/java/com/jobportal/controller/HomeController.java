package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private JobService jobService;
    
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        List<Job> featuredJobs = jobService.getFeaturedJobs();
        Long totalActiveJobs = (long) jobService.findAllActiveJobs().size();
        
        model.addAttribute("featuredJobs", featuredJobs);
        model.addAttribute("totalActiveJobs", totalActiveJobs);
        model.addAttribute("pageTitle", "Job Portal - Find Your Dream Job");
        
        return "home";
    }
    
    @GetMapping("/jobs")
    public String jobs(@RequestParam(value = "search", required = false) String search,
                       @RequestParam(value = "location", required = false) String location,
                       @RequestParam(value = "type", required = false) String type,
                       Model model) {
        
        List<Job> jobs;
        
        if (search != null && !search.trim().isEmpty()) {
            jobs = jobService.searchJobs(search);
            model.addAttribute("searchKeyword", search);
        } else if (location != null && !location.trim().isEmpty()) {
            jobs = jobService.findJobsByLocation(location);
            model.addAttribute("searchLocation", location);
        } else if (type != null && !type.trim().isEmpty()) {
            try {
                Job.JobType jobType = Job.JobType.valueOf(type.toUpperCase());
                jobs = jobService.findJobsByType(jobType);
                model.addAttribute("searchType", jobType);
            } catch (IllegalArgumentException e) {
                jobs = jobService.findAllActiveJobs();
            }
        } else {
            jobs = jobService.findAllActiveJobs();
        }
        
        model.addAttribute("jobs", jobs);
        model.addAttribute("jobTypes", Job.JobType.values());
        model.addAttribute("pageTitle", "Browse Jobs");
        
        return "jobs/list";
    }
    
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us");
        return "about";
    }
    
    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("pageTitle", "Contact Us");
        return "contact";
    }
}
