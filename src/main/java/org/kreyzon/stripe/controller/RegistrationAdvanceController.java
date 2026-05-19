package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.entity.Intake.DateSession;
import org.kreyzon.stripe.entity.Intake.IntakeDetailsDay;
import org.kreyzon.stripe.entity.Intake.IntakeDetailsSession;
import org.kreyzon.stripe.entity.Intake.Week;
import org.kreyzon.stripe.repository.*;
import org.kreyzon.stripe.service.AlumniService;
import org.kreyzon.stripe.service.EmailService;
import org.kreyzon.stripe.service.RegistrationAdvanceService;
import org.kreyzon.stripe.service.StripeService;
import org.kreyzon.stripe.utils.Constant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/registrationadvances")
public class RegistrationAdvanceController {
    @Autowired
    private TimeTableRepository timeTableRepository;
    @Autowired
    private RegistrationAdvanceService registrationAdvanceService;
    @Autowired
    private IntakeDetailsRepository intakeDetailsRepository;
    @Autowired
    private StripeService stripeService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;

    @Autowired
    private AlumniRepository alumniRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private InvoiceSequenceRepository invoiceSequenceRepository;

    @Autowired
    private AlumniService alumniService;

    @Autowired
    private StudentIdSequenceRepository studentIdSequenceRepository;


