package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.ModuleContent;
import org.kreyzon.stripe.service.ModuleContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/module-content")
public class ModuleContentController {

    @Autowired
    private ModuleContentService moduleContentService;

    @PostMapping
    public ResponseEntity<ModuleContent> createModuleContent(@RequestBody ModuleContent moduleContent) {
        return ResponseEntity.ok(moduleContentService.createModuleContent(moduleContent));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<ModuleContent>> getModuleContentsByBatch(@PathVariable Long batchId) {
        return ResponseEntity.ok(moduleContentService.getModuleContentsByBatch(batchId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ModuleContent> updateModuleContent(
            @PathVariable Long id,
            @RequestBody ModuleContent moduleContent) {
        return ResponseEntity.ok(moduleContentService.updateModuleContent(id, moduleContent));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModuleContent(@PathVariable Long id) {
        moduleContentService.deleteModuleContent(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{moduleId}/files/{fileId}")
    public ResponseEntity<Void> deleteFileFromModuleContent(@PathVariable Long moduleId, @PathVariable Long fileId) {
        moduleContentService.deleteFileFromModuleContent(moduleId, fileId);
        return ResponseEntity.noContent().build();
    }

}
