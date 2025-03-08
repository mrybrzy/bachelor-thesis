package com.iaib.tagarakendus.category;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "\"category\"")
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;
    @Column(name = "name")
    private String name;
    @Column(name = "color")
    private String color;
    @Column(name = "emoji_unicode_representation")
    private String emojiUnicodeRepresentation;
    @Column(name = "author")
    private String author;
}

