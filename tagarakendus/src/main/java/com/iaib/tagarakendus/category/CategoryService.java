package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {
    private CategoryRepository categoryRepository;
    private CategoryMapper categoryMapper;
    private UserRepository userRepository;

    public List<CategoryDto> getAllCategories() {
        return categoryMapper.toDtoList(categoryRepository.findAll());
    }

    public List<CategoryDto> getAllCategoriesByAuthorId(Long authorId) {
        return categoryMapper.toDtoList(categoryRepository.findByAuthor(authorId));
    }

    public void createCategory(CategoryDto category) {
        if (category.name() == null || category.name().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }

        UserEntity author = userRepository.findById
                        (category.author().longValue()) // todo author e user has unique email, does it need id??? can be primary key
                .orElseThrow(() -> new IllegalArgumentException("Author not found"));

        CategoryEntity categoryEntity = categoryMapper.toEntity(category);
        categoryRepository.save(categoryEntity);

    }
}
