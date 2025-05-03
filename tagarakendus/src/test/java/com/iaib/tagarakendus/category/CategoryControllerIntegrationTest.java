package com.iaib.tagarakendus.category;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private UserEntity testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserEntity();
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("hashed");
        testUser.setName("Test User");
        userRepository.save(testUser);
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void createNewCategory_returnsCreatedCategoryExpense() throws Exception {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "expense", null, null, "test@example.com");

        mockMvc.perform(post("/api/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.categoryType").value("expense"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void createNewCategory_returnsCreatedCategorySaving() throws Exception {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "saving", null, null, "test@example.com");

        mockMvc.perform(post("/api/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.categoryType").value("saving"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void getDefaultCategoriesByTypeAndByAuthor_returnsCategoriesExpense() throws Exception {
        CategoryEntity defaultCategory = new CategoryEntity();
        defaultCategory.setName("Default Food");
        defaultCategory.setCategoryType("expense");
        defaultCategory.setAuthor(null);
        categoryRepository.save(defaultCategory);

        CategoryEntity userCategory = new CategoryEntity();
        userCategory.setName("My Food");
        userCategory.setCategoryType("expense");
        userCategory.setAuthor(testUser);
        categoryRepository.save(userCategory);

        mockMvc.perform(get("/api/category/expense"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(21)) // because there us default 19 expense categories
                .andExpect(jsonPath("$[0].categoryType").value("expense"));
    }

    @Test
    @WithMockUser(username = "test@example.com")
    void getDefaultCategoriesByTypeAndByAuthor_returnsCategoriesSaving() throws Exception {
        CategoryEntity defaultCategory = new CategoryEntity();
        defaultCategory.setName("Default Food");
        defaultCategory.setCategoryType("saving");
        defaultCategory.setAuthor(null);
        categoryRepository.save(defaultCategory);

        CategoryEntity userCategory = new CategoryEntity();
        userCategory.setName("My Food");
        userCategory.setCategoryType("saving");
        userCategory.setAuthor(testUser);
        categoryRepository.save(userCategory);

        mockMvc.perform(get("/api/category/saving"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(14)) // because there us default 12 expense categories
                .andExpect(jsonPath("$[0].categoryType").value("saving"));
    }
}
