package com.lms.backend.student.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lms.backend.auth.entity.Role;
import com.lms.backend.auth.entity.User;
import com.lms.backend.auth.repository.UserRepository;
import com.lms.backend.batch.entity.Batch;
import com.lms.backend.batch.repository.BatchRepository;
import com.lms.backend.student.dto.StudentRequest;
import com.lms.backend.student.entity.Student;
import com.lms.backend.student.entity.StudentStatus;
import com.lms.backend.student.exception.DuplicateEmailException;
import com.lms.backend.student.mapper.StudentMapper;
import com.lms.backend.student.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BatchRepository batchRepository;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(
                studentRepository,
                userRepository,
                batchRepository,
                new StudentMapper());
    }

    @Test
    void createStudentPersistsStudentLinkedToStudentUserAndBatch() {
        StudentRequest request = new StudentRequest(
                "Asha", "Sharma", "ASHA@EXAMPLE.COM", "+919876543210", "ROLL-101",
                StudentStatus.ACTIVE, 10L, 5L);
        User user = User.builder().id(10L).name("Asha Sharma").email("asha@example.com")
                .password("password").role(Role.ROLE_STUDENT).enabled(true).build();
        Batch batch = Batch.builder().id(5L).name("Java 2026").build();

        when(studentRepository.findByEmail("asha@example.com")).thenReturn(Optional.empty());
        when(studentRepository.findByRollNumber("ROLL-101")).thenReturn(Optional.empty());
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(batchRepository.findById(5L)).thenReturn(Optional.of(batch));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = studentService.createStudent(request);

        assertEquals("asha@example.com", response.email());
        assertEquals(10L, response.userId());
        assertEquals(5L, response.batchId());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudentRejectsDuplicateEmailBeforePersisting() {
        StudentRequest request = new StudentRequest(
                "Asha", "Sharma", "asha@example.com", "+919876543210", "ROLL-101",
                StudentStatus.ACTIVE, 10L, null);
        Student existingStudent = Student.builder().email("asha@example.com").build();

        when(studentRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(existingStudent));

        assertThrows(DuplicateEmailException.class, () -> studentService.createStudent(request));

        verify(studentRepository, never()).save(any(Student.class));
        verify(userRepository, never()).findById(any());
    }
}
