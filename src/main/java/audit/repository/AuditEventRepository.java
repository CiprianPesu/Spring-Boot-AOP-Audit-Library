package audit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import audit.model.AuditEvent;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {
}