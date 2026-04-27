package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.entity.Batch;
import org.kreyzon.stripe.entity.BatchDay;
import org.kreyzon.stripe.entity.IntakeDetails;
import org.kreyzon.stripe.entity.ModuleDetails;
import org.kreyzon.stripe.exception.VenueNotFoundException;
import org.kreyzon.stripe.repository.BatchRepository;
import org.kreyzon.stripe.repository.IntakeDetailsRepository;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.kreyzon.stripe.service.BatchService;
import org.kreyzon.stripe.service.IntakeDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "https://impulz-lms.com")
public class BatchController {
    private final BatchRepository batchRepository;
    private final BatchService batchService;
    private final IntakeDetailsService intakeDetailsService;
    private final IntakeDetailsRepository intakeDetailsRepository;
    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;
    @Autowired
    public BatchController(BatchRepository batchRepository, BatchService batchService, IntakeDetailsService intakeDetailsService, IntakeDetailsRepository intakeDetailsRepository) {
        this.batchRepository = batchRepository;
        this.batchService = batchService;
        this.intakeDetailsService = intakeDetailsService;
        this.intakeDetailsRepository = intakeDetailsRepository;
    }


    @PostMapping("/batch")
    public ResponseEntity<Batch> createBatch(@RequestBody Batch batch) {
        if (batch.getCategory() == null || batch.getCategory().getId() == null) {
            return ResponseEntity.badRequest().body(null);
        }
        Batch savedBatch = batchService.createBatch(batch);
        return ResponseEntity.ok(savedBatch);
    }

