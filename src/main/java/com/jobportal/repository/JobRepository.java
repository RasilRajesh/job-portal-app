package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    
    List<Job> findByStatusOrderByCreatedAtDesc(Job.JobStatus status);
    
    List<Job> findByUserOrderByCreatedAtDesc(User user);
    
    List<Job> findByUserAndStatusOrderByCreatedAtDesc(User user, Job.JobStatus status);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status AND " +
           "(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.company) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY j.createdAt DESC")
    List<Job> findByStatusAndKeywordOrderByCreatedAtDesc(@Param("status") Job.JobStatus status, 
                                                         @Param("keyword") String keyword);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status AND j.location LIKE %:location% " +
           "ORDER BY j.createdAt DESC")
    List<Job> findByStatusAndLocationOrderByCreatedAtDesc(@Param("status") Job.JobStatus status, 
                                                          @Param("location") String location);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status AND j.jobType = :jobType " +
           "ORDER BY j.createdAt DESC")
    List<Job> findByStatusAndJobTypeOrderByCreatedAtDesc(@Param("status") Job.JobStatus status, 
                                                         @Param("jobType") Job.JobType jobType);
    
    @Query("SELECT COUNT(j) FROM Job j WHERE j.user = :user AND j.status = :status")
    Long countByUserAndStatus(@Param("user") User user, @Param("status") Job.JobStatus status);
}
