package com.jobportal.config;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JobService jobService;
    
    @Override
    public void run(String... args) throws Exception {
        // Create demo users if they don't exist
        createDemoUsers();
        createDemoJobs();
    }
    
    private void createDemoUsers() {
        // Create demo employer
        if (!userService.existsByUsername("employer")) {
            User employer = new User();
            employer.setUsername("employer");
            employer.setEmail("employer@jobportal.com");
            employer.setPassword("password");
            employer.setFirstName("John");
            employer.setLastName("Smith");
            employer.setRole(User.Role.EMPLOYER);
            employer.setPhoneNumber("(555) 123-4567");
            employer.setAddress("123 Business St, Corporate City, CC 12345");
            employer.setCompanyName("TechCorp Solutions");
            employer.setCompanyDescription("Leading technology solutions provider specializing in innovative software development and digital transformation services. We help businesses leverage cutting-edge technology to achieve their goals.");
            
            userService.createUser(employer);
        }
        
        // Create demo worker
        if (!userService.existsByUsername("worker")) {
            User worker = new User();
            worker.setUsername("worker");
            worker.setEmail("worker@jobportal.com");
            worker.setPassword("password");
            worker.setFirstName("Jane");
            worker.setLastName("Doe");
            worker.setRole(User.Role.WORKER);
            worker.setPhoneNumber("(555) 987-6543");
            worker.setAddress("456 Residential Ave, Job City, JC 54321");
            worker.setSkills("Java, Spring Boot, React, JavaScript, Python, SQL, Git, Agile, Problem Solving, Team Collaboration");
            worker.setExperience("5+ years of experience in full-stack software development. Worked on various projects including e-commerce platforms, enterprise applications, and mobile apps. Strong background in Java and Spring ecosystem with expertise in modern web technologies.");
            
            userService.createUser(worker);
        }
        
        // Create additional demo users
        if (!userService.existsByUsername("hr_manager")) {
            User hrManager = new User();
            hrManager.setUsername("hr_manager");
            hrManager.setEmail("hr@innovatetech.com");
            hrManager.setPassword("password");
            hrManager.setFirstName("Sarah");
            hrManager.setLastName("Johnson");
            hrManager.setRole(User.Role.EMPLOYER);
            hrManager.setPhoneNumber("(555) 234-5678");
            hrManager.setAddress("789 Innovation Blvd, Tech Valley, TV 67890");
            hrManager.setCompanyName("InnovateTech Inc.");
            hrManager.setCompanyDescription("Fast-growing startup focused on AI and machine learning solutions. We're building the next generation of intelligent applications that will transform how businesses operate.");
            
            userService.createUser(hrManager);
        }
        
        if (!userService.existsByUsername("developer")) {
            User developer = new User();
            developer.setUsername("developer");
            developer.setEmail("alex@email.com");
            developer.setPassword("password");
            developer.setFirstName("Alex");
            developer.setLastName("Rodriguez");
            developer.setRole(User.Role.WORKER);
            developer.setPhoneNumber("(555) 345-6789");
            developer.setAddress("321 Developer Lane, Code City, CD 13579");
            developer.setSkills("Python, Django, React, Node.js, AWS, Docker, Kubernetes, Machine Learning, Data Analysis");
            developer.setExperience("3+ years in full-stack development with focus on Python and modern web frameworks. Experience with cloud platforms and DevOps practices. Passionate about clean code and continuous learning.");
            
            userService.createUser(developer);
        }
    }
    
    private void createDemoJobs() {
        User employer = userService.findByUsername("employer").orElse(null);
        User hrManager = userService.findByUsername("hr_manager").orElse(null);
        
        if (employer != null) {
            // Create demo jobs for employer
            createJobIfNotExists("Senior Java Developer", employer, 
                "We are looking for an experienced Senior Java Developer to join our dynamic team. You will be responsible for developing high-quality applications and working with cross-functional teams to deliver exceptional software solutions.",
                "• 5+ years of Java development experience\n• Strong knowledge of Spring Framework\n• Experience with microservices architecture\n• Proficiency in SQL and database design\n• Experience with Git and Agile methodologies",
                "• Competitive salary and benefits\n• Flexible working hours\n• Professional development opportunities\n• Health and dental insurance\n• 401k with company matching",
                new BigDecimal("95000"), Job.JobType.FULL_TIME, Job.ExperienceLevel.SENIOR_LEVEL);
            
            createJobIfNotExists("Frontend React Developer", employer,
                "Join our frontend team to build beautiful and responsive user interfaces. You'll work with the latest React technologies and collaborate with designers and backend developers.",
                "• 3+ years of React development experience\n• Strong knowledge of JavaScript, HTML, CSS\n• Experience with Redux or similar state management\n• Understanding of responsive design principles\n• Experience with testing frameworks",
                "• Modern tech stack\n• Collaborative work environment\n• Learning and development budget\n• Remote work options\n• Company events and team building",
                new BigDecimal("75000"), Job.JobType.FULL_TIME, Job.ExperienceLevel.MID_LEVEL);
        }
        
        if (hrManager != null) {
            createJobIfNotExists("Machine Learning Engineer", hrManager,
                "We're seeking a talented ML Engineer to develop and deploy machine learning models at scale. You'll work on cutting-edge AI projects and help shape our ML infrastructure.",
                "• Master's degree in Computer Science or related field\n• 3+ years of ML/AI experience\n• Proficiency in Python, TensorFlow, PyTorch\n• Experience with cloud platforms (AWS, GCP)\n• Strong statistical and mathematical background",
                "• Equity participation\n• Cutting-edge projects\n• Conference attendance support\n• Flexible PTO policy\n• Top-tier equipment and tools",
                new BigDecimal("120000"), Job.JobType.FULL_TIME, Job.ExperienceLevel.SENIOR_LEVEL);
            
            createJobIfNotExists("Product Manager", hrManager,
                "Looking for a strategic Product Manager to drive product vision and roadmap. You'll work closely with engineering, design, and business teams to deliver impactful products.",
                "• 4+ years of product management experience\n• Strong analytical and problem-solving skills\n• Experience with agile development processes\n• Excellent communication and leadership skills\n• Technical background preferred",
                "• Stock options\n• Professional growth opportunities\n• Comprehensive healthcare\n• Unlimited PTO\n• Innovation time (20% for personal projects)",
                new BigDecimal("110000"), Job.JobType.FULL_TIME, Job.ExperienceLevel.SENIOR_LEVEL);
            
            createJobIfNotExists("UX/UI Designer Intern", hrManager,
                "Great opportunity for a design student or recent graduate to gain hands-on experience in a fast-paced startup environment.",
                "• Currently pursuing or recently completed degree in Design\n• Portfolio demonstrating design skills\n• Proficiency in Figma, Adobe Creative Suite\n• Basic understanding of user-centered design\n• Eagerness to learn and grow",
                "• Mentorship from senior designers\n• Real project experience\n• Potential for full-time conversion\n• Flexible schedule\n• Learning stipend",
                new BigDecimal("25000"), Job.JobType.INTERNSHIP, Job.ExperienceLevel.ENTRY_LEVEL);
        }
    }
    
    private void createJobIfNotExists(String title, User employer, String description, 
                                     String requirements, String benefits, BigDecimal salary,
                                     Job.JobType jobType, Job.ExperienceLevel experienceLevel) {
        Job job = new Job();
        job.setTitle(title);
        job.setDescription(description);
        job.setCompany(employer.getCompanyName());
        job.setLocation("Remote / " + employer.getAddress().split(",")[1].trim());
        job.setRequirements(requirements);
        job.setBenefits(benefits);
        job.setSalary(salary);
        job.setJobType(jobType);
        job.setExperienceLevel(experienceLevel);
        job.setUser(employer);
        job.setApplicationDeadline(LocalDateTime.now().plusDays(30));
        job.setStatus(Job.JobStatus.ACTIVE);
        
        jobService.createJob(job);
    }
}
