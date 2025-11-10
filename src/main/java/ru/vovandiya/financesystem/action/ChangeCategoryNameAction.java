package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.service.FinanceService;

@Component
@RequiredArgsConstructor
public class ChangeCategoryNameAction implements Action {
  private final FinanceService financeService;

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Change category name";
  }

  @Override
  public void run() {
    System.out.println("Category to change name:");
    var categoryName = scanner.nextLine();
    System.out.println("New name:");
    var newName = scanner.nextLine();

    try {
      var category = financeService.setNewName(categoryName, newName);

      System.out.printf(
          "Successfully changed name of %s to %s\n", categoryName, category.getName());
    } catch (CategoryNotFoundException e) {
      System.out.printf("There is no category with name %s!\n", categoryName);
    }
  }
}
