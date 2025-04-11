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

    @GetMapping("/category/default")
    public ResponseEntity<List<CategoryDto>> getDefaultCategories() {
        return new ResponseEntity<>(categoryService.getDefaultCategories(), HttpStatus.OK);
    }

    @GetMapping("/category/all")
    public ResponseEntity<List<CategoryDto>> getDefaultCategoriesAndByAuthor() {
        return new ResponseEntity<>(categoryService.getDefaultAndAuthorCategories(), HttpStatus.OK);
    }

    @GetMapping("/category/author")
    public ResponseEntity<List<CategoryDto>> getOnlyCategoriesByAuthorId() {
        return new ResponseEntity<>(categoryService.getOnlyCategoriesCreatedByAuthor(), HttpStatus.OK);
    }

    @PostMapping("/category")
    public ResponseEntity<CategoryDto> createNewCategory(@RequestBody CategoryDto category) {
        return new ResponseEntity<>(categoryService.createCategory(category), HttpStatus.CREATED);
    }
}
