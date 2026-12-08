package com.jasondellapenna.capstone;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/signup")
    public String showSignupForm() {
        return "signup";
    }

    @PostMapping("/signup")
    public String registerUser(@RequestParam String username,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               Model model) {
        String cleanUsername = username.trim();

        if (cleanUsername.isEmpty() || password.length() < 8) {
            model.addAttribute("error", "Username is required and password must be at least 8 characters.");
            model.addAttribute("username", cleanUsername);
            return "signup";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("username", cleanUsername);
            return "signup";
        }

        if (userRepository.existsByUsername(cleanUsername)) {
            model.addAttribute("error", "That username is already taken.");
            model.addAttribute("username", cleanUsername);
            return "signup";
        }

        String encodedPassword = passwordEncoder.encode(password);
        User newUser = new User(cleanUsername, encodedPassword);
        userRepository.save(newUser);

        return "redirect:/login?registered";
    }
}