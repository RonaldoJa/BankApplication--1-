package com.devsu.hackerearth.backend.account.model;

import java.util.ArrayList;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class Account extends Base {
    @Column(name = "account_number", nullable = false, unique = true)
    private String number;
    @Column(nullable = false)
	private String type;
    @Column(name = "initial_amount", nullable = false)
	private double initialAmount;
    @Column(name = "isActive", nullable = false)
	private boolean isActive;
    @Column(nullable = false)
    private double balance;

    @Column(name = "client_id", nullable = false)
    private Long clientId;

    @JsonIgnore
    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    private ArrayList<Transaction> transactions = new ArrayList<>();
}
