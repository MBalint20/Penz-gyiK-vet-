package hu.molnarbalint.szakdolgozat.transaction;

import hu.molnarbalint.szakdolgozat.user.User;
import hu.molnarbalint.szakdolgozat.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;

    @BeforeEach
    void setUp(){
        testUser = new User();
        testUser.setUsername("teszt_elek");
    }

    @Test
    void calculateBalance(){
        Transaction income = Transaction.builder()
                .type(TransactionType.INCOME)
                .amount(new BigDecimal("10000.00"))
                .user(testUser)
                .build();
        Transaction expense = Transaction.builder()
                .type(TransactionType.EXPENSE)
                .amount(new BigDecimal("3000.00"))
                .user(testUser)
                .build();

        when(userRepository.findByUsername("teszt_elek")).thenReturn(Optional.of(testUser));
        when(transactionRepository.findByUserOrderByOccurredAtDesc(testUser))
                .thenReturn(List.of(income,expense));
        BigDecimal balance = transactionService.getBalanceForUser("teszt_elek");

        assertEquals(new BigDecimal("7000.00"), balance);
        verify(transactionRepository, times(1)).findByUserOrderByOccurredAtDesc(testUser);
    }

    @Test
    void deleteTransaction(){
        User anotherUser = new User();
        anotherUser.setUsername("masik_felhasznalo");

        Transaction transaction = Transaction.builder()
                .id(1L)
                .user(anotherUser)
                .build();

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        assertThrows(SecurityException.class, ()->{
            transactionService.deleteTransaction(1L, "teszt_elek");
        });

        verify(transactionRepository, never()).delete(any());
    }
}
