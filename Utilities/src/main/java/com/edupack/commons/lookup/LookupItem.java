package com.edupack.commons.lookup;

import java.util.Map;

public record LookupItem(Long id, String label, String code, Map<String, Object> meta) {
    public LookupItem(Long id, String label, String code) {
        this(id, label, code, Map.of());
    }
}
