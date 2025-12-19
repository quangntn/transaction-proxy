package com.example.demo.aspect;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
public class UserCreationAspect {

    @After("execution(* com.example.demo.service.UserService.updateUserOnly(..))")
    public void afterAdvice() {
        log.info("=== AOP @After: Executed BEFORE transaction commit/rollback");
    }

    @AfterThrowing(pointcut = "execution(* com.example.demo.service.UserService.updateUserOnly(..))", throwing = "ex")
    public void afterThrowingAdvice(Exception ex) {
        log.info("=== AOP @AfterThrowing: Method threw exception: {}", ex.getMessage());
    }
}