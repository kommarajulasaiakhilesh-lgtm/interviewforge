package com.interviewforge.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

class OwnedDataRegistryTest {
    private final OwnedDataRegistry registry = new OwnedDataRegistry();

    @Test
    void registryHasUniqueTablesAndEveryOwnedTableHasAnExplicitDisposition() {
        assertEquals(registry.tables().size(),
                new HashSet<>(registry.tables().stream().map(OwnedDataRegistry.OwnedDataTable::tableName).toList()).size());
        assertTrue(registry.tables().stream().allMatch(table -> table.includedInExport()
                ? table.exportSql() != null && table.exportExclusionReason() == null
                : table.exportSql() == null && table.exportExclusionReason() != null));
        assertFalse(registry.tables().stream().filter(table -> table.tableName().equals("auth_sessions"))
                .findFirst().orElseThrow().includedInExport());
    }
}
