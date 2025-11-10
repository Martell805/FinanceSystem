package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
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
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.service.FinanceService;

@ExtendWith(MockitoExtension.class)
class ChangeCategoryNameActionTest {

  @Mock private FinanceService financeService;

  @InjectMocks private ChangeCategoryNameAction changeCategoryNameAction;

  private Category testCategory;

  @BeforeEach
  void setUp() {
    testCategory = Category.builder().id(UUID.randomUUID()).name("newCategoryName").build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = changeCategoryNameAction.getName();

    // Then
    assertEquals("Change category name", result);
  }

  @Test
  void run_ValidInput_ShouldChangeCategoryName() {
    // Given
    String input = "oldCategory\nnewCategoryName\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    changeCategoryNameAction = new ChangeCategoryNameAction(financeService);

    // Use reflection to set scanner with test input
    setScannerField(new Scanner(inputStream));

    when(financeService.setNewName("oldCategory", "newCategoryName")).thenReturn(testCategory);

    // When
    changeCategoryNameAction.run();

    // Then
    verify(financeService).setNewName("oldCategory", "newCategoryName");
  }

  @Test
  void run_CategoryNotFound_ShouldPrintErrorMessage() {
    // Given
    String input = "nonexistentCategory\nnewName\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    changeCategoryNameAction = new ChangeCategoryNameAction(financeService);
    setScannerField(new Scanner(inputStream));

    doThrow(new CategoryNotFoundException())
        .when(financeService)
        .setNewName("nonexistentCategory", "newName");

    // When
    changeCategoryNameAction.run();

    // Then
    verify(financeService).setNewName("nonexistentCategory", "newName");
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = ChangeCategoryNameAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(changeCategoryNameAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
