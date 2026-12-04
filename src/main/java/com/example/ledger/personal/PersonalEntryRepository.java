package com.example.ledger.personal;

import com.example.ledger.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalEntryRepository extends JpaRepository<PersonalEntry, Long> {

    long countByCategory(Category category);

    Optional<PersonalEntry> findByIdAndOwner(Long id, User owner);

    /** Loads the category together with the entries, because the page renders it after the session is closed. */
    @EntityGraph(attributePaths = "category")
    List<PersonalEntry> findByOwnerOrderByDateDescIdDesc(User owner);
}
