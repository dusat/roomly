package cz.dtkacik.backend.common.dto;

import java.util.List;

public record PageDto<T>(
        List<T> content,
        long totalElements,
        int number,   // 0-based
        int size
) {}
