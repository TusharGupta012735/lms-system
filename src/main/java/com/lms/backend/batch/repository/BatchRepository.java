package com.lms.backend.batch.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lms.backend.batch.entity.Batch;

public interface BatchRepository extends JpaRepository<Batch, Long> {
}
