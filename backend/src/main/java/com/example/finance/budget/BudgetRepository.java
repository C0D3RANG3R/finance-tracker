package com.example.finance.budget;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findAllByUserIdAndMonthOrderById(Long userId, LocalDate month);

    Optional<Budget> findByIdAndUserId(Long id, Long userId);
}
