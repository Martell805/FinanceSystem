package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.exception.UserNotFoundException;
import ru.vovandiya.financesystem.service.UserService;

@Component
@RequiredArgsConstructor
public class LoginAction implements AnonymousAction {
  private final UserService userService;
  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Login";
  }

  @Override
  public void run() {
    System.out.println("Enter your name:");
    var name = scanner.nextLine();
    System.out.println("Enter your password:");
    var password = scanner.nextLine();

    try {
      var user = userService.login(name, password);
      System.out.printf("Hello %s!\n", user.getName());
    } catch (UserNotFoundException e) {
      System.out.printf("Incorrect credentials for user %s\n", name);
    }
  }
}
