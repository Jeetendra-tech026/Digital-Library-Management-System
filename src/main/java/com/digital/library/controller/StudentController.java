package com.digital.library.controller;


import com.digital.library.dto.request.StudentRequestDto;
import com.digital.library.dto.response.StudentResponseDto;
import com.digital.library.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Student Management",
description = "API's for registering and managing students")
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    //1. Register a new student
    @Operation(
            summary= "Register a new student",
            description = "Creates a new student record in the library"
    )
    @PostMapping
    public ResponseEntity<StudentResponseDto> registerStudent(
            @Valid @RequestBody StudentRequestDto requestDto) {

        StudentResponseDto responseDto = studentService.registerStudent(requestDto);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    //2. Get student by Id
    @GetMapping("/{studentId}")
    public ResponseEntity<StudentResponseDto> getStudentById(
            @PathVariable Long studentId) {

        StudentResponseDto responseDto =
                studentService.getStudentById(studentId);

        return ResponseEntity.ok(responseDto);
    }

    //3. Get all Students
    @GetMapping
    public ResponseEntity<List<StudentResponseDto>> getAllStudents(){

        List<StudentResponseDto> students =
                studentService.getAllStudents();

        return ResponseEntity.ok(students);
    }


    //4. Update student details
    @PutMapping("/{studentId}")
    public ResponseEntity<StudentResponseDto> updateStudent(
          @PathVariable Long studentId, @Valid @RequestBody StudentRequestDto requestDto) {

        StudentResponseDto responseDto =
                studentService.updateStudent(studentId, requestDto);

        return ResponseEntity.ok(responseDto);
    }

    //5. Delete student by Id
    @Operation(
            summary = "Delete student by Id",
            description = "Deletes a student record from the library"
    )
    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> deleteStudent(
            @PathVariable Long studentId) {

        studentService.deleteStudent(studentId);
        return ResponseEntity.noContent().build();
    }

}
