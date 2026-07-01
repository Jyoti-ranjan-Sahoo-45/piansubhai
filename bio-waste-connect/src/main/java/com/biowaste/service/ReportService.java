package com.biowaste.service;

import com.biowaste.exception.BadRequestException;
import com.biowaste.model.entity.DisposalReport;
import com.biowaste.model.entity.PickupRequest;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.repository.DisposalReportRepository;
import com.biowaste.util.PdfGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DisposalReportRepository disposalReportRepository;
    private final RequestService requestService;
    private final PdfGeneratorUtil pdfGeneratorUtil;
    private final SubscriptionService subscriptionService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Transactional
    public byte[] generateUserReport(Long requestId) {
        PickupRequest request = requestService.getRequestEntity(requestId);

        if (request.getStatus() != RequestStatus.DISPOSED_OFF && request.getStatus() != RequestStatus.CLOSED) {
            throw new BadRequestException("Report available only for disposed requests");
        }

        String reportNumber = "DR-" + request.getRequestId() + "-U-" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        byte[] pdfBytes = pdfGeneratorUtil.generateUserReport(request, reportNumber);

        String reportPath = uploadDir + "/reports/" + reportNumber + ".pdf";
        savePdfToFile(pdfBytes, reportPath);

        if (!disposalReportRepository.existsByPickupRequestIdAndRole(requestId, "USER")) {
            DisposalReport report = DisposalReport.builder()
                    .pickupRequest(request)
                    .reportNumber(reportNumber)
                    .reportUrl(reportPath)
                    .role("USER")
                    .build();
            disposalReportRepository.save(report);
        }

        return pdfBytes;
    }

    @Transactional
    public byte[] generateVendorReport(Long requestId) {
        PickupRequest request = requestService.getRequestEntity(requestId);
        if (request.getVendor() != null && !subscriptionService.isSubscriptionActive(request.getVendor())) {
            throw new BadRequestException("Active subscription required to access reports");
        }

        if (request.getStatus() != RequestStatus.DISPOSED_OFF && request.getStatus() != RequestStatus.CLOSED) {
            throw new BadRequestException("Report available only for disposed requests");
        }

        String reportNumber = "DR-" + request.getRequestId() + "-V-" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        byte[] pdfBytes = pdfGeneratorUtil.generateVendorReport(request, reportNumber);

        String reportPath = uploadDir + "/reports/" + reportNumber + ".pdf";
        savePdfToFile(pdfBytes, reportPath);

        if (!disposalReportRepository.existsByPickupRequestIdAndRole(requestId, "VENDOR")) {
            DisposalReport report = DisposalReport.builder()
                    .pickupRequest(request)
                    .reportNumber(reportNumber)
                    .reportUrl(reportPath)
                    .role("VENDOR")
                    .build();
            disposalReportRepository.save(report);
        }

        return pdfBytes;
    }

    /** Lightweight request-details slip — available at any stage (not gated on disposal). */
    public byte[] generateRequestDetailsPdf(Long requestId) {
        PickupRequest request = requestService.getRequestEntity(requestId);
        return pdfGeneratorUtil.generateRequestDetails(request);
    }

    private void savePdfToFile(byte[] pdfBytes, String path) {
        try {
            File file = new File(path);
            file.getParentFile().mkdirs();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(pdfBytes);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to save PDF report", e);
        }
    }
}
