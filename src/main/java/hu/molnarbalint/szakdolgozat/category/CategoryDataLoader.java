package hu.molnarbalint.szakdolgozat.category;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;


import java.util.List;
import java.math.BigDecimal;

@Component
public class CategoryDataLoader implements ApplicationRunner {
    private  final CategoryRepository categoryRepository;

    public CategoryDataLoader(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }


    @Override
    public void run(ApplicationArguments args) {
        if (categoryRepository.count() > 0) return;
        categoryRepository.saveAll(List.of(
                of("Fizetés / Bevétel", "Rendszeres jövedelem", "#10b981", null),
                of("Élelmiszer", "Bevásárlás, étkezés", "#f59e0b", "80000"),
                of("Rezsi és számlák", "Közüzemi díjak, előfizetések", "#2563eb", "60000"),
                of("Közlekedés", "Bérlet, üzemanyag", "#8b5cf6", "30000"),
                of("Szórakozás", "Mozi, étterem, hobbi", "#ef4444", "25000"),
                of("Egyéb", "Minden más", "#64748b", null)
        ));
    }

    private static Category of(String name, String description, String color, String limit) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        c.setColor(color);
        c.setMonthlyLimit(limit == null ? null : new BigDecimal(limit));
        return c;
    }
}
