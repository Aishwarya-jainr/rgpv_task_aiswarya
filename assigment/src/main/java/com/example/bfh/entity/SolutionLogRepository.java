package com.example.bfh.entity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SolutionLogRepository extends JpaRepository<SolutionLog, Long> {
}
