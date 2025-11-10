package ru.vovandiya.financesystem.action;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.vovandiya.financesystem.exception.ExitException;

@Component
@RequiredArgsConstructor
public class ExitAction implements Action {

  @Override
  public String getName() {
    return "Exit";
  }

  @Override
  public void run() {
    throw new ExitException();
  }
}
