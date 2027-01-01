package com.example.finance.budget;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findAllByUserIdAndMonthOrderById(Long userId, LocalDate month);

    // Row lock: two saves for one budget are checked one after the other
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Budget> findByUserIdAndCategoryIdAndMonth(Long userId, Long categoryId, LocalDate month);

    Optional<Budget> findByIdAndUserId(Long id, Long userId);
}
