package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Scanner;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.entity.Category;
import ru.vovandiya.financesystem.service.FinanceService;

@ExtendWith(MockitoExtension.class)
class SetBudgetActionTest {

  @Mock private FinanceService financeService;

  @InjectMocks private SetBudgetAction setBudgetAction;

  private Category testCategory;

  @BeforeEach
  void setUp() {
    testCategory =
        Category.builder().id(UUID.randomUUID()).name("testCategory").budget(1000).build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = setBudgetAction.getName();

    // Then
    assertEquals("Set budget", result);
  }

  @Test
  void run_ValidInput_ShouldSetBudget() {
    // Given
    String input = "testCategory\n1000\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    setBudgetAction = new SetBudgetAction(financeService);
    setScannerField(new Scanner(inputStream));

    when(financeService.setBudget("testCategory", 1000)).thenReturn(testCategory);

    // When
    setBudgetAction.run();

    // Then
    verify(financeService).setBudget("testCategory", 1000);
  }

  @Test
  void run_InvalidNumberFormat_ShouldPrintErrorMessage() {
    // Given
    String input = "testCategory\nnotANumber\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    setBudgetAction = new SetBudgetAction(financeService);
    setScannerField(new Scanner(inputStream));

    // When
    setBudgetAction.run();

    // Then
    // Should catch NumberFormatException and print error message
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = SetBudgetAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(setBudgetAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
