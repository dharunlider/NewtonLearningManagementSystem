package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.PDFWritten;
import org.kreyzon.stripe.service.PDFWrittenSerice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pdfwritten")
public class PDFWrittenController {
    @Autowired
    private final PDFWrittenSerice pdfWrittenSerice;
    @Autowired
    public PDFWrittenController(PDFWrittenSerice pdfWrittenSerice) {
        this.pdfWrittenSerice = pdfWrittenSerice;
    }
    @GetMapping
    public List<PDFWritten> getAllARWritten() {
        return pdfWrittenSerice.getAllARWritten();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getARWrittenById(@PathVariable Long id) {
        PDFWritten arWritten = pdfWrittenSerice.getARWrittenById(id);
        if (arWritten != null) {
            return ResponseEntity.ok(arWritten);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ARWritten with ID " + id + " not found.");
        }
    }

    @PostMapping
    public PDFWritten addARWritten(@RequestBody PDFWritten aRWritten) {
        return pdfWrittenSerice.saveARWritten(aRWritten);
    }

    @PutMapping("/{id}")
    public PDFWritten updateARWritten(@PathVariable Long id, @RequestBody PDFWritten updatedARWritten) {
        return pdfWrittenSerice.updateARWritten(id, updatedARWritten);
    }

    @DeleteMapping("/{id}")
    public String deleteARWritten(@PathVariable Long id) {
        pdfWrittenSerice.deleteARWritten(id);
        return "ARWritten with ID " + id + " has been deleted successfully.";
    }

    @GetMapping("/search")
    public ResponseEntity<?> getARWrittenUrlByParameters(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long templateId) {

        if (studentId == null && batchId == null && courseId == null && templateId == null) {
            return ResponseEntity.badRequest().body("At least one parameter should be provided.");
        }

        String url = pdfWrittenSerice.findUrlByParameters(studentId, batchId, courseId, templateId);

        if (url != null) {
            return ResponseEntity.ok(url);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No ARWritten found with the provided parameters.");
        }
    }
}