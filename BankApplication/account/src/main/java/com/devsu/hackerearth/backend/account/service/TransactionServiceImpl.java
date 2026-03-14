package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.account.exception.InsufficientFundsException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;
import com.fasterxml.jackson.databind.introspect.TypeResolutionContext.Empty;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public TransactionDto toDto(Transaction tx) {
        return new TransactionDto(
                null,
                tx.getDate(),
                tx.getType(),
                tx.getAmount(),
                tx.getBalance(),
                tx.getAccountId());
    }

    @Override
    public List<TransactionDto> getAll() {
        return transactionRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));

        return toDto(transaction);
    }

    @Override
    public TransactionDto create(TransactionDto transactionDto) {
        Account account = accountRepository.findById(transactionDto.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", transactionDto.getAccountId()));

        double newBalance = account.getBalance() + transactionDto.getAmount();

        if (newBalance < 0) {
            throw new InsufficientFundsException();
        }

        String type = transactionDto.getAmount() >= 0 ? "CREDIT" : "DEBIT";

        Transaction tx = new Transaction();
        tx.setDate(new Date());
        tx.setType(type);
        tx.setAmount(transactionDto.getAmount());
        tx.setBalance(newBalance);
        tx.setAccount(account);

        account.setBalance(newBalance);
        accountRepository.save(account);

        return toDto(transactionRepository.save(tx));

    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {
        List<Transaction> transactions = transactionRepository
                .findByAccountClientIdAndDataBetween(clientId, dateTransactionStart, dateTransactionEnd);

        return transactions.stream().map(tx -> {
            Account acc = tx.getAccount();
            return new BankStatementDto(
                    tx.getDate(),
                    String.valueOf(clientId),
                    acc.getNumber(),
                    acc.getType(),
                    acc.getInitialAmount(),
                    acc.isActive(),
                    tx.getType(),
                    tx.getAmount(),
                    tx.getBalance());
        }).collect(Collectors.toList());
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        List<Transaction> txList = transactionRepository.findTopByAccountIdOrderByDateDesc(accountId);
        if (txList.isEmpty()) {
            return null;
        }
        return toDto(txList.get(0));
    }

}
