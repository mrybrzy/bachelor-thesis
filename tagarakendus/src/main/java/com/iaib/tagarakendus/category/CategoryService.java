package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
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
    private final UserRepository userRepository;

    public List<CategoryDto> getAllCategories() {
        return categoryMapper.toDtoList(categoryRepository.findAll());
    }

    public List<CategoryDto> getAllCategoriesByAuthorId(String authorId) {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor(authorId));
    }

    public void createCategory(CategoryDto category) {
        if (category.name() == null || category.name().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        CategoryEntity categoryEntity = categoryMapper.toEntity(category);
        categoryRepository.save(categoryEntity);
    }
}
