package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.user.UserEntity;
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
    @Column(name = "category_type")
    private String categoryType;
    @Column(name = "color")
    private String color;
    @Column(name = "emoji_unicode_representation")
    private String emojiUnicodeRepresentation;
    @ManyToOne
    @JoinColumn(name = "author_id")
    private UserEntity author;
}

