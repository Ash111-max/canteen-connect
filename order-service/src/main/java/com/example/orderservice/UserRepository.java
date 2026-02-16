package com.example.orderservice;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
    User findByRollNumber(String rollNumber);
}
