package com.transfer.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.valueobjects.transfer.entity.Transaction;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID>{
	
	List<Transaction> findByReferenceId(UUID referenceId);
	
	@Modifying
	@Query("update Transaction t set t.status = 'SUCCESS' where t.referenceId = :refId and t.entryType = 'DEBIT'")
	int markDebitSuccess(@Param("refId") UUID refId);
	
	@Modifying
	@Query("update Transaction t set status = 'SUCCESS' where t.referenceId = :refId and t.entryType = 'CREDIT'")
	int markCreditSuccess(@Param("refId") UUID refId);
}