    @GetMapping("/getAllStudent")
    public ResponseEntity<List<RegistrationAdvance>> getAllEnrollments() {
        List<RegistrationAdvance> enrollments = registrationAdvanceService.getAllEnrollments();
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/student/{studentId}/registration-advances")
    public ResponseEntity<List<RegistrationAdvance>> getRegistrationAdvancesByStudentId(@PathVariable Long studentId) {
        List<RegistrationAdvance> registrationAdvances = registrationAdvanceService.getRegistrationAdvancesByStudentId(studentId);
        if (!registrationAdvances.isEmpty()) {
            return ResponseEntity.ok(registrationAdvances);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    @PostMapping
    public ResponseEntity<RegistrationAdvance> enrollStudent(@RequestBody EnrollmentDTO enrollmentDTO) {
        System.out.println("Received DTO: " + enrollmentDTO);
        RegistrationAdvance enrollment = registrationAdvanceService.enrollStudent(
                enrollmentDTO,
                enrollmentDTO.getStartModulus(),
                enrollmentDTO.getEnrollmentDate(),
                enrollmentDTO.getScheduleDate()

        );
        if (enrollment != null) {
            return ResponseEntity.ok(enrollment);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationAdvance> getRegistrationAdvanceById(@PathVariable Long id) {
        RegistrationAdvance registrationAdvance = registrationAdvanceService.getRegistrationAdvanceById(id);
        if (registrationAdvance != null) {
            return new ResponseEntity<>(registrationAdvance, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @PostMapping("/approvestudent")
    public ResponseEntity<String> sendInvoiceEmail(@RequestParam Long Id
//            @RequestParam String pdfUrl,
//            @RequestParam String approver,
//            @RequestParam String approverId
    ) {
        try {
            // Retrieve RegistrationAdvance entity
            Optional<RegistrationAdvance> optionalRegistrationAdvance = registrationAdvanceRepository.findById(Id);
            if (!optionalRegistrationAdvance.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("RegistrationAdvance not found");
            }
            RegistrationAdvance registrationAdvance = optionalRegistrationAdvance.get();
            Long batchId = registrationAdvance.getBatch().getId();
            if (batchId == null) {

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Batch ID must be provided in RegistrationAdvance");
            }
            // 🛑 Check for duplicate NRIC with status 'Active' in RegistrationAdvance
            String nric = registrationAdvance.getNric();  // adjust if field name differs
            Optional<RegistrationAdvance> existingActive = registrationAdvanceRepository
                    .findByNricAndStatusAndIdNot(nric, "Active", registrationAdvance.getId());

            if (existingActive.isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("An active registration with this NRIC already exists.");
            }
//            registrationAdvanceService.getRegistrationAdvanceInfoAndSendEmail(Id);
            // Retrielve the associated Student entity
            Student student = registrationAdvance.getStudent();
            if (student == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found");
            }
//            registrationAdvanceService.sendApprovalEmail(Id);

            // Retrieve the User entity by sfid (which corresponds to the Student ID)
            Optional<User> optionalUser = userRepository.findBySfidAndUsertype(student.getId(), 1);
            if (!optionalUser.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }
            User user = optionalUser.get();

            // Send email

//            registrationAdvanceService. sendWhatsAppMessageForApprove(pdfUrl, registrationAdvance);
            // Update status of RegistrationAdvance, Student, and User
            registrationAdvance.setStatus("Active");
            student.setStatus("Active");
            user.setStatus("Active");





// Step 1: Generate prefix like MAY25
            LocalDate now = registrationAdvance.getScheduleDate().get(0).getStartDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM");
            String month = now.format(formatter); // e.g., May (no .toUpperCase())
            String year = String.valueOf(now.getYear()).substring(2); // e.g., 25
            String courseShortCode = RegistrationAdvanceService.generateCourseShortCode(registrationAdvance.getBatch().getCourse());

            String monthYearPrefix = courseShortCode + month + year; // e.g., DCOMPAMAY25

            StudentIdSequence sequence = studentIdSequenceRepository.findById(monthYearPrefix)
                    .orElseGet(() -> {
                        StudentIdSequence newSeq = new StudentIdSequence();
                        newSeq.setPrefix(monthYearPrefix);
                        newSeq.setLastUsedNumber(0); // start from 0
                        return newSeq;
                    });

// Increment and generate custom student ID
            int newNumber = sequence.getLastUsedNumber() + 1;
            sequence.setLastUsedNumber(newNumber);
            studentIdSequenceRepository.save(sequence); // persist the updated number

            String customStudentId = monthYearPrefix + "-" + String.format("%02d", newNumber);

// Set the generated student ID to RegistrationAdvance and Student
            registrationAdvance.setStudentIds(customStudentId);

            try {
                registrationAdvanceService.sendApprovalEmail(Id);
                System.out.println("✅ Approval email sent successfully for ID: " + Id);
            } catch (Exception ex) {
                System.err.println("❌ Email sending failed: " + ex.getMessage());
                ex.printStackTrace();
            }
            // Set the email sent date


            // Set approver details
//            registrationAdvance.setApprover(approver);
//            registrationAdvance.setApproverId(approverId);

            // Process schedule dates
            List<ScheduleDate> scheduleDates = registrationAdvance.getScheduleDate();
            LocalDate firstStartDate = null;
            if (!scheduleDates.isEmpty()) {
                firstStartDate = scheduleDates.get(0).getStartDate(); // Use LocalDate directly
            }
            EnrollmentDTO enrollmentDTO = new EnrollmentDTO();
            enrollmentDTO.setBatchId(batchId);
            String intakeId = registrationAdvance.getIntakeId();
//            String intakeIdWith = registrationAdvanceService.generateIntakeIdDetails(enrollmentDTO,  registrationAdvance.getScheduleDate().get(0).getStartDate());
            String intakeIdWith = registrationAdvanceService.generateIntakeIdDetails(enrollmentDTO, registrationAdvance.getScheduleDate().get(0).getStartDate());
            registrationAdvance.setIntakeId(intakeIdWith);
//            registrationAdvance.setIntakeId(intakeIdWith);

            String effectiveIntakeId = intakeId != null ? intakeId : intakeIdWith;

            Optional<IntakeDetails> existingIntakeDetails = intakeDetailsRepository.findByIntakeId(effectiveIntakeId);
            existingIntakeDetails.ifPresentOrElse(
                    intakeDetails -> {
                        // IntakeDetails already exists, no action needed
                        System.out.println("IntakeDetails with intakeId " + effectiveIntakeId + " already exists.");
                    },
                    () -> {
                        // IntakeDetails does not exist, create and save a new entity
                        IntakeDetails newIntakeDetails = new IntakeDetails();
                        TimeTable newTimeTable = new TimeTable();
                        newIntakeDetails.setIntakeId(effectiveIntakeId);

                        // Set batchId and other details
                        newIntakeDetails.setBatchId(registrationAdvance.getBatch().getId());
                        newIntakeDetails.setCourse(registrationAdvance.getBatch().getCourse());
                        newIntakeDetails.setType(registrationAdvance.getBatch().getType());
                        newIntakeDetails.setLessonsPerWeek(registrationAdvance.getBatch().getLessonsPerWeek());
                        newIntakeDetails.setAssignment(registrationAdvance.getBatch().isAssignment());

                        newTimeTable.setCourse(registrationAdvance.getBatch().getCourse());
                        newTimeTable.setBatchId(registrationAdvance.getBatch().getId());
                        newTimeTable.setIntakeId(effectiveIntakeId);
                        newTimeTable.setType(registrationAdvance.getBatch().getType());

                        //set days in intake

                        // Copy the days list from Batch to IntakeDetails
                        List<IntakeDetailsDay> copiedDays = registrationAdvance.getBatch().getDays().stream()
                                .map(day -> {
                                    IntakeDetailsDay newDay = new IntakeDetailsDay();
                                    newDay.setDay(day.getDay());

                                    // Copy sessions for each day
                                    Map<String, IntakeDetailsSession> copiedSessions = day.getSessions().entrySet().stream()
                                            .collect(Collectors.toMap(Map.Entry::getKey, e -> {
                                                Session originalSession = e.getValue();
                                                IntakeDetailsSession newSession = new IntakeDetailsSession();
                                                newSession.setStartTime(originalSession.getStartTime());
                                                newSession.setEndTime(originalSession.getEndTime());
                                                // Set additional fields as needed
                                                return newSession;
                                            }));

                                    newDay.setSessions(copiedSessions); // Set copied sessions for the new day
                                    return newDay;
                                })
                                .collect(Collectors.toList());

// Set the copied days list to IntakeDetails
                        newIntakeDetails.setIntakeDetailsDays(copiedDays);


                        // Copy the moduleDetails list
                        List<ModuleDetail> copiedModuleDetail = registrationAdvance.getBatch().getModuleDetails().stream()
                                .map(md -> {
                                    ModuleDetail moduleDetail = new ModuleDetail();
                                    moduleDetail.setId(md.getId());
                                    moduleDetail.setModuleName(md.getModuleName());
                                    return moduleDetail;
                                })
                                .collect(Collectors.toList());

                        newTimeTable.setModuleDetails(copiedModuleDetail);


                        // Create deep copies of the assessors and trainers lists
                        List<String> copiedAssessors = new ArrayList<>(registrationAdvance.getBatch().getAssessors());
                        List<String> copiedTrainers = new ArrayList<>(registrationAdvance.getBatch().getTrainers());

                        newIntakeDetails.setAssessors(copiedAssessors);
                        newIntakeDetails.setTrainers(copiedTrainers);


                        //schedule date details
                        List<ScheduleDateDetails> copiedScheduleDates = registrationAdvance.getScheduleDate().stream()
                                .map(sd -> {
                                    ScheduleDateDetails scheduleDateDetails = new ScheduleDateDetails();
                                    scheduleDateDetails.setStartModulus(sd.getStartModulus());
                                    scheduleDateDetails.setStartDate(sd.getStartDate());
                                    scheduleDateDetails.setEndDate(sd.getEndDate());

                                    if (registrationAdvance.getBatch() == null) {
                                        throw new IllegalStateException("Batch is null in registrationAdvance");
                                    }

                                    scheduleDateDetails.setVenue(registrationAdvance.getBatch().getVenue());
                                    System.out.println("✅ Venue: " + registrationAdvance.getBatch().getVenue());

                                    // Assign the first trainer from the trainers list
                                    if (!copiedTrainers.isEmpty()) {
                                        scheduleDateDetails.setTrainer(copiedTrainers.get(0));
                                    }

                                    // Create a list of weeks
                                    List<Week> weeks = new ArrayList<>();
                                    int assignedWeekNumber = 1;
                                    int weekNumber = 1;
                                    DayOfWeek weekStartDay = DayOfWeek.MONDAY;

                                    // Set currentDate to the start date of the schedule without adjusting backward
                                    LocalDate currentDate = sd.getStartDate().with(TemporalAdjusters.firstDayOfMonth());
                                    LocalDate endDate = sd.getEndDate().with(TemporalAdjusters.lastDayOfMonth());

                                    boolean isFirstWeek = true;

                                    // Iterate through the date range from startDate to endDate, week by week
                                    while (!currentDate.isAfter(endDate)) {

                                        LocalDate startOfWeek;
                                        LocalDate endOfWeek;

                                        if (isFirstWeek) {
                                            startOfWeek = currentDate;
                                            endOfWeek = currentDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                                            isFirstWeek = false;
                                        } else {
                                            startOfWeek = currentDate.with(TemporalAdjusters.nextOrSame(weekStartDay));
                                            endOfWeek = startOfWeek.plusDays(6);
                                        }
                                        // If the start of the week is after endDate, stop further processing
                                        if (startOfWeek.isAfter(endDate)) break;

                                        List<DateSession> dateSessions = new ArrayList<>();

                                        // Iterate over each day in the batch days list to find specific days within the current week
                                        // Inside the loop where you're setting up the DateSession:
                                        for (Day dayObj : registrationAdvance.getBatch().getDays()) {
                                            String specificDay = dayObj.getDay().toUpperCase(); // e.g., "FRIDAY"
                                            DayOfWeek targetDayOfWeek = DayOfWeek.valueOf(specificDay);

                                            // Find the first occurrence of the target day within the week
                                            LocalDate occurrenceInSameWeek = startOfWeek.with(TemporalAdjusters.nextOrSame(targetDayOfWeek));

                                            // Ensure the occurrence is within the module date range and the current week
                                            if (!occurrenceInSameWeek.isAfter(endDate) &&
//                                                    !occurrenceInSameWeek.isBefore(sd.getStartDate()) &&
                                                    !occurrenceInSameWeek.isAfter(endOfWeek)) {

                                                // Create a sorted map for sessions
                                                Map<String, Session> sortedSessions = new LinkedHashMap<>();

// Sort sessions based on their desired order (Session 1, Session 2, etc.)
// Ensure that session names are sorted by their numeric part (i.e., "Session 1", "Session 2", ...)
                                                dayObj.getSessions().keySet().stream()
                                                        .sorted(Comparator.comparingInt(s -> Integer.parseInt(s.split(" ")[1])))  // Sorting by session number
                                                        .forEach(sessionName -> {
                                                            sortedSessions.put(sessionName, dayObj.getSessions().get(sessionName));
                                                        });


                                                // Create DateSession and add the sorted sessions
                                                DateSession dateSession = new DateSession();
                                                dateSession.setDate(occurrenceInSameWeek);
                                                dateSession.setDay(specificDay.toLowerCase());
                                                dateSession.setSessions(sortedSessions); // Use the sorted sessions
                                                dateSessions.add(dateSession);
                                            }
                                        }

                                        // Only add the week if there are valid date sessions
                                        if (!dateSessions.isEmpty()) {
                                            Week week = new Week();
                                            week.setWeekNumber(assignedWeekNumber++);
                                            week.setDates(dateSessions);
                                            weeks.add(week);
                                        }

                                        // Move to the next week by setting currentDate to the day after the current week's end
                                        weekNumber++;
                                        currentDate = endOfWeek.plusDays(1);
                                    }

                                    // Set the list of weeks to ScheduleDateDetails
                                    scheduleDateDetails.setWeeks(weeks);

                                    return scheduleDateDetails;
                                })
                                .collect(Collectors.toList());

// Now store the copiedScheduleDates in the database
                        newIntakeDetails.setScheduleDateDetails(copiedScheduleDates);


                        // Copy the scheduleDateDetails list with days and their sessions
                        List<ScheduleDateDetail> copiedScheduleDate = registrationAdvance.getScheduleDate().stream()
                                .map(sd -> {
                                    ScheduleDateDetail scheduleDateDetail = new ScheduleDateDetail();
                                    scheduleDateDetail.setStartModulus(sd.getStartModulus());
                                    scheduleDateDetail.setStartDate(sd.getStartDate());
                                    scheduleDateDetail.setEndDate(sd.getEndDate());
                                    scheduleDateDetail.setVenue(registrationAdvance.getBatch().getVenue());

                                    scheduleDateDetail.setStartTime(LocalTime.of(8, 0));
                                    scheduleDateDetail.setEndTime(LocalTime.of(17, 30));
                                    // Extract the day names from the days list in the batch
                                    List<String> dayNames = registrationAdvance.getBatch().getDays().stream()
                                            .map(dayResponse -> dayResponse.getDay()) // Extract the day name
                                            .collect(Collectors.toList());

                                    scheduleDateDetail.setDays(dayNames); // Set the list of day names

                                    // Assign the first trainer from the trainers list
                                    if (!copiedTrainers.isEmpty()) {
                                        scheduleDateDetail.setTrainer(copiedTrainers.get(0));
                                    }

                                    return scheduleDateDetail;
                                })
                                .collect(Collectors.toList());

                        newTimeTable.setScheduleDateDetails(copiedScheduleDate);
                        // Copy the moduleDetails list
                        List<ModuleDetails> copiedModuleDetails = registrationAdvance.getBatch().getModuleDetails().stream()
                                .map(md -> {
                                    ModuleDetails moduleDetails = new ModuleDetails();
                                    moduleDetails.setId(md.getId());
                                    moduleDetails.setModuleName(md.getModuleName());
                                    return moduleDetails;
                                })
                                .collect(Collectors.toList());

                        newIntakeDetails.setModuleDetails(copiedModuleDetails);

                        // Set the days list
//                    newIntakeDetails.setDays(new ArrayList<>(registrationAdvance.getBatch().getDays()));
//
//                    // Set the sessions map
//                    newIntakeDetails.setSessions(new HashMap<>(registrationAdvance.getBatch().getSessions()));

                        intakeDetailsRepository.save(newIntakeDetails);
                        timeTableRepository.save(newTimeTable);
                    }
            );
            // Save the changes
            registrationAdvanceRepository.save(registrationAdvance);

            studentRepository.save(student);
            userRepository.save(user);

            // Include only the overall start date in the response
            return ResponseEntity.ok("Email sent, date stored, and status updated successfully. " +
                    "Overall start date: " + (firstStartDate != null ? firstStartDate.toString() : "No schedule date set") +
                    ". Is Late: " + (firstStartDate != null ? (LocalDate.now().isAfter(firstStartDate) ? "true" : "false") : "N/A"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send email and update status");
        }
    }


    @PostMapping("/addRegistrationFee")
    public ResponseEntity<CourseFee> addCourseFeeToRegistration(@RequestBody CourseFeeDTO courseFeeDTO) {
        String status = courseFeeDTO.getStatus();

        if ("Alumni".equalsIgnoreCase(status)) {
            // --- Handle ALUMNI logic ---
            Optional<Alumni> alumniOptional = alumniRepository.findByNric(courseFeeDTO.getFinNric());
            if (alumniOptional.isPresent()) {
                Alumni alumni = alumniOptional.get();

                // Generate invoice number
                String invoiceNumber = generateInvoiceNumber(courseFeeDTO.getFeestype());

                List<CourseFee> courseFees = alumni.getCourseFees();
                if (courseFees == null) courseFees = new ArrayList<>();

                double totalPaidForCourse = courseFees.stream()
                        .filter(f -> f != null && "Course fee".equalsIgnoreCase(f.getFeestype()))
                        .mapToDouble(CourseFee::getAmount).sum();

                double totalPaidForRegistration = courseFees.stream()
                        .filter(f -> f != null && "Registration fee".equalsIgnoreCase(f.getFeestype()))
                        .mapToDouble(CourseFee::getAmount).sum();

                double totalDiscountForCourse = courseFees.stream()
                        .filter(f -> f != null && "Course fee".equalsIgnoreCase(f.getFeestype()))
                        .mapToDouble(CourseFee::getDiscount).sum();

                double totalDiscountForRegistration = courseFees.stream()
                        .filter(f -> f != null && "Registration fee".equalsIgnoreCase(f.getFeestype()))
                        .mapToDouble(CourseFee::getDiscount).sum();

                double currentCourseFeeBalance = alumni.getCourseFee() - (totalPaidForCourse + totalDiscountForCourse);
                double currentRegistrationFeeBalance = alumni.getRegistrationFee() - (totalPaidForRegistration + totalDiscountForRegistration);

                double effectivePayment = courseFeeDTO.getAmount();
                double discount = courseFeeDTO.getDiscount() != null ? courseFeeDTO.getDiscount() : 0.0;

                if ("Course fee".equalsIgnoreCase(courseFeeDTO.getFeestype())) {
                    currentCourseFeeBalance -= (effectivePayment + discount);
                } else if ("Registration fee".equalsIgnoreCase(courseFeeDTO.getFeestype())) {
                    currentRegistrationFeeBalance -= (effectivePayment + discount);
                }

                currentCourseFeeBalance = Math.max(currentCourseFeeBalance, 0);
                currentRegistrationFeeBalance = Math.max(currentRegistrationFeeBalance, 0);

                CourseFee courseFee = new CourseFee();
                courseFee.setInvoiceNumber(invoiceNumber);
                courseFee.setDate(courseFeeDTO.getDate());
                courseFee.setStudentName(courseFeeDTO.getStudentName());
                courseFee.setFeestype(courseFeeDTO.getFeestype());
                courseFee.setFinNric(courseFeeDTO.getFinNric());
                courseFee.setCourse(courseFeeDTO.getCourse());
                courseFee.setDescription(courseFeeDTO.getDescription());
                courseFee.setAmount(courseFeeDTO.getAmount());
                courseFee.setDiscount(discount);
                courseFee.setCourseFeebalance(currentCourseFeeBalance);
                courseFee.setRegistrationFeebalance(currentRegistrationFeeBalance);

                alumni.getCourseFees().add(courseFee);
                alumniRepository.save(alumni);

                alumniService.sendEmailForReceipt(alumni.getId(), courseFee);

                return new ResponseEntity<>(courseFee, HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
            }
        } else {
            // --- Use your original RegistrationAdvance logic here ---
            return handleRegistrationAdvancePayment(courseFeeDTO);
        }
    }


    private ResponseEntity<CourseFee> handleRegistrationAdvancePayment(CourseFeeDTO courseFeeDTO){
        // Find RegistrationAdvance by NRIC or another unique identifier
        Optional<RegistrationAdvance> registrationOptional = registrationAdvanceRepository.findByNric(courseFeeDTO.getFinNric());

        if (registrationOptional.isPresent()) {
            RegistrationAdvance registrationAdvance = registrationOptional.get();

            // Generate invoice number
            String invoiceNumber = generateInvoiceNumber(courseFeeDTO.getFeestype());

            // Ensure courseFees is not null
            List<CourseFee> courseFees = registrationAdvance.getCourseFees();
            if (courseFees == null) {
                courseFees = new ArrayList<>(); // Initialize to avoid NullPointerException
            }

            // Calculate total paid amounts
            double totalPaidForCourse = courseFees.stream()
                    .filter(fee -> fee != null && "Course fee".equalsIgnoreCase(fee.getFeestype())) // Add null check
                    .mapToDouble(CourseFee::getAmount)
                    .sum();

            double totalPaidForRegistration = courseFees.stream()
                    .filter(fee -> fee != null && "Registration fee".equalsIgnoreCase(fee.getFeestype())) // Add null check
                    .mapToDouble(CourseFee::getAmount)
                    .sum();

            // Calculate total discounts applied
            double totalDiscountForCourse = courseFees.stream()
                    .filter(fee -> fee != null && "Course fee".equalsIgnoreCase(fee.getFeestype())) // Add null check
                    .mapToDouble(CourseFee::getDiscount)
                    .sum();

            double totalDiscountForRegistration = courseFees.stream()
                    .filter(fee -> fee != null && "Registration fee".equalsIgnoreCase(fee.getFeestype())) // Add null check
                    .mapToDouble(CourseFee::getDiscount)
                    .sum();

            // Calculate remaining balances
            double currentCourseFeeBalance = registrationAdvance.getCourseFee() - (totalPaidForCourse + totalDiscountForCourse);
            double currentRegistrationFeeBalance = registrationAdvance.getRegistrationFee() - (totalPaidForRegistration + totalDiscountForRegistration);

            // Get payment and discount from DTO
            double effectivePayment = courseFeeDTO.getAmount(); // This is the amount paid
            double discount = (courseFeeDTO.getDiscount() != null) ? courseFeeDTO.getDiscount() : 0.0; // This is the discount given

            // Adjust remaining balances based on the effective payment
            if ("Course fee".equalsIgnoreCase(courseFeeDTO.getFeestype())) {
                // Deduct effective payment + discount
                currentCourseFeeBalance -= (effectivePayment + discount);
            } else if ("Registration fee".equalsIgnoreCase(courseFeeDTO.getFeestype())) {
                // Deduct effective payment + discount
                currentRegistrationFeeBalance -= (effectivePayment + discount);
            }

            // Prevent negative balances
            currentCourseFeeBalance = Math.max(currentCourseFeeBalance, 0);
            currentRegistrationFeeBalance = Math.max(currentRegistrationFeeBalance, 0);

            // Create a new CourseFee instance
            CourseFee courseFee = new CourseFee();
            courseFee.setInvoiceNumber(invoiceNumber);
            courseFee.setDate(courseFeeDTO.getDate());
            courseFee.setStudentName(courseFeeDTO.getStudentName());
            courseFee.setFeestype(courseFeeDTO.getFeestype());
            courseFee.setFinNric(courseFeeDTO.getFinNric());
            courseFee.setCourse(courseFeeDTO.getCourse());
            courseFee.setDescription(courseFeeDTO.getDescription());
            courseFee.setAmount(courseFeeDTO.getAmount());
            courseFee.setDiscount(discount); // Set the discount value
            courseFee.setCourseFeebalance(currentCourseFeeBalance);
            courseFee.setRegistrationFeebalance(currentRegistrationFeeBalance);

            // Add CourseFee to the RegistrationAdvance's list
            registrationAdvance.getCourseFees().add(courseFee);

            // Save the RegistrationAdvance entity
            registrationAdvanceRepository.save(registrationAdvance);

            registrationAdvanceService.sendEmailForReceipt(registrationAdvance.getId(), courseFee);


            // Return the saved CourseFee data
            return new ResponseEntity<>(courseFee, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }

    }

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

//    private String generateInvoiceNumber() {
//        // Retrieve the single sequence entry, or create it if it doesn't exist
//        InvoiceSequence invoiceSequence = invoiceSequenceRepository.findById(1L)
//                .orElseGet(() -> {
//                    InvoiceSequence newSequence = new InvoiceSequence();
//                    newSequence.setSequence(0);
//                    return invoiceSequenceRepository.save(newSequence);
//                });
//
//        // Increment the sequence
//        int newSequenceNumber = invoiceSequence.getSequence() + 1;
//        invoiceSequence.setSequence(newSequenceNumber);
//        invoiceSequenceRepository.save(invoiceSequence);
//
//        // Format invoice number
//        String prefix = "TII";
//        return prefix + String.format("%05d", newSequenceNumber);
//    }

//    private String generateInvoiceNumber(String feestype) {
//        String prefix = "TII";
//        String suffix = "";
//
//        if ("Registration Fee".equalsIgnoreCase(feestype)) {
//            suffix = "-R";
//        }
//
//        // Fetch or create a unique sequence for this fee type
//        InvoiceSequence invoiceSequence = invoiceSequenceRepository.findByFeestype(feestype)
//                .orElseGet(() -> {
//                    InvoiceSequence newSequence = new InvoiceSequence();
//                    newSequence.setFeestype(feestype);  // Associate with fee type
//                    newSequence.setSequence(0);  // Start sequence from 0
//                    return invoiceSequenceRepository.save(newSequence);
//                });
//
//        // Increment sequence
//        int newSequenceNumber = invoiceSequence.getSequence() + 1;
//        invoiceSequence.setSequence(newSequenceNumber);
//        invoiceSequenceRepository.save(invoiceSequence);
//
//        // Format invoice number
//        return prefix + String.format("%05d", newSequenceNumber) + suffix;
//    }

    //new type
    private String generateInvoiceNumber(String invoiceType) {
        // Retrieve the single sequence entry, or create it if it doesn't exist
        InvoiceSequence invoiceSequence = invoiceSequenceRepository.findById(1L)
                .orElseGet(() -> {
                    InvoiceSequence newSequence = new InvoiceSequence();
                    newSequence.setSequence(0);
                    newSequence.setFeestype(invoiceType);
                    return invoiceSequenceRepository.save(newSequence);
                });

        // Increment the sequence
        int newSequenceNumber = invoiceSequence.getSequence() + 1;
        invoiceSequence.setSequence(newSequenceNumber);
        invoiceSequenceRepository.save(invoiceSequence);

        // Format invoice number
        return String.format("%05d", newSequenceNumber);
    }




    //for payment search by nric
    @GetMapping("/registration/search")
    public ResponseEntity<SearchByNricDTO> getRegistrationByNric(@RequestParam String nric) {
        // Step 1: First try Alumni
        Optional<Alumni> alumniOptional = alumniRepository.findByNric(nric);

        if (alumniOptional.isPresent()) {
            Alumni alumni = alumniOptional.get();

            if (!"Active".equalsIgnoreCase(alumni.getStatus()) &&
                    !"Alumni".equalsIgnoreCase(alumni.getStatus())) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            return ResponseEntity.ok(buildSearchDTOFromAlumni(alumni));
        }

        // Step 2: Fall back to RegistrationAdvance
        Optional<RegistrationAdvance> registrationOptional = registrationAdvanceRepository.findByNric(nric);

        if (registrationOptional.isPresent()) {
            RegistrationAdvance registration = registrationOptional.get();

            if (!"Active".equalsIgnoreCase(registration.getStatus()) &&
                    !"Alumni".equalsIgnoreCase(registration.getStatus())) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            return ResponseEntity.ok(buildSearchDTOFromRegistration(registration));
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }


    private SearchByNricDTO buildSearchDTOFromRegistration(RegistrationAdvance registration) {
        double totalPaidCourseFee = 0.0;
        double totalPaidRegistrationFee = 0.0;
        double totalCourseFeeDiscount = 0.0;

        for (CourseFee fee : registration.getCourseFees()) {
            if ("Course fee".equalsIgnoreCase(fee.getFeestype())) {
                totalPaidCourseFee += fee.getAmount();
                if (fee.getDiscount() != null) {
                    totalCourseFeeDiscount += fee.getDiscount();
                }
            } else if ("Registration fee".equalsIgnoreCase(fee.getFeestype())) {
                totalPaidRegistrationFee += fee.getAmount();
            }
        }

        double remainingCourseFee = Math.max(registration.getCourseFee() - totalPaidCourseFee - totalCourseFeeDiscount, 0);
        double remainingRegistrationFee = Math.max(registration.getRegistrationFee() - totalPaidRegistrationFee, 0);

        return new SearchByNricDTO(
                registration.getName(),
                registration.getNric(),
                registration.getCourse(),
                remainingCourseFee,
                remainingRegistrationFee,
                registration.getStatus(),
                registration.getStudentIds(),
                registration.getEmail()
        );
    }

    private SearchByNricDTO buildSearchDTOFromAlumni(Alumni alumni) {
        double totalPaidCourseFee = 0.0;
        double totalPaidRegistrationFee = 0.0;
        double totalCourseFeeDiscount = 0.0;

        for (CourseFee fee : alumni.getCourseFees()) {
            if ("Course fee".equalsIgnoreCase(fee.getFeestype())) {
                totalPaidCourseFee += fee.getAmount();
                if (fee.getDiscount() != null) {
                    totalCourseFeeDiscount += fee.getDiscount();
                }
            } else if ("Registration fee".equalsIgnoreCase(fee.getFeestype())) {
                totalPaidRegistrationFee += fee.getAmount();
            }
        }

        double courseFee = alumni.getCourseFee() != null ? alumni.getCourseFee() : 0.0;
        double regFee = alumni.getRegistrationFee() != null ? alumni.getRegistrationFee() : 0.0;

        double remainingCourseFee = Math.max(courseFee - totalPaidCourseFee - totalCourseFeeDiscount, 0);
        double remainingRegistrationFee = Math.max(regFee - totalPaidRegistrationFee, 0);

        return new SearchByNricDTO(
                alumni.getName(),
                alumni.getNric(),
                alumni.getCourse(),
                remainingCourseFee,
                remainingRegistrationFee,
                alumni.getStatus(),
                alumni.getStudentIds(),
                alumni.getEmail()
        );
    }


    @GetMapping("/api/course-fee-details")
    public List<Map<String, Object>> getCourseFeeDetails(
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return registrationAdvanceService.getCourseFeeDetailsByDateRange(startDate, endDate);
    }


    @PutMapping("/{id}")
    public ResponseEntity<RegistrationAdvance> updateRegistrationAdvance(
            @PathVariable Long id,
            @RequestBody RegistrationAdvance updatedRegistrationAdvance) {

        Optional<RegistrationAdvance> updatedEntity =
                registrationAdvanceService.updateRegistrationAdvance(id, updatedRegistrationAdvance);

        return updatedEntity.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping("/registration/status")
    public List<RegistrationAdvance> getRegistrationsByStatus(@RequestParam String status) {
        return registrationAdvanceService.getRegistrationsByStatus(status);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestBody UpdateStatusDTO updateStatusDTO) {
        Optional<RegistrationAdvance> optionalRegistrationAdvance = registrationAdvanceRepository.findById(id);
        if (!optionalRegistrationAdvance.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("RegistrationAdvance not found");
        }

        RegistrationAdvance registrationAdvance = optionalRegistrationAdvance.get();
        registrationAdvance.setStatus(updateStatusDTO.getStatus());
        registrationAdvanceRepository.save(registrationAdvance);

        return ResponseEntity.ok("Status updated successfully");
    }

    @GetMapping("/active/{intakeId}")
    public ResponseEntity<List<RegistrationAdvance>> getActiveStudentsByIntakeId(@PathVariable String intakeId) {
        List<RegistrationAdvance> activeStudents = registrationAdvanceService.getActiveStudentsByIntakeId(intakeId);
        return ResponseEntity.ok(activeStudents);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRegistrationAdvance(@PathVariable Long id) {
        registrationAdvanceService.deleteRegistrationAdvance(id);
        return ResponseEntity.ok("RegistrationAdvance with id " + id + " deleted successfully.");
    }


    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkRegistrationExists(
            @RequestParam(required = false) String nric,
            @RequestParam(required = false) String email) {

        if (nric == null && email == null) {
            return ResponseEntity.ok(false);
        }

        boolean exists = registrationAdvanceRepository.existsByNricOrEmailAndStatus(nric, email);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/findExists")
    public ResponseEntity<?> checkIfExists(@RequestParam(required = false) String nric,
                                           @RequestParam(required = false) String email) {

        if (nric != null) {
            List<RegistrationAdvance> regList = registrationAdvanceRepository.findAllByNric(nric);
            if (!regList.isEmpty()) {
                long newCount = regList.stream()
                        .filter(r -> "New".equalsIgnoreCase(r.getStatus()))
                        .count();

                if (newCount > 1) {
                    List<Long> newIds = regList.stream()
                            .filter(r -> "New".equalsIgnoreCase(r.getStatus()))
                            .map(RegistrationAdvance::getId)
                            .toList();

                    return ResponseEntity.ok(Map.of(
                            "status", "two-new",
                            "registrationIds", newIds
                    ));
                } else {
                    RegistrationAdvance one = regList.get(0);
                    return ResponseEntity.ok(Map.of(
                            "status", one.getStatus(),
                            "registrationId", one.getId()
                    ));
                }
            }

//work
            Optional<RegistrationAdvance> regOpt = registrationAdvanceRepository.findByNric(nric);
            if (regOpt.isPresent()) {
                return ResponseEntity.ok(Map.of("status", regOpt.get().getStatus()));
            }

            // ✅ NRIC not found in Alumni or RegistrationAdvance
            return ResponseEntity.ok(true);
        }

        if (email != null) {
            Optional<Alumni> alumniOpt = alumniRepository.findByEmail(email);
            if (alumniOpt.isPresent()) {
                Long regId = alumniOpt.get().getRegistrationAdvanceId();
                boolean regAdvanceExists = registrationAdvanceRepository.findById(regId).isPresent();

                if (regAdvanceExists) {
                    return ResponseEntity.ok(Map.of("status", "Alumni"));
                } else {
                    return ResponseEntity.ok(Map.of("status", "New"));
                }
            }

            Optional<RegistrationAdvance> regOpt = registrationAdvanceRepository.findByEmail(email);
            if (regOpt.isPresent()) {
                return ResponseEntity.ok(Map.of("status", regOpt.get().getStatus()));
            }

            // ✅ Email not found in either table
            return ResponseEntity.ok(false);
        }

        // Default case: no parameters provided
        return ResponseEntity.badRequest().body("Missing NRIC or Email parameter");
    }



    @PostMapping("/update-certificates")
    public ResponseEntity<List<StudentCertificateDTO>> updateCertificates(@RequestBody List<Long> registrationIds) {
        List<StudentCertificateDTO> result = registrationAdvanceService.updateCertificateStatus(registrationIds);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/active/batch/{batchId}")
    public ResponseEntity<List<RegistrationAdvance>> getActiveStudentsByBatchId(
            @PathVariable Long batchId) {
        List<RegistrationAdvance> activeStudents =
                registrationAdvanceService.getActiveStudentsByBatchId(batchId);
        return ResponseEntity.ok(activeStudents);
    }

    @GetMapping("/intake/{intakeId}")
    public ResponseEntity<List<StudentMarkSheetDTO>> getMarkSheetsByIntakeId(@PathVariable String intakeId) {
        List<StudentMarkSheetDTO> grouped = registrationAdvanceService.getGroupedMarkSheetsByIntakeId(intakeId);
        return ResponseEntity.ok(grouped);
    }

    @PutMapping("/registration/{id}/marks")
    public ResponseEntity<?> updateMark(
            @PathVariable Long id,
            @RequestBody MarkUpdateRequest request) {

        Optional<RegistrationAdvance> optional = registrationAdvanceRepository.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        RegistrationAdvance registration = optional.get();

        List<MarkSheet> markSheets = registration.getMarkSheets();
        boolean found = false;
        for (MarkSheet markSheet : markSheets) {
            if (markSheet.getModule().equalsIgnoreCase(request.getModule())) {
                markSheet.setMark(request.getMark());
                found = true;
                break;
            }
        }

        if (!found) {
            return ResponseEntity.badRequest().body("Module not found");
        }

        registration.setMarkSheets(markSheets);
        registrationAdvanceRepository.save(registration);

        return ResponseEntity.ok("Mark updated successfully");
    }

    @GetMapping("/student/marksheet")
    public ResponseEntity<?> getStudentMarksheetByDetails(
            @RequestParam String nric,
            @RequestParam String email,
            @RequestParam String dob) {

        Optional<RegistrationAdvance> regOpt = registrationAdvanceRepository
                .findByStudentNricAndStudentEmailAndStudentDob(nric, email, dob);

        if (regOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Invalid");
        }

        RegistrationAdvance registration = regOpt.get();
        Student student = registration.getStudent();

        if ("Registered".equalsIgnoreCase(student.getStatus()) || "New".equalsIgnoreCase(student.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Still in register. Please contact admin.");
        }

        if (!"Active".equalsIgnoreCase(student.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid");
        }

        // Collect module marks, ignore -1
        Map<String, Integer> moduleMarks = new LinkedHashMap<>();
        for (MarkSheet markSheet : registration.getMarkSheets()) {
            if (markSheet.getMark() != -1) {
                moduleMarks.put(markSheet.getModule(), markSheet.getMark());
            }
        }

        // Prepare response
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("averageGradesPerModule", moduleMarks);
        response.put("student", student);

        return ResponseEntity.ok(response);
    }

}
