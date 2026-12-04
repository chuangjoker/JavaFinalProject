package com.example.ledger.personal;

import com.example.ledger.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalEntryRepository extends JpaRepository<PersonalEntry, Long> {

    long countByCategory(Category category);

    Optional<PersonalEntry> findByIdAndOwner(Long id, User owner);

    List<PersonalEntry> findByOwnerOrderByDateDescIdDesc(User owner);
}
