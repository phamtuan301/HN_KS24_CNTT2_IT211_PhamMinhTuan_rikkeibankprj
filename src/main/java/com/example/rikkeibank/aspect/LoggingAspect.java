package com.example.rikkeibank.aspect;
import com.example.rikkeibank.dto.request.TransferRequest;
import com.example.rikkeibank.dto.response.TransactionResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * =============================================================
 *  AOP AUDIT LOGGING  —  UC-04  (phần 40đ nâng cao)
 * =============================================================
 * @Aspect  : đánh dấu đây là lớp cắt ngang (cross-cutting concern)
 * @Component: để Spring quản lý bean
 *
 * TransactionServiceImpl KHÔNG biết gì về class này.
 * LoggingAspect bắt các sự kiện của Service từ bên ngoài —
 * đây là giá trị cốt lõi của AOP: tách biệt Audit Log
 * hoàn toàn khỏi business logic chuyển tiền.
 * =============================================================
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Pointcut: nhắm vào method transfer() trong TransactionServiceImpl
    private static final String TRANSFER_POINTCUT =
            "execution(* com.example.rikkeibank.service.impl.TransactionServiceImpl.transfer(..))";

    // -------  @Before: Log TRƯỚC KHI bắt đầu  -------

    @Before(TRANSFER_POINTCUT)
    public void logBeforeTransfer(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length >= 2 && args[0] instanceof TransferRequest request) {
            log.info("[AUDIT] === BAT DAU GIAO DICH | Time={} | User={} | From={} | To={} | Amount={}",
                    LocalDateTime.now().format(FMT),
                    args[1],
                    request.getFromAccountId(),
                    request.getToAccountId(),
                    request.getAmount());
        }
    }

    // -------  @AfterReturning: Log khi THANH CONG  -------
    // returning="result" binding return value cua method vao tham so result

    @AfterReturning(pointcut = TRANSFER_POINTCUT, returning = "result")
    public void logAfterTransferSuccess(JoinPoint joinPoint, Object result) {
        Object[] args  = joinPoint.getArgs();
        String username = args.length >= 2 ? String.valueOf(args[1]) : "unknown";

        if (result instanceof TransactionResponseDto txn) {
            // Format chuan SRS: [AUDIT] Account A transferred Amount to Account B
            log.info("[AUDIT] THANH CONG | MaGD={} | {} transferred {} VND from {} to {} | Time={}",
                    txn.getTransactionCode(),
                    username,
                    txn.getAmount(),
                    txn.getFromAccountNumber(),
                    txn.getToAccountNumber(),
                    LocalDateTime.now().format(FMT));
        }
    }

    // -------  @AfterThrowing: Log khi THAT BAI  -------
    // throwing="ex" binding exception bi nem ra vao tham so ex

    @AfterThrowing(pointcut = TRANSFER_POINTCUT, throwing = "ex")
    public void logAfterTransferFailed(JoinPoint joinPoint, Throwable ex) {
        Object[] args     = joinPoint.getArgs();
        String username   = args.length >= 2 ? String.valueOf(args[1]) : "unknown";
        String fromId     = "unknown";
        String amount     = "unknown";

        if (args.length >= 1 && args[0] instanceof TransferRequest req) {
            fromId = String.valueOf(req.getFromAccountId());
            amount = String.valueOf(req.getAmount());
        }

        log.error("[AUDIT-FAIL] THAT BAI | User={} | FromAccount={} | Amount={} | Error={}: {} | Time={}",
                username, fromId, amount,
                ex.getClass().getSimpleName(), ex.getMessage(),
                LocalDateTime.now().format(FMT));
    }
    /**
     * =============================================================
     * PERFORMANCE LOGGING
     * Ghi thời gian thực thi cho toàn bộ ServiceImpl
     * (AF1 - Advanced Function 1)
     * =============================================================
     */
    @Around("execution(* com.example.rikkeibank.service.impl.*.*(..))")
    public Object logExecutionTime(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        long startTime = System.currentTimeMillis();

        try {
            return joinPoint.proceed();
        } finally {

            long executionTime =
                    System.currentTimeMillis() - startTime;

            log.info(
                    "[PERFORMANCE] Method={} | ExecutionTime={} ms | Time={}",
                    joinPoint.getSignature().toShortString(),
                    executionTime,
                    LocalDateTime.now().format(FMT)
            );
        }
    }
}
