package com.iaib.tagarakendus.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryDto> getDefaultCategories() {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor(null));
    }

    public List<CategoryDto> getAllCategoriesByAuthorId(String authorEmail) {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor(authorEmail));
    }

    public List<CategoryDto> getDefaultAndAuthorCategories(String author) {
        List<CategoryDto> defaultCategories = getDefaultCategories();
        List<CategoryDto> authorCategories = getAllCategoriesByAuthorId(author);

        List<CategoryDto> combinedCategories = new ArrayList<>(defaultCategories);
        combinedCategories.addAll(authorCategories);

        return combinedCategories;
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

