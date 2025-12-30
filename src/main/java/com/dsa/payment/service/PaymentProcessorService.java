package com.dsa.payment.service;

import com.dsa.payment.entity.GatewayPayment;
import com.dsa.payment.entity.StudentPayment;
import com.dsa.payment.repository.GatewayPaymentRepository;
import com.dsa.payment.repository.StudentPaymentRepository;
import com.dsa.payment.service.dto.PaymentRequest;
import com.dsa.payment.service.dto.PaymentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentProcessorService {

    @Autowired
    private ExcelService excelService;

    @Autowired
    private StudentPaymentRepository repository;

    @Autowired
    private GatewayPaymentRepository gatewayPaymentRepository;

    @Autowired
    private TelegramService telegramService;

    @Value("${app.telegram.bot.link:}")
    private String telegramBotLink;

    @Transactional
    public String processPayments(String filePath) {
        // Use ExcelService to import and handle telegram additions
        List<StudentPayment> saved = excelService.importPaymentsFromExcelToDb(filePath);

        int processedCount = saved.size();
        int matches = 0;
        for (StudentPayment s : saved) {
            String p = s.getPaymentId();
            String g = s.getGatewayPaymentId();
            if (p != null && g != null && p.equals(g)) {
                matches++;
            }
        }

        return String.format("Imported %d rows; %d rows had matching paymentId and gatewayPaymentId (telegram attempts made).",
                processedCount, matches);
    }

    @Transactional
    public PaymentResponse processSinglePayment(PaymentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is null");
        }

        String paymentId = request.getPaymentId() == null ? "" : request.getPaymentId().trim();
        String telegram = request.getTelegramUsername() == null ? "" : request.getTelegramUsername().trim();

        StudentPayment p = new StudentPayment();
        p.setPaymentId(paymentId);
        p.setTelegramUsername(telegram);

        // set defaults
        p.setValidationStatus("PENDING");
        p.setAddedToTelegram(false);

        StudentPayment saved = repository.save(p);

        String deepLink = null;
        if (!paymentId.isEmpty()) {
            // If submitted paymentId exists in gateway payments, consider VALID
            boolean exists = gatewayPaymentRepository.findByGatewayPaymentId(paymentId).isPresent();
            if (exists && !telegram.isEmpty()) {
                saved.setValidationStatus("VALID");
                saved.setAddedToTelegram(false);
                saved.setTelegramAttemptedAt(Instant.now());
                saved = repository.save(saved);

                // async attempt
                telegramService.addUserToBotAsync(telegram);

                if (telegramBotLink != null && !telegramBotLink.isEmpty()) {
                    String payload = "id=" + saved.getId();
                    deepLink = telegramBotLink + "?start=" + java.net.URLEncoder.encode(payload, java.nio.charset.StandardCharsets.UTF_8);
                }

                return new PaymentResponse(saved.getId(), saved.getValidationStatus(), deepLink);
            } else {
                saved.setValidationStatus("INVALID_MATCH");
                saved.setAddedToTelegram(false);
                saved = repository.save(saved);
                return new PaymentResponse(saved.getId(), saved.getValidationStatus(), null);
            }
        } else {
            saved.setValidationStatus("INVALID_MATCH");
            saved = repository.save(saved);
            return new PaymentResponse(saved.getId(), saved.getValidationStatus(), null);
        }
    }
}
