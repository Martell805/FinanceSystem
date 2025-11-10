package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.entity.Transaction;
import ru.vovandiya.financesystem.service.FinanceService;
import ru.vovandiya.financesystem.service.UserService;

@Component
@RequiredArgsConstructor
public class AddTransactionAction implements Action {
  private final FinanceService financeService;
  private final UserService userService;

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Add transaction";
  }

  @Override
  public void run() {

    try {
      System.out.println("Category to add transaction:");
      var categoryName = scanner.nextLine();
      System.out.println("Amount (positive for income, negative for expense):");
      var amountString = scanner.nextLine();

      var amount = Integer.parseInt(amountString);
      var transaction = financeService.createTransaction(categoryName, amount);

      System.out.printf("Successfully created %s\n", transaction);

      if (amount > 0 || transaction.getCategory().getBudget() == null) {
        return;
      }

      var category = financeService.getOrCreateCategory(categoryName);

      var spent =
          category.getTransactions().stream()
              .mapToInt(Transaction::getAmount)
              .filter(a -> a < 0)
              .sum();

      if (category.getBudget() + spent == 0) {
        System.out.printf(
            "You reached the budget %d in category %s!\n",
            category.getBudget(), category.getName());
      } else if (category.getBudget() + spent < 0) {
        System.out.printf(
            "You broke the budget %d in category %s!\n", category.getBudget(), category.getName());
      } else if (category.getBudget() + spent < category.getBudget() * 0.8) {
        System.out.printf(
            "You are close to reaching the budget %d in category %s!\n",
            category.getBudget(), category.getName());
      }

    } catch (NumberFormatException e) {
      System.out.println("Amount is not a number!");
    }
  }
}
