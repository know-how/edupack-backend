package com.edupack.commons.lookup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Small helper for consistent in-memory paged, searchable lookup responses. */
public final class LookupSupport {
    private LookupSupport() {}

    public static LookupPage page(Collection<LookupItem> source, String search, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size <= 0 ? 20 : size, 200));
        String q = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        List<LookupItem> filtered = new ArrayList<>();
        if (source != null) {
            for (LookupItem item : source) {
                if (item == null) continue;
                if (q.isEmpty() || contains(item.label(), q) || contains(item.code(), q)) {
                    filtered.add(item);
                }
            }
        }
        filtered.sort(Comparator.comparing(i -> i.label() == null ? "" : i.label().toLowerCase(Locale.ROOT)));
        long total = filtered.size();
        int from = Math.min(filtered.size(), safePage * safeSize);
        int to = Math.min(filtered.size(), from + safeSize);
        return new LookupPage(new ArrayList<>(filtered.subList(from, to)), total, safePage, safeSize);
    }

    public static <T> LookupItem item(T entity, Long id, String label, String code, Function<T, java.util.Map<String, Object>> meta) {
        return new LookupItem(id, label, code, meta == null ? java.util.Map.of() : meta.apply(entity));
    }

    private static boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }
}
