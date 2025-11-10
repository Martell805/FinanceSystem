package ru.vovandiya.financesystem.action;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.service.FinanceService;
import ru.vovandiya.financesystem.service.UserService;

@Component
@RequiredArgsConstructor
public class ShowMyReportAction implements Action {
  private final FinanceService financeService;
  private final UserService userService;

  @Override
  public String getName() {
    return "Show my report";
  }

  @Override
  public void run() {
    var user = userService.getCurrentUser();
    var fullIncome = financeService.getFullIncome();
    var incomeByCategory = financeService.getIncomeByCategory();
    var fullExpense = financeService.getFullExpense();
    var expenseByCategory = financeService.getExpenseByCategory();

    System.out.printf("Full income: %s\n", fullIncome);
    System.out.println("Income by category:");
    var haveIncome = false;
    for (int i = 0; i < user.getCategories().size(); i++) {
      if (incomeByCategory.get(i) == 0) {
        continue;
      }
      System.out.printf(
          "\t%s: %d\n", user.getCategories().get(i).getName(), incomeByCategory.get(i));
      haveIncome = true;
    }
    if (!haveIncome) {
      System.out.println("\tNo data");
    }

    System.out.printf("Full expense: %s\n", -fullExpense);
    System.out.println("Budget by category:");
    var haveBudget = false;
    for (int i = 0; i < user.getCategories().size(); i++) {
      if (user.getCategories().get(i).getBudget() == null) {
        continue;
      }
      System.out.printf(
          "\t%s: %d. Remains: %d%s\n",
          user.getCategories().get(i).getName(),
          user.getCategories().get(i).getBudget(),
          user.getCategories().get(i).getBudget() + expenseByCategory.get(i),
          user.getCategories().get(i).getBudget() + expenseByCategory.get(i) < 0
              ? ". You broke the budget!"
              : "");
      haveBudget = true;
    }
    if (!haveBudget) {
      System.out.println("\tNo data");
    }
  }
}
