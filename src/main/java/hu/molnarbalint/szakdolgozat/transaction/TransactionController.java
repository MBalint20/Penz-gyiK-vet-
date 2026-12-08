package hu.molnarbalint.szakdolgozat.transaction;

import hu.molnarbalint.szakdolgozat.category.Category;
import hu.molnarbalint.szakdolgozat.category.CategoryService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class TransactionController {
    private final TransactionService transactionService;
    private final CategoryService categoryService;

    public TransactionController(TransactionService transactionService, CategoryService categoryService) {
        this.transactionService = transactionService;
        this.categoryService = categoryService;
    }


    @PostMapping("/transactions/add")
    public String addTransaction(@Valid @ModelAttribute("newTransaction") Transaction transaction,
        BindingResult bindingResult,
        @AuthenticationPrincipal UserDetails userDetails, Model model){
        if(userDetails == null){
            return "redirect:/login";
        }

        if(bindingResult.hasErrors()){
            model.addAttribute("isLoggedIn", true);
            fillDashboard(model, userDetails.getUsername());
            return "transactions/Home";
        }
        transactionService.saveTransaction(userDetails.getUsername(), transaction);

        return "redirect:/transactions";

    }

    @PostMapping("/transactions/delete/{id}")
    public String deleteTransaction(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails){
        if(userDetails == null){
            return "redirect:/login";
        }

        transactionService.deleteTransaction(id, userDetails.getUsername());

        return "redirect:/transactions";
    }

    @GetMapping({"/","/transactions"})
    public String getDashboard(Authentication authentication, Model model){
        boolean isLoggedIn=authentication !=null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        model.addAttribute("isLoggedIn", isLoggedIn);
        if(isLoggedIn) {
            fillDashboard(model, authentication.getName());
        }else {
            model.addAttribute("transactions", Collections.emptyList());
            model.addAttribute("balance", BigDecimal.ZERO);
            model.addAttribute("totalIncome", BigDecimal.ZERO);
            model.addAttribute("totalExpense", BigDecimal.ZERO);
            model.addAttribute("categoryLabels", Collections.emptyList());
            model.addAttribute("categoryData", Collections.emptyList());
            model.addAttribute("categories", Collections.emptyList());
            model.addAttribute("overLimitCategories", Collections.emptyList());
        }
        if(!model.containsAttribute("newTransaction")) {
            model.addAttribute("newTransaction", new Transaction());
        }
        return "transactions/Home";
    }

    @PostMapping("/transactions/update/{id}")
    public String updateTransaction(@PathVariable Long id,
                                    @Valid @ModelAttribute("transactionDetails") Transaction transactionDetails,
                                    BindingResult bindingResult,
                                    @AuthenticationPrincipal UserDetails userDetails){
        if(userDetails==null){
            return "redirect:/login";
        }
        if(bindingResult.hasErrors()){
            return "redirect:/transactions?updateError=true";
        }
        transactionService.updateTransaction(id, transactionDetails, userDetails.getUsername());
        return "redirect:/transactions";
    }

    private void fillDashboard(Model model, String username){
        List<Transaction> transactions=transactionService.listForUser(username);
        BigDecimal balance=transactionService.getBalanceForUser(username);

        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> expenseByCategory = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE && t.getCategory() != null)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        YearMonth thisMonth=YearMonth.now();
        Map<Long, BigDecimal> spentThisMonth=transactions.stream()
                .filter(t->t.getType()==TransactionType.EXPENSE &&
                        t.getCategory()!=null &&
                        YearMonth.from(t.getOccurredAt()).equals(thisMonth))
                .collect(Collectors.groupingBy(
                        t->t.getCategory().getId(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
        List<Category> categories=categoryService.findAll();
        List<String> overLimit=categories.stream()
                .filter(c->c.getMonthlyLimit()!=null &&
                        spentThisMonth.getOrDefault(c.getId(), BigDecimal.ZERO)
                                .compareTo(c.getMonthlyLimit())>0)
                .map(Category::getName)
                .toList();

        model.addAttribute("transactions", transactions);
        model.addAttribute("balance", balance);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("categoryLabels", new ArrayList<>(expenseByCategory.keySet()));
        model.addAttribute("categoryData", new ArrayList<>(expenseByCategory.values()));
        model.addAttribute("categories", categories);
        model.addAttribute("overLimitCategories", overLimit);
    }








}
