package ru.vovandiya.financesystem.action;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.service.UserService;

@Component
@RequiredArgsConstructor
public class LogoutAction implements Action {
  private final UserService userService;

  @Override
  public String getName() {
    return "Logout";
  }

  @Override
  public void run() {
    userService.logout();
  }
}
