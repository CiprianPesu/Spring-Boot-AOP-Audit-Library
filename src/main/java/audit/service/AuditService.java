package audit.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import audit.model.AuditEvent;
import audit.repository.AuditEventRepository;

@Service
public class AuditService {

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional("auditTransactionManager")
    public void logAuditEvent(AuditEvent event) {
        repository.save(event);
    }
}
