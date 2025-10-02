package com.jobportal.controller;

import com.jobportal.model.User;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    
    @Autowired
    private UserService userService;
    
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            return userService.findByUsername(auth.getName()).orElse(null);
        }
        return null;
    }
    
    @GetMapping
    public String profile(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", currentUser);
        model.addAttribute("pageTitle", "My Profile");
        
        return "profile/view";
    }
    
    @GetMapping("/edit")
    public String editProfile(Model model) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Create a copy of the user for editing to avoid modifying the original
        User userForEdit = new User();
        userForEdit.setId(currentUser.getId());
        userForEdit.setUsername(currentUser.getUsername());
        userForEdit.setEmail(currentUser.getEmail());
        userForEdit.setFirstName(currentUser.getFirstName());
        userForEdit.setLastName(currentUser.getLastName());
        userForEdit.setPhoneNumber(currentUser.getPhoneNumber());
        userForEdit.setAddress(currentUser.getAddress());
        userForEdit.setRole(currentUser.getRole());
        
        if (currentUser.isWorker()) {
            userForEdit.setSkills(currentUser.getSkills());
            userForEdit.setExperience(currentUser.getExperience());
        } else if (currentUser.isEmployer()) {
            userForEdit.setCompanyName(currentUser.getCompanyName());
            userForEdit.setCompanyDescription(currentUser.getCompanyDescription());
        }
        
        model.addAttribute("user", userForEdit);
        model.addAttribute("pageTitle", "Edit Profile");
        
        return "profile/edit";
    }
    
    @PostMapping("/edit")
    public String updateProfile(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // Validate that username hasn't changed or if it has, it's not taken by someone else
        if (!currentUser.getUsername().equals(user.getUsername()) && 
            userService.existsByUsername(user.getUsername())) {
            result.rejectValue("username", "error.user", "Username is already taken!");
        }
        
        // Validate that email hasn't changed or if it has, it's not taken by someone else
        if (!currentUser.getEmail().equals(user.getEmail()) && 
            userService.existsByEmail(user.getEmail())) {
            result.rejectValue("email", "error.user", "Email is already registered!");
        }
        
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Profile");
            return "profile/edit";
        }
        
        try {
            // Update the current user with the new information
            userService.updateUserProfile(currentUser, user);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to update profile. Please try again.");
            model.addAttribute("pageTitle", "Edit Profile");
            return "profile/edit";
        }
    }
}
