package com.biowaste.service;

import com.biowaste.model.dto.response.*;
import com.biowaste.model.entity.*;
import com.biowaste.model.enums.RequestStatus;
import com.biowaste.repository.PickupRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PickupRequestRepository pickupRequestRepository;
    private final UserService userService;
    private final VendorService vendorService;
    private final SubscriptionService subscriptionService;

    public UserKpiResponse getUserKpis(String email) {
        User user = userService.getUserByEmail(email);
        List<PickupRequest> requests = pickupRequestRepository.findByUserOrderByCreatedAtDesc(user);

        long total = requests.size();
        long active = requests.stream().filter(r -> r.getStatus() != RequestStatus.DRAFT
                && r.getStatus() != RequestStatus.REJECTED
                && r.getStatus() != RequestStatus.CLOSED).count();
        long completed = requests.stream().filter(r -> r.getStatus() == RequestStatus.CLOSED).count();
        double totalQuantity = requests.stream().filter(r -> r.getStatus() == RequestStatus.CLOSED)
                .mapToDouble(PickupRequest::getQuantity).sum();
        double totalSpent = requests.stream()
                .filter(r -> r.getTotalAmount() != null && r.getStatus() != RequestStatus.REJECTED && r.getStatus() != RequestStatus.DRAFT)
                .map(PickupRequest::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .doubleValue();
        long pendingQuotesCount = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.AWAITING_USER_APPROVAL).count();
        long pendingPaymentCount = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.AWAITING_PAYMENT).count();

        double avgHours = 0;
        List<PickupRequest> completedRequests = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.CONFIRMED
                        || r.getStatus() == RequestStatus.CLOSED)
                .collect(Collectors.toList());
        if (!completedRequests.isEmpty()) {
            avgHours = completedRequests.stream()
                    .mapToLong(r -> ChronoUnit.HOURS.between(r.getCreatedAt(), r.getUpdatedAt()))
                    .average().orElse(0);
        }

        return UserKpiResponse.builder()
                .totalRequests(total)
                .activeRequests(active)
                .completedRequests(completed)
                .totalQuantityDisposed(totalQuantity)
                .totalAmountSpent(totalSpent)
                .pendingPaymentRequests(pendingPaymentCount)
                .pendingQuotes(pendingQuotesCount)
                .avgTurnaroundHours(avgHours)
                .build();
    }

    public VendorKpiResponse getVendorKpis(String email) {
        Vendor vendor = vendorService.getVendorByEmail(email);
        if (!subscriptionService.isSubscriptionActive(vendor)) {
            throw new com.biowaste.exception.BadRequestException("Active subscription required. Please check subscription status.");
        }
        List<PickupRequest> requests = pickupRequestRepository.findByVendorOrderByCreatedAtDesc(vendor);

        long total = requests.size();
        long pending = requests.stream().filter(r -> r.getStatus() == RequestStatus.SUBMITTED || r.getStatus() == RequestStatus.VENDOR_REVIEW).count();
        long pendingPayment = requests.stream().filter(r -> r.getStatus() == RequestStatus.AWAITING_PAYMENT || r.getStatus() == RequestStatus.AWAITING_USER_APPROVAL).count();
        long inProgress = requests.stream().filter(r -> r.getStatus() == RequestStatus.ACCEPTED
                || r.getStatus() == RequestStatus.SCHEDULED
                || r.getStatus() == RequestStatus.PICKUP_IN_PROGRESS
                || r.getStatus() == RequestStatus.USER_CONFIRMATION_PENDING).count();
        long completed = requests.stream().filter(r -> r.getStatus() == RequestStatus.CLOSED).count();
        double earnings = requests.stream()
                .filter(r -> r.getVendorCost() != null && r.getStatus() == RequestStatus.CLOSED)
                .map(PickupRequest::getVendorCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .doubleValue();
        double totalQuantity = requests.stream()
                .mapToDouble(PickupRequest::getQuantity).sum();

        long accepted = requests.stream().filter(r -> r.getStatus() != RequestStatus.SUBMITTED
                && r.getStatus() != RequestStatus.VENDOR_REVIEW
                && r.getStatus() != RequestStatus.DRAFT
                && r.getStatus() != RequestStatus.REJECTED).count();
        double acceptanceRate = total > 0 ? (double) accepted / total * 100 : 0;

        double avgResponseHours = vendor.getAvgResponseTime();

        return VendorKpiResponse.builder()
                .totalRequestsReceived(total)
                .pendingRequests(pending)
                .pendingPaymentRequests(pendingPayment)
                .inProgressRequests(inProgress)
                .completedRequests(completed)
                .totalEarnings(earnings)
                .totalQuantityCollected(totalQuantity)
                .acceptanceRate(acceptanceRate)
                .avgResponseTimeHours(avgResponseHours)
                .build();
    }

    public UserAnalyticsResponse getUserAnalytics(String email) {
        User user = userService.getUserByEmail(email);
        List<PickupRequest> requests = pickupRequestRepository.findByUserOrderByCreatedAtDesc(user);

        Map<String, Double> wasteByCategory = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.CLOSED)
                .collect(Collectors.groupingBy(
                        r -> r.getCategory().getName(),
                        Collectors.summingDouble(PickupRequest::getQuantity)
                ));

        Map<String, Double> monthlyTrendMap = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.CLOSED)
                .collect(Collectors.groupingBy(
                        r -> String.format("%04d-%02d", r.getCreatedAt().getYear(), r.getCreatedAt().getMonthValue()),
                        Collectors.summingDouble(PickupRequest::getQuantity)
                ));
        List<ChartDataPoint> monthlyTrend = monthlyTrendMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new ChartDataPoint(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        Map<String, Double> spendTrendMap = requests.stream()
                .filter(r -> r.getTotalAmount() != null && r.getStatus() != RequestStatus.REJECTED && r.getStatus() != RequestStatus.DRAFT)
                .collect(Collectors.groupingBy(
                        r -> String.format("%04d-%02d", r.getCreatedAt().getYear(), r.getCreatedAt().getMonthValue()),
                        Collectors.summingDouble(r -> r.getTotalAmount().doubleValue())
                ));
        List<ChartDataPoint> spendTrend = spendTrendMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new ChartDataPoint(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        Map<String, Long> statusDistribution = requests.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getStatus().name(),
                        Collectors.counting()
                ));

        Map<String, Long> vendorUsage = requests.stream()
                .filter(r -> r.getVendor() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getVendor().getName(),
                        Collectors.counting()
                ));

        return UserAnalyticsResponse.builder()
                .wasteByCategory(wasteByCategory)
                .monthlyTrend(monthlyTrend)
                .spendTrend(spendTrend)
                .statusDistribution(statusDistribution)
                .vendorUsage(vendorUsage)
                .build();
    }

    public VendorAnalyticsResponse getVendorAnalytics(String email) {
        Vendor vendor = vendorService.getVendorByEmail(email);
        if (!subscriptionService.isSubscriptionActive(vendor)) {
            throw new com.biowaste.exception.BadRequestException("Active subscription required. Please check subscription status.");
        }
        List<PickupRequest> requests = pickupRequestRepository.findByVendorOrderByCreatedAtDesc(vendor);

        Map<String, Double> earningsTrendMap = requests.stream()
                .filter(r -> r.getVendorCost() != null && (r.getStatus() == RequestStatus.CONFIRMED || r.getStatus() == RequestStatus.CLOSED))
                .collect(Collectors.groupingBy(
                        r -> String.format("%04d-%02d", r.getCreatedAt().getYear(), r.getCreatedAt().getMonthValue()),
                        Collectors.summingDouble(r -> {
                            double cost = r.getVendorCost().doubleValue();
                            double fee = r.getPlatformFee() != null ? r.getPlatformFee().doubleValue() : cost * 0.05;
                            return cost - fee;
                        })
                ));
        List<ChartDataPoint> earningsTrend = earningsTrendMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new ChartDataPoint(e.getKey(), e.getValue()))
                .collect(Collectors.toList());

        Map<String, Long> requestsByCategory = requests.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCategory().getName(),
                        Collectors.counting()
                ));

        Map<String, Long> requestsByGeography = requests.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getUser().getDistrict().getName(),
                        Collectors.counting()
                ));

        long acceptedCount = requests.stream()
                .filter(r -> r.getStatus() != RequestStatus.SUBMITTED && r.getStatus() != RequestStatus.VENDOR_REVIEW && r.getStatus() != RequestStatus.DRAFT && r.getStatus() != RequestStatus.REJECTED)
                .count();
        long rejectedCount = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.REJECTED)
                .count();
        List<ChartDataPoint> acceptanceVsRejection = List.of(
                new ChartDataPoint("Accepted", (double) acceptedCount),
                new ChartDataPoint("Rejected", (double) rejectedCount)
        );

        Map<String, List<Double>> cycleTimeMap = requests.stream()
                .filter(r -> r.getStatus() == RequestStatus.CLOSED && r.getDisposalDate() != null)
                .collect(Collectors.groupingBy(
                        r -> String.format("%04d-%02d", r.getCreatedAt().getYear(), r.getCreatedAt().getMonthValue()),
                        Collectors.mapping(r -> {
                            if (r.getPickupDate() != null && r.getDisposalDate() != null) {
                                return (double) java.time.temporal.ChronoUnit.DAYS.between(r.getPickupDate(), r.getDisposalDate());
                            }
                            return 0.0;
                        }, Collectors.toList())
                ));
        List<ChartDataPoint> cycleTime = cycleTimeMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    double avgDays = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
                    return new ChartDataPoint(e.getKey(), avgDays);
                })
                .collect(Collectors.toList());

        Map<String, Double> quantityByCategory = requests.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCategory().getName(),
                        Collectors.summingDouble(PickupRequest::getQuantity)
                ));

        return VendorAnalyticsResponse.builder()
                .earningsTrend(earningsTrend)
                .requestsByCategory(requestsByCategory)
                .requestsByGeography(requestsByGeography)
                .acceptanceVsRejection(acceptanceVsRejection)
                .cycleTime(cycleTime)
                .quantityByCategory(quantityByCategory)
                .build();
    }
}
