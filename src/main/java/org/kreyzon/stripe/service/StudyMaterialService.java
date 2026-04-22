package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.StudyMaterial;
import org.kreyzon.stripe.repository.StudyMaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudyMaterialService {

    @Autowired
    private StudyMaterialRepository studyMaterialRepository;

    public StudyMaterial addFile(StudyMaterial file) {
        return studyMaterialRepository.save(file);
    }

    public List<StudyMaterial> getFilesByModuleContent(Long moduleContentId) {
        return studyMaterialRepository.findByModuleContentId(moduleContentId);
    }

    public StudyMaterial updateFile(Long id, StudyMaterial updatedFile) {
        return studyMaterialRepository.findById(id).map(existingFile -> {
            existingFile.setFileName(updatedFile.getFileName());
            existingFile.setFileUrl(updatedFile.getFileUrl());
            existingFile.setType(updatedFile.getType());
            return studyMaterialRepository.save(existingFile);
        }).orElseThrow(() -> new RuntimeException("StudyMaterial not found for ID: " + id));
    }


    public void deleteFile(Long id) {
        if (!studyMaterialRepository.existsById(id)) {
            throw new RuntimeException("StudyMaterial not found for ID: " + id);
        }
        studyMaterialRepository.deleteById(id);
    }

}