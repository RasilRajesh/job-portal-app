package com.jobportal.service;

import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import com.jobportal.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JobApplicationService {
    
    @Autowired
    private JobApplicationRepository jobApplicationRepository;
    
    public JobApplication createApplication(JobApplication application) {
        return jobApplicationRepository.save(application);
    }
    
    public Optional<JobApplication> findById(Long id) {
        return jobApplicationRepository.findById(id);
    }
    
    public List<JobApplication> findApplicationsByApplicant(User applicant) {
        return jobApplicationRepository.findByApplicantOrderByAppliedAtDesc(applicant);
    }
    
    public List<JobApplication> findApplicationsByJob(Job job) {
        return jobApplicationRepository.findByJobOrderByAppliedAtDesc(job);
    }
    
    public List<JobApplication> findApplicationsByEmployer(User employer) {
        return jobApplicationRepository.findByJobUserOrderByAppliedAtDesc(employer);
    }
    
    public Optional<JobApplication> findApplicationByJobAndApplicant(Job job, User applicant) {
        return jobApplicationRepository.findByJobAndApplicant(job, applicant);
    }
    
    public boolean hasUserAppliedToJob(Job job, User applicant) {
        return jobApplicationRepository.existsByJobAndApplicant(job, applicant);
    }
    
    public List<JobApplication> findApplicationsByApplicantAndStatus(User applicant, JobApplication.ApplicationStatus status) {
        return jobApplicationRepository.findByApplicantAndStatusOrderByAppliedAtDesc(applicant, status);
    }
    
    public List<JobApplication> findApplicationsByEmployerAndStatus(User employer, JobApplication.ApplicationStatus status) {
        return jobApplicationRepository.findByEmployerAndStatusOrderByAppliedAtDesc(employer, status);
    }
    
    public JobApplication updateApplicationStatus(Long applicationId, JobApplication.ApplicationStatus status, String employerNotes) {
        Optional<JobApplication> applicationOpt = findById(applicationId);
        if (applicationOpt.isPresent()) {
            JobApplication application = applicationOpt.get();
            application.setStatus(status);
            if (employerNotes != null && !employerNotes.trim().isEmpty()) {
                application.setEmployerNotes(employerNotes);
            }
            return jobApplicationRepository.save(application);
        }
        throw new RuntimeException("Job application not found with id: " + applicationId);
    }
    
    public JobApplication updateApplication(JobApplication application) {
        return jobApplicationRepository.save(application);
    }
    
    public void deleteApplication(Long id) {
        jobApplicationRepository.deleteById(id);
    }
    
    public Long countApplicationsByApplicantAndStatus(User applicant, JobApplication.ApplicationStatus status) {
        return jobApplicationRepository.countByApplicantAndStatus(applicant, status);
    }
    
    public Long countApplicationsByEmployerAndStatus(User employer, JobApplication.ApplicationStatus status) {
        return jobApplicationRepository.countByEmployerAndStatus(employer, status);
    }
    
    public Long countPendingApplicationsByApplicant(User applicant) {
        return countApplicationsByApplicantAndStatus(applicant, JobApplication.ApplicationStatus.PENDING);
    }
    
    public Long countPendingApplicationsByEmployer(User employer) {
        return countApplicationsByEmployerAndStatus(employer, JobApplication.ApplicationStatus.PENDING);
    }
    
    public boolean canUserAccessApplication(User user, JobApplication application) {
        // Users can access applications if they are the applicant or the employer who posted the job
        return application.getApplicant().getId().equals(user.getId()) || 
               application.getJob().getUser().getId().equals(user.getId());
    }
    
    public boolean canUserUpdateApplicationStatus(User user, JobApplication application) {
        // Only the employer who posted the job can update application status
        return application.getJob().getUser().getId().equals(user.getId());
    }
    
    public JobApplication applyForJob(Job job, User applicant, String coverLetter) {
        // Check if user has already applied
        if (hasUserAppliedToJob(job, applicant)) {
            throw new RuntimeException("You have already applied for this job");
        }
        
        // Check if job is still active
        if (!job.isActive()) {
            throw new RuntimeException("This job is no longer accepting applications");
        }
        
        // Check if job is expired
        if (job.isExpired()) {
            throw new RuntimeException("The application deadline for this job has passed");
        }
        
        JobApplication application = new JobApplication(job, applicant, coverLetter);
        return createApplication(application);
    }
}
