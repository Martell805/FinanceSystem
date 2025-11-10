package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.entity.Transaction;
import ru.vovandiya.financesystem.exception.CategoryNotFoundException;
import ru.vovandiya.financesystem.service.FinanceService;

@Component
@RequiredArgsConstructor
public class ShowCategoryReportAction implements Action {
  private final FinanceService financeService;

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Show category report";
  }

  @Override
  public void run() {
    System.out.println("Category name:");
    var categoryName = scanner.nextLine();

    try {
      var category = financeService.getCategory(categoryName);

      var fullIncome =
          category.getTransactions().stream()
              .mapToInt(Transaction::getAmount)
              .filter(n -> n >= 0)
              .sum();
      var fullExpense =
          category.getTransactions().stream()
              .mapToInt(Transaction::getAmount)
              .filter(n -> n < 0)
              .sum();

      System.out.printf("Income: %s\n", fullIncome);
      if (category.getBudget() != null) {
        System.out.printf(
            "Expense: %d. Budget: %d. Remains: %d%s\n",
            fullExpense,
            category.getBudget(),
            category.getBudget() + fullExpense,
            category.getBudget() + fullExpense < 0 ? ". You broke the budget!" : "");
      } else {
        System.out.printf("Expense: %d\n", fullExpense);
      }

      System.out.println("All transactions:");
      for (var transaction : category.getTransactions()) {
        System.out.printf("\t%s\n", transaction);
      }
      if (category.getTransactions().isEmpty()) {
        System.out.println("\tNo data\n");
      }
    } catch (CategoryNotFoundException e) {
      System.out.printf("There is no category with name %s!\n", categoryName);
    }
  }
}
