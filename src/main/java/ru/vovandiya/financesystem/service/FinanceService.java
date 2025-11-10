package ru.vovandiya.financesystem.service;

import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.vovandiya.financesystem.entity.Category;
import ru.vovandiya.financesystem.entity.Transaction;
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.repository.CategoryRepository;
import ru.vovandiya.financesystem.repository.TransactionRepository;

@Service
@RequiredArgsConstructor
public class FinanceService {
  private final UserService userService;
  private final CategoryRepository categoryRepository;
  private final TransactionRepository transactionRepository;

  @Transactional
  public Transaction createTransaction(String categoryName, Integer amount) {
    var transaction =
        transactionRepository.save(
            Transaction.builder()
                .category(getOrCreateCategory(categoryName))
                .amount(amount)
                .build());
    userService.changeBalance(amount);
    return transaction;
  }

  @Transactional
  public Category setBudget(String categoryName, Integer amount) {
    var category = getOrCreateCategory(categoryName);
    category.setBudget(amount);
    categoryRepository.save(category);
    return category;
  }

  public Category setNewName(String categoryName, String newName) {
    var category = getCategory(categoryName);
    category.setName(newName);
    categoryRepository.save(category);
    return category;
  }

  public Category getOrCreateCategory(String categoryName) {
    var user = userService.getCurrentUser();

    var category = categoryRepository.findByNameAndUser(categoryName, user);

    return category.orElseGet(
        () -> categoryRepository.save(Category.builder().name(categoryName).user(user).build()));
  }

  public Category getCategory(String categoryName) {
    var user = userService.getCurrentUser();
    return categoryRepository
        .findByNameAndUser(categoryName, user)
        .orElseThrow(CategoryNotFoundException::new);
  }

  public Integer getFullIncome() {
    var user = userService.getCurrentUser();

    return user.getCategories().stream()
        .flatMap(category -> category.getTransactions().stream())
        .mapToInt(Transaction::getAmount)
        .filter(amount -> amount >= 0)
        .sum();
  }

  public List<Integer> getIncomeByCategory() {
    var user = userService.getCurrentUser();

    return user.getCategories().stream()
        .map(
            category ->
                category.getTransactions().stream()
                    .mapToInt(Transaction::getAmount)
                    .filter(amount -> amount >= 0)
                    .sum())
        .toList();
  }

  public Integer getFullExpense() {
    var user = userService.getCurrentUser();

    return user.getCategories().stream()
        .flatMap(category -> category.getTransactions().stream())
        .mapToInt(Transaction::getAmount)
        .filter(amount -> amount < 0)
        .sum();
  }

  public List<Integer> getExpenseByCategory() {
    var user = userService.getCurrentUser();

    return user.getCategories().stream()
        .map(
            category ->
                category.getTransactions().stream()
                    .mapToInt(Transaction::getAmount)
                    .filter(amount -> amount < 0)
                    .sum())
        .toList();
  }

  public Category deleteCategory(String categoryName) {
    var category = getCategory(categoryName);
    categoryRepository.delete(category);
    return category;
  }
}
