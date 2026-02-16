package com.example.orderservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.orderservice.UserRepository;
import com.example.orderservice.User;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import java.util.HashMap;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String WALLET_SERVICE = "http://WALLET-SERVICE";

    @PostMapping("/login")
    public String login(@RequestParam("rollNumber") String rollNumber,
            @RequestParam("password") String password,
            HttpSession session) {
        // Normalize input
        String normalizedRoll = rollNumber.trim();
        String normalizedPass = password.trim();

        System.out.println("🔑 LOGIN ATTEMPT: rollNumber='" + normalizedRoll + "', Session ID=" + session.getId());

        User user = userRepository.findByRollNumber(normalizedRoll);
        if (user != null) {
            System.out.println("✅ User found in DB: " + user.getRollNumber());
            if (user.getPassword().equals(normalizedPass)) {
                session.setAttribute("user", user.getRollNumber());
                System.out.println("✅ Login SUCCESS - Session set for: " + user.getRollNumber() + ", Session ID="
                        + session.getId());
                return "redirect:/home";
            } else {
                System.out.println("❌ Password mismatch");
            }
        } else {
            System.out.println("❌ User NOT found in DB");
        }
        return "redirect:/login?error";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam("rollNumber") String rollNumber,
            @RequestParam("name") String name,
            @RequestParam("password") String password) {
        // Normalize all inputs
        String normalizedRoll = rollNumber.trim();
        String normalizedName = name.trim();
        String normalizedPass = password.trim();

        System.out.println("📝 SIGNUP ATTEMPT: rollNumber='" + normalizedRoll + "', name='" + normalizedName + "'");

        if (userRepository.findByRollNumber(normalizedRoll) != null) {
            System.out.println("❌ User already exists in DB");
            return "redirect:/signup?error=exists";
        }

        User newUser = new User();
        newUser.setRollNumber(normalizedRoll);
        newUser.setName(normalizedName);
        newUser.setPassword(normalizedPass);
        userRepository.save(newUser);
        System.out.println("✅ User saved to DB: " + normalizedRoll);

        // Call Wallet Service to create a wallet
        try {
            String walletUrl = WALLET_SERVICE + "/wallet/register";
            Map<String, String> walletPayload = new HashMap<>();
            walletPayload.put("studentName", normalizedName);
            walletPayload.put("rollNumber", normalizedRoll);
            walletPayload.put("password", normalizedPass);

            restTemplate.postForObject(walletUrl, walletPayload, Object.class);
            System.out.println("✅ Wallet created for: " + normalizedRoll);
        } catch (Exception e) {
            System.err.println("❌ Failed to create wallet: " + e.getMessage());
            e.printStackTrace();
            // Optionally rollback user creation or show error
        }

        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
