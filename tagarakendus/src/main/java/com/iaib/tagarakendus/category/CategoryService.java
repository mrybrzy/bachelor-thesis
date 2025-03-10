package com.iaib.tagarakendus.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryDto> getAllCategories() {
        return categoryMapper.toDtoList(categoryRepository.findAll());
    }

    public List<CategoryDto> getAllCategoriesByAuthorId(String authorId) {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor(authorId));
    }

    public CategoryDto createCategory(CategoryDto category) {
        if (category.name() == null || category.name().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        CategoryEntity categoryEntity = categoryMapper.toEntity(category);
        CategoryEntity savedCategoryEntity = categoryRepository.save(categoryEntity);
        return categoryMapper.toDto(savedCategoryEntity);

    }

    public boolean checkIfCategoryExists(Long categoryId) {
        return categoryRepository.existsById(categoryId);
    }
}
