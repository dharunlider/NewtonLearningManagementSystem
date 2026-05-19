package org.kreyzon.stripe.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;
import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.repository.*;
import org.kreyzon.stripe.service.email.EmailService;
import org.kreyzon.stripe.service.email.NewRegistrationEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RegistrationAdvanceService {
    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;
    @Autowired
    IntakeCounterRepository intakeCounterRepository;

    @Autowired
    private  IntakeDetailsRepository intakeDetailsRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private NewRegistrationEmailService newRegistrationEmailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    public List<RegistrationAdvance> getAllEnrollments() {
        return registrationAdvanceRepository.findAll();
    }


    public List<RegistrationAdvance> getRegistrationAdvancesByStudentId(Long studentId) {
        // Implement logic to fetch registration advances by student ID from your data source (e.g., database)
        return registrationAdvanceRepository.findByStudentId(studentId);
    }

    public List<Map<String, Object>> getCourseFeeDetailsByDateRange(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay(); // 2025-03-01 00:00:00
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59); // 2025-03-01 23:59:59

        List<Object[]> rawData = registrationAdvanceRepository.findCourseFeeDetailsByDateRange(startDateTime, endDateTime);

        List<Map<String, Object>> responseData = new ArrayList<>();
        for (Object[] item : rawData) {
            Map<String, Object> record = new HashMap<>();
            record.put("studentName", item[0]);
            record.put("date", item[1]);
            record.put("amount", item[2]);
            record.put("invoiceNumber", item[3]);
            responseData.add(record);
        }

        return responseData;
    }

    public List<RegistrationAdvance> getRegistrationsByStatus(String status) {
        return registrationAdvanceRepository.findByStatus(status);
    }

    public List<InstallmentDue> generateInstallmentSchedule(LocalDate signDate, long courseFee, int moduleCount, boolean isProject) {
        if (signDate == null) {
            System.err.println("Sign date is null. Skipping installment generation.");
            return Collections.emptyList();
        }

        List<InstallmentDue> installmentList = new ArrayList<>();

        int totalInstallments = moduleCount + (isProject ? 2 : 0);
        long baseAmount = courseFee / totalInstallments;
        long remaining = courseFee % totalInstallments;

        for (int i = 0; i < totalInstallments; i++) {
            InstallmentDue due = new InstallmentDue();
            due.setInstallmentNo(i + 1);
            due.setAmount(i == totalInstallments - 1 ? baseAmount + remaining : baseAmount);

            if (i == 0) {
                due.setDateDue(signDate.plusDays(7));
            } else {
                due.setDateDue(installmentList.get(i - 1).getDateDue().plusMonths(1));
            }

            installmentList.add(due);
        }

        return installmentList;
    }


    public RegistrationAdvance enrollStudent(EnrollmentDTO enrollmentDTO, int startModulus, LocalDate enrollmentDate, List<ScheduleDate> scheduleDate  ) {
        Optional<Batch> batchOpt = batchRepository.findById(enrollmentDTO.getBatchId());
        RegistrationAdvance reg = new RegistrationAdvance();

        if (batchOpt.isPresent()) {
            Batch batch = batchOpt.get();

            // Assuming getDay() returns a String, e.g., "MONDAY"
            String startDayString = batch.getDays().get(0).getDay(); // First day as start
            String endDayString = batch.getDays().get(batch.getDays().size() - 1).getDay(); // Last day as end

// Convert String to DayOfWeek
            DayOfWeek startDay = DayOfWeek.valueOf(startDayString.toUpperCase());
            DayOfWeek endDay = DayOfWeek.valueOf(endDayString.toUpperCase()); // Dynamically choose the end day

            Batch batch1 = batchRepository.findById(batch.getId())
                    .orElseThrow(() -> new RuntimeException("Batch not found"));
            // Build mark sheet from batch modules
            List<MarkSheet> markSheets = new ArrayList<>();
            for (ModuleDetails moduleDetail : batch1.getModuleDetails()) {
                markSheets.add(new MarkSheet(
                        moduleDetail.getModuleName(),      // module
                        moduleDetail.getModuleNameCode(),      // moduleCode (make sure this getter exists)
                        -1                                 // default mark

                ));
                System.out.println("Module: " + moduleDetail.getModuleName() + ", Code: " + moduleDetail.getModuleNameCode());

            }
            reg.setMarkSheets(markSheets);


            // Create and save the new student
            Student student = new Student();
            student.setName(enrollmentDTO.getName());
            student.setNric(enrollmentDTO.getNric());
            student.setEmail(enrollmentDTO.getEmail());
            student.setPhone(enrollmentDTO.getPhone());
            student.setGender(enrollmentDTO.getGender());
            student.setDob((enrollmentDTO.getDob()));
            student.setPassword(enrollmentDTO.getPassword()); // Ensure password is securely hashed later
            student.setDesignation(enrollmentDTO.getDesignation());
            student.setProfileUrl(enrollmentDTO.getProfileUrl());
            student.setStatus("New");
            student.setType(enrollmentDTO.getType());
            student.setApprove(enrollmentDTO.getApprove());// Set profileUrl here
            student = studentRepository.save(student);


            // Create and save the new user
            User user = new User();
            user.setName(enrollmentDTO.getName());
            user.setEmail(enrollmentDTO.getEmail());
            String encodedPassword = passwordEncoder.encode(enrollmentDTO.getPassword());
            user.setPassword(encodedPassword);
            user.setUserId(UUID.randomUUID().toString());
            user.setStatus("New");
            user.setUsertype(1);
            user.setSfid(student.getId());
            userRepository.save(user);


            RegistrationAdvance enrollment = new RegistrationAdvance();
            enrollment.setStudent(student);
            enrollment.setBatch(batch);
            enrollment.setStatus("New");
            enrollment.setEnrolledDate(enrollmentDTO.getEnrollmentDate());
//            System.out.println("enrollment offer: " + enrollmentDTO.getOfferDate());
            enrollment.setOfferDate(enrollmentDTO.getOfferDate());
            enrollment.setName(enrollmentDTO.getName());
            enrollment.setNric(enrollmentDTO.getNric());
            enrollment.setType(enrollmentDTO.getType());
            enrollment.setRegistrationFee(batch.getRegistrationFee()); // Assuming batch has a registration fee
            enrollment.setCourseFee(batch.getCourseFee()); // Assuming batch has a course fee
            enrollment.setDiscountAmount(enrollmentDTO.getDiscountAmount());
            enrollment.setEmail(enrollmentDTO.getEmail());
            // Set personal details
            enrollment.setDob(enrollmentDTO.getDob());
//            enrollment.setEducation(enrollmentDTO.getEducation());
            enrollment.setGender(enrollmentDTO.getGender());
            enrollment.setDesignation(enrollmentDTO.getDesignation());
            enrollment.setAddress(enrollmentDTO.getAddress());
            enrollment.setApprove(enrollmentDTO.getApprove());
            enrollment.setCurrentAddress(enrollmentDTO.getCurrentAddress());
            enrollment.setDesignation(enrollmentDTO.getDesignation());
            enrollment.setCitizenship(enrollmentDTO.getCitizenship());
//            enrollment.setCompanyname(enrollmentDTO.getCompanyname());
            enrollment.setPassport(enrollmentDTO.getPassport());
            enrollment.setPassportExpiryDate(enrollmentDTO.getPassportExpiryDate());
//            enrollment.setFatherName(enrollmentDTO.getFatherName());
//            enrollment.setBrotherName(enrollmentDTO.getBrotherName());
//            enrollment.setFatherPhoneNo(enrollmentDTO.getFatherPhoneNo());
//            enrollment.setBrotherPhoneNo(enrollmentDTO.getBrotherPhoneNo());
            enrollment.setReligion(enrollmentDTO.getReligion());
            enrollment.setPhone(enrollmentDTO.getPhone());
            enrollment.setOfficephone(enrollmentDTO.getOfficephone());
//            enrollment.setRace(enrollmentDTO.getRace());
//            enrollment.setSalary(enrollmentDTO.getSalary());
//            enrollment.setIntake(enrollmentDTO.getIntake());
            enrollment.setPassword(enrollmentDTO.getPassword());
            enrollment.setProfileUrl(enrollmentDTO.getProfileUrl());
            enrollment.setCourse(enrollmentDTO.getCourse());
            enrollment.setNricdoc(enrollmentDTO.getNricdoc());
            enrollment.setPassportdoc(enrollmentDTO.getPassportdoc());
            enrollment.setEducationdoc(enrollmentDTO.getEducationdoc());
            enrollment.setSignDate(enrollmentDTO.getSignDate());
            enrollment.setPreIntake(enrollmentDTO.getPreIntake());
            enrollment.setMaritalStatus(enrollmentDTO.getMaritalStatus());

            LocalDate signDate = enrollmentDTO.getSignDate();
            enrollment.setSignDate(signDate);

            long courseFee = batch.getCourseFee();
            int moduleCount = batch.getModuleDetails().size();
            boolean isProject = batch.isProject();

            List<InstallmentDue> schedule = generateInstallmentSchedule(signDate, courseFee, moduleCount,isProject);
            enrollment.setInstallmentDue(schedule);
//            System.out.println("schedule :s"+schedule);




            enrollment.setStartModulus(startModulus);
            // Set postal code and employment status
            enrollment.setPostalcode(enrollmentDTO.getPostalcode());
//            enrollment.setEmploymentstatus(enrollmentDTO.getEmploymentstatus());

            // Set educational and work experience details
            enrollment.setInstitutionDetails(enrollmentDTO.getInstitutionDetails());
            enrollment.setWorkExpirences(enrollmentDTO.getWorkExpirences());
            enrollment.setScheduleDate(enrollmentDTO.getScheduleDate());
            enrollment.setProjectSchedule(enrollmentDTO.getProjectSchedule());

            enrollment.setCompleteDate(enrollmentDTO.getCompleteDate());
            enrollment.setCommencementDate(enrollmentDTO.getCommencementDate());

            enrollment.setEmergencyContacts(enrollmentDTO.getEmergencyContacts());
            // Calculate and set dates
            LocalDate startDate = calculateEnrollmentStartDate(enrollmentDate,startModulus,startDay);
            LocalDate endDate = calculateEnrollmentEndDate(startDate,endDay);
            enrollment.setStartModulus(startModulus);
            enrollment.setEnrolledDate(enrollmentDate);
            enrollment.setMarkSheets(markSheets);

            // Set end modulus based on batch type and start modulus
//            int duration = 12;
//            int endModulus = (startModulus + duration - 1) % 12;

            // Automatically calculate start dates for subsequent moduli
//            enrollment = calculateSubsequentModuliStartDates(enrollment, batch.getType(), startModulus, scheduleDate, batch);
            newRegistrationEmailService.sendEnrollmentConfirmation(student,enrollment);
            // Save enrollment
            return registrationAdvanceRepository.save(enrollment);
        }
        return null;
    }

    private LocalDate calculateEnrollmentStartDate(LocalDate enrollmentDate,int startModulus ,DayOfWeek startDay) {
        LocalDate startDate = enrollmentDate;

        startDate = enrollmentDate.with(TemporalAdjusters.firstDayOfNextMonth())
                .with(TemporalAdjusters.nextOrSame(startDay));

        return startDate;
    }

    private LocalDate calculateEnrollmentEndDate(LocalDate startDate ,DayOfWeek endDay) {
        LocalDate endDate = startDate;

        endDate = startDate.with(TemporalAdjusters.lastDayOfMonth())
                .with(TemporalAdjusters.previousOrSame(endDay));

        return endDate;
    }


    private RegistrationAdvance calculateSubsequentModuliStartDates(RegistrationAdvance enrollment, String batchType, int startModulus, List<ScheduleDate> scheduleDate, Batch batch) {

        // Create a new instance for the next enrollment
        RegistrationAdvance nextEnrollment = new RegistrationAdvance();

        nextEnrollment.setBatch(enrollment.getBatch());
        nextEnrollment.setRegistrationFee(enrollment.getRegistrationFee());

        // Setting only the relevant fields
        nextEnrollment.setStudent(enrollment.getStudent());
        nextEnrollment.setType(enrollment.getType());
        nextEnrollment.setBatch(enrollment.getBatch());
        nextEnrollment.setEnrolledDate(enrollment.getEnrolledDate());
        System.out.println("calculate offer: " + enrollment.getOfferDate());
        nextEnrollment.setOfferDate(enrollment.getOfferDate());
        nextEnrollment.setNric(enrollment.getNric());
        nextEnrollment.setEmail(enrollment.getEmail());
        nextEnrollment.setPhone(enrollment.getPhone());
        nextEnrollment.setOfficephone(enrollment.getOfficephone());
        nextEnrollment.setGender(enrollment.getGender());
        nextEnrollment.setDob(enrollment.getDob());
//        nextEnrollment.setEducation(enrollment.getEducation());
        nextEnrollment.setName(enrollment.getName());
        nextEnrollment.setAddress(enrollment.getAddress());
        nextEnrollment.setCurrentAddress(enrollment.getCurrentAddress());
        nextEnrollment.setDesignation(enrollment.getDesignation());
        nextEnrollment.setCitizenship(enrollment.getCitizenship());
//        nextEnrollment.setCompanyname(enrollment.getCompanyname());
//        nextEnrollment.setIntake(enrollment.getIntake());
        nextEnrollment.setApprove(enrollment.getApprove());
        nextEnrollment.setDiscountAmount(enrollment.getDiscountAmount()); // Default value if needed
        nextEnrollment.setCourseFee(enrollment.getCourseFee());
        nextEnrollment.setStartModulus(startModulus);
        nextEnrollment.setStatus("New"); // Default status if needed
        nextEnrollment.setCourse(enrollment.getCourse());

        nextEnrollment.setPassport(enrollment.getPassport());
        nextEnrollment.setPassportExpiryDate(enrollment.getPassportExpiryDate());
        nextEnrollment.setPassword(enrollment.getPassword());

        // Additional fields to set
//        nextEnrollment.setFatherName(enrollment.getFatherName());
//        nextEnrollment.setBrotherName(enrollment.getBrotherName());
//        nextEnrollment.setFatherPhoneNo(enrollment.getFatherPhoneNo());
//        nextEnrollment.setBrotherPhoneNo(enrollment.getBrotherPhoneNo());
        nextEnrollment.setReligion(enrollment.getReligion());
        nextEnrollment.setEmergencyContacts(enrollment.getEmergencyContacts());
//        nextEnrollment.setRace(enrollment.getRace());
//        nextEnrollment.setSalary(enrollment.getSalary());
//        nextEnrollment.setPostalcode(enrollment.getPostalcode());
//        nextEnrollment.setEmploymentstatus(enrollment.getEmploymentstatus());
        nextEnrollment.setProfileUrl(enrollment.getProfileUrl());
        nextEnrollment.setNricdoc(enrollment.getNricdoc());
        nextEnrollment.setEducationdoc(enrollment.getEducationdoc());
        nextEnrollment.setPassportdoc(enrollment.getPassportdoc());
        nextEnrollment.setWorkExpirences(enrollment.getWorkExpirences());
        nextEnrollment.setCommencementDate(enrollment.getCommencementDate());
        nextEnrollment.setCompleteDate(enrollment.getCompleteDate());
        nextEnrollment.setSignDate(enrollment.getSignDate());
        LocalDate signDate = enrollment.getSignDate();
        enrollment.setSignDate(signDate);

        long courseFee = batch.getCourseFee();
        int moduleCount = batch.getModuleDetails().size();
        boolean isProject = batch.isProject();


        List<InstallmentDue> schedule = generateInstallmentSchedule(signDate, courseFee, moduleCount,isProject);
        nextEnrollment.setInstallmentDue(schedule);
//        System.out.println("shedule 2:"+schedule);




        nextEnrollment.setInstitutionDetails(enrollment.getInstitutionDetails());
        nextEnrollment.setOfferDate(enrollment.getOfferDate());

        // Assuming getDay() returns a String, e.g., "MONDAY"
        String startDayString = nextEnrollment.getBatch().getDays().get(0).getDay(); // First day as start
        String endDayString = nextEnrollment.getBatch().getDays().get(nextEnrollment.getBatch().getDays().size() - 1).getDay(); // Last day as end

// Convert String to DayOfWeek
        DayOfWeek startDay = DayOfWeek.valueOf(startDayString.toUpperCase());
        DayOfWeek endDay = DayOfWeek.valueOf(endDayString.toUpperCase()); // Dynamically choose the end day

        List<ScheduleDate> objScheduler = calculateSubsequentModuliStartDatesStr(
                enrollment.getEnrolledDate(),
                startModulus,
                batchType,
                startDay,
                endDay
        );

        nextEnrollment.setScheduleDate(scheduleDate);
        nextEnrollment.setProjectSchedule(enrollment.getProjectSchedule());
        System.out.println("scheduleDate : "+scheduleDate);
        System.out.println("saving data offer: " + nextEnrollment.getOfferDate());
        registrationAdvanceRepository.save(nextEnrollment);
        //     System.out.println("Entrolment Id :"+nextEnrollment.getEnrolledDate());
        return nextEnrollment;
    }

    private List<ScheduleDate> calculateSubsequentModuliStartDatesStr(LocalDate enrolledDate, int startModulus, String batchType, DayOfWeek startDay ,DayOfWeek endDay) {
        List<ScheduleDate> objList = new ArrayList<>();

        try {
            LocalDate startDate = enrolledDate;
            int totalModuli = 12;
            for (int i = 0; i < totalModuli; i++) {
                int currentModulus = (startModulus + i - 1) % totalModuli + 1;

                startDate = calculateEnrollmentStartDate(startDate, currentModulus,startDay);
                LocalDate endDate = calculateEnrollmentEndDate(startDate,endDay);
                ScheduleDate objScheduleDate = new ScheduleDate();
                objScheduleDate.setStartDate(startDate);
                objScheduleDate.setEndDate(endDate);
                objScheduleDate.setStartModulus(currentModulus);
                // Add the modulus DTO to the list
                objList.add(objScheduleDate);
            }
        } catch (Exception e) {
            System.out.print("Error on calculation: " + e.getMessage());
        }
        return objList;
    }

    public RegistrationAdvance getRegistrationAdvanceById(Long id) {
        return registrationAdvanceRepository.findById(id).orElse(null);
    }

    public List<CourseFee> getCourseFeesByRegistrationId(Long registrationId) {
        RegistrationAdvance registrationAdvance = registrationAdvanceRepository.findById(registrationId)
                .orElseThrow(() -> new RuntimeException("Registration not found for id: " + registrationId));

        return registrationAdvance.getCourseFees(); // Return the list of CourseFee associated with the registration
    }

