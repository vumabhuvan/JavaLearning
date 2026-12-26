package com.learnspring.demo.service;

import com.learnspring.demo.model.Student;
import com.learnspring.demo.repo.StudentRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepo studentRepo;

    public StudentService(StudentRepo studentRepo) {
        this.studentRepo = studentRepo;
    }

    public List<Student> getStudents() {
        return studentRepo.findAll();
    }

    public Student addStudent(Student student) {
        student.setId(0);
        return studentRepo.save(student);
    }
}
