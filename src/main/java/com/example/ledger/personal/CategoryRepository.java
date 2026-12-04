package com.example.ledger.personal;

import com.example.ledger.user.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByOwnerOrderByNameAsc(User owner);

    Optional<Category> findByIdAndOwner(Long id, User owner);

    boolean existsByOwnerAndNameIgnoreCase(User owner, String name);
}
