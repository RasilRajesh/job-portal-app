package com.jobportal.service;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JobService {
    
    @Autowired
    private JobRepository jobRepository;
    
    public Job createJob(Job job) {
        return jobRepository.save(job);
    }
    
    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }
    
    public List<Job> findAllActiveJobs() {
        return jobRepository.findByStatusOrderByCreatedAtDesc(Job.JobStatus.ACTIVE);
    }
    
    public List<Job> findJobsByUser(User user) {
        return jobRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Job> findActiveJobsByUser(User user) {
        return jobRepository.findByUserAndStatusOrderByCreatedAtDesc(user, Job.JobStatus.ACTIVE);
    }
    
    public List<Job> searchJobs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAllActiveJobs();
        }
        return jobRepository.findByStatusAndKeywordOrderByCreatedAtDesc(Job.JobStatus.ACTIVE, keyword.trim());
    }
    
    public List<Job> findJobsByLocation(String location) {
        return jobRepository.findByStatusAndLocationOrderByCreatedAtDesc(Job.JobStatus.ACTIVE, location);
    }
    
    public List<Job> findJobsByType(Job.JobType jobType) {
        return jobRepository.findByStatusAndJobTypeOrderByCreatedAtDesc(Job.JobStatus.ACTIVE, jobType);
    }
    
    public Job updateJob(Job job) {
        return jobRepository.save(job);
    }
    
    public Job updateJobStatus(Long jobId, Job.JobStatus status) {
        Optional<Job> jobOpt = findById(jobId);
        if (jobOpt.isPresent()) {
            Job job = jobOpt.get();
            job.setStatus(status);
            return jobRepository.save(job);
        }
        throw new RuntimeException("Job not found with id: " + jobId);
    }
    
    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
    
    public Long countJobsByUserAndStatus(User user, Job.JobStatus status) {
        return jobRepository.countByUserAndStatus(user, status);
    }
    
    public Long countActiveJobsByUser(User user) {
        return countJobsByUserAndStatus(user, Job.JobStatus.ACTIVE);
    }
    
    public boolean canUserAccessJob(User user, Job job) {
        // Users can access jobs they posted or if the job is active
        return job.getUser().getId().equals(user.getId()) || job.isActive();
    }
    
    public boolean canUserEditJob(User user, Job job) {
        // Only the job poster can edit their jobs
        return job.getUser().getId().equals(user.getId());
    }
    
    public List<Job> getRecentJobs(int limit) {
        List<Job> allActiveJobs = findAllActiveJobs();
        return allActiveJobs.size() > limit ? 
               allActiveJobs.subList(0, limit) : 
               allActiveJobs;
    }
    
    public List<Job> getFeaturedJobs() {
        // For demo purposes, return the 5 most recent active jobs
        return getRecentJobs(5);
    }
}
