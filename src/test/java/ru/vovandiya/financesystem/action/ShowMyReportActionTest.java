package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.entity.Category;
import ru.vovandiya.financesystem.entity.User;
import ru.vovandiya.financesystem.service.FinanceService;
import ru.vovandiya.financesystem.service.UserService;

@ExtendWith(MockitoExtension.class)
class ShowMyReportActionTest {

  @Mock private FinanceService financeService;

  @Mock private UserService userService;

  @InjectMocks private ShowMyReportAction showMyReportAction;

  private User testUser;

  @BeforeEach
  void setUp() {
    Category testCategory = Category.builder().name("testCategory").budget(500).build();

    testUser = User.builder().name("testUser").categories(List.of(testCategory)).build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = showMyReportAction.getName();

    // Then
    assertEquals("Show my report", result);
  }

  @Test
  void run_WithData_ShouldDisplayReport() {
    // Given
    when(userService.getCurrentUser()).thenReturn(testUser);
    when(financeService.getFullIncome()).thenReturn(1000);
    when(financeService.getIncomeByCategory()).thenReturn(List.of(1000));
    when(financeService.getFullExpense()).thenReturn(-300);
    when(financeService.getExpenseByCategory()).thenReturn(List.of(-300));

    // When
    showMyReportAction.run();

    // Then
    verify(userService).getCurrentUser();
    verify(financeService).getFullIncome();
    verify(financeService).getIncomeByCategory();
    verify(financeService).getFullExpense();
    verify(financeService).getExpenseByCategory();
  }

  @Test
  void run_NoData_ShouldDisplayNoDataMessage() {
    // Given
    User emptyUser = User.builder().name("emptyUser").categories(List.of()).build();

    when(userService.getCurrentUser()).thenReturn(emptyUser);
    when(financeService.getFullIncome()).thenReturn(0);
    when(financeService.getIncomeByCategory()).thenReturn(List.of());
    when(financeService.getFullExpense()).thenReturn(0);
    when(financeService.getExpenseByCategory()).thenReturn(List.of());

    // When
    showMyReportAction.run();

    // Then
    verify(userService).getCurrentUser();
    verify(financeService).getFullIncome();
    verify(financeService).getIncomeByCategory();
    verify(financeService).getFullExpense();
    verify(financeService).getExpenseByCategory();
  }
}
