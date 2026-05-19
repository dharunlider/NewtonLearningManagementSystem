package org.kreyzon.stripe.controller;


import org.kreyzon.stripe.dto.MeetingAttendanceDTO;
import org.kreyzon.stripe.entity.MeetingAttendance;
import org.kreyzon.stripe.entity.RegistrationAdvance;
import org.kreyzon.stripe.repository.MeetingAttendanceRepository;
import org.kreyzon.stripe.repository.RegistrationAdvanceRepository;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/online-meeting")
public class MeetingAttendanceController {


    private final MeetingAttendanceRepository meetingAttendanceRepository;
    private final RegistrationAdvanceRepository registrationAdvanceRepository;

    public MeetingAttendanceController(MeetingAttendanceRepository meetingAttendanceRepository, RegistrationAdvanceRepository registrationAdvanceRepository) {
        this.meetingAttendanceRepository = meetingAttendanceRepository;
        this.registrationAdvanceRepository = registrationAdvanceRepository;
    }

    // In RegistrationAdvanceController.java or a new AttendanceController.java
    @PostMapping("/meeting-attendance/save")
    public ResponseEntity<?> saveMeetingAttendance(
            @RequestBody MeetingAttendanceDTO dto) {

        // Prevent saving same session twice
        if (meetingAttendanceRepository.existsBySessionId(dto.getSessionId())) {
            return ResponseEntity.ok("Attendance already saved for this session.");
        }

        List<MeetingAttendance> records = dto.getParticipants().stream()
                .map(p -> {
                    MeetingAttendance record = new MeetingAttendance();
                    record.setSessionId(dto.getSessionId());
                    record.setMeetingId(dto.getMeetingId());
                    record.setIntakeId(dto.getIntakeId());
                    record.setBatchId(dto.getBatchId());
                    record.setStudentId(p.getStudentId());
                    record.setStudentName(p.getStudentName());
                    record.setStatus(p.isPresent() ? "Present" : "Absent");
                    record.setSavedAt(LocalDateTime.now());

                    // Convert duration seconds to minutes
                    if (p.getDurationSeconds() != null) {
                        record.setDurationMinutes(p.getDurationSeconds() / 60);
                    }

                    // Parse ISO date strings
                    if (p.getJoinedAt() != null) {
                        record.setJoinedAt(LocalDateTime.parse(
                                p.getJoinedAt(),
                                DateTimeFormatter.ISO_DATE_TIME
                        ));
                    }
                    if (p.getLeftAt() != null) {
                        record.setLeftAt(LocalDateTime.parse(
                                p.getLeftAt(),
                                DateTimeFormatter.ISO_DATE_TIME
                        ));
                    }
                    return record;
                })
                .collect(Collectors.toList());

        meetingAttendanceRepository.saveAll(records);
        return ResponseEntity.ok("Attendance saved successfully.");
    }

    @GetMapping("/meeting-attendance/{batchId}/{intakeId}")
    public ResponseEntity<List<MeetingAttendance>> getAttendance(
            @PathVariable Long batchId,
            @PathVariable String intakeId) {
        return ResponseEntity.ok(
                meetingAttendanceRepository.findByBatchIdAndIntakeId(batchId, intakeId)
        );
    }

