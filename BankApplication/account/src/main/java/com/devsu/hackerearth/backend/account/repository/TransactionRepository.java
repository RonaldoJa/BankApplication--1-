package com.devsu.hackerearth.backend.account.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.devsu.hackerearth.backend.account.model.Transaction;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountId(Long accountId);

    @Query("SELECT T FROM TRANSACTION T WHERE T.ACCOUNT.CLIENTID = :clientId AND t.date BETWEEN :startDate and :endDate")
    List<Transaction> findByAccountClientIdAndDataBetween(Long clientId, Date startDate, Date endDate);

    @Query("SELECT T FROM TRANSACTION WHERE T.ACCOUNT.ID = :accountId ORDER BY t.date DESC")
    List<Transaction> findTopByAccountIdOrderByDateDesc(Long accountId);
}
