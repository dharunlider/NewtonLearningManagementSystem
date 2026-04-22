package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.RegistrationFee;
import org.kreyzon.stripe.repository.RegistrationFeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationFeeService {
    @Autowired
    private RegistrationFeeRepository registrationFeeRepository;

    private static final String INVOICE_PREFIX = "TII";
    private static final String SEQUENCE_FORMAT = "00000";

    public RegistrationFee createRegistrationFee(RegistrationFee registrationFee) {
        String invoiceNumber = generateInvoiceNumber();
        registrationFee.setInvoiceNumber(invoiceNumber);
        return registrationFeeRepository.save(registrationFee);
    }

    public List<RegistrationFee> getAllRegistrationFees() {
        return registrationFeeRepository.findAll();
    }

    public Optional<RegistrationFee> getRegistrationFeeById(Long id) {
        return registrationFeeRepository.findById(id);
    }

//    public RegistrationFee updateRegistrationFee(Long id, RegistrationFee registrationFeeDetails) {
//        RegistrationFee registrationFee = registrationFeeRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("RegistrationFee not found with id: " + id));
//
//        registrationFee.setInvoiceNumber(registrationFeeDetails.getInvoiceNumber());
//        registrationFee.setDate(registrationFeeDetails.getDate());
//        registrationFee.setStudentName(registrationFeeDetails.getStudentName());
//        registrationFee.setFinNo(registrationFeeDetails.getFinNo());
//        registrationFee.setNricNo(registrationFeeDetails.getNricNo());
//        registrationFee.setCourse(registrationFeeDetails.getCourse());
//        registrationFee.setDescription(registrationFeeDetails.getDescription());
//        registrationFee.setAmount(registrationFeeDetails.getAmount());
//
//        return registrationFeeRepository.save(registrationFee);
//    }
//
//    public void deleteRegistrationFee(Long id) {
//        registrationFeeRepository.deleteById(id);
//    }

    private String generateInvoiceNumber() {
        // Fetch the last invoice number from the database
        Optional<RegistrationFee> lastFee = registrationFeeRepository.findTopByOrderByIdDesc();
        if (lastFee.isPresent()) {
            String lastInvoiceNumber = lastFee.get().getInvoiceNumber();
            String sequenceNumber = lastInvoiceNumber.substring(INVOICE_PREFIX.length());
            int newSequence = Integer.parseInt(sequenceNumber) + 1;
            return INVOICE_PREFIX + new DecimalFormat(SEQUENCE_FORMAT).format(newSequence);
        } else {
            return INVOICE_PREFIX + new DecimalFormat(SEQUENCE_FORMAT).format(1);
        }
    }
}
