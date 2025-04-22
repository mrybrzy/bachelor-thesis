package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserMapper;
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
    private final UserMapper userMapper;

    public List<CategoryDto> getDefaultCategories(String categoryType) {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor_UserIdAndCategoryType(null, categoryType));
    }

    public List<CategoryDto> getOnlyCategoriesCreatedByAuthor(String categoryType) {
        UserDto user = userService.getAuthenticatedUser();
        return categoryMapper.toDtoList(categoryRepository.findByAuthor_UserIdAndCategoryType(user.userId(), categoryType));
    }

    public List<CategoryDto> getDefaultAndAuthorCategories(String categoryType) {
        List<CategoryDto> defaultCategories = getDefaultCategories(categoryType);
        List<CategoryDto> authorCategories = getOnlyCategoriesCreatedByAuthor(categoryType);

        List<CategoryDto> combinedCategories = new ArrayList<>(defaultCategories);
        combinedCategories.addAll(authorCategories);

        return combinedCategories;
    }

    public CategoryDto createCategory(CategoryDto category) {
        if (category.name() == null || category.name().isEmpty()) {
            throw new ApplicationException("CATEGORY_NAME_REQUIRED");
        }
        if (!List.of("expense", "saving").contains(category.categoryType())) {
            throw new ApplicationException("INVALID_CATEGORY_TYPE");
        }
        if (!userService.getAuthenticatedUser().email().equals(category.authorEmail())) {
            throw new ApplicationException("INVALID_AUTHOR_EMAIL");
        }
        CategoryEntity categoryEntity = categoryMapper.toEntity(category);
        categoryEntity.setAuthor(userMapper.toEntity(userService.getUserByEmail(category.authorEmail())));
        CategoryEntity savedCategoryEntity = categoryRepository.save(categoryEntity);
        return categoryMapper.toDto(savedCategoryEntity);

    }

    public boolean checkIfCategoryExists(Long categoryId) {
        return categoryRepository.existsById(categoryId);
    }
}

