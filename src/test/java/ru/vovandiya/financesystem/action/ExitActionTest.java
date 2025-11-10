package ru.vovandiya.financesystem.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.exception.ExitException;

@ExtendWith(MockitoExtension.class)
class ExitActionTest {

  private final ExitAction exitAction = new ExitAction();

  @Test
  void getName_ShouldReturnCorrectName() {
    // When
    String result = exitAction.getName();

    // Then
    assertEquals("Exit", result);
  }

  @Test
  void run_ShouldThrowExitException() {
    // When & Then
    assertThrows(ExitException.class, () -> exitAction.run());
  }
}
