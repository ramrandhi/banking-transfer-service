package com.transfer.controller;

import java.util.UUID;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.transfer.client.AccountClient;
import com.transfer.service.TransferService;
import com.valueobjects.accounts.entity.Account;
import com.valueobjects.transfer.dto.AccountDto;
import com.valueobjects.transfer.dto.TransferRequest;
import com.valueobjects.transfer.enums.TransferResult;

@RestController
@RequestMapping(value = "/api/transfers")
public class TransferController {

	private final TransferService transferService;
	private final AccountClient accountClient;

	public TransferController(TransferService transferService, AccountClient accountClient) {
		this.transferService = transferService;
		this.accountClient = accountClient;
	}

	@PostMapping
	public ResponseEntity<?> transfer(@RequestHeader("X-User-Id") Long userId,
			@RequestHeader("Idempotency-Key") String key, @RequestBody TransferRequest request)
			throws AccountNotFoundException {

		UUID referenceId = UUID.fromString(key);

		AccountDto account = accountClient.getAccountByUser(userId);

		TransferResult result = transferService.transfer(account.accountId() , request.getToAccountId(), request.getAmount(),
				referenceId);

		return switch (result) {
		case SUCCESS -> ResponseEntity.status(HttpStatus.CREATED).build();
		case ALREADY_COMPLETED -> ResponseEntity.accepted().build();
		case IN_PROGRESS -> ResponseEntity.status(HttpStatus.CONFLICT).body("Transfer already in progress");
		};
	}

}
