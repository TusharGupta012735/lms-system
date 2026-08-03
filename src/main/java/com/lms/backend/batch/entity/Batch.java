package com.lms.backend.batch.entity;

import java.util.List;

import com.lms.backend.batch.entity.Batch;
import com.lms.backend.student.entity.Student;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "batch")
    private List<Student> students;
}