package com.dsa.payment.service;

import com.dsa.payment.entity.StudentPayment;
import com.dsa.payment.repository.StudentPaymentRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {

    // Default path requested by the user
    private static final String DEFAULT_AURO_EXCEL_PATH = "C:\\Users\\User\\Documents\\Auro.xlsx";

    private final StudentPaymentRepository studentPaymentRepository;
    private final TelegramService telegramService;

    public ExcelService(StudentPaymentRepository studentPaymentRepository, TelegramService telegramService) {
        this.studentPaymentRepository = studentPaymentRepository;
        this.telegramService = telegramService;
    }

    /**
     * Convenience method that reads payments from the default Auro Excel file.
     */
    public List<StudentPayment> readPaymentsFromDefaultExcel() {
        return readPaymentsFromExcel(DEFAULT_AURO_EXCEL_PATH);
    }

    public List<StudentPayment> readPaymentsFromExcel(String filePath) {
        // if caller passes null or empty, fall back to the default Auro path
        if (filePath == null || filePath.trim().isEmpty()) {
            filePath = DEFAULT_AURO_EXCEL_PATH;
        }
        List<StudentPayment> payments = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            // Simple header mapping by index for robustness if headers move.
            int paymentIdIdx = -1;
            int gatewayIdIdx = -1;
            int telegramUserIdx = -1;

            for (Cell cell : headerRow) {
                String header = cell.getStringCellValue().toLowerCase().trim();
                // normalize: remove spaces and underscores to match paymentId, payment_id, payment id etc.
                String normalized = header.replaceAll("[\\s_]+", "");

                if (normalized.contains("payment") && normalized.contains("id") && !normalized.contains("gateway")) {
                    paymentIdIdx = cell.getColumnIndex();
                } else if ((normalized.contains("gateway") && normalized.contains("id"))
                        || normalized.contains("pgatewayid") || normalized.contains("pgateway")) {
                    gatewayIdIdx = cell.getColumnIndex();
                } else if (normalized.contains("telegram")) {
                    telegramUserIdx = cell.getColumnIndex();
                }
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                StudentPayment payment = new StudentPayment();

                if (paymentIdIdx != -1) {
                    payment.setPaymentId(getCellValue(row.getCell(paymentIdIdx)));
                }
                if (gatewayIdIdx != -1) {
                    payment.setGatewayPaymentId(getCellValue(row.getCell(gatewayIdIdx)));
                }
                if (telegramUserIdx != -1) {
                    payment.setTelegramUsername(getCellValue(row.getCell(telegramUserIdx)));
                }

                // Do not set validation/telegram flags here — user requested these fields aren't needed.

                payments.add(payment);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to read Excel file: " + e.getMessage());
        }
        return payments;
    }

    /**
     * Read rows from an Excel file and persist them to the database. If a row's
     * paymentId equals gatewayPaymentId, attempt to add the telegram user to the bot.
     * Returns the list of saved entities.
     */
    @Transactional
    public List<StudentPayment> importPaymentsFromExcelToDb(String filePath) {
        List<StudentPayment> payments = readPaymentsFromExcel(filePath);
        List<StudentPayment> saved = new ArrayList<>();

        for (StudentPayment p : payments) {
            // normalize nulls
            String payId = p.getPaymentId() == null ? "" : p.getPaymentId().trim();
            String gwId = p.getGatewayPaymentId() == null ? "" : p.getGatewayPaymentId().trim();
            String telegram = p.getTelegramUsername() == null ? "" : p.getTelegramUsername().trim();

            // persist the row
            StudentPayment persisted = studentPaymentRepository.save(p);

            // If paymentId equals gatewayPaymentId, call telegram service
            if (!payId.isEmpty() && payId.equals(gwId) && !telegram.isEmpty()) {
                try {
                    telegramService.addUserToBot(telegram);
                } catch (Exception ex) {
                    // log and continue — do not fail the entire import because Telegram may be flaky
                    ex.printStackTrace();
                }
                // per user request, we don't update validation/telegram flags on the DB entity
            }

            saved.add(persisted);
        }

        return saved;
    }

    private String getCellValue(Cell cell) {
        if (cell == null)
            return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue()); // Assuming IDs might be numeric but treated
                                                                          // as string
            default:
                return "";
        }
    }
}
