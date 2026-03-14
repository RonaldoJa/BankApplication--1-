package com.devsu.hackerearth.backend.account.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    private Account toEntity(AccountDto dto) {
        Account account = new Account();
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setBalance(dto.getBalance());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());
        return account;
    }

    private AccountDto toDto(Account account) {
        return new AccountDto(
                null,
                account.getNumber(),
                account.getType(),
                account.getInitialAmount(),
                account.getBalance(),
                account.isActive(),
                account.getClientId());
    }

    @Override
    public List<AccountDto> getAll() {
        return accountRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        return toDto(account);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {
        Account account = toEntity(accountDto);
        account.setActive(true);
        return toDto(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountDto update(AccountDto accountDto) {
        Account account = accountRepository.findById(accountDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", accountDto.getId()));

        account.setNumber(accountDto.getNumber());
        account.setType(accountDto.getType());
        account.setInitialAmount(accountDto.getInitialAmount());
        account.setBalance(accountDto.getBalance());
        account.setActive(accountDto.isActive());
        account.setClientId(accountDto.getClientId());
        return toDto(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));

        account.setActive(partialAccountDto.isActive());

        return toDto(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));

        accountRepository.delete(account);
    }

}
