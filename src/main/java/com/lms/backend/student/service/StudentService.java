package com.lms.backend.student.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.lms.backend.student.dto.StudentRequest;
import com.lms.backend.student.dto.StudentResponse;
import com.lms.backend.student.dto.StudentUpdateRequest;
import com.lms.backend.student.entity.StudentStatus;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentResponse updateStudent(UUID studentId, StudentUpdateRequest request);

    void deleteStudent(UUID studentId);

    StudentResponse getStudentById(UUID studentId);

    Page<StudentResponse> getAllStudents(Pageable pageable);

    Page<StudentResponse> searchStudents(
            String firstName,
            String lastName,
            String email,
            Long batchId,
            StudentStatus status,
            Pageable pageable);
}
