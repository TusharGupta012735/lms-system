package com.lms.backend.student.entity;

import java.util.UUID;

import com.lms.backend.auth.entity.User;
import com.lms.backend.batch.entity.Batch;
import com.lms.backend.common.entity.BaseEntity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "students",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_students_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_students_roll_number", columnNames = "roll_number"),
                @UniqueConstraint(name = "uk_students_user_id", columnNames = "user_id")
        },
        indexes = {
                @Index(name = "idx_students_first_name", columnList = "first_name"),
                @Index(name = "idx_students_last_name", columnList = "last_name"),
                @Index(name = "idx_students_batch_id", columnList = "batch_id"),
                @Index(name = "idx_students_status", columnList = "status")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "roll_number", nullable = false, length = 50)
    private String rollNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StudentStatus status;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_students_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", foreignKey = @ForeignKey(name = "fk_students_batch"))
    private Batch batch;
}
