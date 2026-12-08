package hu.molnarbalint.szakdolgozat.transaction;

import hu.molnarbalint.szakdolgozat.category.Category;
import hu.molnarbalint.szakdolgozat.category.CategoryRepository;
import hu.molnarbalint.szakdolgozat.user.User;
import hu.molnarbalint.szakdolgozat.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Transaction> listForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nincs ilyen felhasznalo: " + username));
        return transactionRepository.findByUserOrderByOccurredAtDesc(user);
    }

    public void saveTransaction(String username, Transaction transaction) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nincs ilyen felhasznalo" + username));
        transaction.setUser(user);
        transaction.setCategory(resolveCategory(transaction.getCategory()));

        if (transaction.getOccurredAt() == null) {
            transaction.setOccurredAt(LocalDateTime.now());
        }

        transactionRepository.save(transaction);
    }

    public BigDecimal getBalanceForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Nincs ilyen felhasznalo: " + username));

        return transactionRepository.findByUserOrderByOccurredAtDesc(user).stream()
                .map(t -> t.getType() == TransactionType.INCOME ? t.getAmount() : t.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void deleteTransaction(Long id, String username) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A tranzakcio nem talalhato: " + id));

        if (!transaction.getUser().getUsername().equals(username)) {
            throw new SecurityException("Nincs jogosultsagod torolni ezt a tetelt!!");
        }

        transactionRepository.delete(transaction);
    }

    public void updateTransaction(Long id, Transaction updateData, String username) {
        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tranzakcio nem talalhato!"));

        if (!existing.getUser().getUsername().equals(username)) {
            throw new SecurityException("Nincs jogosultsagod a tranzakcio modositasahoz!");
        }

        existing.setType(updateData.getType());
        existing.setCategory(resolveCategory(updateData.getCategory()));
        existing.setAmount(updateData.getAmount());
        existing.setDescription(updateData.getDescription());
    }

    private Category resolveCategory(Category ref) {
        if (ref == null || ref.getId() == null) {
            throw new IllegalArgumentException("A ketgoria megadasa kotelezo!");
        }
        return categoryRepository.findById(ref.getId())
                .orElseThrow(() -> new IllegalArgumentException("A kategoria nem talalhato"));
    }
}
