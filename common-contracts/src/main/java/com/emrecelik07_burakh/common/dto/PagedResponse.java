package com.emrecelik07_burakh.common.dto;

import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        int pageNo,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
}
