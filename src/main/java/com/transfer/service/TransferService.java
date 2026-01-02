package com.transfer.service;

import java.math.BigDecimal;
import java.util.UUID;

import javax.security.auth.login.AccountNotFoundException;
import com.valueobjects.transfer.enums.TransferResult;



public interface TransferService {

	TransferResult transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, UUID referenceId) throws AccountNotFoundException;

}
