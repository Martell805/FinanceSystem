package ru.vovandiya.financesystem.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.vovandiya.financesystem.entity.Category;
import ru.vovandiya.financesystem.entity.User;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
  Optional<Category> findByNameAndUser(String name, User user);
}
