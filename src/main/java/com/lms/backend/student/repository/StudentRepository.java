package com.lms.backend.student.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.lms.backend.student.entity.Student;

public interface StudentRepository extends JpaRepository<Student, UUID>  {
    Optional<Student> findById();
    boolean existsById();
    Optional<Student> findByRollNumber();
}
