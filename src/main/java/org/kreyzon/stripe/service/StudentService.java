package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.Student;
import org.kreyzon.stripe.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    @Autowired
    private StudentRepository studentRepository;

    public void saveStudent(Student student) {
        studentRepository.save(student);
    }
}

