package com.interviewforge.user;

import static com.interviewforge.user.UserDataExportDtos.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.interviewforge.questionbank.ResourceNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class UserDataExportService {
    private final UserAccountRepository accounts;
    private final JdbcTemplate jdbc;
    private final OwnedDataRegistry registry;
    private final ObjectMapper mapper;

    public UserDataExportService(UserAccountRepository accounts, JdbcTemplate jdbc,
            OwnedDataRegistry registry, ObjectMapper mapper) {
        this.accounts = accounts;
        this.jdbc = jdbc;
        this.registry = registry;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public UserDataExportResponse export(UUID userId) {
        UserAccount account = accounts.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Map<String, List<Object>> data = new LinkedHashMap<>();
        for (OwnedDataRegistry.OwnedDataTable table : registry.tables()) {
            if (!table.includedInExport()) continue;
            List<Object> rows = jdbc.query(table.exportSql(), (result, row) -> camelCase(mapper.readValue(
                    result.getString(1), Object.class)), userId);
            data.put(table.exportKey(), rows);
        }
        ExportAccount exportedAccount = new ExportAccount(account.getId(), account.getEmail(),
                account.getRole().name(), account.getCreatedAt());
        return new UserDataExportResponse(1, java.time.Instant.now(), exportedAccount, data);
    }

    private Object camelCase(Object value) {
        if (value instanceof Map<?, ?> source) {
            Map<String, Object> result = new LinkedHashMap<>();
            source.forEach((key, child) -> result.put(toCamelCase(String.valueOf(key)), camelCase(child)));
            return result;
        }
        if (value instanceof List<?> source) {
            List<Object> result = new ArrayList<>(source.size());
            source.forEach(item -> result.add(camelCase(item)));
            return result;
        }
        return value;
    }

    private String toCamelCase(String value) {
        StringBuilder result = new StringBuilder(value.length());
        boolean uppercaseNext = false;
        for (char character : value.toCharArray()) {
            if (character == '_') uppercaseNext = true;
            else if (uppercaseNext) { result.append(Character.toUpperCase(character)); uppercaseNext = false; }
            else result.append(character);
        }
        return result.toString();
    }
}
