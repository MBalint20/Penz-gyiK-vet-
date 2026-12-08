package hu.molnarbalint.szakdolgozat.transaction;

import hu.molnarbalint.szakdolgozat.user.User;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByOccurredAtDesc(User user);
    boolean existsByCategoryId(Long categoryId);
}