//    public String generateIntakeIdDetails(EnrollmentDTO enrollmentDTO, LocalDate enrollmentDate) {
//        Long batchId = enrollmentDTO.getBatchId();
//        if (batchId == null) {
//            throw new IllegalArgumentException("Batch ID must be provided to generate intakeId.");
//        }
//
//        // Fetch the Batch entity from the repository
//        Optional<Batch> batchOpt = batchRepository.findById(batchId);
//        if (batchOpt.isEmpty()) {
//            throw new IllegalArgumentException("Batch not found for ID: " + batchId);
//        }
//        Batch batch = batchOpt.get();
//        System.out.println(enrollmentDate+"enrollmentDate");
//        int enrolledMonth = enrollmentDate.getMonthValue();
//        int enrolledYear = enrollmentDate.getYear();
//
//        String coursename=batch.getCourse();
//
//        List<String> excludeWords1 = Arrays.asList("in", "to", "for","as","and","of","from","part-time","full-time","PartTime","FullTime");
//
//
//        String coursenamesplitted = Arrays.stream(coursename.split("\\s+")) // Split into words
//                .filter(word -> !word.isEmpty()) // Remove empty strings
//                .filter(word -> !excludeWords1.contains(word.toLowerCase())) // Filter out excluded words
//                .map(word -> {
//
//                    if (word.equalsIgnoreCase("computer")) {
//                        return "comp";
//                    } else if (word.matches("\\d+")) {
//                        return word;
//                    } else {
//                        // For any other non-numeric word, return the first letter
//                        return String.valueOf(word.charAt(0));
//                    }
//                })
//                .collect(Collectors.joining("")) // Join letters with dots
//                .replace("-", "") // Remove hyphens
//                .toUpperCase(); // Convert to uppercase
//
//        // Remove the trailing period if present
//        if (coursenamesplitted.endsWith(".")) {
//            coursenamesplitted = coursenamesplitted.substring(0, coursenamesplitted.length() - 1);
//        }
//// Fetch all existing IntakeDetails for the batch
//        List<IntakeDetails> intakeDetailsList = intakeDetailsRepository.findByBatchId(batchId);
//
//// Map the list of IntakeDetails to IntakeDetailsDTO
//        List<IntakeDetailsDTO> existingIntakeDetails = intakeDetailsList.stream()
//                .map(IntakeDetailsMapper::toDto)
//                .collect(Collectors.toList());
//
//// Check if the enrolled date matches any existing IntakeDetails' startDate
//        for (IntakeDetailsDTO details : existingIntakeDetails) {
//            LocalDate startDate = details.getStartDate(); // No parsing needed
//            String existingIntakeId = details.getIntakeId();
//            if (startDate.getYear() == enrolledYear && startDate.getMonthValue() == enrolledMonth && existingIntakeId.contains(coursenamesplitted)) {
//
//                enrollmentDTO.setIntakeId(existingIntakeId);
//                batch.setIntakeId(existingIntakeId);
//                batchRepository.save(batch);
//                return existingIntakeId;
//            }
//        }
//
//        // Fetch or create IntakeCounter entity
////        IntakeCounter intakeCounter = intakeCounterRepository.findById(1L).orElse(new IntakeCounter());
//        Optional<IntakeCounter> intakeCounterOpt = intakeCounterRepository.findByBatchId(batchId);
//        IntakeCounter intakeCounter;
//        if (intakeCounterOpt.isPresent()) {
//            intakeCounter = intakeCounterOpt.get();
//        } else {
//            // Create a new IntakeCounter if none exists for the batch
//            intakeCounter = new IntakeCounter();
//            intakeCounter.setBatchId(batchId);
//            intakeCounter.setLastGeneratedMonth(0); // Initialize with defaults
//            intakeCounter.setLastGeneratedYear(0);
//            intakeCounter.setGlobalIntakeCounter(0);
//            intakeCounter.setPreviousGlobalIntakeCounter(0);
//
//            // Save the new IntakeCounter entity
//            intakeCounterRepository.save(intakeCounter);
//        }
//
//
//        boolean isGapOfMonth = (enrolledYear != intakeCounter.getLastGeneratedYear()) ||
//                (enrolledMonth - intakeCounter.getLastGeneratedMonth() > 1) ||
//                (enrolledMonth - intakeCounter.getLastGeneratedMonth() < -10);
//
//        if (intakeCounter.getLastGeneratedMonth() == 0||intakeCounter.getGlobalIntakeCounter() == 0) {
//            // Reset counter for new month or year or if it's the first entity
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getGlobalIntakeCounter()+1);
//        }
//
//        else if (enrolledMonth == intakeCounter.getLastGeneratedMonth() && enrolledYear == intakeCounter.getLastGeneratedYear()) {
//            // Same month and year as before
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter());
//        }
//        else if (isGapOfMonth) {
//            // Increment counter for new month or year
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);
//        } else {
//            // Increment counter for new month or year
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);
//        }
//
//        // Store current globalIntakeCounter as previousGlobalIntakeCounter for next comparison
//        intakeCounter.setPreviousGlobalIntakeCounter(intakeCounter.getGlobalIntakeCounter());
//
//        // Save/update IntakeCounter entity
//        intakeCounterRepository.save(intakeCounter);
//
//        // Fetch the last intake count for the given month and year (assuming this logic is implemented elsewhere)
//
//        // Extract batchTypeCode, batchCourseCode, and enrolledYear
//        String batchTypeCode = batch.getType();
//        String batchCourseCode = batch.getCourse();
//
//
//        String result = Arrays.stream(batchTypeCode.split("[\\s_]+"))                  // Split into words
//                .filter(word -> !word.isEmpty())
//                .map(word -> String.valueOf(word.charAt(0)))
//                .collect(Collectors.joining())
//                .toUpperCase();
//
//        List<String> excludeWords = Arrays.asList("in", "to", "for","as","and","of","from","part-time","full-time","PartTime","FullTime");
//
////        String result1 = Arrays.stream(batchCourseCode.split("\\s+"))        // Split into words
////                .filter(word -> !word.isEmpty())
////                .filter(word -> !excludeWords.contains(word))
////                .map(word -> String.valueOf(word.charAt(0)))
////                .collect(Collectors.joining("."))
////                .replace("-", "")
////                .toUpperCase();
//        String result1 = Arrays.stream(batchCourseCode.split("\\s+")) // Split into words
//                .filter(word -> !word.isEmpty()) // Remove empty strings
//                .filter(word -> !excludeWords.contains(word.toLowerCase())) // Filter out excluded words
//                .map(word -> {
//                    // If the word is a number, keep it as is
////                    if (word.matches("\\d+")) {
////                        return word;
////                    }
////                    // Otherwise, return the first letter
////                    return String.valueOf(word.charAt(0));
//                    if (word.equals("computer")) {
//                        return "comp";
//                    } else if (word.matches("\\d+")) {
//                        return word;
//                    } else {
//                        // For any other non-numeric word, return the first letter
//                        return String.valueOf(word.charAt(0));
//                    }
//                })
//                .collect(Collectors.joining("")) // Join letters with dots
//                .replace("-", "") // Remove hyphens
//                .toUpperCase(); // Convert to uppercase
//
//        // Remove the trailing period if present
//        if (result1.endsWith(".")) {
//            result1 = result1.substring(0, result1.length() - 1);
//        }
//
//
//
//        int enrolledYear1 = enrollmentDate.getYear() % 100;
//
//        // Format the intakeId using the determined globalIntakeCounter
//        String intakeId = String.format("%s-%02d%d", result1, enrolledYear1, intakeCounter.getGlobalIntakeCounter());
//
//        // Set intakeId to the EnrollmentDTO
//        enrollmentDTO.setIntakeId(intakeId);
//
//
//// Set intakeId to the Batch entity
//        batch.setIntakeId(intakeId);
//
//// Save/update Batch entity
//        batchRepository.save(batch);
//
//
//        return intakeId;
//    }


    public String generateIntakeIdDetails(EnrollmentDTO enrollmentDTO, LocalDate enrollmentDate) {
        Long batchId = enrollmentDTO.getBatchId();
        if (batchId == null) {
            throw new IllegalArgumentException("Batch ID must be provided to generate intakeId.");
        }

        // Fetch the Batch entity from the repository
        Optional<Batch> batchOpt = batchRepository.findById(batchId);
        if (batchOpt.isEmpty()) {
            throw new IllegalArgumentException("Batch not found for ID: " + batchId);
        }
        Batch batch = batchOpt.get();
        System.out.println(enrollmentDate + "enrollmentDate");

        int enrolledMonth = enrollmentDate.getMonthValue();
        int enrolledYear = enrollmentDate.getYear();

        // Use generateCourseShortCode for consistent abbreviation (handles punctuation, &, schedule tags)
        String coursenamesplitted = generateCourseShortCode(batch.getCourse());

        // Fetch all existing IntakeDetails for the batch
        List<IntakeDetails> intakeDetailsList = intakeDetailsRepository.findByBatchId(batchId);

        // Map the list of IntakeDetails to IntakeDetailsDTO
        List<IntakeDetailsDTO> existingIntakeDetails = intakeDetailsList.stream()
                .map(IntakeDetailsMapper::toDto)
                .collect(Collectors.toList());

        // Check if the enrolled date matches any existing IntakeDetails' startDate
        for (IntakeDetailsDTO details : existingIntakeDetails) {
            LocalDate startDate = details.getStartDate();
            String existingIntakeId = details.getIntakeId();
            if (startDate.getYear() == enrolledYear
                    && startDate.getMonthValue() == enrolledMonth
                    && existingIntakeId.contains(coursenamesplitted)) {

                enrollmentDTO.setIntakeId(existingIntakeId);
                batch.setIntakeId(existingIntakeId);
                batchRepository.save(batch);
                return existingIntakeId;
            }
        }

        // Fetch or create IntakeCounter entity per batch
        Optional<IntakeCounter> intakeCounterOpt = intakeCounterRepository.findByBatchId(batchId);
        IntakeCounter intakeCounter;
        if (intakeCounterOpt.isPresent()) {
            intakeCounter = intakeCounterOpt.get();
        } else {
            intakeCounter = new IntakeCounter();
            intakeCounter.setBatchId(batchId);
            intakeCounter.setLastGeneratedMonth(0);
            intakeCounter.setLastGeneratedYear(0);
            intakeCounter.setGlobalIntakeCounter(0);
            intakeCounter.setPreviousGlobalIntakeCounter(0);
            intakeCounterRepository.save(intakeCounter);
        }

//        boolean isGapOfMonth = (enrolledYear != intakeCounter.getLastGeneratedYear()) ||
//                (enrolledMonth - intakeCounter.getLastGeneratedMonth() > 1) ||
//                (enrolledMonth - intakeCounter.getLastGeneratedMonth() < -10);
//
//        if (intakeCounter.getLastGeneratedMonth() == 0 || intakeCounter.getGlobalIntakeCounter() == 0) {
//            // First time — initialise
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getGlobalIntakeCounter() + 1);
//        } else if (enrolledMonth == intakeCounter.getLastGeneratedMonth()
//                && enrolledYear == intakeCounter.getLastGeneratedYear()) {
//            // Same month and year — reuse existing counter value
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter());
//        } else if (isGapOfMonth) {
//            // Gap of more than 1 month or year changed — increment
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);
//        } else {
//            // Consecutive new month — increment
//            intakeCounter.setLastGeneratedMonth(enrolledMonth);
//            intakeCounter.setLastGeneratedYear(enrolledYear);
//            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);
//        }

        boolean isNewYear = enrolledYear != intakeCounter.getLastGeneratedYear();
        boolean isGapOfMonth = isNewYear ||
                (enrolledMonth - intakeCounter.getLastGeneratedMonth() > 1) ||
                (enrolledMonth - intakeCounter.getLastGeneratedMonth() < -10);

        if (intakeCounter.getLastGeneratedMonth() == 0 || intakeCounter.getGlobalIntakeCounter() == 0) {
            // First time ever for this batch — initialise at 1
            intakeCounter.setLastGeneratedMonth(enrolledMonth);
            intakeCounter.setLastGeneratedYear(enrolledYear);
            intakeCounter.setGlobalIntakeCounter(1);

        } else if (isNewYear) {
            // New calendar year — reset counter back to 1
            intakeCounter.setLastGeneratedMonth(enrolledMonth);
            intakeCounter.setLastGeneratedYear(enrolledYear);
            intakeCounter.setGlobalIntakeCounter(1);

        } else if (enrolledMonth == intakeCounter.getLastGeneratedMonth()
                && enrolledYear == intakeCounter.getLastGeneratedYear()) {
            // Same month and year — reuse existing counter value
            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter());

        } else if (isGapOfMonth) {
            // Gap of more than 1 month (same year) — increment
            intakeCounter.setLastGeneratedMonth(enrolledMonth);
            intakeCounter.setLastGeneratedYear(enrolledYear);
            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);

        } else {
            // Consecutive new month (same year) — increment
            intakeCounter.setLastGeneratedMonth(enrolledMonth);
            intakeCounter.setLastGeneratedYear(enrolledYear);
            intakeCounter.setGlobalIntakeCounter(intakeCounter.getPreviousGlobalIntakeCounter() + 1);
        }

        // Store current as previous for next comparison
        intakeCounter.setPreviousGlobalIntakeCounter(intakeCounter.getGlobalIntakeCounter());
        intakeCounterRepository.save(intakeCounter);

        // Use generateCourseShortCode for the final intake ID abbreviation as well
        String result1 = generateCourseShortCode(batch.getCourse());

        int enrolledYear1 = enrollmentDate.getYear() % 100;

        // Format: {courseAbbr}-{YY}{counter}
        // Examples: HDCEC-2501, HDCEC-WE-2501, HDFMMEES-WD-2501
        String intakeId = String.format("%s-%02d%d", result1, enrolledYear1, intakeCounter.getGlobalIntakeCounter());

        enrollmentDTO.setIntakeId(intakeId);
        batch.setIntakeId(intakeId);
        batchRepository.save(batch);

        return intakeId;
    }

    public List<RegistrationAdvance> getActiveStudentsByIntakeId(String intakeId) {
        return registrationAdvanceRepository.findActiveStudentsByIntakeId(intakeId);
    }

    public void sendApprovalEmailWithPdf(String recipientEmail, RegistrationAdvance approvedStudents) throws MessagingException, IOException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true); // true = multipartio

        // Compose the email content
        String emailContent = "Dear " + approvedStudents.getStudent().getName() + ",<br><br>" +
                "As per your request, we send you the Letter of Offer. <br><br>" +
                "Please find the attached letter of offer and receipt for your reference.<br><br>" +
                "Please do email us if you have any questions or concerns.<br><br>" +
                "Please sign and send me back<br><br>" +
                "--<br><br>" +
                "<img src=\"https://res.cloudinary.com/dpz3ic2yn/image/upload/v1752726878/logopng_1_f8kzwd.jpg\" alt='CompanyLogo' style='width:30px; height:auto;display:block;' /><br>" +
                "<div style='margin-top:8px; font-size:8px; color:black;'>" +
                "Kind Regards<br>" +
                "Newton International Group<br>" +
                "Sydney HQ Division <br>" +
                "<a href='www.newtoncollege.edu.sg/' style='color:blue; text-decoration:none;'>www.newtoncollege.edu.sg/</a><br>" +
                "</div>";

        // Set email subject, recipient, and body
