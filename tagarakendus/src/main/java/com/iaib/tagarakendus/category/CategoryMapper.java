package com.iaib.tagarakendus.category;

import com.iaib.tagarakendus.category.CategoryDto;
import com.iaib.tagarakendus.category.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {
    CategoryDto toDto(CategoryEntity CategoryEntity);

    List<CategoryDto> toDtoList(List<CategoryEntity> CategoryEntities);

    CategoryEntity toEntity(CategoryDto CategoryDto);
}
