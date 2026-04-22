package org.kreyzon.stripe.service;

import org.kreyzon.stripe.entity.ModuleContent;
import org.kreyzon.stripe.entity.StudyMaterial;
import org.kreyzon.stripe.repository.ModuleContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

@Service
public class ModuleContentService {

    @Autowired
    private ModuleContentRepository moduleContentRepository;

    public ModuleContent createModuleContent(ModuleContent moduleContent) {
        return moduleContentRepository.save(moduleContent);
    }

    public List<ModuleContent> getModuleContentsByBatch(Long batchId) {
        return moduleContentRepository.findByBatchId(batchId);
    }

    public ModuleContent updateModuleContent(Long id, ModuleContent moduleContent) {
        Optional<ModuleContent> existingModuleContent = moduleContentRepository.findById(id);

        if (existingModuleContent.isPresent()) {
            ModuleContent updatedContent = existingModuleContent.get();
            updatedContent.setName(moduleContent.getName());
            updatedContent.setBatchId(moduleContent.getBatchId());
            return moduleContentRepository.save(updatedContent);
        } else {
            throw new EntityNotFoundException("ModuleContent not found for ID: " + id);
        }
    }



    public void deleteModuleContent(Long id) {
        if (moduleContentRepository.existsById(id)) {
            moduleContentRepository.deleteById(id);
        } else {
            throw new RuntimeException("ModuleContent not found for ID: " + id);
        }
    }

    public void deleteFileFromModuleContent(Long moduleId, Long fileId) {
        Optional<ModuleContent> moduleContentOptional = moduleContentRepository.findById(moduleId);
        if (moduleContentOptional.isPresent()) {
            ModuleContent moduleContent = moduleContentOptional.get();
            List<StudyMaterial> files = moduleContent.getFiles();

            // Find the file to remove
            StudyMaterial fileToRemove = files.stream()
                    .filter(file -> file.getId().equals(fileId))
                    .findFirst()
                    .orElse(null);

            if (fileToRemove != null) {
                files.remove(fileToRemove); // Remove file from the list
                moduleContentRepository.save(moduleContent); // Save updated ModuleContent
            } else {
                throw new RuntimeException("File not found for ID: " + fileId);
            }
        } else {
            throw new RuntimeException("ModuleContent not found for ID: " + moduleId);
        }
    }


}
