package ru.vovandiya.financesystem.action;

import java.util.Scanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.service.UserService;

@Component
@RequiredArgsConstructor
public class RegisterAction implements AnonymousAction {
  private final UserService userService;
  private final Scanner scanner = new Scanner(System.in);

  @Override
  public String getName() {
    return "Register";
  }

  @Override
  public void run() {
    System.out.println("Enter your name:");
    var name = scanner.nextLine();

    if (userService.isNameTaken(name)) {
      System.out.printf("Name %s is already taken!\n", name);
    }

    System.out.println("Enter your password:");
    var password = scanner.nextLine();

    var user = userService.register(name, password);
    System.out.printf("Hello %s!\n", user.getName());
  }
}
