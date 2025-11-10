package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.entity.User;
import ru.vovandiya.financesystem.exception.UserNotFoundException;
import ru.vovandiya.financesystem.service.UserService;

@ExtendWith(MockitoExtension.class)
class LoginActionTest {

  @Mock private UserService userService;

  @InjectMocks private LoginAction loginAction;

  private User testUser;

  @BeforeEach
  void setUp() {
    testUser = User.builder().name("testUser").password("password").build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = loginAction.getName();

    // Then
    assertEquals("Login", result);
  }

  @Test
  void run_ValidCredentials_ShouldLoginSuccessfully() {
    // Given
    String input = "testUser\npassword\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    loginAction = new LoginAction(userService);
    setScannerField(new Scanner(inputStream));

    when(userService.login("testUser", "password")).thenReturn(testUser);

    // When
    loginAction.run();

    // Then
    verify(userService).login("testUser", "password");
  }

  @Test
  void run_InvalidCredentials_ShouldPrintErrorMessage() {
    // Given
    String input = "testUser\nwrongPassword\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    loginAction = new LoginAction(userService);
    setScannerField(new Scanner(inputStream));

    doThrow(new UserNotFoundException()).when(userService).login("testUser", "wrongPassword");

    // When
    loginAction.run();

    // Then
    verify(userService).login("testUser", "wrongPassword");
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = LoginAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(loginAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