//        messageHelper.setFrom("ss.newtoncollege.edu.sg@gmail.com");
        messageHelper.setFrom("dummy");
        messageHelper.setTo(recipientEmail);
        messageHelper.setSubject("Registration Approved");
        messageHelper.setText(emailContent, true); // Set true to enable HTML content

//        // Modify the Invitation PDF with student details
//        ClassPathResource pdfResource = new ClassPathResource("Invitation.pdf");
//        byte[] modifiedInvitationPdf = modifyPdfWithStudentInfo(pdfResource, approvedStudents);
//        attachPdfFromByteArray(modifiedInvitationPdf, messageHelper, "Invitation.pdf");
//
//
        // Add the company logo (CID - Content-ID)
        ClassPathResource logoResource = new ClassPathResource("CompanyLogo.png"); // Path to the logo image
        messageHelper.addInline("logo", logoResource); // The "logo" matches the CID in the HTML body

        try {
            mailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new RuntimeException("Failed to send email with PDF", e);
        }
    }

    private void attachPdfFromByteArray(byte[] pdfBytes, MimeMessageHelper messageHelper, String filename) throws MessagingException {
        ByteArrayDataSource dataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
        messageHelper.addAttachment(filename, dataSource);
    }

    public byte[] modifyPdfWithStudentInfo(ClassPathResource pdfResource, RegistrationAdvance approvedStudents) throws IOException {
        PDDocument document = PDDocument.load(pdfResource.getInputStream());
        PDPage page = document.getPage(0);  // Get the first page (you can loop through if needed)
        LocalDate offerDate = approvedStudents.getOfferDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String formattedDate = offerDate.format(formatter);
        // Create a content stream to write to the PDF
        PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);

        // Set font and size for the text
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        PDColor blueColor = new PDColor(new float[]{0, 0.1216F, 0.3725F}, PDDeviceRGB.INSTANCE);
        contentStream.setNonStrokingColor(blueColor);
        // Set the position for student name
        contentStream.beginText();
        contentStream.newLineAtOffset(100, 545); // X, Y coordinates
        contentStream.showText( approvedStudents.getName());
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(480, 620); // X, Y coordinates
        contentStream.showText(formattedDate);
        contentStream.endText();
        String studentId = (approvedStudents.getStudent().getNric() != null && !approvedStudents.getStudent().getNric().isEmpty())
                ? approvedStudents.getStudent().getNric()
                : approvedStudents.getPassport();

        String admissionMessage = "I am pleased to inform you that you have been admitted to Charisma University Diploma in\n" +
                "mech Engineering! Your student ID is " + studentId +
                " and your login information has been e-mailed\n" +
                "to you.";

        // Split the message by newlines and add each line separately
        String[] lines = admissionMessage.split("\n");
        float yPosition = 520;  // Starting Y position for the next line

        for (String line : lines) {
            contentStream.beginText();
            contentStream.newLineAtOffset(72, yPosition); // Adjust the Y position for each line
            contentStream.showText(line);
            contentStream.endText();
            yPosition -= 15;  // Adjust the line height
        }
        // You can add more fields here (e.g., contact number, etc.)

        // Close the content stream and save the modified PDF
        contentStream.close();

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        document.save(byteArrayOutputStream);
        document.close();

        return byteArrayOutputStream.toByteArray();
    }

    @Async
    public void sendApprovalEmail(Long registrationAdvanceId) throws MessagingException, IOException {
        // Fetch the RegistrationAdvance entity
        RegistrationAdvance registrationAdvance = registrationAdvanceRepository.findById(registrationAdvanceId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid registration advance ID"));

        // Check if the status is "active"

        // Get the student's email address
        String studentEmail = registrationAdvance.getEmail(); // Assuming `email` is a field in RegistrationAdvance

        // Send the approval email with attached PDFs
        emailService.sendApprovalEmailWithPdf(studentEmail, registrationAdvance );
    }

    public byte[] modifyPdfWithStudentInfoPayment(ClassPathResource pdfResource, RegistrationAdvance approvedStudents,CourseFee coursefee) throws IOException {
        PDDocument document = PDDocument.load(pdfResource.getInputStream());
        PDPage page = document.getPage(0);  // Get the first page (you can loop through if needed)
        LocalDateTime offerDate = coursefee.getDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String formattedDate = offerDate.format(formatter);
        // Create a content stream to write to the PDF
        PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);

        // Set font and size for the text
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11); // Use Courier-Bold font
        PDColor blueColor = new PDColor(new float[]{0, 0, 0}, PDDeviceRGB.INSTANCE);
        contentStream.setNonStrokingColor(blueColor);
        // Set the position for student name
        contentStream.beginText();
        contentStream.newLineAtOffset(120, 570); // X, Y coordinates
        contentStream.showText( approvedStudents.getName().toUpperCase());
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(120, 558); // X, Y coordinates
        contentStream.showText( approvedStudents.getNric());
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(121, 529); // X, Y coordinates
        contentStream.showText( approvedStudents.getCourse().toUpperCase());
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(475, 466); // X, Y coordinates
        contentStream.showText(formattedDate);
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(467, 572); // X, Y coordinates
        contentStream.showText(coursefee.getInvoiceNumber());
        contentStream.endText();

        //contentStream.beginText();
        //contentStream.newLineAtOffset(78, 520); // X, Y coordinates
        //contentStream.showText(coursefee.getDescription());//
        //contentStream.endText();
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        contentStream.beginText();
        contentStream.newLineAtOffset(114, 504); // X, Y coordinates
        contentStream.showText(approvedStudents.getEmail() != null ? approvedStudents.getEmail() : "N/A");
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(480, 293);



        if ("Course fee".equals(coursefee.getFeestype())) {
            contentStream.showText("$" + (long) coursefee.getCourseFeebalance());
        } else if ("Registration fee".equals(coursefee.getFeestype())) {
            contentStream.showText("$" + (long) coursefee.getRegistrationFeebalance());
        }


        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(90, 384);// X, Y coordinates
        contentStream.showText(formattedDate);
        contentStream.endText();
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11); // Use Courier-Bold font
        contentStream.beginText();
        contentStream.newLineAtOffset(480, 385); // X, Y coordinates
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        contentStream.showText("$"+String.valueOf(coursefee.getAmount().longValue()));
        contentStream.endText();
        contentStream.beginText();
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        contentStream.newLineAtOffset(480, 314); // X, Y coordinates
        contentStream.showText("$"+String.valueOf(coursefee.getAmount().longValue()));
        contentStream.endText();
        float maxWidth = 260;
        float fontSize = 10; // Example: Adjust as needed
        PDType1Font font =PDType1Font.TIMES_ROMAN;