    // controller/MeetingAttendanceController.java

//    @PostMapping("/webhook/session-ended")
//    public ResponseEntity<?> handleDyteWebhook(
//            @RequestBody Map<String, Object> payload,
//            @RequestHeader(value = "dyte-webhook-secret", required = false) String secret) {
//
//        System.out.println("Webhook received: " + payload);
//
//        try {
//            // Dyte sends event type in the payload
//            String event = (String) payload.get("event");
//
//            if (!"meeting.ended".equals(event) && !"session.ended".equals(event)) {
//                return ResponseEntity.ok("Event ignored: " + event);
//            }
//
//            // Extract session and meeting info from webhook payload
//            Map<String, Object> meeting = (Map<String, Object>) payload.get("meeting");
//            String meetingId = meeting != null ? (String) meeting.get("id") : null;
//
//            if (meetingId == null) {
//                return ResponseEntity.badRequest().body("Meeting ID missing in webhook.");
//            }
//
//            // Call Dyte API to get session list for this meeting
//            String orgId = "81f3a191-869d-4402-be85-ac9d293ccb71"; // your Username
//            String apiKey = "c9a8a118dc82df9561ac";                 // your Password
//            String authHeader = "Basic " + Base64.getEncoder()
//                    .encodeToString((orgId + ":" + apiKey).getBytes());
//
//            RestTemplate restTemplate = new RestTemplate();
//            HttpHeaders headers = new HttpHeaders();
//            headers.set("Authorization", authHeader);
//            HttpEntity<String> entity = new HttpEntity<>(headers);
//
//            // Get sessions for this meeting
//            ResponseEntity<Map> sessionsResponse = restTemplate.exchange(
//                    "https://api.dyte.io/v2/sessions?meeting_id=" + meetingId,
//                    HttpMethod.GET, entity, Map.class);
//
//            Map<String, Object> sessionsData = (Map<String, Object>) sessionsResponse.getBody().get("data");
//            List<Map<String, Object>> sessions = (List<Map<String, Object>>) sessionsData.get("sessions");
//
//            if (sessions == null || sessions.isEmpty()) {
//                return ResponseEntity.ok("No sessions found for meeting.");
//            }
//
//            // Get the latest session
//            Map<String, Object> latestSession = sessions.get(sessions.size() - 1);
//            String sessionId = (String) latestSession.get("id");
//
//            // Prevent duplicate saves
//            if (meetingAttendanceRepository.existsBySessionId(sessionId)) {
//                return ResponseEntity.ok("Attendance already saved for session: " + sessionId);
//            }
//
//            // Get participants for this session
//            ResponseEntity<Map> participantsResponse = restTemplate.exchange(
//                    "https://api.dyte.io/v2/sessions/" + sessionId + "/participants",
//                    HttpMethod.GET, entity, Map.class);
//
//            Map<String, Object> participantsData = (Map<String, Object>) participantsResponse.getBody().get("data");
//            List<Map<String, Object>> participants = (List<Map<String, Object>>) participantsData.get("participants");
//
//            // Find matching RegistrationAdvance records by meetingId via batch
//            // Look up batch by matching onlineclasslink containing meetingId
//            List<RegistrationAdvance> enrollments = registrationAdvanceRepository
//                    .findActiveByMeetingId("%" + meetingId + "%");
//
//            if (enrollments.isEmpty()) {
//                return ResponseEntity.ok("No enrolled students found for meetingId: " + meetingId);
//            }
//
//            Long batchId = enrollments.get(0).getBatch().getId();
//            String intakeId = enrollments.get(0).getIntakeId();
//
//            // Save attendance for every enrolled student
//            List<MeetingAttendance> records = enrollments.stream().map(enrollment -> {
//                // Find matching Dyte participant by custom_participant_id = student.id
//                Map<String, Object> match = participants.stream()
//                        .filter(p -> String.valueOf(p.get("custom_participant_id"))
//                                .equals(String.valueOf(enrollment.getStudent().getId()))
//                                && "group_call_participant".equals(p.get("role")))
//                        .findFirst()
//                        .orElse(null);
//
//                MeetingAttendance record = new MeetingAttendance();
//                record.setSessionId(sessionId);
//                record.setMeetingId(meetingId);
//                record.setIntakeId(intakeId);
//                record.setBatchId(batchId);
//                record.setStudentId(enrollment.getStudent().getId());
//                record.setStudentName(enrollment.getName());
//                record.setSavedAt(LocalDateTime.now());
//
//                if (match != null) {
//                    record.setStatus("Present");
//                    Object duration = match.get("duration");
//                    if (duration != null) {
//                        record.setDurationMinutes(Double.parseDouble(duration.toString()) / 60);
//                    }
//                    String joinedAt = (String) match.get("joined_at");
//                    String leftAt = (String) match.get("left_at");
//                    if (joinedAt != null) {
//                        record.setJoinedAt(LocalDateTime.parse(joinedAt,
//                                DateTimeFormatter.ISO_DATE_TIME));
//                    }
//                    if (leftAt != null) {
//                        record.setLeftAt(LocalDateTime.parse(leftAt,
//                                DateTimeFormatter.ISO_DATE_TIME));
//                    }
//                } else {
//                    record.setStatus("Absent");
//                }
//
//                return record;
//            }).collect(Collectors.toList());
//
//            meetingAttendanceRepository.saveAll(records);
//            System.out.println("Auto-saved attendance for session: " + sessionId);
//            return ResponseEntity.ok("Attendance auto-saved for session: " + sessionId);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(500).body("Webhook error: " + e.getMessage());
//        }
//    }

