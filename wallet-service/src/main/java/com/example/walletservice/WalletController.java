package com.example.walletservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/wallet")
@CrossOrigin(origins = "*")
public class WalletController {

    @Autowired
    private WalletRepository repository;

    // 1. Get all wallets (For debugging)
    @GetMapping
    public List<StudentWallet> getAllWallets() {
        return repository.findAll();
    }

    // 2. Get Balance by Roll Number
    @GetMapping("/{rollNumber}")
    public StudentWallet getWallet(@PathVariable("rollNumber") String rollNumber) {
        String normalizedRoll = rollNumber.trim();
        System.out.println("💰 GET WALLET: rollNumber='" + normalizedRoll + "'");

        return repository.findByRollNumber(normalizedRoll)
                .orElseThrow(() -> {
                    System.out.println("❌ Student NOT FOUND in wallet DB: '" + normalizedRoll + "'");
                    return new RuntimeException("Student not found");
                });
    }

    // 3. Deduct Money
    @PostMapping("/deduct")
    public StudentWallet deductBalance(@RequestParam("rollNumber") String rollNumber,
            @RequestParam("amount") double amount) {
        StudentWallet student = repository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (student.getBalance() < amount) {
            throw new RuntimeException("Insufficient Funds!");
        }

        student.setBalance(student.getBalance() - amount);
        return repository.save(student);
    }

    // 4. Register
    @PostMapping("/register")
    public StudentWallet register(@RequestBody Map<String, String> payload) {
        String name = payload.get("studentName").trim();
        String roll = payload.get("rollNumber").trim();
        String pass = payload.get("password").trim();

        System.out.println("📝 WALLET REGISTER: rollNumber='" + roll + "', name='" + name + "'");

        if (repository.findByRollNumber(roll).isPresent()) {
            System.out.println("❌ Wallet already exists for: " + roll);
            throw new RuntimeException("Student already registered!");
        }

        StudentWallet newStudent = new StudentWallet(name, roll, 500.00, pass);
        repository.save(newStudent);
        System.out.println("✅ Wallet created in DB: " + roll);
        return newStudent;
    }

    // 5. Login
    @PostMapping("/login")
    public StudentWallet login(@RequestBody Map<String, String> payload) {
        String roll = payload.get("rollNumber").trim();
        String pass = payload.get("password").trim();

        System.out.println("🔑 WALLET LOGIN: rollNumber='" + roll + "'");

        StudentWallet student = repository.findByRollNumber(roll)
                .orElseThrow(() -> {
                    System.out.println("❌ Student NOT found in wallet DB");
                    return new RuntimeException("User not found");
                });

        if (student.getPassword() == null || !student.getPassword().equals(pass)) {
            System.out.println("❌ Password mismatch for: " + roll);
            throw new RuntimeException("Wrong Password");
        }

        System.out.println("✅ Wallet login SUCCESS: " + roll);
        return student;
    }

    // 6. Add Money (Top-up)
    @PostMapping("/add")
    public StudentWallet addMoney(@RequestBody Map<String, Object> payload) {
        String rollNumber = (String) payload.get("rollNumber");
        Double amount = Double.valueOf(payload.get("amount").toString());

        StudentWallet student = repository.findByRollNumber(rollNumber)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        student.setBalance(student.getBalance() + amount);
        return repository.save(student);
    }

    // ✅ 7. NEW: Verify Student Exists (For Password Reset)
    @PostMapping("/verify")
    public Map<String, Object> verifyStudent(@RequestBody Map<String, String> payload) {
        String rollNumber = payload.get("rollNumber");
        String studentName = payload.get("studentName");

        Map<String, Object> response = new HashMap<>();

        try {
            StudentWallet student = repository.findByRollNumber(rollNumber)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            // Verify name matches (case-insensitive)
            if (student.getStudentName().trim().equalsIgnoreCase(studentName.trim())) {
                response.put("verified", true);
                response.put("message", "Student verified successfully");
            } else {
                response.put("verified", false);
                response.put("message", "Name does not match our records");
            }
        } catch (Exception e) {
            response.put("verified", false);
            response.put("message", "Roll number not found");
        }

        return response;
    }

    // ✅ 8. NEW: Reset Password
    @PostMapping("/reset-password")
    public Map<String, Object> resetPassword(@RequestBody Map<String, String> payload) {
        String rollNumber = payload.get("rollNumber");
        String newPassword = payload.get("newPassword");

        Map<String, Object> response = new HashMap<>();

        try {
            StudentWallet student = repository.findByRollNumber(rollNumber)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            student.setPassword(newPassword);
            repository.save(student);

            response.put("success", true);
            response.put("message", "Password reset successful");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to reset password");
        }

        return response;
    }
}
