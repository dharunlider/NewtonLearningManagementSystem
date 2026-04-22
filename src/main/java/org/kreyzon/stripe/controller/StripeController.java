package org.kreyzon.stripe.controller;
import lombok.RequiredArgsConstructor;
import org.kreyzon.stripe.dto.CreatePaymentRequest;
import org.kreyzon.stripe.dto.CreatePaymentResponse;
import org.kreyzon.stripe.dto.SessionDto;
import org.kreyzon.stripe.dto.StripeResponse;
import org.kreyzon.stripe.service.StripeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stripe")
@RequiredArgsConstructor
public class StripeController {

    private final StripeService stripeService;

    @PostMapping("/create-payment")
    public ResponseEntity<StripeResponse> createPayment(@RequestBody CreatePaymentRequest createPaymentRequest) {
        StripeResponse stripeResponse = stripeService.createPayment(createPaymentRequest);

        // Set the name in the response if it's not already set
        if (stripeResponse.getData() != null && stripeResponse.getData() instanceof CreatePaymentResponse) {
            CreatePaymentResponse responseData = (CreatePaymentResponse) stripeResponse.getData();
            if (responseData.getName() == null) {
                responseData.setName(createPaymentRequest.getName());
            }
        }

        return ResponseEntity
                .status(stripeResponse.getHttpStatus())
                .body(stripeResponse);
    }

    @GetMapping("/capture-payment")
    public ResponseEntity<StripeResponse> capturePayment(@RequestParam String sessionId) {
        StripeResponse stripeResponse = stripeService.capturePayment(sessionId);
        return ResponseEntity
                .status(stripeResponse.getHttpStatus())
                .body(stripeResponse);
    }

    @GetMapping("/list-sessions")
    public ResponseEntity<List<SessionDto>> listAllSessions() {
        List<SessionDto> allSessions = stripeService.listAllSessions();
        return ResponseEntity.ok(allSessions);
    }

    @GetMapping("/paid-sessions")
    public ResponseEntity<List<SessionDto>> getAllPaidSessions() {
        List<SessionDto> paidSessions = stripeService.getAllPaidSessions();
        return ResponseEntity.ok(paidSessions);
    }

    @GetMapping("/unpaid-sessions")
    public ResponseEntity<List<SessionDto>> getAllUnpaidSessions() {
        List<SessionDto> unpaidSessions = stripeService.getAllUnpaidSessions();
        return ResponseEntity.ok(unpaidSessions);
    }
}