package com.edupack.commons.lookup;

import java.util.List;

public record LookupPage(List<LookupItem> items, long total, int page, int size) {
    public static LookupPage empty(int page, int size) {
        return new LookupPage(List.of(), 0, page, size);
    }
}
