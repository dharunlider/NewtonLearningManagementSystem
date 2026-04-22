package org.kreyzon.stripe.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.SessionCollection;
import com.stripe.param.checkout.SessionListParams;
import lombok.extern.slf4j.Slf4j;
import org.kreyzon.stripe.dto.*;
import org.kreyzon.stripe.utils.Constant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Stripe API calls.
 *
 * @author Lorenzo Orlando
 */
@Service
@Slf4j
public class StripeService {

    @Value("${stripe.secretKey}")
    private String secretKey;

    public List<SessionDto> getUnpaidSessions() {
        return getSessionsByPaymentStatus(false);
    }

    /**
     * Creates a new payment.
     *
     * @param createPaymentRequest Payment request object
     * @return Payment response object
     */
    public StripeResponse createPayment(CreatePaymentRequest createPaymentRequest) {
        Stripe.apiKey = secretKey;

        // Create a PaymentIntent with the order amount and currency
        SessionCreateParams.LineItem.PriceData.ProductData productData =
                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                        .setName(createPaymentRequest.getName())
                        .build();

        // Create new line item with the above product data and associated price
        SessionCreateParams.LineItem.PriceData priceData =
                SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency(createPaymentRequest.getCurrency())
                        .setUnitAmount(createPaymentRequest.getAmount())
                        .setProductData(productData)
                        .build();

        // Create new line item with the above price data
        SessionCreateParams.LineItem lineItem =
                SessionCreateParams
                        .LineItem.builder()
                        .setQuantity(createPaymentRequest.getQuantity())
                        .setPriceData(priceData)
                        .build();

        // Create new session with the line items
        SessionCreateParams params =
                SessionCreateParams.builder()
                        .setMode(SessionCreateParams.Mode.PAYMENT)
                        .setSuccessUrl(createPaymentRequest.getSuccessUrl())
                        .setCancelUrl(createPaymentRequest.getCancelUrl())
                        .addLineItem(lineItem)
                        // Set the name metadata here
                        .putMetadata("name", createPaymentRequest.getName())
                        .build();

        // Create new session
        Session session;
        try {
            session = Session.create(params);
        } catch (StripeException e) {
            e.printStackTrace();
            return StripeResponse.builder()
                    .status(Constant.FAILURE)
                    .message("Payment session creation failed")
                    .httpStatus(400)
                    .data(null)
                    .build();
        }

        CreatePaymentResponse responseData = CreatePaymentResponse
                .builder()
                .sessionId(session.getId())
                .sessionUrl(session.getUrl())
                .build();

        return StripeResponse.builder()
                .status(Constant.SUCCESS)
                .message("Payment session created successfully")
                .httpStatus(200)
                .data(responseData)
                .build();
    }

    public StripeResponse capturePayment(String sessionId) {
        Stripe.apiKey = secretKey;

        try {
            // Retrieve the Stripe session
            Session session = Session.retrieve(sessionId);
            String status = session.getStatus();

            if (status.equalsIgnoreCase(Constant.STRIPE_SESSION_STATUS_SUCCESS)) {
                // Handle logic for successful payment capture
                log.info("Payment successfully captured.");
            }

            // Retrieve the name from the session metadata
            String name = session.getMetadata().get("name");

            // Build the response
            CapturePaymentResponse responseData = CapturePaymentResponse
                    .builder()
                    .sessionId(sessionId)
                    .sessionStatus(status)
                    .name(name)
                    .paymentStatus(session.getPaymentStatus())
                    .build();

            // Return success response
            return StripeResponse
                    .builder()
                    .status(Constant.SUCCESS)
                    .message("Payment successfully captured.")
                    .httpStatus(200)
                    .data(responseData)
                    .build();
        } catch (StripeException e) {
            // Handle capture failure due to StripeException
            e.printStackTrace();
            return StripeResponse
                    .builder()
                    .status(Constant.FAILURE)
                    .message("Payment capture failed due to a server error.")
                    .httpStatus(500)
                    .data(null)
                    .build();
        } catch (Exception ex) {
            // Handle other exceptions
            ex.printStackTrace();
            return StripeResponse
                    .builder()
                    .status(Constant.FAILURE)
                    .message("Payment capture failed due to an unexpected error.")
                    .httpStatus(500)
                    .data(null)
                    .build();
        }
    }

    public List<SessionDto> listSessions(int limit) {
        Stripe.apiKey = secretKey;

        try {
            SessionListParams params = SessionListParams.builder().setLimit((long) limit).build();
            SessionCollection sessions = Session.list(params);

            // Map Session objects to SessionDto objects
            return sessions.getData().stream()
                    .map(this::mapToSessionDto)
                    .collect(Collectors.toList());
        } catch (StripeException e) {
            // Handle StripeException
            e.printStackTrace();
            // Return empty list or throw custom exception as needed
            return Collections.emptyList();
        }
    }

    private SessionDto mapToSessionDto(Session session) {
        // Map Session object to SessionDto
        return SessionDto.builder()
                .sessionId(session.getId())
                .paid(session.getPaymentStatus()) // Assuming paymentStatus is "paid" when paid
                .amount(session.getAmountTotal()) // Assuming amountTotal is the total amount of the session
                .name(session.getMetadata().get("name")) // Assuming name is stored in metadata
                // Map other fields as needed
                .build();
    }

    public List<SessionDto> getAllPaidSessions() {
        return getSessionsByPaymentStatus(true);
    }

    public List<SessionDto> getAllUnpaidSessions() {
        return getSessionsByPaymentStatus(false);
    }

    private List<SessionDto> getSessionsByPaymentStatus(boolean paid) {
        Stripe.apiKey = secretKey;

        List<SessionDto> sessions = new ArrayList<>();
        String startingAfter = null;

        try {
            do {
                SessionListParams params = SessionListParams.builder()
                        .setStartingAfter(startingAfter)
                        .build();

                SessionCollection sessionCollection = Session.list(params);

                for (Session session : sessionCollection.getData()) {
                    if (session.getPaymentStatus().equals(paid ? "paid" : "unpaid")) {
                        sessions.add(mapToSessionDto(session));
                    }
                }

                startingAfter = sessionCollection.getData().isEmpty() ? null : sessionCollection.getData().get(sessionCollection.getData().size() - 1).getId();
            } while (startingAfter != null);
        } catch (StripeException e) {
            e.printStackTrace();
            // Handle StripeException
            // You can return an empty list or throw a custom exception as needed
        }

        return sessions;
    }

    public List<SessionDto> listAllSessions() {
        Stripe.apiKey = secretKey;

        List<SessionDto> allSessions = new ArrayList<>();
        String startingAfter = null;

        try {
            do {
                SessionListParams params = SessionListParams.builder()
                        .setStartingAfter(startingAfter)
                        .build();

                SessionCollection sessions = Session.list(params);

                for (Session session : sessions.getData()) {
                    allSessions.add(mapToSessionDto(session));
                }

                startingAfter = sessions.getData().isEmpty() ? null : sessions.getData().get(sessions.getData().size() - 1).getId();
            } while (startingAfter != null);

            return allSessions;
        } catch (StripeException e) {
            e.printStackTrace();
            // Handle StripeException
            // You can return an empty list or throw a custom exception as needed
            return Collections.emptyList();
        }
    }
}
