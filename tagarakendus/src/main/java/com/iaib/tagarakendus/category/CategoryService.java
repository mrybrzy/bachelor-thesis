package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserService;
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
    private final UserService userService;

    public List<CategoryDto> getDefaultCategories() {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor_UserId(null));
    }

    public List<CategoryDto> getOnlyCategoriesCreatedByAuthor() {
        UserDto user = userService.getAuthenticatedUser();
        return categoryMapper.toDtoList(categoryRepository.findByAuthor_UserId(user.userId()));
    }

    public List<CategoryDto> getDefaultAndAuthorCategories() {
        List<CategoryDto> defaultCategories = getDefaultCategories();
        List<CategoryDto> authorCategories = getOnlyCategoriesCreatedByAuthor();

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

