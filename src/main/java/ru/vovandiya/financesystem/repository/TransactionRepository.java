package ru.vovandiya.financesystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vovandiya.financesystem.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {}
