package ru.vovandiya.financesystem.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vovandiya.financesystem.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
  boolean existsByName(String name);

  Optional<User> findByNameAndPassword(String name, String password);
}
