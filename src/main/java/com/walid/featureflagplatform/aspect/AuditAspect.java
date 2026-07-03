package com.walid.featureflagplatform.aspect;

import com.walid.featureflagplatform.entity.Audit;
import com.walid.featureflagplatform.entity.AuditAction;
import com.walid.featureflagplatform.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditRepository auditRepository;

    @Pointcut("execution(* com.walid.featureflagplatform.service.DomainService.create*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.DomainService.update*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.DomainService.delete*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.FeatureService.create*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.FeatureService.update*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.FeatureService.delete*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.FeatureService.toggle*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.StrategyService.create*(..)) || " +
              "execution(* com.walid.featureflagplatform.service.StrategyService.delete*(..))")
    public void auditMethods() {
    }

    @Around("auditMethods()")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        String methodName = joinPoint.getSignature().getName();
        String targetClass = joinPoint.getTarget().getClass().getSimpleName();
        String entityType = targetClass.replace("Service", "");
        AuditAction action = determineAction(methodName);

        if (action != null) {
            String entityId = extractEntityId(result, joinPoint.getArgs(), methodName);
            Audit entry = new Audit();
            entry.setTimestamp(LocalDateTime.now());
            entry.setAction(action);
            entry.setEntityType(entityType);
            entry.setEntityId(entityId);
            entry.setWho("system");
            auditRepository.save(entry);
        }

        return result;
    }

    private AuditAction determineAction(String methodName) {
        if (methodName.startsWith("create")) return AuditAction.CREATE;
        if (methodName.startsWith("update") || methodName.startsWith("toggle")) return AuditAction.UPDATE;
        if (methodName.startsWith("delete")) return AuditAction.DELETE;
        return null;
    }

    private String extractEntityId(Object result, Object[] args, String methodName) {
        if (methodName.startsWith("delete")) {
            if (args.length > 0 && args[0] != null) {
                return String.valueOf(args[0]);
            }
            return "unknown";
        }
        if (result != null) {
            try {
                Method getId = result.getClass().getMethod("getId");
                Object id = getId.invoke(result);
                return String.valueOf(id);
            } catch (Exception e) {
                return "unknown";
            }
        }
        return "unknown";
    }
}
