package org.kreyzon.stripe.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.kreyzon.stripe.dto.MergedIntakeDTO;
import org.kreyzon.stripe.dto.RegistrationAdvanceIntakeDTO;
import org.kreyzon.stripe.entity.*;
import org.kreyzon.stripe.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BatchService {
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private IntakeDetailsRepository intakeDetailsRepository;
    @Autowired
    private CategoriesRepository categoriesRepository;

    @Autowired
    private RegistrationAdvanceRepository registrationAdvanceRepository;

    public List<Student> getStudentsByBatchId(Long batchId) {
        List<RegistrationAdvance> registrations = registrationAdvanceRepository.findByBatchId(batchId);
        return registrations.stream()
                .map(RegistrationAdvance::getStudent)
                .collect(Collectors.toList());
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Batch convertJsonToBatch(String json) throws IOException {
        return objectMapper.readValue(json, Batch.class);
    }

    public Optional<Batch> getBatchById(Long batchId) {
        return batchRepository.findById(batchId);
    }
    public Batch createBatch(Batch batch) {
        if (batch.getCategory() == null || batch.getCategory().getId() == null) {
            throw new IllegalArgumentException("Category ID is required.");
        }
        // Fetch the Category entity by categoryId
        Long categoryId = batch.getCategory().getId(); // Assuming category is already set in batch
        Categories category = categoriesRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category ID: " + categoryId));

        // Set the Category entity in the Batch
        batch.setCategory(category);

        int currentModule = batch.getCurrentModule();

        // Assuming getDay() returns a String, e.g., "MONDAY"
        String startDayString = batch.getDays().get(0).getDay(); // First day as start
        String endDayString = batch.getDays().get(batch.getDays().size() - 1).getDay(); // Last day as end

// Convert String to DayOfWeek
        DayOfWeek startDay = DayOfWeek.valueOf(startDayString.toUpperCase());
        DayOfWeek endDay = DayOfWeek.valueOf(endDayString.toUpperCase()); // Dynamically choose the end day

        LocalDate firstModuleStartDate = calculateFirstModuleStartDate(currentModule, batch.getType(),startDay,endDay);
        batch.setStartDate(firstModuleStartDate);
System.out.println("batch:"+batch);
        return batchRepository.save(batch);
    }

    private LocalDate calculateFirstSundayOfMonth(LocalDate currentDate ,DayOfWeek startDay) {
        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
        return firstDayOfMonth.with(TemporalAdjusters.firstInMonth(startDay));
    }

    //    private LocalDate calculateFirstSaturdayOfMonth(LocalDate currentDate) {
//        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
//        return firstDayOfMonth.with(TemporalAdjusters.firstInMonth(DayOfWeek.SATURDAY));
//    }
//
//    private LocalDate calculateFirstSaturdayOfMonth(LocalDate currentDate, boolean oddMonth) {
//        LocalDate firstDayOfMonth = currentDate.with(TemporalAdjusters.firstDayOfMonth());
//        int month = firstDayOfMonth.getMonthValue();
//
//        return firstDayOfMonth.with(TemporalAdjusters.firstInMonth(DayOfWeek.SATURDAY));
//    }
    private LocalDate calculateFirstModuleStartDate(int currentModule, String type ,DayOfWeek startDay, DayOfWeek endDay) {
        LocalDate currentDate = LocalDate.now();
        LocalDate firstDay;
        LocalDate startMonth;

        firstDay = calculateFirstSundayOfMonth(currentDate ,startDay);
        int monthOffset = currentModule - 1;
        startMonth = currentDate.minusMonths(monthOffset).with(TemporalAdjusters.firstInMonth(startDay));

        return (currentModule == 1) ? firstDay : startMonth;
    }

    public Batch findById(Long batchId) {
        Optional<Batch> optionalBatch = batchRepository.findById(batchId);
        return optionalBatch.orElse(null); // Return the Batch or null if not present
    }

    public int getCurrentModule(LocalDate batchStartDate, LocalDate givenDate) {
        // Calculate the number of complete months between the batch start date and the given date
        long monthsBetween = ChronoUnit.MONTHS.between(
                batchStartDate.withDayOfMonth(1),
                givenDate.withDayOfMonth(1)
        );

        // Calculate the current module (1 to 6) with cyclical behavior
        int currentModule = (int) (((monthsBetween + 3) % 12) + 1);

        // If currentModule is already greater than 6, adjust it to loop back to 1
        if (currentModule > 12) {
            currentModule = currentModule % 12;
        }

        return currentModule;
    }

    public Batch updateBatch(Long id, Batch updatedBatch) {
        return batchRepository.findById(id)
                .map(existingBatch -> {
                    // Update simple properties
                    existingBatch.setCourse(updatedBatch.getCourse());
                    existingBatch.setCourseImage(updatedBatch.getCourseImage());
                    // existingBatch.setCourseId(updatedBatch.getCourseId());
                    existingBatch.setBatchcode(updatedBatch.getBatchcode());
                    existingBatch.setOnlineclasslink(updatedBatch.getOnlineclasslink());
                    //  existingBatch.setAttendanceqrlink(updatedBatch.getAttendanceqrlink());
                    // existingBatch.setEsignrequired(updatedBatch.getEsignrequired());
                    // existingBatch.setThreshold(updatedBatch.getThreshold());
                    // existingBatch.setIntakesize(updatedBatch.getIntakesize());
                    existingBatch.setType(updatedBatch.getType());
                    existingBatch.setVenue(updatedBatch.getVenue());
                    existingBatch.setDuration(updatedBatch.getDuration());
                    // existingBatch.setStatus(updatedBatch.getStatus());
                    existingBatch.setAssessors(updatedBatch.getAssessors());
                    existingBatch.setTrainers(updatedBatch.getTrainers());
                    existingBatch.setCourseFee(updatedBatch.getCourseFee());
                    existingBatch.setRegistrationFee(updatedBatch.getRegistrationFee());
                    existingBatch.setModuleDetails(updatedBatch.getModuleDetails());
                    existingBatch.setAssignment(updatedBatch.isAssignment());
                    existingBatch.setLessonsPerWeek(updatedBatch.getLessonsPerWeek());
//existingBatch.setType(updatedBatch.getType());
                    // Update current_module property
                    existingBatch.setCurrentModule(updatedBatch.getCurrentModule());
                    // Update the category if it has changed
//                    if (updatedBatch.getCategory() != null) {
//                        Categories category = categoriesRepository.findById(updatedBatch.getCategory().getId())
//                                .orElseThrow(() -> new IllegalArgumentException("Invalid category ID: " + updatedBatch.getCategory().getId()));
//                        existingBatch.setCategory(category);
//                    }

                    // Update the days collection
                    //  existingBatch.setDays(updatedBatch.getDays());

                    if (updatedBatch.getDays() != null) {
                        existingBatch.getDays().clear();
                        existingBatch.getDays().addAll(updatedBatch.getDays());
                    }

                    // Update type-specific properties

                    LocalDate currentDate = LocalDate.now();
                    int currentModule = existingBatch.getCurrentModule();

                    if (currentModule >= 1 && currentModule <= 12) {
                        currentDate = currentDate.minusMonths(currentModule - 1).with(TemporalAdjusters.firstDayOfMonth());
                    } else {
                        throw new IllegalArgumentException("Invalid currentModule value for advance diploma");
                    }

                    // Assuming getDay() returns a String, e.g., "MONDAY"
                    String startDayString = existingBatch.getDays().get(0).getDay(); // First day as start
                    String endDayString = existingBatch.getDays().get(existingBatch.getDays().size() - 1).getDay(); // Last day as end

// Convert String to DayOfWeek
                    DayOfWeek startDay = DayOfWeek.valueOf(startDayString.toUpperCase());
                    DayOfWeek endDay = DayOfWeek.valueOf(endDayString.toUpperCase()); // Dynamically choose the end day

                    LocalDate firstSundayOfMonth = currentDate.with(TemporalAdjusters.firstInMonth(startDay));
                    existingBatch.setStartDate(firstSundayOfMonth);


                    // Save the updated Batch entity
                    return batchRepository.save(existingBatch);
                })
                .orElse(null);
    }


}