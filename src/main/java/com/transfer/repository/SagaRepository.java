package com.transfer.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.valueobjects.transfer.entity.TransferSaga;

@Repository
public interface SagaRepository extends JpaRepository<TransferSaga, UUID> {


}
