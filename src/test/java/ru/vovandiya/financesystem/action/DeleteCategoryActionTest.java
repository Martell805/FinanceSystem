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
class DeleteCategoryActionTest {

  @Mock private FinanceService financeService;

  @InjectMocks private DeleteCategoryAction deleteCategoryAction;

  private Category testCategory;
  private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

  @BeforeEach
  void setUp() {
    testCategory = Category.builder().id(UUID.randomUUID()).name("testCategory").build();

    System.setOut(new PrintStream(outputStream));
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = deleteCategoryAction.getName();

    // Then
    assertEquals("Delete category", result);
  }

  @Test
  void run_ValidCategory_ShouldDeleteCategorySuccessfully() {
    // Given
    String input = "testCategory\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    setScannerField(new Scanner(inputStream));

    when(financeService.deleteCategory("testCategory")).thenReturn(testCategory);

    // When
    deleteCategoryAction.run();

    // Then
    verify(financeService).deleteCategory("testCategory");

    String output = outputStream.toString();
    assertTrue(output.contains("Successfully deleted testCategory"));
  }

  @Test
  void run_CategoryNotFound_ShouldDisplayErrorMessage() {
    // Given
    String input = "nonexistentCategory\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    setScannerField(new Scanner(inputStream));

    doThrow(new CategoryNotFoundException())
        .when(financeService)
        .deleteCategory("nonexistentCategory");

    // When
    deleteCategoryAction.run();

    // Then
    verify(financeService).deleteCategory("nonexistentCategory");

    String output = outputStream.toString();
    assertTrue(output.contains("There is no category with name nonexistentCategory!"));
  }

  @Test
  void run_EmptyCategoryName_ShouldDisplayErrorMessage() {
    // Given
    String input = "\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    setScannerField(new Scanner(inputStream));

    doThrow(new CategoryNotFoundException()).when(financeService).deleteCategory("");

    // When
    deleteCategoryAction.run();

    // Then
    verify(financeService).deleteCategory("");

    String output = outputStream.toString();
    assertTrue(output.contains("There is no category with name !"));
  }

  @Test
  void run_CategoryWithSpaces_ShouldTrimAndProcess() {
    // Given
    String input = "  testCategory  \n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    setScannerField(new Scanner(inputStream));

    when(financeService.deleteCategory("  testCategory  ")).thenReturn(testCategory);

    // When
    deleteCategoryAction.run();

    // Then
    verify(financeService).deleteCategory("  testCategory  ");

    String output = outputStream.toString();
    assertTrue(output.contains("Successfully deleted testCategory"));
  }

  @Test
  void run_MultipleDeletions_ShouldWorkCorrectly() {
    // Given
    String input = "category1\ncategory2\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    Scanner scanner = new Scanner(inputStream);
    setScannerField(scanner);

    Category category1 = Category.builder().name("category1").build();
    Category category2 = Category.builder().name("category2").build();

    when(financeService.deleteCategory("category1")).thenReturn(category1);
    when(financeService.deleteCategory("category2")).thenReturn(category2);

    // When - first deletion
    deleteCategoryAction.run();
    String output1 = outputStream.toString();

    // Reset output for second deletion
    outputStream.reset();

    // Simulate second call with same scanner
    deleteCategoryAction.run();
    String output2 = outputStream.toString();

    // Then
    verify(financeService).deleteCategory("category1");
    verify(financeService).deleteCategory("category2");

    assertTrue(output1.contains("Successfully deleted category1"));
    assertTrue(output2.contains("Successfully deleted category2"));
  }

  @Test
  void run_CaseSensitiveCategory_ShouldHandleCorrectly() {
    // Given
    String input = "Food\nFOOD\nfood\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    deleteCategoryAction = new DeleteCategoryAction(financeService);
    setScannerField(new Scanner(inputStream));

    Category foodCategory = Category.builder().name("Food").build();

    when(financeService.deleteCategory("Food")).thenReturn(foodCategory);
    when(financeService.deleteCategory("FOOD")).thenThrow(new CategoryNotFoundException());
    when(financeService.deleteCategory("food")).thenThrow(new CategoryNotFoundException());

    // When - first attempt (success)
    deleteCategoryAction.run();
    String output1 = outputStream.toString();

    // Reset output for second attempt
    outputStream.reset();

    // Second attempt (failure)
    deleteCategoryAction.run();
    String output2 = outputStream.toString();

    // Reset output for third attempt
    outputStream.reset();

    // Third attempt (failure)
    deleteCategoryAction.run();
    String output3 = outputStream.toString();

    // Then
    verify(financeService).deleteCategory("Food");
    verify(financeService).deleteCategory("FOOD");
    verify(financeService).deleteCategory("food");

    assertTrue(output1.contains("Successfully deleted Food"));
    assertTrue(output2.contains("There is no category with name FOOD!"));
    assertTrue(output3.contains("There is no category with name food!"));
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = DeleteCategoryAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(deleteCategoryAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
