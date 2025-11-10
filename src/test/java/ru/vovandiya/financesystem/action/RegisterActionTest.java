package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import ru.vovandiya.financesystem.service.UserService;

@ExtendWith(MockitoExtension.class)
class RegisterActionTest {

  @Mock private UserService userService;

  @InjectMocks private RegisterAction registerAction;

  private User testUser;

  @BeforeEach
  void setUp() {
    testUser = User.builder().name("newUser").password("password").build();
  }

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = registerAction.getName();

    // Then
    assertEquals("Register", result);
  }

  @Test
  void run_NewUser_ShouldRegisterSuccessfully() {
    // Given
    String input = "newUser\npassword\n";
    InputStream inputStream = new ByteArrayInputStream(input.getBytes());
    registerAction = new RegisterAction(userService);
    setScannerField(new Scanner(inputStream));

    when(userService.isNameTaken("newUser")).thenReturn(false);
    when(userService.register("newUser", "password")).thenReturn(testUser);

    // When
    registerAction.run();

    // Then
    verify(userService).isNameTaken("newUser");
    verify(userService).register("newUser", "password");
  }

  private void setScannerField(Scanner scanner) {
    try {
      var field = RegisterAction.class.getDeclaredField("scanner");
      field.setAccessible(true);
      field.set(registerAction, scanner);
    } catch (Exception e) {
      throw new RuntimeException("Failed to set scanner field", e);
    }
  }
}
