package com.jobportal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_applications")
public class JobApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id")
    @NotNull(message = "Job application must be associated with a job")
    private Job job;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id")
    @NotNull(message = "Job application must have an applicant")
    private User applicant;
    
    @NotBlank(message = "Cover letter is required")
    @Column(length = 2000)
    private String coverLetter;
    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
    
    @Column(updatable = false)
    private LocalDateTime appliedAt;
    
    private LocalDateTime updatedAt;
    
    private String employerNotes;
    
    public enum ApplicationStatus {
        PENDING("Pending"),
        REVIEWED("Reviewed"),
        ACCEPTED("Accepted"),
        REJECTED("Rejected"),
        WITHDRAWN("Withdrawn");
        
        private final String displayName;
        
        ApplicationStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    // Constructors
    public JobApplication() {
        this.appliedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = ApplicationStatus.PENDING;
    }
    
    public JobApplication(Job job, User applicant, String coverLetter) {
        this();
        this.job = job;
        this.applicant = applicant;
        this.coverLetter = coverLetter;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Job getJob() {
        return job;
    }
    
    public void setJob(Job job) {
        this.job = job;
    }
    
    public User getApplicant() {
        return applicant;
    }
    
    public void setApplicant(User applicant) {
        this.applicant = applicant;
    }
    
    public String getCoverLetter() {
        return coverLetter;
    }
    
    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
    
    public ApplicationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }
    
    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getEmployerNotes() {
        return employerNotes;
    }
    
    public void setEmployerNotes(String employerNotes) {
        this.employerNotes = employerNotes;
    }
    
    // Utility methods
    public boolean isPending() {
        return ApplicationStatus.PENDING.equals(status);
    }
    
    public boolean isAccepted() {
        return ApplicationStatus.ACCEPTED.equals(status);
    }
    
    public boolean isRejected() {
        return ApplicationStatus.REJECTED.equals(status);
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
