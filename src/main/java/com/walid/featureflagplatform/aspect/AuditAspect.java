package com.walid.featureflagplatform.aspect;

import com.walid.featureflagplatform.annotation.Action;
import com.walid.featureflagplatform.annotation.AuditLogAnnotation;
import com.walid.featureflagplatform.entity.AuditLog;
import com.walid.featureflagplatform.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditRepository auditRepository;

    @Around("@annotation(auditLogAnnotation)")
    public Object logAudit(ProceedingJoinPoint joinPoint, AuditLogAnnotation auditLogAnnotation) throws Throwable {
        LocalDateTime timestamp = LocalDateTime.now();

        Object result = joinPoint.proceed();

        Long entityId = extractEntityId(result, joinPoint.getArgs(), auditLogAnnotation.action());
        AuditLog log = new AuditLog();
        log.setTimestamp(timestamp);
        log.setAction(auditLogAnnotation.action().name());
        log.setEntityType(auditLogAnnotation.entityType().name());
        log.setEntityId(entityId);
        log.setPerformedBy("system");
        auditRepository.save(log);

        return result;
    }

    private Long extractEntityId(Object result, Object[] args, Action action) {
        if (action == Action.DELETE) {
            for (Object arg : args) {
                if (arg instanceof Long id) return id;
                if (arg instanceof Integer i) return i.longValue();
            }
            return 0L;
        }

        if (result != null) {
            try {
                Method getId = result.getClass().getMethod("getId");
                Object id = getId.invoke(result);
                if (id instanceof Long l) return l;
                if (id instanceof Integer i) return i.longValue();
            } catch (Exception ignored) {
            }
        }

        return 0L;
    }
}
