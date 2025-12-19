package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.UserService;
import com.example.demo.service.UserServiceCorrect;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Slf4j
public class TestController {
    
    private final UserService userServiceBroken;
    private final UserServiceCorrect userServiceCorrect;
    private final UserRepository userRepository;


    @PostMapping("/user")
    public ResponseEntity<User> testCreateOnly(@RequestParam(defaultValue = "broken_user") String username, @RequestParam(defaultValue = "broken@example.com") String email) {
        long countBefore = userRepository.count();
        log.info("Số user TRƯỚC khi test: {}", countBefore);
        User user = null;
        try {
            userServiceBroken.createUserOnly(
                username, email
            );
        } catch (Exception e) {
            log.error("Exception", e);
        }
        countBefore = userRepository.count();
        log.info("Số user SAU khi test: {}", countBefore);

        return ResponseEntity.ok(user);
    }

    @PostMapping("/update-user")
    public void testUpdateOnly(@RequestParam(defaultValue = "broken_user") String username,
        @RequestParam(defaultValue = "broken@example.com") String email, @RequestParam(defaultValue = "false") boolean isFlush,
        @RequestParam(defaultValue = "false") boolean isNative) {
        log.info("========================================");
        long countBefore = userRepository.count();
        log.info("Số user TRƯỚC khi test: {}", countBefore);
        try {
            userServiceBroken.updateUserOnly(
                username, email, isFlush, isNative
            );
        } catch (Exception e) {
            log.error("Exception", e);
        }

    }

//    @PostMapping("/native-update")
//    public void testNativeUpdateOnly(@RequestParam(defaultValue = "broken_user") String username, @RequestParam(defaultValue = "broken@example.com") String email, @RequestParam(defaultValue = "false") boolean isFlush) {
//        try {
//            userServiceBroken.updateUserOnly(
//                username, email, isFlush
//            );
//        } catch (Exception e) {
//            log.error("Exception", e);
//        }
//        log.error("Update success");
//    }
    /**
     * Lấy tất cả users
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    /**
     * Xóa tất cả users
     */
    @DeleteMapping("/users")
    public ResponseEntity<String> deleteAllUsers() {
        userRepository.deleteAll();
        return ResponseEntity.ok("All users deleted");
    }


    /**
     * Test cách SAI: @Async + @Transactional trên cùng method
     * Transaction sẽ KHÔNG rollback khi có exception
     */
//    @PostMapping("/broken")
//    public ResponseEntity<Map<String, Object>> testBroken(@RequestParam(defaultValue = "false") boolean shouldFail) {
//        log.info("========================================");
//        log.info("TEST BROKEN: Bắt đầu test cách SAI");
//        log.info("========================================");
//
//        long countBefore = userRepository.count();
//        log.info("Số user TRƯỚC khi test: {}", countBefore);
//
//        CompletableFuture<User> future = userServiceBroken.createUserWithProcessingBroken(
//            "broken_user",
//            "broken@example.com",
//            shouldFail
//        );
//
//        // Đợi async hoàn thành
//        try {
//            Thread.sleep(3000);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//
//        long countAfter = userRepository.count();
//        log.info("Số user SAU khi test: {}", countAfter);
//
//        Map<String, Object> result = new HashMap<>();
//        result.put("method", "BROKEN (@Async + @Transactional on same method)");
//        result.put("shouldFail", shouldFail);
//        result.put("userCountBefore", countBefore);
//        result.put("userCountAfter", countAfter);
//        result.put("userCreated", countAfter > countBefore);
//        result.put("explanation", shouldFail ?
//            "User vẫn được tạo mặc dù có exception! Transaction KHÔNG rollback!" :
//            "User được tạo thành công");
//
//        log.info("========================================");
//        log.info("KẾT QUẢ: {}", result);
//        log.info("========================================\n");
//
//        return ResponseEntity.ok(result);
//    }

//    @PostMapping("/users")
//    public ResponseEntity<Map<String, Object>> testCreate(@RequestParam(defaultValue = "false") boolean shouldFail) {
//        log.info("========================================");
//        log.info("TEST BROKEN: Bắt đầu test cách SAI");
//        log.info("========================================");
//
//        long countBefore = userRepository.count();
//        log.info("Số user TRƯỚC khi test: {}", countBefore);
//
//        try {
//            User user = userServiceBroken.createUser(
//                "broken_user",
//                "broken@example.com",
//                shouldFail
//            );
//        } catch (Exception e) {
//            log.error("Exception", e);
//        }
//
//        long countAfter = userRepository.count();
//        log.info("Số user SAU khi test: {}", countAfter);
//        Map<String, Object> result = new HashMap<>();
//        result.put("method", "BROKEN (@Async + @Transactional on same method)");
//        result.put("shouldFail", shouldFail);
//        result.put("userCountBefore", countBefore);
//        result.put("userCountAfter", countAfter);
//        result.put("userCreated", countAfter > countBefore);
//        result.put("explanation", shouldFail ?
//            "User vẫn được tạo mặc dù có exception! Transaction KHÔNG rollback!" :
//            "User được tạo thành công");
//
//        log.info("========================================");
//        log.info("KẾT QUẢ: {}", result);
//        log.info("========================================\n");
//
//        return ResponseEntity.ok(result);
//    }


    //    /**
//     * Test cách ĐÚNG: Tách riêng @Async và @Transactional
//     * Transaction sẽ rollback đúng cách khi có exception
//     */
//    @PostMapping("/correct")
//    public ResponseEntity<Map<String, Object>> testCorrect(@RequestParam(defaultValue = "false") boolean shouldFail) {
//        log.info("========================================");
//        log.info("TEST CORRECT: Bắt đầu test cách ĐÚNG");
//        log.info("========================================");
//
//        long countBefore = userRepository.count();
//        log.info("Số user TRƯỚC khi test: {}", countBefore);
//
//        CompletableFuture<User> future = userServiceCorrect.createUserWithProcessingCorrect(
//            "correct_user",
//            "correct@example.com",
//            shouldFail
//        );
//
//        // Đợi async hoàn thành
//        try {
//            Thread.sleep(3000);
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        }
//
//        long countAfter = userRepository.count();
//        log.info("Số user SAU khi test: {}", countAfter);
//
//        Map<String, Object> result = new HashMap<>();
//        result.put("method", "CORRECT (Separate @Async and @Transactional)");
//        result.put("shouldFail", shouldFail);
//        result.put("userCountBefore", countBefore);
//        result.put("userCountAfter", countAfter);
//        result.put("userCreated", countAfter > countBefore);
//        result.put("explanation", shouldFail ?
//            "User KHÔNG được tạo vì transaction đã rollback đúng cách!" :
//            "User được tạo thành công");
//
//        log.info("========================================");
//        log.info("KẾT QUẢ: {}", result);
//        log.info("========================================\n");
//
//        return ResponseEntity.ok(result);
//    }


}





