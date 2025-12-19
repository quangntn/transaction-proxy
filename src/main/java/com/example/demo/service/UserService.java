package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Service này demonstrate vấn đề khi đặt @Async và @Transactional 
 * trên cùng một method
 * 
 * VẤN ĐỀ: @Transactional sẽ KHÔNG hoạt động vì @Async được xử lý trước
 * và tạo proxy, khiến transaction không được quản lý đúng cách
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    


    @Transactional
    public void createUserOnly(String username, String email) {
        try {
            User savedUser = null;
            log.info("=== BROKEN: Thread [{}] ", Thread.currentThread().getName());

            // Tạo user mới
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setProcessed(false);

            savedUser = userRepository.save(user);
            log.info("=== BROKEN: User saved with ID: {}", savedUser.getId());

            // Update user
            savedUser.setProcessed(true);
            userRepository.save(savedUser);
            log.info("=== BROKEN: Thread [{}] - Hoàn thành", Thread.currentThread().getName());
        } catch (DataIntegrityViolationException e) {
            log.error("DataIntegrityViolationException", e);

        }
    }

    @PersistenceContext
    EntityManager entityManager;


    @Transactional
    public void updateUserOnly(String username, String email, boolean isFlush, boolean isNative) {
        try {
            User savedUser = null;
            log.info("=== BROKEN: Thread [{}] - Bắt đầu tạo user", Thread.currentThread().getName());



            if(isNative){
                int result = userRepository.updateUsernameByEmail(username, email);
                log.info("=== BROKEN: User saved with row success: {}", result);
            }else{
                User user = userRepository.findUserByEmail(email);
                user.setUsername(username);
                user.setProcessed(false);
                savedUser = userRepository.save(user);
                log.info("=== BROKEN: User saved with ID: {}", savedUser.getId());
                if(isFlush){
                    entityManager.flush();
                }
            }
            // Update user
            savedUser.setProcessed(true);
            userRepository.save(savedUser);
            log.info("=== BROKEN: Thread [{}] - Hoàn thành", Thread.currentThread().getName());
        } catch (DataIntegrityViolationException e) {
            log.error("DataIntegrityViolationException", e);

        } catch (Exception e){
            log.error("Exception", e);
        }
    }


    //    /**
//     * CÁCH SAI: Đặt cả @Async và @Transactional trên cùng method
//     * Transaction sẽ KHÔNG rollback khi có exception trong async thread
//     */
//    @Async
//    @Transactional
//    public CompletableFuture<User> createUserWithProcessingBroken(String username, String email, boolean shouldFail) {
//        log.info("=== BROKEN: Thread [{}] - Bắt đầu tạo user", Thread.currentThread().getName());
//
//        // Tạo user mới
//        User user = new User();
//        user.setUsername(username);
//        user.setEmail(email);
//        user.setProcessed(false);
//
//        User savedUser = userRepository.save(user);
//        log.info("=== BROKEN: User saved with ID: {}", savedUser.getId());
//
//        // Simulate processing
//        try {
//            Thread.sleep(1000);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//
//        // Update user
//        savedUser.setProcessed(true);
//        userRepository.save(savedUser);
//        log.info("=== BROKEN: User processed: {}", savedUser.getId());
//
//        // Nếu shouldFail = true, throw exception
//        if (shouldFail) {
//            log.error("=== BROKEN: Throwing exception - Transaction SHOULD rollback but WON'T!");
//            throw new RuntimeException("Simulated failure - Transaction won't rollback!");
//        }
//
//        log.info("=== BROKEN: Thread [{}] - Hoàn thành", Thread.currentThread().getName());
//        return CompletableFuture.completedFuture(savedUser);
//    }
//
//    @Transactional
//    public User createUser(String username, String email, boolean shouldFail) {
//        try {
//            User savedUser = null;
//            log.info("=== BROKEN: Thread [{}] - Bắt đầu tạo user", Thread.currentThread().getName());
//
//            // Tạo user mới
//            User user = new User();
//            user.setUsername(username);
//            user.setEmail(email);
//            user.setProcessed(false);
//
//            savedUser = userRepository.save(user);
//            log.info("=== BROKEN: User saved with ID: {}", savedUser.getId());
//
//            // Update user
//            savedUser.setProcessed(true);
//            userRepository.save(savedUser);
//            log.info("=== BROKEN: User processed: {}", savedUser.getId());
//
//            // Nếu shouldFail = true, throw exception
//            if (shouldFail) {
//                log.error("=== BROKEN: Throwing exception - Transaction SHOULD rollback but WON'T!");
//                throw new RuntimeException("Simulated failure - Transaction won't rollback!");
//            }
//
//            log.info("=== BROKEN: Thread [{}] - Hoàn thành", Thread.currentThread().getName());
//            return savedUser;
//        } catch (DataIntegrityViolationException e) {
//            log.error("DataIntegrityViolationException Servlet.service() for servlet [dispatcherServlet] in context with path [] threw exception [Request processing failed; nested exception is org.springframework.dao.DataIntegrityViolationException: could not execute statement; SQL [n/a]; constraint [ux_users_username]; nested exception is org.hibernate.exception.ConstraintViolationException: could not execute statement] with root cause");
//            log.error("DataIntegrityViolationException", e);
//            return new User();
//        }
//    }

}