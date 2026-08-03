package com.lms.backend.student.service;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lms.backend.auth.entity.Role;
import com.lms.backend.auth.entity.User;
import com.lms.backend.auth.repository.UserRepository;
import com.lms.backend.batch.entity.Batch;
import com.lms.backend.batch.repository.BatchRepository;
import com.lms.backend.common.config.RedisConfig;
import com.lms.backend.student.dto.StudentRequest;
import com.lms.backend.student.dto.StudentResponse;
import com.lms.backend.student.dto.StudentUpdateRequest;
import com.lms.backend.student.entity.Student;
import com.lms.backend.student.entity.StudentStatus;
import com.lms.backend.student.exception.DuplicateEmailException;
import com.lms.backend.student.exception.DuplicateRollNumberException;
import com.lms.backend.student.exception.ReferencedResourceNotFoundException;
import com.lms.backend.student.exception.StudentNotFoundException;
import com.lms.backend.student.mapper.StudentMapper;
import com.lms.backend.student.repository.StudentRepository;
import com.lms.backend.student.specification.StudentSpecification;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final BatchRepository batchRepository;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(
            StudentRepository studentRepository,
            UserRepository userRepository,
            BatchRepository batchRepository,
            StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.batchRepository = batchRepository;
        this.studentMapper = studentMapper;
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(cacheNames = RedisConfig.STUDENT_BY_ID_CACHE, key = "#result.id"),
            evict = @CacheEvict(cacheNames = RedisConfig.STUDENT_PAGE_CACHE, allEntries = true))
    public StudentResponse createStudent(StudentRequest request) {
        String email = normalizeEmail(request.email());
        String rollNumber = normalizeRollNumber(request.rollNumber());
        validateUniqueFields(email, rollNumber, null);

        User user = findStudentUser(request.userId());
        Batch batch = findBatch(request.batchId());
        Student student = studentMapper.toEntity(request, user, batch);

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    @Caching(
            put = @CachePut(cacheNames = RedisConfig.STUDENT_BY_ID_CACHE, key = "#result.id"),
            evict = @CacheEvict(cacheNames = RedisConfig.STUDENT_PAGE_CACHE, allEntries = true))
    public StudentResponse updateStudent(UUID studentId, StudentUpdateRequest request) {
        Student student = findStudent(studentId);
        String email = normalizeEmail(request.email());
        String rollNumber = normalizeRollNumber(request.rollNumber());
        validateUniqueFields(email, rollNumber, studentId);

        studentMapper.updateEntity(student, request, findBatch(request.batchId()));
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = RedisConfig.STUDENT_BY_ID_CACHE, key = "#studentId"),
            @CacheEvict(cacheNames = RedisConfig.STUDENT_PAGE_CACHE, allEntries = true)
    })
    public void deleteStudent(UUID studentId) {
        studentRepository.delete(findStudent(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = RedisConfig.STUDENT_BY_ID_CACHE, key = "#studentId")
    public StudentResponse getStudentById(UUID studentId) {
        return studentMapper.toResponse(findStudent(studentId));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = RedisConfig.STUDENT_PAGE_CACHE,
            key = "'page=' + #pageable.pageNumber + ':size=' + #pageable.pageSize + ':sort=' + #pageable.sort")
    public Page<StudentResponse> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(
                StudentSpecification.withFilters(null, null, null, null, null), pageable)
                .map(studentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentResponse> searchStudents(
            String firstName,
            String lastName,
            String email,
            Long batchId,
            StudentStatus status,
            Pageable pageable) {

        return studentRepository.findAll(
                StudentSpecification.withFilters(firstName, lastName, email, batchId, status), pageable)
                .map(studentMapper::toResponse);
    }

    private Student findStudent(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    private User findStudentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ReferencedResourceNotFoundException("User", userId));

        System.out.println(user.getRole());
        if (user.getRole() != Role.ROLE_STUDENT) {
            throw new IllegalArgumentException("The linked user must have the STUDENT role");
        }
        return user;
    }

    private Batch findBatch(Long batchId) {
        if (batchId == null) {
            return null;
        }
        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ReferencedResourceNotFoundException("Batch", batchId));
    }

    private void validateUniqueFields(String email, String rollNumber, UUID currentStudentId) {
        studentRepository.findByEmail(email)
                .filter(student -> currentStudentId == null || !Objects.equals(student.getId(), currentStudentId))
                .ifPresent(student -> {
                    throw new DuplicateEmailException(email);
                });

        studentRepository.findByRollNumber(rollNumber)
                .filter(student -> currentStudentId == null || !Objects.equals(student.getId(), currentStudentId))
                .ifPresent(student -> {
                    throw new DuplicateRollNumberException(rollNumber);
                });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeRollNumber(String rollNumber) {
        return rollNumber.trim();
    }
}
