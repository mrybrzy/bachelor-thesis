package com.iaib.tagarakendus.category;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class CreateCategoryRequest {
    private String name;
    private String color;
    private String emoji;
    private Long author;
}
