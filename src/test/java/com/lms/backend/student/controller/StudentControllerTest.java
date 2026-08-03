package com.lms.backend.student.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.lms.backend.common.exception.GlobalExceptionHandler;
import com.lms.backend.student.dto.StudentRequest;
import com.lms.backend.student.dto.StudentResponse;
import com.lms.backend.student.entity.StudentStatus;
import com.lms.backend.student.service.StudentService;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new StudentController(studentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createStudentReturnsCreatedResponse() throws Exception {
        UUID studentId = UUID.randomUUID();
        when(studentService.createStudent(any(StudentRequest.class))).thenReturn(new StudentResponse(
                studentId, "Asha", "Sharma", "asha@example.com", "+919876543210", "ROLL-101",
                StudentStatus.ACTIVE, 10L, null, null, null, null));

        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName":"Asha","lastName":"Sharma","email":"asha@example.com",
                         "phone":"+919876543210","rollNumber":"ROLL-101","status":"ACTIVE","userId":10}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(studentId.toString()))
                .andExpect(jsonPath("$.email").value("asha@example.com"));
    }

    @Test
    void createStudentRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"firstName":"","lastName":"","email":"invalid","phone":"123","rollNumber":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void getStudentByIdUsesAuthenticatedAuthorization() throws Exception {
        Method method = StudentController.class.getMethod("getStudentById", UUID.class);
        PreAuthorize authorization = method.getAnnotation(PreAuthorize.class);

        assertEquals("isAuthenticated()", authorization.value());

        UUID studentId = UUID.randomUUID();
        when(studentService.getStudentById(studentId)).thenReturn(new StudentResponse(
                studentId, "Asha", "Sharma", "asha@example.com", "+919876543210", "ROLL-101",
                StudentStatus.ACTIVE, 10L, null, null, null, null));

        mockMvc.perform(get("/api/v1/students/{studentId}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(studentId.toString()));
    }

    @Test
    void createStudentUsesAdminAuthorization() throws Exception {
        Method method = StudentController.class.getMethod("createStudent", StudentRequest.class);
        PreAuthorize authorization = method.getAnnotation(PreAuthorize.class);

        assertEquals("hasRole('ADMIN')", authorization.value());
    }
}
