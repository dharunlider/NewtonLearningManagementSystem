package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.StudyMaterial;
import org.kreyzon.stripe.service.StudyMaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/study-materials")
public class StudyMaterialController {

    @Autowired
    private StudyMaterialService studyMaterialService;

    @PostMapping
    public ResponseEntity<StudyMaterial> uploadFile(@RequestBody StudyMaterial file) {
        return ResponseEntity.ok(studyMaterialService.addFile(file));
    }

    @GetMapping("/module-content/{moduleContentId}")
    public ResponseEntity<List<StudyMaterial>> getFilesByModuleContent(@PathVariable Long moduleContentId) {
        return ResponseEntity.ok(studyMaterialService.getFilesByModuleContent(moduleContentId));
    }
    @PutMapping("/{id}")
    public ResponseEntity<StudyMaterial> updateFile(@PathVariable Long id, @RequestBody StudyMaterial file) {
        return ResponseEntity.ok(studyMaterialService.updateFile(id, file));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFile(@PathVariable Long id) {
        studyMaterialService.deleteFile(id);
        return ResponseEntity.ok("Study material deleted successfully."); // Return a message with 200 OK
    }

}
