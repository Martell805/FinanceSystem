package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Scanner;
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
import ru.vovandiya.financesystem.service.FinanceService;
import ru.vovandiya.financesystem.service.UserService;

@ExtendWith(MockitoExtension.class)
class AddTransactionActionTest {

  @Mock private FinanceService financeService;

  @Mock private UserService userService;

  @InjectMocks private AddTransactionAction addTransactionAction;

  private User testUser;
  private Category testCategory;
  private Transaction testTransaction;

  @BeforeEach
  void setUp() {
    testCategory =
        Category.builder()
            .id(UUID.randomUUID())
            .name("testCategory")
            .budget(1000)
            .transactions(List.of())
            .build();

    testUser = User.builder().name("testUser").categories(List.of(testCategory)).build();

    testTransaction =
        Transaction.builder().id(UUID.randomUUID()).category(testCategory).amount(-200).build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = addTransactionAction.getName();

    // Then
    assertEquals("Add transaction", result);
  }

  @Test
  void run_ValidIncomeTransaction_ShouldCreateTransaction() {
    // Given
    String input = "testCategory\n500\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    addTransactionAction = new AddTransactionAction(financeService, userService);
    setScannerField(new Scanner(inputStream));

    Transaction incomeTransaction =
        Transaction.builder().amount(500).category(testCategory).build();

    when(financeService.createTransaction("testCategory", 500)).thenReturn(incomeTransaction);

    // When
    addTransactionAction.run();

    // Then
    verify(financeService).createTransaction("testCategory", 500);
  }

  @Test
  void run_ValidExpenseTransaction_ShouldCreateTransactionAndCheckBudget() {
    // Given
    String input = "testCategory\n-200\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    addTransactionAction = new AddTransactionAction(financeService, userService);
    setScannerField(new Scanner(inputStream));

    when(financeService.createTransaction("testCategory", -200)).thenReturn(testTransaction);
    when(userService.getCurrentUser()).thenReturn(testUser);
    when(financeService.getOrCreateCategory("testCategory")).thenReturn(testCategory);

    // When
    addTransactionAction.run();

    // Then
    verify(financeService).createTransaction("testCategory", -200);
    verify(userService).getCurrentUser();
    verify(financeService).getOrCreateCategory("testCategory");
  }

  @Test
  void run_InvalidNumberFormat_ShouldPrintErrorMessage() {
    // Given
    String input = "testCategory\nnotANumber\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    addTransactionAction = new AddTransactionAction(financeService, userService);
    setScannerField(new Scanner(inputStream));

    // When
    addTransactionAction.run();

    // Then
    // Should catch NumberFormatException and print error message
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = AddTransactionAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(addTransactionAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
