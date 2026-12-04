package com.example.ledger.personal;

import com.example.ledger.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoryService {

    private final CategoryRepository categories;
    private final PersonalEntryRepository entries;

    public CategoryService(CategoryRepository categories, PersonalEntryRepository entries) {
        this.categories = categories;
        this.entries = entries;
    }

    public List<Category> listFor(User owner) {
        return categories.findByOwnerOrderByNameAsc(owner);
    }

    public Category create(User owner, String name) {
        String trimmed = name.trim();
        if (categories.existsByOwnerAndNameIgnoreCase(owner, trimmed)) {
            throw new DuplicateCategoryException(trimmed);
        }
        return categories.save(new Category(owner, trimmed));
    }

    public void delete(User owner, Long id) {
        Category category = categories.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        long used = entries.countByCategory(category);
        if (used > 0) {
            throw new CategoryInUseException(used);
        }
        categories.delete(category);
    }
}
