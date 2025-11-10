package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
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
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.service.FinanceService;

@ExtendWith(MockitoExtension.class)
class ShowCategoryReportActionTest {

  @Mock private FinanceService financeService;

  @InjectMocks private ShowCategoryReportAction showCategoryReportAction;

  private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

  @BeforeEach
  void setUp() {
    Transaction testIncomeTransaction =
        Transaction.builder().id(UUID.randomUUID()).amount(1000).build();

    Transaction testExpenseTransaction =
        Transaction.builder().id(UUID.randomUUID()).amount(-500).build();

    Category testCategory =
        Category.builder()
            .id(UUID.randomUUID())
            .name("testCategory")
            .budget(1000)
            .transactions(List.of(testIncomeTransaction, testExpenseTransaction))
            .build();

    System.setOut(new PrintStream(outputStream));
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = showCategoryReportAction.getName();

    // Then
    assertEquals("Show category report", result);
  }

  @Test
  void run_CategoryWithNoTransactions_ShouldDisplayNoDataMessage() {
    // Given
    String input = "emptyCategory\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    showCategoryReportAction = new ShowCategoryReportAction(financeService);
    setScannerField(new Scanner(inputStream));

    Category emptyCategory =
        Category.builder()
            .id(UUID.randomUUID())
            .name("emptyCategory")
            .budget(1000)
            .transactions(List.of())
            .build();

    when(financeService.getCategory("emptyCategory")).thenReturn(emptyCategory);

    // When
    showCategoryReportAction.run();

    // Then
    verify(financeService).getCategory("emptyCategory");

    String output = outputStream.toString();
    assertTrue(output.contains("Income: 0"));
    assertTrue(output.contains("Expense: 0"));
    assertTrue(output.contains("Budget: 1000"));
    assertTrue(output.contains("Remains: 1000"));
    assertTrue(output.contains("All transactions:"));
    assertTrue(output.contains("No data"));
  }

  @Test
  void run_CategoryNotFound_ShouldDisplayErrorMessage() {
    // Given
    String input = "nonexistentCategory\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    showCategoryReportAction = new ShowCategoryReportAction(financeService);
    setScannerField(new Scanner(inputStream));

    doThrow(new CategoryNotFoundException())
        .when(financeService)
        .getCategory("nonexistentCategory");

    // When
    showCategoryReportAction.run();

    // Then
    verify(financeService).getCategory("nonexistentCategory");

    String output = outputStream.toString();
    assertTrue(output.contains("There is no category with name nonexistentCategory!"));
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = ShowCategoryReportAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(showCategoryReportAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
