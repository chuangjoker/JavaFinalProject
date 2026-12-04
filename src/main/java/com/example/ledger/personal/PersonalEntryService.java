package com.example.ledger.personal;

import com.example.ledger.user.User;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PersonalEntryService {

    private final PersonalEntryRepository entries;
    private final CategoryRepository categories;

    public PersonalEntryService(PersonalEntryRepository entries, CategoryRepository categories) {
        this.entries = entries;
        this.categories = categories;
    }

    public List<PersonalEntry> listFor(User owner) {
        return entries.findByOwnerOrderByDateDescIdDesc(owner);
    }

    public PersonalEntry getOwned(User owner, Long id) {
        return entries.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public void update(User owner, Long id, EntryForm form) {
        PersonalEntry entry = getOwned(owner, id);
        entry.update(form.getDate(), form.getAmount(), form.getType(), findCategory(owner, form), form.getNote());
        entries.save(entry);
    }

    public void delete(User owner, Long id) {
        entries.delete(getOwned(owner, id));
    }

    public PersonalEntry create(User owner, EntryForm form) {
        return entries.save(new PersonalEntry(owner, form.getDate(), form.getAmount(), form.getType(),
                findCategory(owner, form), form.getNote()));
    }

    private Category findCategory(User owner, EntryForm form) {
        return categories.findByIdAndOwner(form.getCategoryId(), owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
