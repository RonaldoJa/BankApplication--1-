package com.devsu.hackerearth.backend.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.devsu.hackerearth.backend.account.controller.AccountController;
import com.devsu.hackerearth.backend.account.controller.TransactionController;
import com.devsu.hackerearth.backend.account.exception.InsufficientFundsException;
import com.devsu.hackerearth.backend.account.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.service.AccountService;
import com.devsu.hackerearth.backend.account.service.TransactionService;

@SpringBootTest
public class sampleTest {

	private AccountService accountService = mock(AccountService.class);
	private AccountController accountController = new AccountController(accountService);
	private TransactionService transactionService = mock(TransactionService.class);
	private TransactionController transactionController = new TransactionController(transactionService);

	@Test
	void createAccountTest() {
		// Arrange
		AccountDto newAccount = new AccountDto(null, "100001", "SAVINGS", 500.0, 500.0, true, 1L);
		AccountDto createdAccount = new AccountDto(1L, "100001", "SAVINGS", 500.0, 500.0, true, 1L);
		when(accountService.create(newAccount)).thenReturn(createdAccount);

		// Act
		ResponseEntity<AccountDto> response = accountController.create(newAccount);

		// Assert
		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(createdAccount, response.getBody());
	}

	@Test
	void getAccountByIdTest() {
		AccountDto expected = new AccountDto(1L, "10001", "SAVINGS", 500.0, 400.0, true, 1L);
		when(accountService.getById(1L)).thenReturn(expected);

		ResponseEntity<AccountDto> response = accountController.get(1L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(expected, response.getBody());
	}

	@Test
	void getAccountNotFoundThrowsException() {
		when(accountService.getById(99L)).thenThrow(new ResourceNotFoundException("Account", 99L));

		assertThrows(ResourceNotFoundException.class, () -> accountController.get(99L));
	}

	@Test
	void createTransactionInsufficientsFundThrowsException() {
		TransactionDto txDto = new TransactionDto(null, null, "DEBIT", -9999.0, 0.0, 1L);
		when(transactionService.create(txDto)).thenThrow(new InsufficientFundsException());

		assertThrows(InsufficientFundsException.class, () -> transactionController.create(txDto));
	}

	@Test
	void createTransactionTest() {
		TransactionDto txDto = new TransactionDto(null, null, "DEBIT", -100.0, 0.0, 1L);
		TransactionDto createdTx = new TransactionDto(null, null, "DEBIT", -100.0, 400.0, 1L);
		when(transactionService.create(txDto)).thenReturn(createdTx);

		ResponseEntity<TransactionDto> response = transactionController.create(txDto);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(createdTx, response.getBody());
	}
}
