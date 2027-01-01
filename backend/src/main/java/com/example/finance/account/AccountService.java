package com.example.finance.account;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class AccountService {

    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    public List<AccountResponse> list(Long userId) {
        return accounts.findAllByUserIdOrderByName(userId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse get(Long userId, Long id) {
        return AccountResponse.from(find(userId, id));
    }

    public AccountResponse create(Long userId, AccountRequest request) {
        return save(new Account(userId, request));
    }

    public AccountResponse update(Long userId, Long id, AccountRequest request) {
        Account account = find(userId, id);
        account.update(request);
        return save(account);
    }

    public void delete(Long userId, Long id) {
        Account found = find(userId, id);
        try {
            accounts.delete(found);
        } catch (DataIntegrityViolationException e) {
            throw AccountException.inUse();
        }
    }

    private Account find(Long userId, Long id) {
        return accounts.findByIdAndUserId(id, userId).orElseThrow(AccountException::notFound);
    }

    private AccountResponse save(Account account) {
        try {
            return AccountResponse.from(accounts.saveAndFlush(account));
        } catch (DataIntegrityViolationException e) {
            throw AccountException.duplicateName();
        }
    }
}
