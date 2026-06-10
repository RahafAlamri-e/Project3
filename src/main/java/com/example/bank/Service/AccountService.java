package com.example.bank.Service;

import com.example.bank.API.ApiException;
import com.example.bank.Model.Account;
import com.example.bank.Model.Customer;
import com.example.bank.Model.User;
import com.example.bank.Repository.AccountRepository;
import com.example.bank.Repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public void createAccount(Integer customerId, Account account) {
        Customer customer = customerRepository.findCustomerByUserId(customerId);
        if (customer == null) {
            throw new ApiException("Customer with id " + customerId + " not found");
        }
        account.setIsActive(false);
        account.setCustomer(customer);
        accountRepository.save(account);
    }

    public void updateAccount(Integer userId,Account account, Integer id) {
        Account existing = accountRepository.findAccountById(id);
        Customer customer = customerRepository.findCustomerByUserId(userId);

        if (customer == null) {
            throw new ApiException("Customer not found");
        }

        if (existing == null) {
            throw new ApiException("Account not found");
        }

        if (!existing.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("You are not the owner of this account");
        }

        existing.setAccountNumber(account.getAccountNumber());
        existing.setBalance(account.getBalance());
        accountRepository.save(existing);
    }

    public void deleteAccount(Integer userId, Integer id) {
        Customer customer = customerRepository.findCustomerByUserId(userId);

        Account account = accountRepository.findAccountById(id);
        if (account == null) {
            throw new ApiException("Account not found");
        }

        if (!account.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("You are not the owner of this account");
        }
        accountRepository.delete(account);
    }


    public void activateAccount(Integer accountId) {
        Account account = accountRepository.findAccountById(accountId);
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (account.getIsActive()) {
            throw new ApiException("Account is already active");
        }
        account.setIsActive(true);
        accountRepository.save(account);
    }

    public Account getAccountById(Integer userId,Integer accountId) {
        Account account = accountRepository.findAccountById(accountId);
        Customer customer = customerRepository.findCustomerByUserId(userId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (!account.getCustomer().getId().equals(customer.getId())) {
            throw new ApiException("You are not the owner of this account");
        }
        return account;
    }

    public List<Account> getAccountsByCustomer(Integer customerId) {
        Customer customer = customerRepository.findCustomerByUserId(customerId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        return accountRepository.findAccountsByCustomerId(customerId);
    }

    public void deposit(Integer userId, Integer accountId, Double amount) {
        Account account = accountRepository.findAccountById(accountId);
        Customer customer = customerRepository.findCustomerByUserId(userId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (!account.getCustomer().getId().equals(customer.getId())) {
            throw new ApiException("You are not the owner of this account");
        }
        if (!account.getIsActive()) {
            throw new ApiException("Account is not active");
        }
        if (amount <= 0) {
            throw new ApiException("Deposit amount must be greater than zero");
        }
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
    }

    public void withdraw(Integer userId, Integer accountId, Double amount) {
        Account account = accountRepository.findAccountById(accountId);
        Customer customer = customerRepository.findCustomerByUserId(userId);
        if (customer == null) {
            throw new ApiException("Customer not found");
        }
        if (account == null) {
            throw new ApiException("Account not found");
        }
        if (!account.getCustomer().getId().equals(customer.getId())) {
            throw new ApiException("You are not the owner of this account");
        }
        if (!account.getIsActive()) {
            throw new ApiException("Account is not active");
        }
        if (amount <= 0) {
            throw new ApiException("Withdrawal amount must be greater than zero");
        }
        if (account.getBalance() < amount) {
            throw new ApiException("Insufficient balance");
        }
        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);
    }

    public void transfer(Integer fromAccountId, Integer toAccountId, Double amount) {
        Account from = accountRepository.findAccountById(fromAccountId);
        Account to   = accountRepository.findAccountById(toAccountId);

        if (from == null) {
            throw new ApiException("Source account not found");
        }
        if (to == null) {
            throw new ApiException("Destination account not found");
        }
        if (!from.getIsActive()) {
            throw new ApiException("Source account is not active");
        }
        if (!to.getIsActive()) {
            throw new ApiException("Destination account is not active");
        }
        if (amount <= 0) {
            throw new ApiException("Transfer amount must be greater than zero");
        }
        if (from.getBalance() < amount) {
            throw new ApiException("Insufficient balance");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        accountRepository.save(from);
        accountRepository.save(to);
    }

    public void blockAccount(Integer accountId) {
        Account account = accountRepository.findAccountById(accountId);
        if (account == null) {
            throw new ApiException("Account with id " + accountId + " not found");
        }
        if (!account.getIsActive()) {
            throw new ApiException("Account is already blocked");
        }
        account.setIsActive(false);
        accountRepository.save(account);
    }
}
