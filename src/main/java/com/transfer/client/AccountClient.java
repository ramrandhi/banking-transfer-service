package com.transfer.client;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.valueobjects.transfer.dto.AccountDto;
import com.valueobjects.transfer.dto.AmountRequest;

@Component
public class AccountClient {

	private final WebClient webClient;

	public AccountClient(WebClient.Builder builder) {
		this.webClient = builder.baseUrl("http://localhost:8081/api/accounts").build();
	}

	public AccountDto getAccountByUser(Long userId) {
		return webClient.get().uri("/internal/accounts/by-user/{userId}", userId).retrieve()
				.bodyToMono(AccountDto.class).block();
	}

	public void debit(Long accountId, BigDecimal amount) {
		webClient.post().uri("/internal/accounts/{id}/debit", accountId).bodyValue(new AmountRequest(amount)).retrieve()
				.toBodilessEntity().block();
	}

	public void credit(Long accountId, BigDecimal amount) {
		webClient.post().uri("/internal/accounts/{id}/credit", accountId).bodyValue(new AmountRequest(amount))
				.retrieve().toBodilessEntity().block();
	}
}
