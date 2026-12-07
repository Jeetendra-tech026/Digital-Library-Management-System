package com.digital.library.service;

import com.digital.library.dto.request.StudentRequestDto;
import com.digital.library.dto.response.StudentResponseDto;
import com.digital.library.entity.Student;

import java.util.List;

public interface StudentService {

    StudentResponseDto registerStudent(StudentRequestDto requestDto);

    StudentResponseDto getStudentById(Long studentId);

    List<StudentResponseDto> getAllStudents();

    StudentResponseDto updateStudent(Long studentId, StudentRequestDto requestDto);

    void deleteStudent(Long studentId);
}
