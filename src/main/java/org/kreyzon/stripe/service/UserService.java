package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.User;
import org.kreyzon.stripe.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.util.*;

@Service
public class UserService {

    //  private List<User> store=new ArrayList<>();

/*   For in memory data
    public UserService() {

        store.add(new User(UUID.randomUUID().toString(), "Swapnil Take", "swapniltake1@outlook.com"));
    store.add(new User(UUID.randomUUID().toString(), "Kiran Take", "ktake1@outlook.com"));
    store.add(new User(UUID.randomUUID().toString(), "Mahesh Take", "mtake1@outlook.com"));

    }
*/

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    // Fetch user by email
    public List<User> getUsers(){
        // return this.store;      // this is for in memory data
        return this.userRepository.findAll();
    }

    // Create User
    public User createUser(User user){
        user.setUserId(UUID.randomUUID().toString());
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return this.userRepository.save(user);
    }

    public User getUserById(String userId) {
        return userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    // Update user by userId
//    public User updateUser(String userId, User user) {
//        User existingUser = userRepository.findByUserId(userId)
//                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
//
//        existingUser.setName(user.getName());
//        existingUser.setEmail(user.getEmail());
//        existingUser.setAbout(user.getAbout());
//        existingUser.setProfile_Url(user.getProfile_Url());
//
//        // Update the password if provided
//        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
//            // Directly set the password without encoding
//            existingUser.setPassword(user.getPassword());
//        }
//
//        return userRepository.save(existingUser);
//    }

    public User updateUser(String userId, User user) {
        User existingUser = userRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getName() != null) {
            existingUser.setName(user.getName());
        }

        if (user.getEmail() != null) {
            existingUser.setEmail(user.getEmail());
        }

        if (user.getAbout() != null) {
            existingUser.setAbout(user.getAbout());
        }

        if (user.getProfile_Url() != null) {
            existingUser.setProfile_Url(user.getProfile_Url());
        }

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword())); // 🔥 encode!
        }

        return userRepository.save(existingUser);
    }

    private static final int OTP_LENGTH = 6; // Length of OTP
//    String otp = generateOtp();
    //    public boolean sendOtp(String email) {
//        String otp = generateOtp();
//        String subject = "Password Reset OTP";
//        String body = "Your OTP for password reset is: " + otp;
//        boolean emailSent = EmailService.sendEmail(email, subject, body);
//
//        return emailSent;
//    }
//
//
//    private String generateOtp() {
//        // Generate a random OTP
//        Random random = new Random();
//        StringBuilder otp = new StringBuilder();
//
//        for (int i = 0; i < OTP_LENGTH; i++) {
//            otp.append(random.nextInt(10)); // Append a random digit (0-9)
//        }
//
//        return otp.toString();
//    }
    private final JavaMailSender javaMailSender;

    //    public boolean sendOtp(String email) {
//        String otp = generateOtp();
//        String subject = "Password Reset OTP";
//        String body = "Your OTP for password reset is: " + otp;
//        return sendEmail(email, subject, body);
//    }
//
//    private boolean sendEmail(String to, String subject, String body) {
//        try {
//            MimeMessage message = javaMailSender.createMimeMessage();
//            MimeMessageHelper helper = new MimeMessageHelper(message, true);
//            helper.setTo(to);
//            helper.setSubject(subject);
//            helper.setText(body, true);
//            javaMailSender.send(message);
//            return true; // Email sent successfully
//        } catch (MessagingException e) {
//            e.printStackTrace();
//            return false; // Failed to send email
//        }
//    }
//
//    private String generateOtp() {
//        int OTP_LENGTH = 6; // Length of OTP
//        Random random = new Random();
//        StringBuilder otp = new StringBuilder();
//        for (int i = 0; i < OTP_LENGTH; i++) {
//            otp.append(random.nextInt(10)); // Append a random digit (0-9)
//        }
//        return otp.toString();
//    }
//
//
//    public boolean verifyOtp(String email, String enteredOtp) {
//        Optional<User> userOptional = userRepository.findByEmail(email);
//
//        // Check if the Optional contains a User object
//        if (userOptional.isPresent()) {
//            User user = userOptional.get(); // Retrieve the User object from Optional
//            return enteredOtp.equals(user.getOtp());
//        }
//
//        return false; // If the Optional is empty (no User found with the email)
//    }
    private Map<String, String> otpStorage = new HashMap<>();
    private static final long OTP_EXPIRATION_TIME = 5* 60 * 1000;// 30 seconds in milliseconds
    private static final Timer timer = new Timer();

    // Generate OTP and send it to the user's email
    public boolean isEmailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    ;

    public boolean sendOtp(String email) {
        String otp = generateOtp();
        otpStorage.put(email, otp);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                otpStorage.remove(email);
            }
        }, OTP_EXPIRATION_TIME);

        // Send OTP via email
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(email);
//            helper.setFrom("ss.newtoncollege.edu.sg@gmail.com");
            helper.setFrom("dummy");
            helper.setSubject(" OTP verification for Impulz");

            ClassPathResource resource = new ClassPathResource("Company Logo.jpg");
            // HTML content with image
            String htmlContent = "<div style='background-color: #f4f4f4; padding: 20px; font-family: Arial, sans-serif;'>" +
                    "<div style='max-width: 600px; margin: auto; background-color: #ffffff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);'>" +
                    "<div style='text-align: center; margin-bottom: 20px;'>" +
                    "<img src='cid:companyLogo' alt='College Logo' style='max-width: 150px;' />" +
                    "</div>" +
                    "<h2 style='color: #333; text-align: center;'>Password Reset Request</h2>" +
                    "<p style='color: #555; font-size: 16px;'>Dear Student,</p>" +
                    "<p style='color: #555; font-size: 16px;'>We have received a request to reset your password. To proceed, please use the One-Time Password (OTP) provided below:</p>" +
                    "<div style='text-align: center; font-size: 24px; font-weight: bold; color: #007bff; margin: 20px 0;'>" + otp + "</div>" +
                    "<p style='color: #555; font-size: 16px;'>This OTP is valid for a limited time and should not be shared with anyone for security reasons.</p>" +
                    "<p style='color: #555; font-size: 16px;'>If you did not request a password reset, please ignore this email or contact administration.</p>" +
                    "<br/>" +
                    "<p style='color: #555; font-size: 16px;'>Regards,</p>" +
                    "<p style='color: #555; font-size: 16px;'><strong>Trent International Institute</strong></p>" +
                    "</div>" +
                    "</div>";

            // Set HTML content
            helper.setText(htmlContent, true);


            helper.addInline("companyLogo", resource);

            javaMailSender.send(message);
            return true;
        } catch (Exception e) {
            // Handle exception (e.g., email sending failure)
            e.printStackTrace();
            return false;
        }
    }

    // Verify OTP provided by the user
    public boolean verifyOtp(String email, String enteredOtp) {
        String storedOtp = otpStorage.get(email);
        return storedOtp != null && storedOtp.equals(enteredOtp);
    }

    // Generate a 6-digit OTP
    private String generateOtp() {
        Random random = new Random();
        int otpValue = 100000 + random.nextInt(900000);
        return String.valueOf(otpValue);
    }

    public void resetPassword(String email, String newPassword) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            // Encode the new password before saving it
            String encodedPassword = passwordEncoder.encode(newPassword);
            user.setPassword(encodedPassword);
            userRepository.save(user);
        } else {
            // Handle the case where no user is found with the provided email
            throw new RuntimeException("User with email " + email + " not found");
        }
    }


}
