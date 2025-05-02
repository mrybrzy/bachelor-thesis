package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.exception.ApplicationException;
import com.iaib.tagarakendus.user.UserDto;
import com.iaib.tagarakendus.user.UserEntity;
import com.iaib.tagarakendus.user.UserMapper;
import com.iaib.tagarakendus.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @InjectMocks
    private CategoryService categoryService;

    @Mock
    private UserService mockUserService;

    @Mock
    private CategoryRepository mockCategoryRepository;

    @Mock
    private CategoryMapper mockCategoryMapper;

    @Mock
    private UserMapper mockUserMapper;

    private UserEntity userEntity;
    private UserDto authenticatedUser;
    private CategoryEntity categoryEntity;

    @BeforeEach
    void setUp() {
        userEntity = new UserEntity();
        userEntity.setEmail("test@example.com");
        userEntity.setPasswordHash("encodedPasswordHash");
        userEntity.setName("John");

        authenticatedUser = new UserDto(null, "test@example.com", "John", null);

        categoryEntity = new CategoryEntity();
        categoryEntity.setName("Food");
        categoryEntity.setAuthor(userEntity);
    }

    @Test
    void createCategory_successfulCreation_returnsCategoryDtoExpense() {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "expense", null, null, userEntity.getEmail());
        categoryEntity.setCategoryType("expense");

        when(mockUserService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(mockUserService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(mockUserMapper.toEntity(authenticatedUser)).thenReturn(userEntity);
        when(mockCategoryMapper.toEntity(categoryDto)).thenReturn(categoryEntity);
        when(mockCategoryRepository.save(categoryEntity)).thenReturn(categoryEntity);
        when(mockCategoryMapper.toDto(categoryEntity)).thenReturn(categoryDto);

        CategoryDto result = categoryService.createCategory(categoryDto);

        assertThat(result).isEqualTo(categoryDto);
    }

    @Test
    void createCategory_successfulCreation_returnsCategoryDtoSaving() {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "saving", null, null, userEntity.getEmail());
        categoryEntity.setCategoryType("saving");

        when(mockUserService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(mockUserService.getUserByEmail(authenticatedUser.email())).thenReturn(authenticatedUser);
        when(mockUserMapper.toEntity(authenticatedUser)).thenReturn(userEntity);
        when(mockCategoryMapper.toEntity(categoryDto)).thenReturn(categoryEntity);
        when(mockCategoryRepository.save(categoryEntity)).thenReturn(categoryEntity);
        when(mockCategoryMapper.toDto(categoryEntity)).thenReturn(categoryDto);

        CategoryDto result = categoryService.createCategory(categoryDto);

        assertThat(result).isEqualTo(categoryDto);
    }

    @Test
    void createCategory_missingName_throwsException() {
        CategoryDto categoryDto = new CategoryDto(null, null, "expense", null, null, userEntity.getEmail());

        assertThatThrownBy(() -> categoryService.createCategory(categoryDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("CATEGORY_NAME_REQUIRED");
    }


    @Test
    void createCategory_invalidType_throwsException() {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "invalid", null, null, userEntity.getEmail());

        assertThatThrownBy(() -> categoryService.createCategory(categoryDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("INVALID_CATEGORY_TYPE");
    }

    @Test
    void createCategory_invalidAuthorEmail_throwsException() {
        CategoryDto categoryDto = new CategoryDto(null, "Food", "saving", null, null, "invalidEmail");

        when(mockUserService.getAuthenticatedUser()).thenReturn(authenticatedUser);

        assertThatThrownBy(() -> categoryService.createCategory(categoryDto))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("INVALID_AUTHOR_EMAIL");
    }

    @Test
    void getDefaultCategories_returnsMappedDefaultCategoriesExpense() {
        String categoryType = "expense";
        List<CategoryEntity> defaultEntities = List.of(new CategoryEntity(), new CategoryEntity());
        List<CategoryDto> expectedDtos = List.of(
                new CategoryDto(null, "Food", categoryType, null, null, null),
                new CategoryDto(null, "Food", categoryType, null, null, null));

        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(null, categoryType))
                .thenReturn(defaultEntities);
        when(mockCategoryMapper.toDtoList(defaultEntities)).thenReturn(expectedDtos);

        List<CategoryDto> result = categoryService.getDefaultCategories(categoryType);

        assertThat(result).isEqualTo(expectedDtos);
    }

    @Test
    void getDefaultCategories_returnsMappedDefaultCategoriesSaving() {
        String categoryType = "saving";
        List<CategoryEntity> defaultEntities = List.of(new CategoryEntity(), new CategoryEntity());
        List<CategoryDto> expectedDtos = List.of(
                new CategoryDto(null, "Food", categoryType, null, null, null),
                new CategoryDto(null, "Food", categoryType, null, null, null));

        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(null, categoryType))
                .thenReturn(defaultEntities);
        when(mockCategoryMapper.toDtoList(defaultEntities)).thenReturn(expectedDtos);

        List<CategoryDto> result = categoryService.getDefaultCategories(categoryType);

        assertThat(result).isEqualTo(expectedDtos);
    }

    @Test
    void getOnlyCategoriesCreatedByAuthor_returnsMappedAuthorCategoriesExpense() {
        String categoryType = "expense";
        categoryEntity.setCategoryType(categoryType);

        List<CategoryEntity> authorEntities = List.of(categoryEntity);
        List<CategoryDto> expectedDtos = List.of(new CategoryDto(null, "Food", categoryType, null, null, authenticatedUser.email()));

        when(mockUserService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(authenticatedUser.userId(), categoryType))
                .thenReturn(authorEntities);
        when(mockCategoryMapper.toDtoList(authorEntities)).thenReturn(expectedDtos);

        List<CategoryDto> result = categoryService.getOnlyCategoriesCreatedByAuthor(categoryType);

        assertThat(result).isEqualTo(expectedDtos);
    }

    @Test
    void getOnlyCategoriesCreatedByAuthor_returnsMappedAuthorCategoriesSaving() {
        String categoryType = "saving";
        categoryEntity.setCategoryType(categoryType);

        List<CategoryEntity> authorEntities = List.of(categoryEntity);
        List<CategoryDto> expectedDtos = List.of(new CategoryDto(null, "Food", categoryType, null, null, authenticatedUser.email()));

        when(mockUserService.getAuthenticatedUser()).thenReturn(authenticatedUser);
        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(authenticatedUser.userId(), categoryType))
                .thenReturn(authorEntities);
        when(mockCategoryMapper.toDtoList(authorEntities)).thenReturn(expectedDtos);

        List<CategoryDto> result = categoryService.getOnlyCategoriesCreatedByAuthor(categoryType);

        assertThat(result).isEqualTo(expectedDtos);
    }

    @Test
    void getDefaultAndAuthorCategories_combinesBothListsExpense() {
        String categoryType = "expense";
        Long userId = 123L;

        UserDto userDto = new UserDto(userId, "test@example.com", "John", null);

        List<CategoryEntity> defaultEntities = List.of(new CategoryEntity());
        List<CategoryEntity> authorEntities = List.of(new CategoryEntity());

        List<CategoryDto> defaultDtos = List.of(new CategoryDto(null, "Default", categoryType, null, null, null));
        List<CategoryDto> authorDtos = List.of(new CategoryDto(null, "Author", categoryType, null, null, null));

        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(null, categoryType))
                .thenReturn(defaultEntities);
        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(userId, categoryType))
                .thenReturn(authorEntities);

        when(mockCategoryMapper.toDtoList(defaultEntities)).thenReturn(defaultDtos);
        when(mockCategoryMapper.toDtoList(authorEntities)).thenReturn(authorDtos);

        when(mockUserService.getAuthenticatedUser()).thenReturn(userDto);

        List<CategoryDto> result = categoryService.getDefaultAndAuthorCategories(categoryType);

        assertThat(result).containsExactlyElementsOf(List.of(defaultDtos.get(0), authorDtos.get(0)));
    }

    @Test
    void getDefaultAndAuthorCategories_combinesBothListsSaving() {
        String categoryType = "saving";
        Long userId = 123L;

        UserDto userDto = new UserDto(userId, "test@example.com", "John", null);

        List<CategoryEntity> defaultEntities = List.of(new CategoryEntity());
        List<CategoryEntity> authorEntities = List.of(new CategoryEntity());

        List<CategoryDto> defaultDtos = List.of(new CategoryDto(null, "Default", categoryType, null, null, null));
        List<CategoryDto> authorDtos = List.of(new CategoryDto(null, "Author", categoryType, null, null, null));

        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(null, categoryType))
                .thenReturn(defaultEntities);
        when(mockCategoryRepository.findByAuthor_UserIdAndCategoryType(userId, categoryType))
                .thenReturn(authorEntities);

        when(mockCategoryMapper.toDtoList(defaultEntities)).thenReturn(defaultDtos);
        when(mockCategoryMapper.toDtoList(authorEntities)).thenReturn(authorDtos);

        when(mockUserService.getAuthenticatedUser()).thenReturn(userDto);

        List<CategoryDto> result = categoryService.getDefaultAndAuthorCategories(categoryType);

        assertThat(result).containsExactlyElementsOf(List.of(defaultDtos.get(0), authorDtos.get(0)));
    }

    @Test
    void checkIfCategoryExists_whenCategoryExists_returnsTrue() {
        Long categoryId = 1L;

        when(mockCategoryRepository.existsById(categoryId)).thenReturn(true);

        boolean result = categoryService.checkIfCategoryExists(categoryId);

        assertThat(result).isTrue();
    }

    @Test
    void checkIfCategoryExists_whenCategoryDoesNotExist_returnsFalse() {
        Long categoryId = 2L;

        when(mockCategoryRepository.existsById(categoryId)).thenReturn(false);

        boolean result = categoryService.checkIfCategoryExists(categoryId);

        assertThat(result).isFalse();
    }

}
