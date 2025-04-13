package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {
    @Mapping(source = "author.email", target = "authorEmail")
    CategoryDto toDto(CategoryEntity categoryEntity);

    List<CategoryDto> toDtoList(List<CategoryEntity> categoryEntities);

    CategoryEntity toEntity(CategoryDto categoryDto);
}
