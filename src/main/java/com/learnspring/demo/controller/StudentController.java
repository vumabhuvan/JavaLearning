package com.learnspring.demo.controller;

import com.learnspring.demo.model.Student;
import com.learnspring.demo.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class StudentController {

 private final StudentService studentService;

 public StudentController(StudentService studentService) {
     this.studentService = studentService;
 }

@GetMapping("/students")
 public List<Student> getStudents()
 {
    return studentService.getStudents();
 }

 @GetMapping("/csrf-token")
 public CsrfToken getCsrfToken(HttpServletRequest request)
 {
     return (CsrfToken) request.getAttribute("_csrf");

 }
    @PostMapping("/students")
    public Student AddStudents(@RequestBody Student e)
    {
        return studentService.addStudent(e);
    }
}
