package org.kreyzon.stripe.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.color.PDColor;
import org.apache.pdfbox.pdmodel.graphics.color.PDDeviceRGB;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.repository.AlumniRepository;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.kreyzon.stripe.repository.StudentRepository;
import org.kreyzon.stripe.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import javax.mail.util.ByteArrayDataSource;
import javax.transaction.Transactional;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlumniService {

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AlumniRepository alumniRepository;

    @Autowired
    private JavaMailSender mailSender;

    private void updateUserStatus(Long studentId, String status) {
        userRepository.findBySfidAndUsertype(studentId, 1).ifPresent(user -> {
            user.setStatus(status);
            userRepository.save(user);
        });
    }

    @Transactional
    public void moveToAlumni(Long registrationAdvanceId, String reason) {
        RegistrationAdvance registrationAdvance = registrationAdvanceRepository.findById(registrationAdvanceId)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        System.out.println(registrationAdvanceId+"regid");
        Alumni alumni = new Alumni();
        // Populate alumni fields based on registrationAdvance
        alumni.setRegistrationAdvanceId(registrationAdvance.getId());
        alumni.setName(registrationAdvance.getName());
        alumni.setGender(registrationAdvance.getGender());
        alumni.setDob(registrationAdvance.getDob());
        alumni.setNric(registrationAdvance.getNric());
        alumni.setPassport(registrationAdvance.getPassport());
        alumni.setPassportExpiryDate(registrationAdvance.getPassportExpiryDate());
        alumni.setCitizenship(registrationAdvance.getCitizenship());
//        alumni.setFatherName(registrationAdvance.getFatherName());
//        alumni.setFatherPhoneNo(registrationAdvance.getFatherPhoneNo());
//        alumni.setBrotherName(registrationAdvance.getBrotherName());
//        alumni.setBrotherPhoneNo(registrationAdvance.getBrotherPhoneNo());
        alumni.setPostalcode(registrationAdvance.getPostalcode());
        alumni.setStudentIds(registrationAdvance.getStudentIds());
        alumni.setProjectSchedule(registrationAdvance.getProjectSchedule());
        alumni.setCommencementDate(registrationAdvance.getCommencementDate());
        alumni.setCompleteDate(registrationAdvance.getCompleteDate());
        alumni.setReligion(registrationAdvance.getReligion());
        alumni.setEmail(registrationAdvance.getEmail());
        alumni.setPhone(registrationAdvance.getPhone());
        alumni.setOfficephone(registrationAdvance.getOfficephone());
        alumni.setCurrentAddress(registrationAdvance.getCurrentAddress());
        alumni.setAddress(registrationAdvance.getAddress());
        alumni.setDesignation(registrationAdvance.getDesignation());
        alumni.setType(registrationAdvance.getType());
        alumni.setCourse(registrationAdvance.getCourse());
        alumni.setIntakeId(registrationAdvance.getIntakeId());
        alumni.setEnrolledDate(registrationAdvance.getEnrolledDate());
        alumni.setOfferDate(registrationAdvance.getOfferDate());
        alumni.setApprove(registrationAdvance.getApprove());
        alumni.setStatus("Alumni"); // Set status to Alumni
        alumni.setStartModulus(registrationAdvance.getStartModulus());
        alumni.setEndModulus(registrationAdvance.getEndModulus());
        alumni.setCourseFee(registrationAdvance.getCourseFee());
        alumni.setDiscountAmount(registrationAdvance.getDiscountAmount());
        alumni.setRegistrationFee(registrationAdvance.getRegistrationFee());
        alumni.setProfileUrl(registrationAdvance.getProfileUrl());
        alumni.setNricdoc(registrationAdvance.getNricdoc());
        alumni.setPassportdoc(registrationAdvance.getPassportdoc());
        alumni.setEducationdoc(registrationAdvance.getEducationdoc());
        alumni.setMovedToAlumniDate(LocalDate.now()); // Set the current date
        alumni.setReasonForAlumni(reason); // Set the reason for alumni status
        alumni.setCourseFees(new ArrayList<>(registrationAdvance.getCourseFees()));
        alumni.setCompleteDate(registrationAdvance.getCompleteDate());
        alumni.setPostalcode(registrationAdvance.getPostalcode());
        alumni.setCommencementDate(registrationAdvance.getCommencementDate());
        alumni.setProjectSchedule(registrationAdvance.getProjectSchedule());
        alumni.setSignDate(registrationAdvance.getSignDate());
        alumni.setPreIntake(registrationAdvance.getPreIntake());
        alumni.setMaritalStatus(registrationAdvance.getMaritalStatus());
        alumni.setProofType(registrationAdvance.getProofType());
        alumni.setBatch(registrationAdvance.getBatch());
        alumni.setStudent(registrationAdvance.getStudent());



        alumni.setInstitutionDetails(
                registrationAdvance.getInstitutionDetails() != null
                        ? new ArrayList<>(registrationAdvance.getInstitutionDetails())
                        : new ArrayList<>()
        );



        if (registrationAdvance.getEmergencyContacts() != null) {
            List<EmergencyContact> copiedContacts = registrationAdvance.getEmergencyContacts()
                    .stream()
                    .map(contact -> {
                        EmergencyContact copy = new EmergencyContact();
                        copy.setName(contact.getName());
                        copy.setNumber(contact.getNumber());
                        copy.setRelationship(contact.getRelationship());
                        copy.setOthersRelationship(contact.getOthersRelationship());

                        return copy;
                    })
                    .collect(Collectors.toList());

            alumni.setEmergencyContacts(copiedContacts);
        } else {
            alumni.setEmergencyContacts(new ArrayList<>());
        }


        if (registrationAdvance.getInstitutionDetails() != null) {
            alumni.setInstitutionDetails(new ArrayList<>(registrationAdvance.getInstitutionDetails()));
        } else {
            alumni.setInstitutionDetails(new ArrayList<>());
        }

        if (registrationAdvance.getWorkExpirences() != null) {
            alumni.setWorkExpirences(new ArrayList<>(registrationAdvance.getWorkExpirences()));
        } else {
            alumni.setWorkExpirences(new ArrayList<>());
        }

        if (registrationAdvance.getScheduleDate() != null) {
            alumni.setScheduleDate(new ArrayList<>(registrationAdvance.getScheduleDate()));
        } else {
            alumni.setScheduleDate(new ArrayList<>());
        }

        alumni.setCourseFees(new ArrayList<>(registrationAdvance.getCourseFees()));


        alumniRepository.save(alumni);

        // Update the RegistrationAdvance status to Alumni
        registrationAdvance.setStatus("Alumni");
        registrationAdvance.getStudent().setStatus("Alumni");

        updateUserStatus(registrationAdvance.getStudent().getId(), "Alumni");
//      updateUserStatus(registrationAdvance.getStudent().getId(), "Alumni");
        registrationAdvanceRepository.save(registrationAdvance);
    }

    // Method to move all students to alumni based on the end date of their last schedule date
    @Transactional
    public void moveExpiredStudentsToAlumni() {
        List<RegistrationAdvance> activeStudents = registrationAdvanceRepository.findAllByStatus("Active");

        for (RegistrationAdvance registrationAdvance : activeStudents) {
            List<ScheduleDate> scheduleDates = registrationAdvance.getScheduleDate();
            if (!scheduleDates.isEmpty()) {
                ScheduleDate lastScheduleDate = scheduleDates.get(scheduleDates.size() - 1);
                LocalDate endDate = lastScheduleDate.getEndDate(); // Get the end date from the last schedule date
                boolean isFullyPaid = registrationAdvance.getCourseFees().stream()
                        .allMatch(courseFee -> courseFee.getCourseFeebalance() == 0 && courseFee.getRegistrationFeebalance() == 0);

// Check if the end date has passed
                if (endDate != null && endDate.isBefore(LocalDate.now()) ) {
                    moveToAlumni(registrationAdvance.getId(), "Course completed or expired");
                }
            }
        }
    }

//    public Alumni getAlumniByNric(String nric) {
//        return alumniRepository.findByNric(nric)
//                .orElseThrow(() -> new RuntimeException("Alumni not found with NRIC: " + nric));
//    }
//    private void updateUserStatus(Long sfid, String status) {
//        User user = userRepository.findById(sfid) // Ensure sfid is a Long
//                .orElseThrow(() -> new RuntimeException("User not found"));
//        user.setStatus(status);
//        userRepository.save(user);
//    }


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

    @Async
    @Transactional
    public void sendEmailForReceipt(Long alumniId, CourseFee courseFee) {
        try {
            Alumni alumni = alumniRepository.findById(alumniId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid alumni ID"));

            List<CourseFee> courseFees = alumni.getCourseFees();
            if (courseFees == null || courseFees.isEmpty()) {
                throw new IllegalStateException("No CourseFee records found for the given Alumni");
            }

            CourseFee latestCourseFee = courseFees.get(courseFees.size() - 1);
            String studentEmail = alumni.getEmail();

            sendReceiptEmailWithPdf(studentEmail, alumni, latestCourseFee);
        } catch (MessagingException | IOException e) {
            // Log the error for debugging
            System.err.println("Failed to send receipt email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            System.err.println("Unexpected error in sendEmailForReceipt: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public void sendReceiptEmailWithPdf(String recipientEmail, Alumni alumni, CourseFee courseFee) throws MessagingException, IOException {


        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true); // true = multipart

        String emailContent = "Hi " + alumni.getName() + ",<br><br>" +
                "Please find the attached receipt for the distance learning fee.<br><br>" +
                "Thank you!<br><br>" +
                "<img src='cid:logo' alt='Company Logo' style='width:150px; height:auto;' /><br>" +
                "<div style='margin-top:10px; font-size:12px; color:black;'>" +
                "Kind Regards<br>" +
                "Trent International Group<br>" +
                "Sydney HQ Division <br>" +
                "<a href='https://www.trentaustralia.com' style='color:blue; text-decoration:none;'>www.trentaustralia.com</a><br>" +
                "</div>";

        messageHelper.setFrom("dummy");
//        messageHelper.setFrom("ss.newtoncollege.edu.sg@gmail.com");
        messageHelper.setTo(recipientEmail);
        messageHelper.setSubject("Payment Receipt");
        messageHelper.setText(emailContent, true);

        ClassPathResource pdfResource = new ClassPathResource("courserecipt.pdf");
        byte[] modifiedInvitationPdf = modifyPdfWithStudentInfoPayment(pdfResource, alumni, courseFee);
        attachPdfFromByteArray(modifiedInvitationPdf, messageHelper, "courserecipt.pdf");

        ClassPathResource logoResource = new ClassPathResource("Company Logo.jpg");
        messageHelper.addInline("logo", logoResource);

        try {
            mailSender.send(mimeMessage);
        } catch (MailException e) {
            throw new RuntimeException("Failed to send email with PDF", e);
        }
    }


    public byte[] modifyPdfWithStudentInfoPayment(ClassPathResource pdfResource, Alumni alumni, CourseFee courseFee) throws IOException {
        PDDocument document = PDDocument.load(pdfResource.getInputStream());
        PDPage page = document.getPage(0);
        LocalDateTime offerDate = courseFee.getDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String formattedDate = offerDate.format(formatter);

        PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true);

        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        PDColor blackColor = new PDColor(new float[]{0, 0, 0}, PDDeviceRGB.INSTANCE);
        contentStream.setNonStrokingColor(blackColor);

        contentStream.beginText();
        contentStream.newLineAtOffset(120, 570);
        contentStream.showText(alumni.getName().toUpperCase());
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(120, 558);
        contentStream.showText(alumni.getNric());
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(121, 529);
        contentStream.showText(alumni.getCourse().toUpperCase());
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(475, 466);
        contentStream.showText(formattedDate);
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(90, 384);// X, Y coordinates
        contentStream.showText(formattedDate);
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(467, 572);
        contentStream.showText(courseFee.getInvoiceNumber());
        contentStream.endText();

        contentStream.beginText();
        contentStream.newLineAtOffset(480, 385);
        contentStream.showText("$" + courseFee.getAmount().longValue());
        contentStream.endText();


        //.beginText();
        //contentStream.newLineAtOffset(78, 520);
        // contentStream.showText(courseFee.getDescription());
        // contentStream.endText();


        // contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        // contentStream.beginText();
        //contentStream.newLineAtOffset(78, 480);
        // contentStream.showText("Balance: ");

        //if ("Course fee".equals(courseFee.getFeestype())) {
        //  contentStream.showText("$" + (long) courseFee.getCourseFeebalance());
        //  } else if ("Registration fee".equals(courseFee.getFeestype())) {
        //contentStream.showText("$" + (long) courseFee.getRegistrationFeebalance());
        //}

        // contentStream.endText();




        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        contentStream.beginText();
        contentStream.newLineAtOffset(480, 317);
        contentStream.showText("$" + courseFee.getAmount().longValue());
        contentStream.endText();
        contentStream.beginText();
        contentStream.newLineAtOffset(480, 290);
        contentStream.showText("$" + courseFee.getCourseFeebalance());
        contentStream.endText();
        contentStream.setFont(PDType1Font.TIMES_ROMAN, 11);
        contentStream.beginText();
        contentStream.newLineAtOffset(114, 504); // X, Y coordinates
        contentStream.showText(alumni.getEmail() != null ? alumni.getEmail() : "N/A");
        contentStream.endText();


        // // Amount in words
        // float maxWidth = 260;
        //float fontSize = 10;
        // PDType1Font font = PDType1Font.TIMES_ROMAN;

        // String amountInWords = convertAmountToWords(courseFee.getAmount());
        // List<String> lines = new ArrayList<>();
        //String[] words = amountInWords.split(" ");
        //StringBuilder currentLine = new StringBuilder();

        // for (String word : words) {
        // String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
        // float textWidth = font.getStringWidth(testLine) / 1000 * fontSize;
        //  if (textWidth > maxWidth) {
        // lines.add(currentLine.toString());
        // currentLine = new StringBuilder(word);
        //  } else {
        //    currentLine = new StringBuilder(testLine);
        //   }
        /// }
        // if (currentLine.length() > 0) {
        //    lines.add(currentLine.toString());
        //}

        //float startY = 464;
        // float lineHeight = 14;

        // contentStream.beginText();
        //contentStream.newLineAtOffset(176, startY);

        //for (String line : lines) {
        //   contentStream.showText(line);
        //  startY -= lineHeight;
        //  contentStream.newLineAtOffset(0, -lineHeight);
        // }

        // contentStream.endText();

        // contentStream.beginText();
        // contentStream.newLineAtOffset(492, 436);
        // contentStream.showText("AUD");
        // contentStream.endText();

        contentStream.close();

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        document.save(byteArrayOutputStream);
        document.close();

        return byteArrayOutputStream.toByteArray();
    }

    private void attachPdfFromByteArray(byte[] pdfBytes, MimeMessageHelper messageHelper, String filename) throws MessagingException {
        ByteArrayDataSource dataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
        messageHelper.addAttachment(filename, dataSource);
    }

}
