package com.transfer.service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.stereotype.Service;

import com.transfer.client.AccountClient;
import com.transfer.repository.SagaRepository;
import com.transfer.repository.TransactionRepository;
import com.valueobjects.transfer.entity.Transaction;
import com.valueobjects.transfer.entity.TransferSaga;
import com.valueobjects.transfer.enums.SagaState;
import com.valueobjects.transfer.enums.TransferResult;
import jakarta.transaction.Transactional;

@Service
public class TransferServiceImpl implements TransferService {

	private TransactionRepository transactionRepository;
	private AccountClient accountClient;
	private SagaRepository sagaRepository;

	public TransferServiceImpl(TransactionRepository transactionRepository, AccountClient accountClient,
			SagaRepository sagaRepository) {
		super();
		this.transactionRepository = transactionRepository;
		this.accountClient = accountClient;
		this.sagaRepository = sagaRepository;
	}

	@Transactional(rollbackOn = Exception.class)
	public TransferResult transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, UUID referenceId)
			throws AccountNotFoundException {

		Optional<TransferSaga> existingSaga = sagaRepository.findById(referenceId);

		if (existingSaga.isPresent()) {
			SagaState state = existingSaga.get().getState();

			if (state == SagaState.CREDIT_SUCCESS) {
				return TransferResult.ALREADY_COMPLETED;
			}
			return TransferResult.IN_PROGRESS;
		}

		// DB uniqueness must enforce this (explained below)
		sagaRepository.save(new TransferSaga(referenceId, SagaState.STARTED));

		try {
			transactionRepository.save(Transaction.debit(referenceId, fromAccountId, amount));
			accountClient.debit(fromAccountId, amount);
			transactionRepository.markDebitSuccess(referenceId);
			sagaRepository.findById(referenceId).ifPresent(s -> s.updateState(SagaState.DEBIT_SUCCESS));

			transactionRepository.save(Transaction.credit(referenceId, toAccountId, amount));
			accountClient.credit(toAccountId, amount);
			transactionRepository.markCreditSuccess(referenceId);
			sagaRepository.findById(referenceId).ifPresent(s -> s.updateState(SagaState.CREDIT_SUCCESS));

			return TransferResult.SUCCESS;

		} catch (Exception ex) {
			compensate(referenceId, fromAccountId, amount);
			throw ex;
		}
	}

	private void compensate(UUID referenceId, Long fromAccountId, BigDecimal amount) throws AccountNotFoundException {
		try {
			Optional<TransferSaga> saga = sagaRepository.findById(referenceId);

			if (saga.isPresent() && saga.get().getState() == SagaState.DEBIT_SUCCESS) {
				accountClient.credit(fromAccountId, amount);
			}
			transactionRepository.save(Transaction.credit(referenceId, fromAccountId, amount));
			sagaRepository.findById(referenceId).ifPresent(s -> s.updateState(SagaState.COMPENSATED));
		} catch (Exception ex) {
			throw ex;
		}
	}
}
