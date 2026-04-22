package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.CourseFeeDTO;
import org.kreyzon.stripe.entity.CourseFee;
import org.kreyzon.stripe.entity.InvoiceSequence;
import org.kreyzon.stripe.entity.Student;
import org.kreyzon.stripe.entity.User;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.InvoiceSequenceRepository;
import org.kreyzon.stripe.repository.StudentRepository;
import org.kreyzon.stripe.repository.UserRepository;
import org.kreyzon.stripe.service.EmailService;
import org.kreyzon.stripe.service.EmailServices;
import org.kreyzon.stripe.service.StudentService;
import org.kreyzon.stripe.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "https://impulz-lms.com")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private EmailServices emailServices;
    @Autowired
    private InvoiceSequenceRepository invoiceSequenceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @PostMapping("/student")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        // Set status to "active"
        student.setStatus("active");

        // Save the student first to get the ID
        Student savedStudent = studentRepository.save(student);

        // Create a corresponding User
        User user = new User();
        user.setName(savedStudent.getName());
        user.setEmail(savedStudent.getEmail());
        // Ensure that the password is hashed before storing
        user.setPassword(savedStudent.getPassword());
        user.setUsertype(1);
        user.setStatus("active");
        // Set the sfid to the saved student's ID
        user.setSfid(savedStudent.getId());

        // Save the user
        userService.createUser(user);

        return ResponseEntity.ok(savedStudent);
    }

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/student/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new VenueNotFoundException(id));
    }

    @PutMapping("/student/{id}")
    public Student updateUser(@RequestBody Student newStudent, @PathVariable Long id) {
        return studentRepository.findById(id).map(student -> {
                    student.setName(newStudent.getName());
                    student.setNric(newStudent.getNric());
                    student.setEmail(newStudent.getEmail());
                    student.setPhone(newStudent.getPhone());
                    student.setGender(newStudent.getGender());
                    student.setDob(newStudent.getDob());
                    student.setPassword(newStudent.getPassword());
//                    student.setAddress(newStudent.getAddress());
//                    student.setPostalcode(newStudent.getPostalcode());
//                    student.setRace(newStudent.getRace());
//                    student.setPassport(newStudent.getPassport());
//                    student.setPassportexpiredate(newStudent.getPassportexpiredate());
//                    student.setCourse(newStudent.getCourse());
//                    student.setCitizenship(newStudent.getCitizenship());
//                    student.setEduction(newStudent.getEduction());
//                    student.setEmploymentstatus(newStudent.getEmploymentstatus());
//                    student.setSalary(newStudent.getSalary());
//                    student.setCompanyname(newStudent.getCompanyname());
//                    student.setCorporatecompanysponsored(newStudent.getCorporatecompanysponsored());
                    student.setDesignation(newStudent.getDesignation());
                    student.setProfileUrl(newStudent.getProfileUrl());
//                    student.setStudentId(newStudent.getStudentId());
//                    student.setCertificateStatus(newStudent.isCertificateStatus()); // Update certificateStatus
//                    student.setInstitutionDetails(newStudent.getInstitutionDetails()); // Update institutionDetails
//                    student.setWorkExpirences(newStudent.getWorkExpirences()); // Update workExpirences
                    // Save updated student
                    Student updatedStudent = studentRepository.save(student);

                    // Update User password by email
//                    userRepository.findByEmail(updatedStudent.getEmail())
//                            .ifPresentOrElse(user -> {
//                                String encodedPassword = passwordEncoder.encode(newStudent.getPassword()); // Encode the new password
//                                user.setPassword(encodedPassword); // Set the encoded password
//                                userRepository.save(user); // Save the user with the new password
//                                System.out.println("Password updated for user with email: " + user.getEmail()); // Logging for confirmation
//                            }, () -> {
//                                System.out.println("User not found for email: " + updatedStudent.getEmail()); // Logging if user not found
//                            });

                    return updatedStudent;
                })
                .orElseThrow(() -> new VenueNotFoundException(id));
    }

    @DeleteMapping("/student/{id}")
    public String deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            throw new VenueNotFoundException(id);
        }
        studentRepository.deleteById(id);
        return "Student with id " + id + " has been deleted successfully.";
    }

    @GetMapping("/count/active")
    public Long getActiveStudentCount() {
        return studentRepository.countByStatus("Active"); // Filter by active status
    }

    // Endpoint to update certificate status
    @PutMapping("/student/{id}/certificate")
    public Student updateCertificateStatus(@PathVariable Long id, @RequestParam boolean certificateStatus) {
        return studentRepository.findById(id)
                .map(student -> {
                    student.setCertificateStatus(certificateStatus);
                    return studentRepository.save(student);
                })
                .orElseThrow(() -> new VenueNotFoundException(id));
    }


//    @PostMapping("/add")
//    public ResponseEntity<CourseFee> addCourseFee(@RequestBody CourseFeeDTO courseFeeDTO) {
//        // Find student by NRIC or other unique identifier
//        Optional<Student> studentOptional = studentRepository.findByNric(courseFeeDTO.getFinNric());
//
//        if (studentOptional.isPresent()) {
//            Student student = studentOptional.get();
//
//            // Generate invoice number
//            String invoiceNumber = generateInvoiceNumber(courseFeeDTO.getFeestype());
//
//            // Create a new CourseFee instance
//            CourseFee courseFee = new CourseFee();
//            courseFee.setInvoiceNumber(invoiceNumber);
//            courseFee.setDate(courseFeeDTO.getDate());
//            courseFee.setStudentName(courseFeeDTO.getStudentName());
//            courseFee.setFeestype(courseFeeDTO.getFeestype());
//            courseFee.setFinNric(courseFeeDTO.getFinNric());
//            courseFee.setCourse(courseFeeDTO.getCourse());
//            courseFee.setDescription(courseFeeDTO.getDescription());
//            courseFee.setAmount(courseFeeDTO.getAmount());
//
//            // Add CourseFee to the student's list
//            student.getCourseFee().add(courseFee);
//
//            // Save the student entity
//            studentRepository.save(student);
//
//            // Return the saved course fee data
//            return new ResponseEntity<>(courseFee, HttpStatus.CREATED);
//        } else {
//            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
//        }
//    }
//
//
//    private String generateInvoiceNumber(String feestype) {
//        // Find or create sequence for the given feestype
//        InvoiceSequence invoiceSequence = invoiceSequenceRepository.findByFeestype(feestype)
//                .orElseGet(() -> {
//                    InvoiceSequence newSequence = new InvoiceSequence();
//                    newSequence.setFeestype(feestype);
//                    newSequence.setSequence(0);
//                    return invoiceSequenceRepository.save(newSequence);
//                });
//
//        // Increment sequence
//        int newSequenceNumber = invoiceSequence.getSequence() + 1;
//        invoiceSequence.setSequence(newSequenceNumber);
//        invoiceSequenceRepository.save(invoiceSequence);
//
//        // Format invoice number
//        String prefix = feestype.equals("Registration fee") ? "TII" : "TII-";
//        return prefix + String.format("%05d", newSequenceNumber);
//    }

    @GetMapping("/student/search")
    public ResponseEntity<Student> getStudentByNric(@RequestParam String nric) {
        Optional<Student> studentOptional = studentRepository.findByNric(nric);

        if (studentOptional.isPresent()) {
            return new ResponseEntity<>(studentOptional.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkStudentExists(
            @RequestParam(required = false) String nric,
            @RequestParam(required = false) String email) {

        boolean exists = studentRepository.existsByNricOrEmail(nric, email);
        return ResponseEntity.ok(exists);
    }

}
