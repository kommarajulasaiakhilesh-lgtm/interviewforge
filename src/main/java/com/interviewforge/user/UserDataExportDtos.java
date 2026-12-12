package com.interviewforge.user;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class UserDataExportDtos {
    private UserDataExportDtos() { }

    public record UserDataExportResponse(int schemaVersion, Instant exportedAt,
            ExportAccount account, Map<String, List<Object>> data) { }

    public record ExportAccount(UUID id, String email, String role, Instant createdAt) { }
}
