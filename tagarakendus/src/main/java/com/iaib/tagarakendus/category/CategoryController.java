package com.iaib.tagarakendus.category;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class CategoryController {
    private CategoryService categoryService;
    @GetMapping("/category")
    public List<CategoryDto> getAllCategories(){
        return categoryService.getAllCategories();
    }
    @GetMapping("category/{author_id}")
    public List<CategoryDto> getAllCategoriesByAuthorId(@PathVariable("author_id") Long authorId) {
        return categoryService.getAllCategoriesByAuthorId(authorId);
    }

    @PostMapping("/category")
    public void createNewCategory(@RequestBody CategoryDto category) {
        categoryService.createCategory(category);
    }
}
