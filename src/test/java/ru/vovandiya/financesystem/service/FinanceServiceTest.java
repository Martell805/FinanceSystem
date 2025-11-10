package ru.vovandiya.financesystem.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.entity.Category;
import ru.vovandiya.financesystem.entity.Transaction;
import ru.vovandiya.financesystem.entity.User;
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.repository.CategoryRepository;
import ru.vovandiya.financesystem.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class FinanceServiceTest {

  @Mock private UserService userService;

  @Mock private CategoryRepository categoryRepository;

  @Mock private TransactionRepository transactionRepository;

  @InjectMocks private FinanceService financeService;

  private User testUser;
  private Category testCategory;
  private Transaction testTransaction;

  @BeforeEach
  void setUp() {
    testUser = User.builder().name("testUser").password("password").balance(1000).build();

    testCategory =
        Category.builder()
            .id(UUID.randomUUID())
            .name("testCategory")
            .user(testUser)
            .budget(500)
            .build();

    testTransaction =
        Transaction.builder().id(UUID.randomUUID()).category(testCategory).amount(100).build();
  }

  @Test
  void createTransaction_ValidInput_ShouldReturnTransaction() {
    // Given
    String categoryName = "testCategory";
    Integer amount = 100;

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(categoryName, testUser)).thenReturn(Optional.empty());
    when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);
    when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

    // When
    Transaction result = financeService.createTransaction(categoryName, amount);

    // Then
    assertNotNull(result);
    assertEquals(testTransaction, result);
    verify(transactionRepository).save(any(Transaction.class));
    verify(userService).changeBalance(amount);
  }

  @Test
  void setBudget_ValidInput_ShouldReturnCategory() {
    // Given
    String categoryName = "testCategory";
    Integer budgetAmount = 1000;

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(categoryName, testUser)).thenReturn(Optional.empty());
    when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

    // When
    Category result = financeService.setBudget(categoryName, budgetAmount);

    // Then
    assertNotNull(result);
    assertEquals(budgetAmount, result.getBudget());
    verify(categoryRepository, times(2)).save(any(Category.class));
  }

  @Test
  void setNewName_ValidInput_ShouldReturnUpdatedCategory() {
    // Given
    String oldName = "oldCategory";
    String newName = "newCategory";
    Category existingCategory =
        Category.builder().id(UUID.randomUUID()).name(oldName).user(testUser).build();

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(oldName, testUser))
        .thenReturn(Optional.of(existingCategory));
    when(categoryRepository.save(any(Category.class))).thenReturn(existingCategory);

    // When
    Category result = financeService.setNewName(oldName, newName);

    // Then
    assertNotNull(result);
    assertEquals(newName, result.getName());
    verify(categoryRepository).save(existingCategory);
  }

  @Test
  void setNewName_CategoryNotFound_ShouldThrowException() {
    // Given
    String categoryName = "nonexistent";
    String newName = "newName";

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(categoryName, testUser)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(
        CategoryNotFoundException.class, () -> financeService.setNewName(categoryName, newName));
  }

  @Test
  void getOrCreateCategory_ExistingCategory_ShouldReturnCategory() {
    // Given
    String categoryName = "existingCategory";

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(categoryName, testUser))
        .thenReturn(Optional.of(testCategory));

    // When
    Category result = financeService.getOrCreateCategory(categoryName);

    // Then
    assertNotNull(result);
    assertEquals(testCategory, result);
    verify(categoryRepository, times(0)).save(any(Category.class));
  }

  @Test
  void getOrCreateCategory_NewCategory_ShouldCreateAndReturnCategory() {
    // Given
    String categoryName = "newCategory";

    when(userService.getCurrentUser()).thenReturn(testUser);
    when(categoryRepository.findByNameAndUser(categoryName, testUser)).thenReturn(Optional.empty());
    when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

    // When
    Category result = financeService.getOrCreateCategory(categoryName);

    // Then
    assertNotNull(result);
    assertEquals(testCategory, result);
    verify(categoryRepository).save(any(Category.class));
  }

  @Test
  void getFullIncome_WithTransactions_ShouldReturnCorrectSum() {
    // Given
    Category category1 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category1")
            .user(testUser)
            .transactions(
                List.of(
                    Transaction.builder().amount(100).build(),
                    Transaction.builder().amount(200).build(),
                    Transaction.builder().amount(-50).build() // should be filtered out
                    ))
            .build();

    Category category2 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category2")
            .user(testUser)
            .transactions(List.of(Transaction.builder().amount(300).build()))
            .build();

    testUser.setCategories(List.of(category1, category2));

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    Integer result = financeService.getFullIncome();

    // Then
    assertEquals(600, result); // 100 + 200 + 300
  }

  @Test
  void getIncomeByCategory_WithTransactions_ShouldReturnCorrectList() {
    // Given
    Category category1 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category1")
            .user(testUser)
            .transactions(
                List.of(
                    Transaction.builder().amount(100).build(),
                    Transaction.builder().amount(200).build(),
                    Transaction.builder().amount(-50).build() // should be filtered out
                    ))
            .build();

    Category category2 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category2")
            .user(testUser)
            .transactions(List.of(Transaction.builder().amount(300).build()))
            .build();

    testUser.setCategories(List.of(category1, category2));

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    List<Integer> result = financeService.getIncomeByCategory();

    // Then
    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals(300, result.get(0)); // 100 + 200
    assertEquals(300, result.get(1));
  }

  @Test
  void getFullExpense_WithTransactions_ShouldReturnCorrectSum() {
    // Given
    Category category1 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category1")
            .user(testUser)
            .transactions(
                List.of(
                    Transaction.builder().amount(-100).build(),
                    Transaction.builder().amount(-200).build(),
                    Transaction.builder().amount(50).build() // should be filtered out
                    ))
            .build();

    Category category2 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category2")
            .user(testUser)
            .transactions(List.of(Transaction.builder().amount(-300).build()))
            .build();

    testUser.setCategories(List.of(category1, category2));

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    Integer result = financeService.getFullExpense();

    // Then
    assertEquals(-600, result); // -100 + -200 + -300
  }

  @Test
  void getExpenseByCategory_WithTransactions_ShouldReturnCorrectList() {
    // Given
    Category category1 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category1")
            .user(testUser)
            .transactions(
                List.of(
                    Transaction.builder().amount(-100).build(),
                    Transaction.builder().amount(-200).build(),
                    Transaction.builder().amount(50).build() // should be filtered out
                    ))
            .build();

    Category category2 =
        Category.builder()
            .id(UUID.randomUUID())
            .name("category2")
            .user(testUser)
            .transactions(List.of(Transaction.builder().amount(-300).build()))
            .build();

    testUser.setCategories(List.of(category1, category2));

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    List<Integer> result = financeService.getExpenseByCategory();

    // Then
    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals(-300, result.get(0)); // -100 + -200
    assertEquals(-300, result.get(1));
  }

  @Test
  void getFullIncome_NoTransactions_ShouldReturnZero() {
    // Given
    testUser.setCategories(List.of());

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    Integer result = financeService.getFullIncome();

    // Then
    assertEquals(0, result);
  }

  @Test
  void getFullExpense_NoTransactions_ShouldReturnZero() {
    // Given
    testUser.setCategories(List.of());

    when(userService.getCurrentUser()).thenReturn(testUser);

    // When
    Integer result = financeService.getFullExpense();

    // Then
    assertEquals(0, result);
  }
}
