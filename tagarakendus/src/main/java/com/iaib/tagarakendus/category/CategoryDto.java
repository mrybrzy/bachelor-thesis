package com.iaib.tagarakendus.category;


public record CategoryDto(
        Long categoryId,
        String name,
        String categoryType,
        String color,
        String emojiUnicodeRepresentation,
        String authorEmail
) {
}
