package com.edupack.procurement.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

public final class PageableSupport {

    private PageableSupport() {
    }

    public static Pageable build(int page, int size, String[] sort) {
        Sort sorting = Sort.by(Sort.Direction.ASC, "id");
        if (sort != null && sort.length > 0) {
            List<Sort.Order> orders = new ArrayList<>();
            if (sort.length == 1) {
                orders.add(new Sort.Order(Sort.Direction.ASC, sort[0]));
            } else {
                for (int i = 0; i + 1 < sort.length; i += 2) {
                    orders.add(new Sort.Order(Sort.Direction.fromString(sort[i + 1]), sort[i]));
                }
            }
            if (!orders.isEmpty()) {
                sorting = Sort.by(orders);
            }
        }
        return PageRequest.of(page, size, sorting);
    }
}
