package audit.aspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import audit.annotation.Audit;
import audit.context.AuditResolver;
import audit.model.AuditEvent;
import audit.service.AuditService;
import tools.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.*;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;
    private final AuditResolver auditResolver;
    private final ObjectMapper objectMapper;

    public AuditAspect(AuditService auditService,
                       AuditResolver auditResolver,
                       ObjectMapper objectMapper) {
        this.auditService = auditService;
        this.auditResolver = auditResolver;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(auditAnnotation)")
    public Object audit(ProceedingJoinPoint jp, Audit auditAnnotation) throws Throwable {

        MethodSignature methodSig = (MethodSignature) jp.getSignature();
        String methodName = methodSig.getName();

        Map<String, Object> paramMap = captureParameters(jp);
        String paramsJson = objectMapper.writeValueAsString(sanitizeParams(paramMap));
        AuditEvent event = new AuditEvent();
        event.setTimestamp(LocalDateTime.now());
        event.setUserName(auditResolver.resolveCurrentUser());
        event.setAppIdentification(auditResolver.resolveApplicationIdentifier());
        event.setEventType(auditAnnotation.value().isBlank() ? "METHOD_EXECUTED" : auditAnnotation.value());
        event.setMethodName(methodName);
        event.setParameters(paramsJson);

        Object result;
        String httpStatus = "";
        String bodyJson = "";
        try {
            result = jp.proceed();

            if (result instanceof ResponseEntity<?> entity) {
                httpStatus = String.valueOf(entity.getStatusCode().value());

                Object body = entity.getBody();
                if (body != null) {
                    try {
                        bodyJson =  objectMapper.writeValueAsString(body);
                    } catch (Exception e) {
                        bodyJson =  "\"<serialization_error: " + e.getClass().getSimpleName() + ">\"";
                    }
                }
                else {
                    bodyJson = "\"empty body\"";
                }
            } else if (result != null) {
                bodyJson = objectMapper.writeValueAsString(result);
                httpStatus = "200";
            }

            event.setMethodResult(bodyJson);
            event.setMethodResultStatus(httpStatus);

            return result;
        } catch (Throwable t) {
            event.setMethodResult("FAILED TO IDENTIFY");
            throw t;
        } finally {
            auditService.logAuditEvent(event);
        }
    }

    private Map<String, Object> captureParameters(ProceedingJoinPoint jp) {
        Map<String, Object> params = new LinkedHashMap<>();

        CodeSignature codeSig = (CodeSignature) jp.getSignature();
        String[] paramNames = codeSig.getParameterNames();
        Object[] args = jp.getArgs();

        if (paramNames != null && paramNames.length > 0) {
            for (int i = 0; i < paramNames.length; i++) {
                String name = paramNames[i];
                Object value = args[i];
                params.put(name, value);
            }
        } else {
            for (int i = 0; i < args.length; i++) {
                params.put("arg" + i, args[i]);
            }
        }

        return params;
    }

    private Map<String, Object> sanitizeParams(Map<String, Object> params) {
        Map<String, Object> sanitized = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            Object value = entry.getValue();

            if (value instanceof MultipartFile file) {
                sanitized.put(entry.getKey(), Map.of(
                        "fileName", file.getOriginalFilename(),
                        "size", file.getSize(),
                        "contentType", file.getContentType()
                ));
            } else {
                sanitized.put(entry.getKey(), value);
            }
        }

        return sanitized;
    }
}