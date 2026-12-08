package hu.molnarbalint.szakdolgozat.category;

import hu.molnarbalint.szakdolgozat.transaction.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public void create(Category category) {
        String name = category.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Mar van ilyen kategoria!");
        }
        category.setId(null);
        category.setName(name);
        categoryRepository.save(category);
    }

    public void update(Long id, Category data) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A kategoria nem talalhato!"));
        String newName = data.getName().trim();
        if (!existing.getName().equalsIgnoreCase(newName)
                && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new IllegalArgumentException("Mar van ilyen kategoria!");
        }
        existing.setName(newName);
        existing.setDescription(data.getDescription());
        existing.setColor(data.getColor());
        existing.setMonthlyLimit(data.getMonthlyLimit());
    }

    public void delete(long id) {
        if (!categoryRepository.existsById(id)) {
            throw new IllegalArgumentException("A kategoria nem talalhato!");
        }
        if (transactionRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("A kategoria nem torolheto, mert tartoznak hozza tranzakciok!");
        }

        categoryRepository.deleteById(id);
    }
}