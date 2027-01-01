package com.example.finance.account;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Always read by user id as well. Never use findById or findAll for user requests
public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findAllByUserIdOrderByName(Long userId);

    Optional<Account> findByIdAndUserId(Long id, Long userId);
}
