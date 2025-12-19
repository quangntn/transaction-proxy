package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

/**
 * Service này demonstrate cách ĐÚNG để sử dụng @Async và @Transactional
 *
 * GIẢI PHÁP: Tách riêng method async và method transactional
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceCorrect {

    private final UserRepository userRepository;
    private final UserTransactionalService transactionalService;

    /**
     * CÁCH ĐÚNG 1: Method async gọi đến method transactional riêng biệt
     */
    @Async
    public CompletableFuture<User> createUserWithProcessingCorrect(String username, String email, boolean shouldFail) {
        log.info("=== CORRECT: Thread [{}] - Bắt đầu async task", Thread.currentThread().getName());

        try {
            // Gọi method transactional từ service khác
            User user = transactionalService.createAndProcessUser(username, email, shouldFail);
            log.info("=== CORRECT: Thread [{}] - Hoàn thành thành công", Thread.currentThread().getName());
            return CompletableFuture.completedFuture(user);
        } catch (Exception e) {
            log.error("=== CORRECT: Exception caught - Transaction ROLLED BACK successfully!", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}

/**
 * Service riêng biệt chứa logic transactional
 */
@Service
@RequiredArgsConstructor
@Slf4j
class UserTransactionalService {

    private final UserRepository userRepository;

    /**
     * Method này chỉ có @Transactional, không có @Async
     * Transaction sẽ rollback đúng cách khi có exception
     */
    @Transactional
    public User createAndProcessUser(String username, String email, boolean shouldFail) {
        log.info("=== TRANSACTIONAL: Thread [{}] - Trong transaction", Thread.currentThread().getName());

        // Tạo user mới
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setProcessed(false);

        User savedUser = userRepository.save(user);
        log.info("=== TRANSACTIONAL: User saved with ID: {}", savedUser.getId());

        // Simulate processing
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Update user
        savedUser.setProcessed(true);
        userRepository.save(savedUser);
        log.info("=== TRANSACTIONAL: User processed: {}", savedUser.getId());

        // Nếu shouldFail = true, throw exception
        if (shouldFail) {
            log.error("=== TRANSACTIONAL: Throwing exception - Transaction WILL rollback!");
            throw new RuntimeException("Simulated failure - Transaction will rollback!");
        }

        return savedUser;
    }
}