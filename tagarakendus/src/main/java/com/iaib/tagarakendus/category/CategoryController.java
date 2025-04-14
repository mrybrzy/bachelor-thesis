package com.iaib.tagarakendus.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Slf4j
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/category/{category-type}")
    public ResponseEntity<List<CategoryDto>> getDefaultCategoriesByTypeAndByAuthor(@PathVariable("category-type") String categoryType) {
        return new ResponseEntity<>(categoryService.getDefaultAndAuthorCategories(categoryType), HttpStatus.OK);
    }

    @PostMapping("/category")
    public ResponseEntity<CategoryDto> createNewCategory(@RequestBody CategoryDto category) {
        log.info("category: {}", category);
        return new ResponseEntity<>(categoryService.createCategory(category), HttpStatus.CREATED);
    }
}
