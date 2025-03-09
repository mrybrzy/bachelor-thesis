package com.iaib.tagarakendus.budget;

import com.iaib.tagarakendus.category.CategoryRepository;
import com.iaib.tagarakendus.category.CategoryService;
import com.iaib.tagarakendus.user.UserRepository;
import com.iaib.tagarakendus.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final BudgetMapper budgetMapper;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;
    private final CategoryService categoryService;

    public List<BudgetDto> getBudgetByAuthor(String author) {
        return budgetMapper.toDtoList(budgetRepository.findByAuthor(author));
    }


    public void createBudget(BudgetDto budgetDto) {
        //todo checl startdate before enddate
        if (!userService.checkIfUserExists(budgetDto.author())) {
            throw new RuntimeException(); //todo add exception that user doesnt exist
        }
        if (!categoryService.checkIfCategoryExists(budgetDto.categoryId())) {
            throw new RuntimeException(); //todo add exception that category doesnt exist
        }

        if (budgetDto.startDate().isAfter(budgetDto.endDAte())) {
            throw new RuntimeException(); // todo exception start and enddate are not valid
        }

        if (budgetDto.estimate() < 0) {
            throw new RuntimeException(); // todo estimate not valid
        }
        budgetRepository.save(budgetMapper.toEntity(budgetDto));
    }

}