// Convert amount to words
        // String amountInWords = convertAmountToWords(coursefee.getAmount());
        //List<String> lines = new ArrayList<>();
        // String[] words = amountInWords.split(" ");
        // StringBuilder currentLine = new StringBuilder();

        // for (String word : words) {
        // String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
        // float textWidth = font.getStringWidth(testLine) / 1000 * fontSize;
        // if (textWidth > maxWidth) {
        //  lines.add(currentLine.toString());
        //currentLine = new StringBuilder(word);
        //  } else {
        //  currentLine = new StringBuilder(testLine);
        // }
        // }
        // if (currentLine.length() > 0) {
        // lines.add(currentLine.toString());
        // }

// Write the text lines to the PDF
        float startY = 464; // Starting Y position
        float lineHeight = 14; // Line height

        // contentStream.beginText();
        //contentStream.newLineAtOffset(176, startY); // Starting position

        //for (String line : lines) {
        // contentStream.showText(line);
        // startY -= lineHeight;
        // contentStream.newLineAtOffset(0, -lineHeight); // Move to the next line
        // }

        //contentStream.endText();
        //  contentStream.beginText();
        // contentStream.newLineAtOffset(492, 436); // X, Y coordinates
        // contentStream.showText("AUD");
        // contentStream.endText();
        // Close the content stream and save the modified PDF
        contentStream.close();

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        document.save(byteArrayOutputStream);
        document.close();

        return byteArrayOutputStream.toByteArray();
    }
    public String convertAmountToWords(double amount) {
        long intPart = (long) amount;  // Get integer part
        int decimalPart = (int) ((amount - intPart) * 100);  // Get decimal part (cents)

        String integerPartInWords = convertIntegerToWords(intPart);

        // Append "Dollars Only" at the end
        return integerPartInWords + " Dollars Only";
    }

    public String convertIntegerToWords(long number) {
        if (number == 0) return "Zero";  // Special case for 0

        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine"};
        String[] teens = {"Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};
        String[] thousands = {"", "Thousand", "Million", "Billion"};

        StringBuilder words = new StringBuilder();
        int thousandIndex = 0;

        while (number > 0) {
            int part = (int) (number % 1000);  // Get the last 3 digits
            if (part > 0) {
                String partInWords = convertThreeDigitNumberToWords(part);
                if (thousandIndex > 0) {
                    partInWords += " " + thousands[thousandIndex];
                }
                if (words.length() > 0) {
                    words.insert(0, " " + partInWords);
                } else {
                    words.insert(0, partInWords);
                }
            }
            number /= 1000;  // Remove the last 3 digits
            thousandIndex++;
        }

        return words.toString().trim();
    }

    public String convertThreeDigitNumberToWords(int number) {
        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine"};
        String[] teens = {"Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        StringBuilder words = new StringBuilder();

        if (number >= 100) {
            words.append(ones[number / 100]).append(" Hundred");
            number %= 100;
            if (number > 0) {
                words.append(" and ");
            }
        }

        if (number >= 20) {
            words.append(tens[number / 10]);
            number %= 10;
            if (number > 0) {
                words.append(" " + ones[number]);
            }
        } else if (number >= 10) {
            words.append(teens[number - 10]);
        } else if (number > 0) {
            words.append(ones[number]);
        }

        return words.toString().trim();
    }



    public void sendReceiptEmailWithPdf(String recipientEmail, RegistrationAdvance approvedStudents, CourseFee courseFee) throws MessagingException, IOException {
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true); // true = multipart

        // Compose the email content
        String emailContent = "Hi " + approvedStudents.getStudent().getName() + ",<br><br>" +
                "Please find the attached receipt for the distance learning fee.<br><br>" +
                "Thank you!<br><br>" +
                "<img src='cid:logo' alt='CompanyLogo' style='width:150px; height:auto;' /><br>" +
                "<div style='margin-top:10px; font-size:12px; color:black;'>" +
                "Kind Regards<br>" +
                "Newton International College<br>" +
                "Sydney HQ Division <br>" +
                "<a href='www.newton.edu.sg/' style='color:blue; text-decoration:none;'>Newtoninternationalcollege@gmail.com</a><br>" +
                "</div>";
        // Set email subject, recipient, and body
        messageHelper.setFrom(" info@newtoncollege.edu.sg"); // Must match your Zoho account
        messageHelper.setTo(recipientEmail);
        messageHelper.setSubject("Payment Receipt");
        messageHelper.setText(emailContent, true); // Set true to enable HTML content

        // Modify the Invitation PDF with student details
        ClassPathResource pdfResource = new ClassPathResource("courserecipt.pdf");
        byte[] modifiedInvitationPdf = modifyPdfWithStudentInfoPayment(pdfResource, approvedStudents,courseFee);
        attachPdfFromByteArray(modifiedInvitationPdf, messageHelper, "courserecipt.pdf");

        // Modify the Offer Letter PDF with student details

        // Add the company logo (CID - Content-ID)
        ClassPathResource logoResource = new ClassPathResource("CompanyLogo.png"); // Path to the logo image
        messageHelper.addInline("logo", logoResource); // The "logo" matches the CID in the HTML body

        try {
            mailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new RuntimeException("Failed to send email with PDF", e);
        }
    }

    @Async
    public void sendEmailForReceipt(Long registrationAdvanceId, CourseFee courseFee) {
        try {
            // Fetch the RegistrationAdvance entity
            RegistrationAdvance registrationAdvance = registrationAdvanceRepository.findWithFeesById(registrationAdvanceId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid registration advance ID"));

            // Get the latest CourseFee details
            List<CourseFee> courseFees = registrationAdvance.getCourseFees();
            if (courseFees == null || courseFees.isEmpty()) {
                throw new IllegalStateException("No CourseFee records found for the given RegistrationAdvance");
            }

            // Assuming the latest fee is the last in the list
            CourseFee latestCourseFee = courseFees.get(courseFees.size() - 1);

            // Get the student's email address
            String studentEmail = registrationAdvance.getEmail(); // Assuming `email` exists

            // Send the email
            sendReceiptEmailWithPdf(studentEmail, registrationAdvance, latestCourseFee);

        } catch (MessagingException | IOException e) {
            System.err.println("Email sending failed: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error in async email sending: " + e.getMessage());
            e.printStackTrace();
        }
    }


    //update method
    public Optional<RegistrationAdvance> updateRegistrationAdvance(  Long id, RegistrationAdvance updatedRegistrationAdvance) {

        // Find the existing RegistrationAdvance by ID
        Optional<RegistrationAdvance> existingRegistrationAdvanceOpt = registrationAdvanceRepository.findById(id);

        if (existingRegistrationAdvanceOpt.isPresent()) {
            RegistrationAdvance existingRegistrationAdvance = existingRegistrationAdvanceOpt.get();

            // Update RegistrationAdvance fields
            updateFields(existingRegistrationAdvance, updatedRegistrationAdvance);

            // Update the related Student entity
            Student student = existingRegistrationAdvance.getStudent();
            if (student != null) {
                updateStudentFields(student, updatedRegistrationAdvance);
                studentRepository.save(student);
            }

            //update the usertable
            Optional<User> userOpt = userRepository.findBySfidAndUsertype(student.getId(), 1);
            if (userOpt.isPresent()) {
                User user = userOpt.get();

                user.setEmail(updatedRegistrationAdvance.getEmail());
                user.setPassword(passwordEncoder.encode(updatedRegistrationAdvance.getPassword()));
                user.setName(updatedRegistrationAdvance.getName());
            }

            // Assuming getDay() returns a String, e.g., "MONDAY"
            String startDayString = existingRegistrationAdvance.getBatch().getDays().get(0).getDay(); // First day as start
            String endDayString = existingRegistrationAdvance.getBatch().getDays().get(existingRegistrationAdvance.getBatch().getDays().size() - 1).getDay(); // Last day as end

// Convert String to DayOfWeek
            DayOfWeek startDay = DayOfWeek.valueOf(startDayString.toUpperCase());
            DayOfWeek endDay = DayOfWeek.valueOf(endDayString.toUpperCase()); // Dynamically choose the end day

//            List<ScheduleDate> objScheduler = calculateSubsequentModuliStartDatesStr(existingRegistrationAdvance.getEnrolledDate(),existingRegistrationAdvance.getStartModulus(),existingRegistrationAdvance.getBatch().getType(),startDay,endDay);
//            existingRegistrationAdvance.setScheduleDate(objScheduler);

            // Save and return the updated RegistrationAdvance entity
            return Optional.of(registrationAdvanceRepository.save(existingRegistrationAdvance));
        } else {
            return Optional.empty();
        }
    }

    private void updateFields(RegistrationAdvance existing, RegistrationAdvance updated) {
        existing.setType(updated.getType());
        existing.setAddress(updated.getAddress());
//        existing.setBrotherName(updated.getBrotherName());
//        existing.setBrotherPhoneNo(updated.getBrotherPhoneNo());
        existing.setCitizenship(updated.getCitizenship());
        existing.setCourse(updated.getCourse());
        existing.setCourseFee(updated.getCourseFee());
        existing.setCurrentAddress(updated.getCurrentAddress());
        existing.setDesignation(updated.getDesignation());
        existing.setDiscountAmount(updated.getDiscountAmount());
        existing.setDob(updated.getDob());
        existing.setEmail(updated.getEmail());
        existing.setEndModulus(updated.getEndModulus());
        existing.setEnrolledDate(updated.getEnrolledDate());
//        existing.setFatherName(updated.getFatherName());
//        existing.setFatherPhoneNo(updated.getFatherPhoneNo());
        existing.setEmergencyContacts(updated.getEmergencyContacts());
        existing.setName(updated.getName());
        existing.setGender(updated.getGender());
        existing.setNric(updated.getNric());
        existing.setApprove(updated.getApprove());
        existing.setOfficephone(updated.getOfficephone());
        existing.setPassport(updated.getPassport());
        existing.setPassportExpiryDate(updated.getPassportExpiryDate());
        existing.setPassword(updated.getPassword());
        existing.setPhone(updated.getPhone());
        existing.setProfileUrl(updated.getProfileUrl());
        existing.setReligion(updated.getReligion());
        existing.setOfferDate(updated.getOfferDate());
        existing.setStartModulus(updated.getStartModulus());
        existing.setStatus(updated.getStatus());
        existing.setRegistrationFee(updated.getRegistrationFee());
        existing.setNricdoc(updated.getNricdoc());
        existing.setPassportdoc(updated.getPassportdoc());
        existing.setEducationdoc(updated.getEducationdoc());
        existing.setInstitutionDetails(updated.getInstitutionDetails());
        existing.setWorkExpirences(updated.getWorkExpirences());
        existing.setScheduleDate(updated.getScheduleDate());
        existing.setBatch(updated.getBatch());
        existing.setIntakeId(updated.getIntakeId());
        existing.setCourseFees(updated.getCourseFees());
        existing.setEmergencyContacts(updated.getEmergencyContacts());
        existing.setProjectSchedule(updated.getProjectSchedule());
        existing.setPostalcode(updated.getPostalcode());
        existing.setCommencementDate(updated.getCommencementDate());
        existing.setCompleteDate(updated.getCompleteDate());
        existing.setStudentIds(updated.getStudentIds());
        existing.setScheduleDate(updated.getScheduleDate());
        existing.setSignDate(updated.getSignDate());
        existing.setPreIntake(updated.getPreIntake());
        existing.setMaritalStatus(updated.getMaritalStatus());
//        existing.setProjectSchedule(updated.getProjectSchedule());

        LocalDate signDate = updated.getSignDate();
        existing.setSignDate(signDate);

        long courseFee =  updated.getBatch().getCourseFee();
        int moduleCount = updated.getBatch().getModuleDetails().size();
        boolean isProject = updated.getBatch().isProject();


        List<InstallmentDue> schedule = generateInstallmentSchedule(signDate, courseFee, moduleCount,isProject);
        existing.setInstallmentDue(schedule);



    }

    private void updateStudentFields(Student student, RegistrationAdvance updated) {
        student.setName(updated.getName());
        student.setNric(updated.getNric());
        student.setEmail(updated.getEmail());
        student.setPhone(updated.getPhone());
        student.setGender(updated.getGender());
        student.setDob(updated.getDob());
        student.setPassword(updated.getPassword());
        student.setDesignation(updated.getDesignation());
        student.setProfileUrl(updated.getProfileUrl());
        student.setType(updated.getType());
        student.setApprove(updated.getApprove());
    }

    public void deleteRegistrationAdvance(Long id) {
        Optional<RegistrationAdvance> registrationAdvance = registrationAdvanceRepository.findById(id);
        if (registrationAdvance.isPresent()) {
            registrationAdvanceRepository.delete(registrationAdvance.get());
        } else {
            throw new RuntimeException("RegistrationAdvance not found for id: " + id);
        }
    }

//    public static String generateCourseShortCode(String courseName) {
//        if (courseName == null || courseName.trim().isEmpty()) {
//            throw new IllegalArgumentException("Course name cannot be null or empty.");
//        }
//
//        List<String> excludeWords = Arrays.asList(
//                "in", "to", "for", "as", "and", "of", "from",
//                "part-time", "full-time", "parttime", "fulltime"
//        );
//
//        return Arrays.stream(courseName.split("\\s+")) // Split by whitespace
//                .filter(word -> !word.isEmpty()) // Remove empty strings
//                .filter(word -> !excludeWords.contains(word.toLowerCase())) // Exclude filler words
//                .map(word -> {
//                    if (word.matches("\\d+")) {
//                        return word; // Keep numbers
//                    } else {
//                        return String.valueOf(word.charAt(0)); // First letter
//                    }
//                })
//                .collect(Collectors.joining("")) // Join without separators
//                .replace("-", "") // Remove hyphens
//                .toUpperCase(); // Final output in uppercase
//    }

//
//    public static String generateCourseShortCode(String courseName) {
//        if (courseName == null || courseName.trim().isEmpty()) {
//            throw new IllegalArgumentException("Course name cannot be null or empty.");
//        }
//
//        List<String> excludeWords = Arrays.asList(
//                "in", "to", "for", "as", "and", "of", "from",
//                "part-time", "full-time", "parttime", "fulltime", "&"
//        );
//
//        Set<String> wdWords = new HashSet<>(Arrays.asList(
//                "weekdays", "weekday", "monday", "tuesday",
//                "wednesday", "thursday", "friday",
//                "saturday", "saturdays"
//        ));
//        Set<String> weWords = new HashSet<>(Arrays.asList(
//                "weekend", "weekends", "sunday", "sundays"
//        ));
//
//        // Step 1: detect schedule tag first
//        String scheduleTag = "";
//        for (String raw : courseName.split("\\s+")) {
//            String w = raw.replaceAll("^[^a-zA-Z0-9]+", "")
//                    .replaceAll("[^a-zA-Z0-9]+$", "")
//                    .toLowerCase();
//            if (wdWords.contains(w)) { scheduleTag = "-WD"; break; }
//            if (weWords.contains(w)) { scheduleTag = "-WE"; break; }
//        }
//
//        // Step 2: build core abbreviation
//        Set<String> allSchedule = new HashSet<>(wdWords);
//        allSchedule.addAll(weWords);
//
//        String core = Arrays.stream(courseName.split("\\s+"))
//                .filter(word -> !word.isEmpty())
//                .map(word -> word.replaceAll("^[^a-zA-Z0-9]+", "")
//                        .replaceAll("[^a-zA-Z0-9]+$", ""))
//                .filter(word -> !word.isEmpty())
//                .filter(word -> !excludeWords.contains(word.toLowerCase()))
//                .filter(word -> !allSchedule.contains(word.toLowerCase()))
//                .map(word -> {
//                    if (word.equalsIgnoreCase("computer")) return "comp";
//                    if (word.matches("\\d+")) return word;
//                    return String.valueOf(word.charAt(0));
//                })
//                .collect(Collectors.joining(""))
//                .replace("-", "")
//                .toUpperCase();
//
//        // Step 3: append schedule tag
//        return core + scheduleTag;
//    }

    public static String generateCourseShortCode(String courseName) {
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be null or empty.");
        }

        Set<String> excludeWords = new HashSet<>(Arrays.asList(
                "in", "to", "for", "as", "and", "of", "from",
                "part-time", "full-time", "parttime", "fulltime", "&"
        ));

        Set<String> wdWords = new HashSet<>(Arrays.asList(
                "weekdays", "weekday", "monday", "tuesday",
                "wednesday", "thursday", "friday",
                "saturday", "saturdays"
        ));

        Set<String> weWords = new HashSet<>(Arrays.asList(
                "weekend", "weekends", "sunday", "sundays"
        ));

        Set<String> allSchedule = new HashSet<>(wdWords);
        allSchedule.addAll(weWords);

        // Step 1: detect schedule tag
        // Split on EVERY non-alphanumeric character so "Engineering-sunday",
        // "Engineering/sunday", "Engineering--sunday" are all caught correctly
        String scheduleTag = "";
        for (String token : courseName.split("[^a-zA-Z0-9]+")) {
            String lc = token.toLowerCase();
            if (wdWords.contains(lc)) { scheduleTag = "-WD"; break; }
            if (weWords.contains(lc)) { scheduleTag = "-WE"; break; }
        }

        // Step 2: build core abbreviation
        // First split on spaces, then sub-split each space-token on non-alphanumeric
        // so "Engineering-sunday" → ["Engineering", "sunday"]
        // This ensures "Engineering" still contributes its first letter
        // even when a schedule word is hyphen-joined directly to it
        List<String> coreParts = new ArrayList<>();
        for (String spaceToken : courseName.split("\\s+")) {
            for (String sub : spaceToken.split("[^a-zA-Z0-9]+")) {
                if (sub.isEmpty()) continue;
                String lc = sub.toLowerCase();
                if (allSchedule.contains(lc)) continue;
                if (excludeWords.contains(lc))  continue;

                if (lc.equals("computer")) {
                    coreParts.add("comp");
                } else if (sub.matches("\\d+")) {
                    coreParts.add(sub);
                } else {
                    coreParts.add(String.valueOf(sub.charAt(0)));
                }
            }
        }

        String core = String.join("", coreParts).toUpperCase();

        // Step 3: append schedule tag
        return core + scheduleTag;
    }

    @Transactional
    public List<StudentCertificateDTO> updateCertificateStatus(List<Long> registrationAdvanceIds) {
        // 1. Set false for all students where certificate is true but NOT in the selected list
        registrationAdvanceRepository.unsetCertificatesNotInList(registrationAdvanceIds);

        // 2. Set true only for selected IDs
        registrationAdvanceRepository.updateCertificatesToTrueForIds(registrationAdvanceIds);

        // 3. Return updated
        List<RegistrationAdvance> updatedList = registrationAdvanceRepository.findAllById(registrationAdvanceIds);
        return updatedList.stream()
                .map(r -> new StudentCertificateDTO(r.getId(), r.getStudent().getName()))
                .collect(Collectors.toList());
    }


    public List<RegistrationAdvance> getActiveStudentsByBatchId(Long batchId) {
        return registrationAdvanceRepository.findActiveStudentsByBatchId(batchId);
    }


    public List<StudentMarkSheetDTO> getGroupedMarkSheetsByIntakeId(String intakeId) {
        List<RegistrationAdvance> registrations = registrationAdvanceRepository.findByIntakeId(intakeId);
        List<StudentMarkSheetDTO> result = new ArrayList<>();

        for (RegistrationAdvance reg : registrations) {
            Student student = reg.getStudent();
            result.add(new StudentMarkSheetDTO(
                    student.getId(),
                    reg.getId(),
                    student.getName(),
                    reg.getMarkSheets()
            ));
        }

        return result;
    }

}