package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.JobApplication;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    
    List<JobApplication> findByApplicantOrderByAppliedAtDesc(User applicant);
    
    List<JobApplication> findByJobOrderByAppliedAtDesc(Job job);
    
    List<JobApplication> findByJobUserOrderByAppliedAtDesc(User employer);
    
    Optional<JobApplication> findByJobAndApplicant(Job job, User applicant);
    
    boolean existsByJobAndApplicant(Job job, User applicant);
    
    @Query("SELECT ja FROM JobApplication ja WHERE ja.applicant = :applicant AND ja.status = :status " +
           "ORDER BY ja.appliedAt DESC")
    List<JobApplication> findByApplicantAndStatusOrderByAppliedAtDesc(@Param("applicant") User applicant, 
                                                                      @Param("status") JobApplication.ApplicationStatus status);
    
    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.user = :employer AND ja.status = :status " +
           "ORDER BY ja.appliedAt DESC")
    List<JobApplication> findByEmployerAndStatusOrderByAppliedAtDesc(@Param("employer") User employer, 
                                                                     @Param("status") JobApplication.ApplicationStatus status);
    
    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE ja.applicant = :applicant AND ja.status = :status")
    Long countByApplicantAndStatus(@Param("applicant") User applicant, 
                                   @Param("status") JobApplication.ApplicationStatus status);
    
    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE ja.job.user = :employer AND ja.status = :status")
    Long countByEmployerAndStatus(@Param("employer") User employer, 
                                  @Param("status") JobApplication.ApplicationStatus status);
}
