package com.lms.backend.student.mapper;

import java.util.Locale;

import org.springframework.stereotype.Component;

import com.lms.backend.auth.entity.User;
import com.lms.backend.batch.entity.Batch;
import com.lms.backend.student.dto.StudentRequest;
import com.lms.backend.student.dto.StudentResponse;
import com.lms.backend.student.dto.StudentUpdateRequest;
import com.lms.backend.student.entity.Student;

@Component
public class StudentMapper {

    public Student toEntity(StudentRequest request, User user, Batch batch) {
        return Student.builder()
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(request.email().trim().toLowerCase(Locale.ROOT))
                .phone(request.phone().trim())
                .rollNumber(request.rollNumber().trim())
                .status(request.status())
                .user(user)
                .batch(batch)
                .build();
    }

    public void updateEntity(Student student, StudentUpdateRequest request, Batch batch) {
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        student.setPhone(request.phone().trim());
        student.setRollNumber(request.rollNumber().trim());
        student.setStatus(request.status());
        student.setBatch(batch);
    }

    public StudentResponse toResponse(Student student) {
        Batch batch = student.getBatch();

        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                student.getRollNumber(),
                student.getStatus(),
                student.getUser().getId(),
                batch != null ? batch.getId() : null,
                batch != null ? batch.getName() : null,
                student.getCreatedAt(),
                student.getUpdatedAt());
    }
}