    @GetMapping("/batch-summary")
    public ResponseEntity<List<BatchSummaryDTO>> getAllBatchSummaries() {
        List<Batch> batches = batchRepository.findAll();
        List<BatchSummaryDTO> batchDTOs = batches.stream()
                .map(batch -> {
                    // Ensure intakeId is fetched from Batch entity
                    String intakeId = batch.getIntakeId(); // Assuming intakeId is a field in Batch entity

                    // Get the active student count for the current batch
                    long activeStudentCount = registrationAdvanceRepository.countActiveStudentsByBatchId(batch.getId());

                    ModuleResult moduleResult = calculateCurrentModule(batch);
                    LocalDate intakeStartDate=moduleResult.getIntakeStartDate();
                    int currentModule = moduleResult.getCurrentModule(); // Extract currentModule from ModuleResult
                    boolean status=moduleResult.isCalculated();
                    // Extract currentModule from ModuleResult
                    return new BatchSummaryDTO(
                            batch.getId(),
                            batch.getType(),
                            batch.getCourse(),
                            batch.getBatchcode(),
                            batch.getVenue(),
                            batch.getModuleDetails(),
                            currentModule,
                            Collections.singletonList(intakeId),// Use intakeId from Batch entity
                            activeStudentCount,
                            batch.getStartDate(),
                            batch.getDays(),
                            status,
                            intakeStartDate,
                            batch.getWeekPerModule(),
                            batch.isProject()

                            // Include the active student count
                    );
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(batchDTOs);
    }


    private ModuleResult calculateCurrentModule(Batch batch) {
        // Get the current module from the batch
        int currentModule = batch.getCurrentModule();
        System.out.println("Current Module" + batch.getCurrentModule());
        System.out.println("hellowoeld" + batch.getId());
        List<IntakeDetailsDTO> intakeDetailsDTOList = intakeDetailsService.getIntakeDetailsByBatchIdBatchSummary(batch.getId());



        if (intakeDetailsDTOList == null || intakeDetailsDTOList.isEmpty()) {

            return new ModuleResult(currentModule, true,null);
        }

        // Get the start date of the first intake
        LocalDate startDate = intakeDetailsDTOList.get(0).getStartDate();
        System.out.println("Intake Start Date: " + startDate);

        LocalDate intakeStartDate=startDate;

        // Get the current date (you can replace this with your desired reference date)
        LocalDate currentDate = LocalDate.now();
        System.out.println("Current Date: " + currentDate);

        // If the current date is before or equal to the start date, return true
        if (!currentDate.isAfter(startDate)) {
            System.out.println("Current date has not crossed start date yet.");
            return new ModuleResult(currentModule, true,intakeStartDate);
        }

        // Calculate how many months have passed
        int startMonth = startDate.getMonthValue();
        int currentMonth = currentDate.getMonthValue();
        int startYear = startDate.getYear();
        int currentYear = currentDate.getYear();

        // Compute total month difference
        int monthsBetween = (currentYear - startYear) * 12 + (currentMonth - startMonth);
        System.out.println("Months Between: " + monthsBetween);

        // If any month has passed, update the module
        if (monthsBetween > 0) {
            currentModule += monthsBetween;

            // Ensure module wraps back to 1 if it exceeds 12
            if (currentModule > 12) {
                currentModule = (currentModule - 1) % 12 + 1;
            }
        }

        System.out.println("Updated Current Module: " + currentModule);
        return new ModuleResult(currentModule, false,intakeStartDate);
    }



    @GetMapping("/batches")
    public ResponseEntity<List<Batch>> getAllBatches() {
        List<Batch> batches = batchRepository.findAll();
        LocalDate currentDate = LocalDate.now();

        // Set the current module for each batch
        batches.forEach(batch -> {
            int currentModule = calculateCurrentModule(batch.getStartDate(), currentDate);
            batch.setCurrentModule(currentModule);  // Assuming Batch has a currentModule field
        });

        return ResponseEntity.ok(batches);
    }
    private int calculateCurrentModule(LocalDate batchStartDate, LocalDate givenDate) {
        long monthsBetween = ChronoUnit.MONTHS.between(
                batchStartDate.withDayOfMonth(1),
                givenDate.withDayOfMonth(1)
        );
        return (int) ((monthsBetween % 12) + 1);
    }


    @GetMapping("/batchesize")
    public Page<Batch> getAllBatches(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return batchRepository.findAll(pageable);
    }

    @GetMapping("/batches/search")
    public Page<Batch> searchBatches(
            @RequestParam(defaultValue = "") String batchcode,
            @RequestParam(defaultValue = "") String type, // New parameter
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (!batchcode.isEmpty() && !type.isEmpty()) {
            // Both batchcode and type are provided
            return batchRepository.findByBatchcodeContainingIgnoreCaseAndType(batchcode, type, pageable);
        } else if (!batchcode.isEmpty()) {
            // Only batchcode is provided
            return batchRepository.findByBatchcodeContainingIgnoreCase(batchcode, pageable);
        } else if (!type.isEmpty()) {
            // Only type is provided
            return batchRepository.findByType(type, pageable);
        } else {
            // Neither batchcode nor type is provided
            return batchRepository.findAll(pageable);
        }
    }


    @GetMapping("/batch/{id}")
    public Batch getBatchById(@PathVariable Long id) {
        return batchRepository.findById(id).orElseThrow(() -> new VenueNotFoundException(id));
    }



    @PutMapping("/batch/{id}")
    public ResponseEntity<Batch> updateBatch(@PathVariable Long id,@RequestBody Batch updatedBatch) {

        Batch updatedEntity = batchService.updateBatch(id,updatedBatch);
        if (updatedEntity != null) {
            return ResponseEntity.ok(updatedEntity);
        }else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/batch/{id}")
    public String deleteBatch(@PathVariable Long id) {
        if (!batchRepository.existsById(id)) {
            throw new VenueNotFoundException(id);
        } else {
            batchRepository.deleteById(id);
            return "Batch with id " + id + " has been deleted successfully.";
        }
    }

    @GetMapping("/batch/count")
    public Long getBatchCount() {
        return batchRepository.count();
    }


    @GetMapping("/batch/byTrainersAndAssessors")
    public ResponseEntity<?> getBatchesByTrainerIdOrAssessorId(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String searchCriteria,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (id == null || id.isEmpty()) {
            // Return a message indicating that ID should be provided
            return ResponseEntity.badRequest().body("Please provide an ID");
        }

        Pageable pageable = PageRequest.of(page, size);

        // Retrieve batches from the repository
        List<Batch> allBatches = batchRepository.findAll();

        // Filter batches based on the provided ID (either trainerId or assessorId)
        List<Batch> filteredBatches = allBatches.stream()
                .filter(batch -> batch.getTrainers().contains(id) || batch.getAssessors().contains(id))
                .collect(Collectors.toList());

        // Apply search criteria to the filtered batches
        if (searchCriteria != null && !searchCriteria.isEmpty()) {
            filteredBatches = filteredBatches.stream()
                    .filter(batch -> batch.getBatchcode().contains(searchCriteria))
                    .collect(Collectors.toList());
        }

        // Paginate the filtered batches
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filteredBatches.size());
        Page<Batch> pageResult = new PageImpl<>(filteredBatches.subList(start, end), pageable, filteredBatches.size());

        // Return the paginated result
        return ResponseEntity.ok(pageResult);
    }
    @GetMapping("/{id}/current-module")
    public ResponseEntity<ModuleResponseDTO> getCurrentModuleByBatchId(@PathVariable("id") Long batchId) {
        // Fetch the batch by ID
        Optional<Batch> optionalBatch = batchRepository.findById(batchId);

        if (optionalBatch.isEmpty()) {
            // Return 404 Not Found if batch is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        Batch batch = optionalBatch.get();

        // Use current date to calculate the current module
        LocalDate givenDate = LocalDate.now();

        // Calculate current module
        int currentModule = calculateCurrentModule(batch.getStartDate(), givenDate);

        // Get the module name corresponding to the current module
        String moduleName = getModuleNameByCurrentModule(batch.getModuleDetails(), currentModule);

        // Create response DTO
        ModuleResponseDTO response = new ModuleResponseDTO(currentModule, moduleName);

        // Return response
        return ResponseEntity.ok(response);
    }

    private String getModuleNameByCurrentModule(List<ModuleDetails> moduleDetailsList, int currentModule) {
        if (moduleDetailsList == null || moduleDetailsList.isEmpty()) {
            return "Module details not available";
        }

        // Ensure the module number is within the list size range
        if (currentModule <= moduleDetailsList.size()) {
            ModuleDetails moduleDetails = moduleDetailsList.get(currentModule - 1);
            return moduleDetails.getModuleName();
        } else {
            return "Module name not found";
        }
    }

    @GetMapping("/intake-detail/batch/{batchId}")
    public ResponseEntity<List<IntakeDetailDTO>> getIntakesByBatchId(
            @PathVariable Long batchId) {

        List<IntakeDetails> intakes = intakeDetailsRepository.findByBatchId(batchId);

        List<IntakeDetailDTO> response = intakes.stream().map(intake -> {

            IntakeDetailDTO dto = new IntakeDetailDTO();

            dto.setIntakeId(intake.getIntakeId());
            dto.setBatchId(intake.getBatchId());
            dto.setCourse(intake.getCourse());
            dto.setType(intake.getType());
            dto.setTrainers(intake.getTrainers());
            dto.setAssessors(intake.getAssessors());
            dto.setModuleDetails(intake.getModuleDetails());
            dto.setCurrentModule(intake.getCurrentModule());
            dto.setLessonsPerWeek(intake.getLessonsPerWeek());
            dto.setAssignment(intake.isAssignment());

            return dto;

        }).toList();

        return ResponseEntity.ok(response);
    }


}
