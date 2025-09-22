package com.example.bfh.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "solution_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SolutionLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "reg_no", nullable = false)
    private String regNo;
    
    @Column(name = "question", nullable = false)
    private String question;
    
    @Lob
    @Column(name = "final_query", nullable = false)
    private String finalQuery;
    
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