    @PostMapping("/webhook/session-ended")
    public ResponseEntity<?> handleDyteWebhook(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "dyte-webhook-secret", required = false) String secret) {

        System.out.println("=== WEBHOOK HIT === Event: " + payload.get("event"));
        System.out.println("Full payload: " + payload);

        try {
            String event = (String) payload.get("event");

            if (!"meeting.ended".equals(event)) {
                return ResponseEntity.ok("Event ignored: " + event);
            }

            // ── Extract meetingId AND sessionId directly from webhook payload ──
            Map<String, Object> meeting = (Map<String, Object>) payload.get("meeting");
            String meetingId = meeting != null ? (String) meeting.get("id") : null;
            String sessionId = meeting != null ? (String) meeting.get("sessionId") : null;

            System.out.println("meetingId: " + meetingId);
            System.out.println("sessionId: " + sessionId);

            if (meetingId == null || sessionId == null) {
                return ResponseEntity.badRequest().body("meetingId or sessionId missing in webhook.");
            }

            // ── Prevent duplicate saves ──────────────────────────────────────────
            if (meetingAttendanceRepository.existsBySessionId(sessionId)) {
                return ResponseEntity.ok("Attendance already saved for session: " + sessionId);
            }

            // ── Call Dyte to get participants for this sessionId ─────────────────
            String orgId = "c695814c-7c71-4615-a9f5-617c45cb55f8";
            String apiKey = "3e791128537845f8c8f2";
            String authHeader= "Basic YzY5NTgxNGMtN2M3MS00NjE1LWE5ZjUtNjE3YzQ1Y2I1NWY4OjNlNzkxMTI4NTM3ODQ1ZjhjOGYy";
//            String authHeader = "Basic " + Base64.getEncoder()
//                    .encodeToString((orgId + ":" + apiKey).getBytes());

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authHeader);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // ── Use sessionId directly — no need to query sessions list ──────────
            ResponseEntity<Map> participantsResponse = restTemplate.exchange(
                    "https://api.dyte.io/v2/sessions/" + sessionId + "/participants",
                    HttpMethod.GET, entity, Map.class);

            System.out.println("Participants response: " + participantsResponse.getBody());

            Map<String, Object> participantsData = (Map<String, Object>) participantsResponse.getBody().get("data");
            List<Map<String, Object>> participants = (List<Map<String, Object>>) participantsData.get("participants");

            System.out.println("Total participants from Dyte: " + (participants != null ? participants.size() : 0));

            // ── Find enrolled students by meetingId via batch onlineclasslink ─────
            List<RegistrationAdvance> enrollments = registrationAdvanceRepository
                    .findActiveByMeetingId("%" + meetingId + "%");

            System.out.println("Enrolled students found: " + enrollments.size());

            if (enrollments.isEmpty()) {
                return ResponseEntity.ok("No enrolled students found for meetingId: " + meetingId);
            }

            Long batchId = enrollments.get(0).getBatch().getId();
            String intakeId = enrollments.get(0).getIntakeId();

            // ── Save attendance for every enrolled student ────────────────────────
            List<MeetingAttendance> records = enrollments.stream().map(enrollment -> {

                Map<String, Object> match = null;
                if (participants != null) {
                    match = participants.stream()
                            .filter(p ->
                                    String.valueOf(p.get("custom_participant_id"))
                                            .equals(String.valueOf(enrollment.getStudent().getId()))
                                            && "group_call_participant".equals(p.get("role"))
                            )
                            .findFirst()
                            .orElse(null);
                }

                MeetingAttendance record = new MeetingAttendance();
                record.setSessionId(sessionId);
                record.setMeetingId(meetingId);
                record.setIntakeId(intakeId);
                record.setBatchId(batchId);
                record.setStudentId(enrollment.getStudent().getId());
                record.setStudentName(enrollment.getName());
                record.setSavedAt(LocalDateTime.now());

                if (match != null) {
                    record.setStatus("Present");

                    Object duration = match.get("duration");
                    if (duration != null) {
                        record.setDurationMinutes(Double.parseDouble(duration.toString()) / 60);
                    }

                    String joinedAt = (String) match.get("joined_at");
                    String leftAt = (String) match.get("left_at");

                    if (joinedAt != null) {
                        record.setJoinedAt(LocalDateTime.parse(joinedAt,
                                DateTimeFormatter.ISO_DATE_TIME));
                    }
                    if (leftAt != null) {
                        record.setLeftAt(LocalDateTime.parse(leftAt,
                                DateTimeFormatter.ISO_DATE_TIME));
                    }
                } else {
                    record.setStatus("Absent");
                }


                // new 5 minutes

//                if (match != null) {
//
//                    double durationMinutes = 0;
//
//                    Object duration = match.get("duration");
//                    if (duration != null) {
//                        durationMinutes = Double.parseDouble(duration.toString()) / 60;
//                    }
//
//                    record.setDurationMinutes(durationMinutes);
//
//                    if (durationMinutes >= 5) {
//                        record.setStatus("Present");
//                    } else {
//                        record.setStatus("Absent"); // or "Short Attendance"
//                    }
//
//                } else {
//                    record.setStatus("Absent");
//                }

               // percentage

//                if (match != null) {
//
//                    double durationMinutes = 0;
//
//                    Object duration = match.get("duration");
//                    if (duration != null) {
//                        durationMinutes = Double.parseDouble(duration.toString()) / 60;
//                    }
//
//                    record.setDurationMinutes(durationMinutes);
//
//                    // 🔥 DEFINE SESSION DURATION (for now static)
//                    double sessionDuration = 60; // minutes (change later dynamically)
//
//                    double percentage = 0;
//                    if (sessionDuration > 0) {
//                        percentage = (durationMinutes / sessionDuration) * 100;
//                    }
//
//                    // 🔥 FINAL STATUS LOGIC
//                    if (percentage >= 75) {
//                        record.setStatus("Present");
//                    } else if (percentage >= 30) {
//                        record.setStatus("Partial");
//                    } else {
//                        record.setStatus("Absent");
//                    }
//
//                } else {
//                    record.setStatus("Absent");
//                }

                return record;

            }).collect(Collectors.toList());

            meetingAttendanceRepository.saveAll(records);

            System.out.println("✅ Attendance saved for " + records.size() + " students. Session: " + sessionId);
            return ResponseEntity.ok("Attendance saved for session: " + sessionId);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Webhook error: " + e.getMessage());
        }
    }

    @GetMapping("/meeting-attendance/{batchId}")
    public ResponseEntity<List<MeetingAttendance>> getAttendanceByBatch(
            @PathVariable Long batchId) {
        return ResponseEntity.ok(
                meetingAttendanceRepository.findByBatchId(batchId)
        );
    }

    @GetMapping("/meeting-attendance/{batchId}/session/{sessionId}")
    public ResponseEntity<List<MeetingAttendance>> getAttendanceBySession(
            @PathVariable Long batchId,
            @PathVariable String sessionId) {
        return ResponseEntity.ok(
                meetingAttendanceRepository.findByBatchIdAndSessionId(batchId, sessionId)
        );
    }
}
