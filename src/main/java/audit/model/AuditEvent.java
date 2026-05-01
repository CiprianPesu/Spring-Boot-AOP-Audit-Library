package audit.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_events", indexes = {
        @Index(name = "idx_audit_timestamp", columnList = "timestamp"),
        @Index(name = "idx_audit_user", columnList = "userName"),
        @Index(name = "idx_audit_event_type", columnList = "eventType"),
        @Index(name = "idx_audit_method_name", columnList = "methodName"),
        @Index(name = "idx_audit_app_identification", columnList = "appIdentification")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private String userName;
    private String appIdentification;
    private String eventType;
    private String methodName;

    @Column(columnDefinition = "TEXT")
    private String methodResult;
    private String methodResultStatus;

    @Column(columnDefinition = "TEXT")
    private String parameters;

}