package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.service.FinanceService;

@Component
@RequiredArgsConstructor
public class DeleteCategoryAction implements Action {
  private final FinanceService financeService;

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Delete category";
  }

  @Override
  public void run() {
    System.out.println("Category to delete:");
    var categoryName = scanner.nextLine();

    try {
      var category = financeService.deleteCategory(categoryName);
      System.out.printf("Successfully deleted %s\n", category.getName());
    } catch (CategoryNotFoundException e) {
      System.out.printf("There is no category with name %s!\n", categoryName);
    }
  }
}
