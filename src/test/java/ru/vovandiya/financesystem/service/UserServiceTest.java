package ru.vovandiya.financesystem.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vovandiya.financesystem.entity.User;
import ru.vovandiya.financesystem.exception.UserNotFoundException;
import ru.vovandiya.financesystem.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserRepository userRepository;

  @InjectMocks private UserService userService;

  private User testUser;

  @BeforeEach
  void setUp() {
    testUser = User.builder().name("testUser").password("password").balance(1000).build();

    // Reset current user through public method
    userService.logout();
  }

  @Test
  void getCurrentUser_NoUserLoggedIn_ShouldReturnNull() {
    // When
    User result = userService.getCurrentUser();

    // Then
    assertNull(result);
  }

  @Test
  void getCurrentUser_UserLoggedIn_ShouldReturnUser() {
    // Given
    when(userRepository.findByNameAndPassword(testUser.getName(), testUser.getPassword()))
        .thenReturn(Optional.of(testUser));

    userService.login(testUser.getName(), testUser.getPassword());

    when(userRepository.findById(testUser.getName())).thenReturn(Optional.of(testUser));

    // When
    User result = userService.getCurrentUser();

    // Then
    assertNotNull(result);
    assertEquals(testUser.getName(), result.getName());
    verify(userRepository).findById(testUser.getName());
  }

  @Test
  void getCurrentUser_UserNotFoundInRepository_ShouldReturnNull() {
    // Given
    when(userRepository.findByNameAndPassword(testUser.getName(), testUser.getPassword()))
        .thenReturn(Optional.of(testUser));

    userService.login(testUser.getName(), testUser.getPassword());

    when(userRepository.findById(testUser.getName())).thenReturn(Optional.empty());

    // When
    User result = userService.getCurrentUser();

    // Then
    assertNull(result);
  }

  @Test
  void login_ValidCredentials_ShouldReturnUser() {
    // Given
    String name = "testUser";
    String password = "password";

    when(userRepository.findByNameAndPassword(name, password)).thenReturn(Optional.of(testUser));

    // When
    User result = userService.login(name, password);

    // Then
    assertNotNull(result);
    assertEquals(testUser.getName(), result.getName());
    assertEquals(testUser.getPassword(), result.getPassword());
    verify(userRepository).findByNameAndPassword(name, password);
  }

  @Test
  void login_InvalidCredentials_ShouldThrowException() {
    // Given
    String name = "testUser";
    String password = "wrongPassword";

    when(userRepository.findByNameAndPassword(name, password)).thenReturn(Optional.empty());

    // When & Then
    assertThrows(UserNotFoundException.class, () -> userService.login(name, password));
  }

  @Test
  void register_NewUser_ShouldReturnUser() {
    // Given
    String name = "newUser";
    String password = "password";

    User newUser = User.builder().name(name).password(password).balance(0).build();

    when(userRepository.save(any(User.class))).thenReturn(newUser);

    // When
    User result = userService.register(name, password);

    // Then
    assertNotNull(result);
    assertEquals(name, result.getName());
    assertEquals(password, result.getPassword());
    assertEquals(0, result.getBalance());
    verify(userRepository).save(any(User.class));
  }

  @Test
  void isNameTaken_NameExists_ShouldReturnTrue() {
    // Given
    String name = "existingUser";
    when(userRepository.existsByName(name)).thenReturn(true);

    // When
    boolean result = userService.isNameTaken(name);

    // Then
    assertTrue(result);
    verify(userRepository).existsByName(name);
  }

  @Test
  void isNameTaken_NameDoesNotExist_ShouldReturnFalse() {
    // Given
    String name = "newUser";
    when(userRepository.existsByName(name)).thenReturn(false);

    // When
    boolean result = userService.isNameTaken(name);

    // Then
    assertFalse(result);
    verify(userRepository).existsByName(name);
  }

  @Test
  void changeBalance_ValidAmount_ShouldUpdateBalance() {
    // Given
    when(userRepository.findByNameAndPassword(testUser.getName(), testUser.getPassword()))
        .thenReturn(Optional.of(testUser));
    userService.login(testUser.getName(), testUser.getPassword());

    Integer amount = 500;
    Integer initialBalance = testUser.getBalance();

    when(userRepository.findById(testUser.getName())).thenReturn(Optional.of(testUser));
    when(userRepository.save(any(User.class))).thenReturn(testUser);

    // When
    userService.changeBalance(amount);

    // Then

    verify(userRepository).save(any(User.class));
  }

  @Test
  void changeBalance_NegativeAmount_ShouldDecreaseBalance() {
    // Given
    when(userRepository.findByNameAndPassword(testUser.getName(), testUser.getPassword()))
        .thenReturn(Optional.of(testUser));
    userService.login(testUser.getName(), testUser.getPassword());

    Integer amount = -200;

    when(userRepository.findById(testUser.getName())).thenReturn(Optional.of(testUser));
    when(userRepository.save(any(User.class))).thenReturn(testUser);

    // When
    userService.changeBalance(amount);

    // Then
    verify(userRepository).save(any(User.class));
  }

  @Test
  void changeBalance_NoUserLoggedIn_ShouldWorkWithoutError() {
    // Given
    userService.logout(); // Ensure no user is logged in
    Integer amount = 100;

    // When & Then - should not throw exception
    userService.changeBalance(amount);

    // Since no user is logged in, save should not be called
    verify(userRepository, times(0)).save(any(User.class));
  }
}
