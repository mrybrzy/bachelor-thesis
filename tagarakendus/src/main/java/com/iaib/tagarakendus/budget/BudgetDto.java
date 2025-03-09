package com.iaib.tagarakendus.budget;

import java.time.LocalDateTime;

public record BudgetDto(
        String author,
        Long categoryId,
        Float estimate,
        LocalDateTime startDate,
        LocalDateTime endDAte
) {
}
