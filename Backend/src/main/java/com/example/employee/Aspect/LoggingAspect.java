package com.example.employee.Aspect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger Logger= LoggerFactory.getLogger(LoggingAspect.class);
    @Before("execution(* com.example.employee.Service..*(..))")
public void logBefore() {
    Logger.info("Before service method execution");
}

@After("execution(* com.example.employee.Service..*(..))")
public void logAfter() {
    Logger.info("After service method execution");
}
    
    @Around("execution(* com.example.employee.Service..*(..))"    )
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable{
        String methodName=joinPoint.getSignature().toShortString();
        long startTime=System.nanoTime();
        Logger.info("Method execution started: {}",methodName);
        try{
            Object result=joinPoint.proceed();
            Logger.info("Method executed successfully : {}",methodName);
            return  result;
        }
        catch(Throwable exception){
            Logger.error("Exception occurred in method : {}",methodName , exception);
            throw exception;
        }
        finally{
            long endTime= System.nanoTime();
            long executionTime=(endTime-startTime)/1_000_000;
            Logger.info("Execution Time of {} : {} ms",methodName, executionTime);

        }



    }

    @AfterReturning( pointcut = "execution(* com.example.employee.Service..*(..))" ,
        returning = "result"
    )
    public void logAfterReturning(Object result){
        Logger.info("Service method executed successfully");
    }
    @AfterThrowing(
    pointcut = "execution(* com.example.employee.Service..*(..))",
    throwing = "exception"
)
public void logAfterThrowing(Throwable exception) {
    Logger.error("Service method failed: {}", exception.getMessage());
}
}
