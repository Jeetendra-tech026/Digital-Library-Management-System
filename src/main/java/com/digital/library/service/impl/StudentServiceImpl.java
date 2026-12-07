package com.digital.library.service.impl;


import com.digital.library.dto.request.StudentRequestDto;
import com.digital.library.dto.response.StudentResponseDto;
import com.digital.library.entity.Student;
import com.digital.library.repository.StudentRepository;
import com.digital.library.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    //We are using constructor injection through Lombok's @RequiredArgsConstructor,
    // rather than field injection with @Autowired.

    private final StudentRepository studentRepository;

    @Override
    @Transactional
    public StudentResponseDto registerStudent(StudentRequestDto requestDto) {

        //check duplicate Email
        if(studentRepository.existsByEmail((requestDto.getEmail()))) {
            throw new IllegalArgumentException(("Email already registered"));
        }

        //check duplicate Phone Number
        if(studentRepository.existsByPhoneNumber((requestDto.getPhoneNumber()))) {
            throw new IllegalArgumentException(("phone number already registered"));
        }

        //convert DTO into Entity
        Student student = new Student();

        student.setName((requestDto.getName()));;
        student.setEmail((requestDto.getEmail()));;
        student.setPhoneNumber((requestDto.getPhoneNumber()));
        student.setAddress((requestDto.getAddress()));

        //save entity into database
        Student saveStudent= studentRepository.save(student);

        //convert entity into Response DTO
        return mapToResponseDto(saveStudent);

    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found with ID: " + studentId));
        return mapToResponseDto(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudents() {

        return studentRepository.findAll().stream().map((this::mapToResponseDto)).toList();

    }

    @Override
    @Transactional
    public StudentResponseDto updateStudent(Long studentId,
                                            StudentRequestDto requestDto) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found with Id :"  + studentId));


         //check email belongs to another student
        studentRepository.findByEmail(requestDto.getEmail())
                .filter(existing -> !existing.getId().equals(studentId))
                .ifPresent(existing ->{
                    throw new IllegalArgumentException("Email already registered");
                });

        //check phone number belongs to another student
        studentRepository.findByPhoneNumber(requestDto.getPhoneNumber())
                .filter(existing -> !existing.getId().equals(studentId))
                .ifPresent(existing ->{
                    throw new IllegalArgumentException("phone Number already registered");
                });

        student.setName((requestDto.getName()));
        student.setEmail(requestDto.getEmail());
        student.setPhoneNumber(requestDto.getPhoneNumber());
        student.setAddress((requestDto.getAddress()));

        Student updateStudent = studentRepository.save((student));

        return mapToResponseDto(updateStudent);
    }

    @Override
    @Transactional
    public void deleteStudent(Long studentId) {

        //Check whether student exists
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found with Id :"  + studentId));

        //Delete student from database
        studentRepository.delete(student);
    }

    //entity to Response DTO conversion
    private StudentResponseDto mapToResponseDto(Student student) {

        StudentResponseDto responseDto = new StudentResponseDto();

        responseDto.setId((student.getId()));
        responseDto.setName((student.getName()));
        responseDto.setPhoneNumber(student.getPhoneNumber());
        responseDto.setEmail((student.getEmail()));
        responseDto.setAddress((student.getAddress()));

        return responseDto;

    }
}
