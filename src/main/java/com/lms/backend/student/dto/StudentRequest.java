package com.lms.backend.student.dto;

import jakarta.validation.constraints.NotBlank;

public record StudentRequest(

    @NotBlank String firstName,

    String lastName,

    @NotBlank String phone,

    @NotBlank String rollNumber
){}
