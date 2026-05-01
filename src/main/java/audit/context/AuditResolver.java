package audit.context;

import jakarta.annotation.Nullable;

public interface AuditResolver {

    @Nullable
    String resolveCurrentUser();

    @Nullable
    String resolveApplicationIdentifier();
}