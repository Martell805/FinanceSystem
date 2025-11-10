package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.service.FinanceService;

@Component
@RequiredArgsConstructor
public class SetBudgetAction implements Action {
  private final FinanceService financeService;

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Set budget";
  }

  @Override
  public void run() {

    try {
      System.out.println("Category to set budget:");
      var categoryName = scanner.nextLine();
      System.out.println("Budget:");
      var amountString = scanner.nextLine();

      var amount = Integer.parseInt(amountString);
      var category = financeService.setBudget(categoryName, amount);

      System.out.printf(
          "Successfully changed budget of %s to %d\n", category.getName(), category.getBudget());
    } catch (NumberFormatException e) {
      System.out.println("Budget is not a number!");
    }
  }
}
