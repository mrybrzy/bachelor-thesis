package com.iaib.tagarakendus.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/category")
    public List<CategoryDto> getAllCategories() {
        return categoryService.getAllCategories();
    }

    @GetMapping("category/{author}")
    public List<CategoryDto> getAllCategoriesByAuthorId(@PathVariable("author") String authorId) {
        return categoryService.getAllCategoriesByAuthorId(authorId);
    }

    @PostMapping("/category")
    public CategoryDto createNewCategory(@RequestBody CategoryDto category) {
        return categoryService.createCategory(category);
    }
}
