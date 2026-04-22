package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.PDFWritten;
import org.kreyzon.stripe.repository.PDFWrittenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PDFWrittenSerice {
    @Autowired
    private final PDFWrittenRepository pdfWrittenRepository;
    @Autowired
    public PDFWrittenSerice(PDFWrittenRepository pdfWrittenRepository) {
        this.pdfWrittenRepository = pdfWrittenRepository;
    }
    public PDFWritten saveARWritten(PDFWritten aRWritten){
        return pdfWrittenRepository.save(aRWritten);
    }
    public List<PDFWritten> getAllARWritten() {
        return pdfWrittenRepository.findAll();
    }

    public PDFWritten getARWrittenById(Long id) {
        Optional<PDFWritten> optionalARWritten = pdfWrittenRepository.findById(id);
        return optionalARWritten.orElse(null); // Or throw an exception if not found
    }


    public PDFWritten updateARWritten(Long id, PDFWritten updatedARWritten) {
        // Check if ARWritten with given id exists
        Optional<PDFWritten> optionalARWritten = pdfWrittenRepository.findById(id);
        if (optionalARWritten.isPresent()) {
            PDFWritten existingARWritten = optionalARWritten.get();
            existingARWritten.setBatchId(updatedARWritten.getBatchId());
            existingARWritten.setCourseId(updatedARWritten.getCourseId());
            existingARWritten.setTemplateId(updatedARWritten.getTemplateId());
            existingARWritten.setStudentId(updatedARWritten.getStudentId());

            existingARWritten.setUrl(updatedARWritten.getUrl());
            return pdfWrittenRepository.save(existingARWritten);
        } else {
            return null; // Or throw an exception if not found
        }
    }

    public void deleteARWritten(Long id) {
        pdfWrittenRepository.deleteById(id);
    }




    public String findUrlByParameters(Long studentId, Long batchId, Long courseId, Long templateId) {
        PDFWritten arWritten = pdfWrittenRepository.findByStudentIdAndBatchIdAndCourseIdAndTemplateId(
                studentId, batchId, courseId, templateId);
        return arWritten != null ? arWritten.getUrl() : null;
    }
}