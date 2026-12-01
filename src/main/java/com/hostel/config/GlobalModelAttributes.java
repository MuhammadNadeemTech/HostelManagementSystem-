package com.hostel.config;

import com.hostel.entity.AppUser;
import com.hostel.repository.UserRepository;
import java.security.Principal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds the logged-in user's full name to EVERY page,
 * so the top bar can show "Welcome, Muhammad Aslam".
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final UserRepository userRepository;

    public GlobalModelAttributes(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(Principal principal) {
        if (principal == null) {
            return null;   // not logged in (login page)
        }
        return userRepository.findByUsername(principal.getName())
                .map(AppUser::getFullName)
                .orElse(principal.getName());
    }
}
