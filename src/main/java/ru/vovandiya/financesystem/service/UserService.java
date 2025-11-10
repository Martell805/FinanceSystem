package ru.vovandiya.financesystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.vovandiya.financesystem.entity.User;
import ru.vovandiya.financesystem.exception.UserNotFoundException;
import ru.vovandiya.financesystem.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;

  private static User currentUser;

  public User getCurrentUser() {
    if (currentUser == null) {
      return null;
    }

    var userUpdate = userRepository.findById(currentUser.getName());
    currentUser = userUpdate.orElse(null);
    return currentUser;
  }

  public User login(String name, String password) {
    var user = userRepository.findByNameAndPassword(name, password);

    if (user.isEmpty()) {
      throw new UserNotFoundException();
    }

    currentUser = user.get();
    return currentUser;
  }

  public User register(String name, String password) {
    currentUser =
        userRepository.save(User.builder().name(name).password(password).balance(0).build());
    return currentUser;
  }

  public boolean isNameTaken(String name) {
    return userRepository.existsByName(name);
  }

  public void logout() {
    currentUser = null;
  }

  public void changeBalance(Integer amount) {
    var user = getCurrentUser();

    if (user == null) {
      return;
    }

    user.setBalance(user.getBalance() + amount);
    userRepository.save(user);
  }
}
