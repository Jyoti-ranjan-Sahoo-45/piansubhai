package com.biowaste.config;

import com.biowaste.model.entity.*;
import com.biowaste.model.enums.*;
import com.biowaste.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final CityRepository cityRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final PickupRequestRepository pickupRequestRepository;
    private final PaymentRepository paymentRepository;
    private final DisposalReportRepository disposalReportRepository;
    private final RequestStatusHistoryRepository requestStatusHistoryRepository;
    private final RequestImageRepository requestImageRepository;
    private final AuditLogRepository auditLogRepository;
    private final VendorSubscriptionRepository vendorSubscriptionRepository;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("ALTER TABLE vendors ADD COLUMN service_area VARCHAR(255)");
            log.info("Successfully added service_area column to vendors table");
        } catch (Exception e) {
            log.info("service_area column may already exist: {}", e.getMessage());
        }

        // Seed categories and location data first
        seedWasteCategories();
        seedStateDistrictCity();

        // Seed/update demo users and assign location fields
        seedDemoUsers();
        
        // Seed audit logs
        seedAuditLogs();

        log.info("Database seeded successfully");
    }

    private void seedWasteCategories() {
        List<String> categories = Arrays.asList("Plastic", "Glass", "Paper", "Metal", "E-Waste", "Organic Waste", "Biomedical Waste", "Others");
        categories.forEach(name -> {
            if (wasteCategoryRepository.findByName(name).isEmpty()) {
                wasteCategoryRepository.save(WasteCategory.builder().name(name).build());
            }
        });
    }

    private void seedLocation(String stateName, String districtName, String cityName) {
        State state = stateRepository.findByName(stateName)
                .orElseGet(() -> stateRepository.save(State.builder().name(stateName).build()));
        District district = districtRepository.findByName(districtName)
                .orElseGet(() -> districtRepository.save(District.builder().state(state).name(districtName).build()));
        if (cityRepository.findByName(cityName).isEmpty()) {
            cityRepository.save(City.builder().district(district).name(cityName).build());
        }
    }

    private void seedStateDistrictCity() {
        // States & Capitals
        seedLocation("Andhra Pradesh", "Guntur", "Amaravati");
        seedLocation("Arunachal Pradesh", "Papum Pare", "Itanagar");
        seedLocation("Assam", "Kamrup Metropolitan", "Guwahati");
        seedLocation("Bihar", "Patna", "Patna");
        seedLocation("Chhattisgarh", "Raipur", "Raipur");
        seedLocation("Goa", "North Goa", "Panaji");
        seedLocation("Gujarat", "Gandhinagar", "Gandhinagar");
        seedLocation("Haryana", "Panchkula", "Panchkula");
        seedLocation("Himachal Pradesh", "Shimla", "Shimla");
        seedLocation("Jharkhand", "Ranchi", "Ranchi");
        seedLocation("Karnataka", "Bengaluru", "Bengaluru");
        seedLocation("Kerala", "Thiruvananthapuram", "Thiruvananthapuram");
        seedLocation("Madhya Pradesh", "Bhopal", "Bhopal");
        seedLocation("Maharashtra", "Mumbai", "Mumbai");
        seedLocation("Manipur", "Imphal East", "Imphal");
        seedLocation("Meghalaya", "East Khasi Hills", "Shillong");
        seedLocation("Mizoram", "Aizawl", "Aizawl");
        seedLocation("Nagaland", "Kohima", "Kohima");
        
        // Odisha (with multiple cities)
        seedLocation("Odisha", "Khordha", "Bhubaneswar");
        seedLocation("Odisha", "Khordha", "Jatni");
        seedLocation("Odisha", "Cuttack", "Cuttack City");
        
        seedLocation("Punjab", "Amritsar", "Amritsar");
        seedLocation("Rajasthan", "Jaipur", "Jaipur");
        seedLocation("Sikkim", "Gangtok", "Gangtok");
        seedLocation("Tamil Nadu", "Chennai", "Chennai");
        seedLocation("Telangana", "Hyderabad", "Hyderabad");
        seedLocation("Tripura", "West Tripura", "Agartala");
        seedLocation("Uttar Pradesh", "Lucknow", "Lucknow");
        seedLocation("Uttarakhand", "Dehradun", "Dehradun");
        seedLocation("West Bengal", "Kolkata", "Kolkata");

        // Union Territories
        seedLocation("Andaman and Nicobar Islands", "South Andaman", "Port Blair");
        seedLocation("Chandigarh", "Chandigarh", "Chandigarh");
        seedLocation("Dadra and Nagar Haveli and Daman and Diu", "Daman", "Daman");
        seedLocation("Delhi", "New Delhi", "New Delhi");
        seedLocation("Jammu and Kashmir", "Srinagar", "Srinagar");
        seedLocation("Ladakh", "Leh", "Leh");
        seedLocation("Lakshadweep", "Kavaratti", "Kavaratti");
        seedLocation("Puducherry", "Puducherry", "Puducherry");
    }

    private void seedDemoUsers() {
        State odisha = stateRepository.findByName("Odisha").orElse(null);
        District khordha = districtRepository.findByName("Khordha").orElse(null);
        City bhubaneswar = cityRepository.findByName("Bhubaneswar").orElse(null);

        State maharashtra = stateRepository.findByName("Maharashtra").orElse(null);
        District mumbaiDistrict = districtRepository.findByName("Mumbai").orElse(null);
        City mumbai = cityRepository.findByName("Mumbai").orElse(null);

        State karnataka = stateRepository.findByName("Karnataka").orElse(null);
        District bengaluruDistrict = districtRepository.findByName("Bengaluru").orElse(null);
        City bengaluru = cityRepository.findByName("Bengaluru").orElse(null);

        State tamilNadu = stateRepository.findByName("Tamil Nadu").orElse(null);
        District chennaiDistrict = districtRepository.findByName("Chennai").orElse(null);
        City chennai = cityRepository.findByName("Chennai").orElse(null);

        // Platform Admin
        User admin = userRepository.findByEmail("admin@biowaste.io").orElse(null);
        if (admin == null) {
            admin = User.builder()
                    .name("Platform Admin")
                    .mobile("0000000001")
                    .email("admin@biowaste.io")
                    .password(passwordEncoder.encode("admin123"))
                    .pincode("400001")
                    .active(true)
                    .state(maharashtra)
                    .district(mumbaiDistrict)
                    .city(mumbai)
                    .build();
        } else {
            admin.setName("Platform Admin");
            admin.setActive(true);
            admin.setState(maharashtra);
            admin.setDistrict(mumbaiDistrict);
            admin.setCity(mumbai);
        }
        userRepository.save(admin);
        log.info("Admin created/updated: admin@biowaste.io / admin123");

        // User 1: Apollo Hospital
        User user1 = userRepository.findByEmail("user@biowaste.io").orElse(null);
        if (user1 == null) {
            user1 = User.builder()
                    .name("Apollo Hospital")
                    .mobile("9111111111")
                    .email("user@biowaste.io")
                    .password(passwordEncoder.encode("user123"))
                    .pincode("400001")
                    .company("Apollo Hospital Pvt Ltd")
                    .active(true)
                    .state(maharashtra)
                    .district(mumbaiDistrict)
                    .city(mumbai)
                    .createdAt(LocalDateTime.of(2026, 2, 24, 10, 0))
                    .build();
        } else {
            user1.setName("Apollo Hospital");
            user1.setMobile("9111111111");
            user1.setCompany("Apollo Hospital Pvt Ltd");
            user1.setPincode("400001");
            user1.setActive(true);
            user1.setState(maharashtra);
            user1.setDistrict(mumbaiDistrict);
            user1.setCity(mumbai);
        }
        userRepository.save(user1);
        log.info("User 1 created/updated: user@biowaste.io / user123");

        // User 2: Genelabs Research
        User user2 = userRepository.findByEmail("labs@biowaste.io").orElse(null);
        if (user2 == null) {
            user2 = User.builder()
                    .name("Genelabs Research")
                    .mobile("9111111112")
                    .email("labs@biowaste.io")
                    .password(passwordEncoder.encode("user123"))
                    .pincode("560001")
                    .company("Genelabs Research Center")
                    .active(true)
                    .state(karnataka)
                    .district(bengaluruDistrict)
                    .city(bengaluru)
                    .createdAt(LocalDateTime.of(2026, 4, 5, 10, 0))
                    .build();
        } else {
            user2.setName("Genelabs Research");
            user2.setMobile("9111111112");
            user2.setCompany("Genelabs Research Center");
            user2.setPincode("560001");
            user2.setActive(true);
            user2.setState(karnataka);
            user2.setDistrict(bengaluruDistrict);
            user2.setCity(bengaluru);
        }
        userRepository.save(user2);
        log.info("User 2 created/updated: labs@biowaste.io / user123");

        // User 3: Acme Manufacturing
        User user3 = userRepository.findByEmail("acme@biowaste.io").orElse(null);
        if (user3 == null) {
            user3 = User.builder()
                    .name("Acme Manufacturing")
                    .mobile("9111111113")
                    .email("acme@biowaste.io")
                    .password(passwordEncoder.encode("user123"))
                    .pincode("600001")
                    .company("Acme Industries")
                    .active(true)
                    .state(tamilNadu)
                    .district(chennaiDistrict)
                    .city(chennai)
                    .createdAt(LocalDateTime.of(2026, 4, 25, 10, 0))
                    .build();
        } else {
            user3.setName("Acme Manufacturing");
            user3.setMobile("9111111113");
            user3.setCompany("Acme Industries");
            user3.setPincode("600001");
            user3.setActive(true);
            user3.setState(tamilNadu);
            user3.setDistrict(chennaiDistrict);
            user3.setCity(chennai);
        }
        userRepository.save(user3);
        log.info("User 3 created/updated: acme@biowaste.io / user123");

        // Vendor 1: EcoCycle Disposal
        Vendor vendor1 = vendorRepository.findByEmail("vendor@biowaste.io").orElse(null);
        if (vendor1 == null) {
            vendor1 = Vendor.builder()
                    .name("EcoCycle Disposal")
                    .contact("9222222221")
                    .email("vendor@biowaste.io")
                    .password(passwordEncoder.encode("vendor123"))
                    .pincode("400001")
                    .active(true)
                    .state(maharashtra)
                    .district(mumbaiDistrict)
                    .city(mumbai)
                    .createdAt(LocalDateTime.of(2026, 1, 10, 10, 0))
                    .build();
        } else {
            vendor1.setName("EcoCycle Disposal");
            vendor1.setContact("9222222221");
            vendor1.setActive(true);
            vendor1.setState(maharashtra);
            vendor1.setDistrict(mumbaiDistrict);
            vendor1.setCity(mumbai);
        }
        vendor1.setSubscriptionStatus(SubscriptionStatus.ACTIVE);
        vendor1.setSubscriptionExpiry(LocalDateTime.now().plusDays(59)); // Active (59d)
        vendor1.setAvgResponseTime(2.4);
        vendor1.setRating(4.8);
        vendor1.setCompletedPickups(142);
        vendor1.setServiceArea("Mumbai, Pune, Thane");

        WasteCategory biomedical = wasteCategoryRepository.findByName("Biomedical Waste").orElse(null);
        WasteCategory plastic = wasteCategoryRepository.findByName("Plastic").orElse(null);
        WasteCategory eWaste = wasteCategoryRepository.findByName("E-Waste").orElse(null);
        WasteCategory paper = wasteCategoryRepository.findByName("Paper").orElse(null);
        WasteCategory glass = wasteCategoryRepository.findByName("Glass").orElse(null);
        WasteCategory metal = wasteCategoryRepository.findByName("Metal").orElse(null);
        WasteCategory organic = wasteCategoryRepository.findByName("Organic Waste").orElse(null);

        if (biomedical != null && plastic != null && eWaste != null) {
            vendor1.setPreferredCategories(Set.of(biomedical, plastic, eWaste));
        }
        vendorRepository.save(vendor1);
        log.info("Vendor 1 created/updated: vendor@biowaste.io (Subscription: ACTIVE 59d)");

        // Vendor 2: GreenLoop Recyclers
        Vendor vendor2 = vendorRepository.findByEmail("greenloop@biowaste.io").orElse(null);
        if (vendor2 == null) {
            vendor2 = Vendor.builder()
                    .name("GreenLoop Recyclers")
                    .contact("9222222222")
                    .email("greenloop@biowaste.io")
                    .password(passwordEncoder.encode("vendor123"))
                    .pincode("560001")
                    .active(true)
                    .state(karnataka)
                    .district(bengaluruDistrict)
                    .city(bengaluru)
                    .createdAt(LocalDateTime.of(2026, 1, 15, 10, 0))
                    .build();
        } else {
            vendor2.setName("GreenLoop Recyclers");
            vendor2.setContact("9222222222");
            vendor2.setActive(true);
            vendor2.setState(karnataka);
            vendor2.setDistrict(bengaluruDistrict);
            vendor2.setCity(bengaluru);
        }
        vendor2.setSubscriptionStatus(SubscriptionStatus.ACTIVE);
        vendor2.setSubscriptionExpiry(LocalDateTime.now().plusDays(19)); // Expires in 19d
        vendor2.setAvgResponseTime(3.1);
        vendor2.setRating(4.5);
        vendor2.setCompletedPickups(98);
        vendor2.setServiceArea("Bengaluru, Mysore");

        if (plastic != null && paper != null && glass != null && metal != null) {
            vendor2.setPreferredCategories(Set.of(plastic, paper, glass, metal));
        }
        vendorRepository.save(vendor2);
        log.info("Vendor 2 created/updated: greenloop@biowaste.io (Subscription: ACTIVE 19d)");

        // Vendor 3: ZeroWaste India
        Vendor vendor3 = vendorRepository.findByEmail("zerowaste@biowaste.io").orElse(null);
        if (vendor3 == null) {
            vendor3 = Vendor.builder()
                    .name("ZeroWaste India")
                    .contact("9222222223")
                    .email("zerowaste@biowaste.io")
                    .password(passwordEncoder.encode("vendor123"))
                    .pincode("600001")
                    .active(true)
                    .state(tamilNadu)
                    .district(chennaiDistrict)
                    .city(chennai)
                    .createdAt(LocalDateTime.of(2026, 1, 20, 10, 0))
                    .build();
        } else {
            vendor3.setName("ZeroWaste India");
            vendor3.setContact("9222222223");
            vendor3.setActive(true);
            vendor3.setState(tamilNadu);
            vendor3.setDistrict(chennaiDistrict);
            vendor3.setCity(chennai);
        }
        vendor3.setSubscriptionStatus(SubscriptionStatus.ACTIVE);
        vendor3.setSubscriptionExpiry(LocalDateTime.now().plusDays(299)); // Active (299d)
        vendor3.setAvgResponseTime(1.8);
        vendor3.setRating(4.7);
        vendor3.setCompletedPickups(76);
        vendor3.setServiceArea("Chennai, Coimbatore");

        if (organic != null && paper != null && eWaste != null) {
            vendor3.setPreferredCategories(Set.of(organic, paper, eWaste));
        }
        vendorRepository.save(vendor3);
        log.info("Vendor 3 created/updated: zerowaste@biowaste.io (Subscription: ACTIVE 299d)");

        // Seed VendorSubscription records for demo vendors so the "All Subscriptions" tab works
        if (vendorSubscriptionRepository.count() == 0) {
            vendorSubscriptionRepository.save(VendorSubscription.builder()
                    .vendor(vendor1)
                    .amount(new BigDecimal("500"))
                    .planName("Professional")
                    .billingCycle("monthly")
                    .transactionRef("TXN-DEMO-V1")
                    .paymentScreenshot("uploads/demo_receipt_v1.png")
                    .status(SubscriptionStatus.ACTIVE)
                    .validFrom(LocalDateTime.now().minusDays(59))
                    .validUntil(LocalDateTime.now().plusDays(59))
                    .build());
            vendorSubscriptionRepository.save(VendorSubscription.builder()
                    .vendor(vendor2)
                    .amount(new BigDecimal("500"))
                    .planName("Starter")
                    .billingCycle("monthly")
                    .transactionRef("TXN-DEMO-V2")
                    .paymentScreenshot("uploads/demo_receipt_v2.png")
                    .status(SubscriptionStatus.ACTIVE)
                    .validFrom(LocalDateTime.now().minusDays(19))
                    .validUntil(LocalDateTime.now().plusDays(19))
                    .build());
            vendorSubscriptionRepository.save(VendorSubscription.builder()
                    .vendor(vendor3)
                    .amount(new BigDecimal("500"))
                    .planName("Enterprise")
                    .billingCycle("monthly")
                    .transactionRef("TXN-DEMO-V3")
                    .paymentScreenshot("uploads/demo_receipt_v3.png")
                    .status(SubscriptionStatus.ACTIVE)
                    .validFrom(LocalDateTime.now().minusDays(299))
                    .validUntil(LocalDateTime.now().plusDays(299))
                    .build());
            log.info("Demo VendorSubscription records created for all 3 vendors");
        }

        // Seed demo requests matching exact mockup details
        seedDemoPickupRequests(user1, user2, user3, vendor1, vendor2, vendor3);
    }

    private void seedDemoPickupRequests(User u1, User u2, User u3, Vendor v1, Vendor v2, Vendor v3) {
        log.info("Truncating request tables to clean state...");
        try {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
            jdbcTemplate.execute("TRUNCATE TABLE request_status_history");
            jdbcTemplate.execute("TRUNCATE TABLE request_images");
            jdbcTemplate.execute("TRUNCATE TABLE disposal_reports");
            jdbcTemplate.execute("TRUNCATE TABLE payments");
            jdbcTemplate.execute("TRUNCATE TABLE pickup_requests");
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
            log.info("Request tables truncated successfully");
        } catch (Exception e) {
            log.error("Failed to truncate tables using raw SQL: {}", e.getMessage());
        }

        WasteCategory biomedical = wasteCategoryRepository.findByName("Biomedical Waste").orElse(null);
        WasteCategory glass = wasteCategoryRepository.findByName("Glass").orElse(null);
        WasteCategory plastic = wasteCategoryRepository.findByName("Plastic").orElse(null);
        WasteCategory metal = wasteCategoryRepository.findByName("Metal").orElse(null);
        WasteCategory paper = wasteCategoryRepository.findByName("Paper").orElse(null);
        WasteCategory eWaste = wasteCategoryRepository.findByName("E-Waste").orElse(null);
        WasteCategory organic = wasteCategoryRepository.findByName("Organic Waste").orElse(null);

        // Seeding 12 requests.
        // Sum of PAID request amounts: 5250 + 5033 + 3096 + 5489 + 7962 + 3150 + 4410 + 3500 + 5500 + 3000 + 9500 + 3931 = 59,821.
        // Sum of PAID request platform fees: 250 + 240 + 147 + 261 + 379 + 150 + 210 + 167 + 262 + 143 + 452 + 188 = 2,849.

        // REQ-1001: Closed, Paid, May 30
        PickupRequest r1 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1001")
                .user(u1)
                .vendor(v1)
                .category(biomedical)
                .quantity(80.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 5, 30))
                .pickupTime(LocalTime.of(10, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("5000"))
                .platformFee(new BigDecimal("250"))
                .totalAmount(new BigDecimal("5250"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Incineration")
                .disposalFacility("EcoCycle Waste Treatment Hub")
                .disposalDate(LocalDate.of(2026, 6, 7))
                .createdAt(LocalDateTime.of(2026, 5, 30, 10, 0))
                .build());
        createDemoPaymentAndReport(r1, true); // Report YES

        // REQ-1002: Disposed Off, Paid, Jun 10
        PickupRequest r2 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1002")
                .user(u2)
                .vendor(v2)
                .category(plastic)
                .quantity(200.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Bengaluru, Karnataka")
                .pickupDate(LocalDate.of(2026, 6, 10))
                .pickupTime(LocalTime.of(14, 30))
                .status(RequestStatus.DISPOSED_OFF)
                .vendorCost(new BigDecimal("3000"))
                .platformFee(new BigDecimal("150"))
                .totalAmount(new BigDecimal("3150"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Recycling")
                .disposalFacility("GreenLoop Recyclers Facility")
                .disposalDate(LocalDate.of(2026, 6, 12))
                .createdAt(LocalDateTime.of(2026, 6, 10, 14, 30))
                .build());
        createDemoPaymentAndReport(r2, false); // Report NO

        // REQ-1003: Awaiting Payment, Unpaid, Jun 21
        PickupRequest r3 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1003")
                .user(u3)
                .vendor(v3)
                .category(eWaste)
                .quantity(35.0)
                .unit(WasteUnit.PIECES)
                .pickupLocation("Chennai, Tamil Nadu")
                .pickupDate(LocalDate.of(2026, 6, 21))
                .pickupTime(LocalTime.of(11, 0))
                .status(RequestStatus.AWAITING_PAYMENT)
                .vendorCost(new BigDecimal("3500"))
                .platformFee(new BigDecimal("175"))
                .totalAmount(new BigDecimal("3675"))
                .paymentStatus(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 6, 21, 11, 0))
                .build());
        createDemoPaymentAndReport(r3, false);

        // REQ-1004: Pickup In Progress, Paid, Jun 18
        PickupRequest r4 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1004")
                .user(u1)
                .vendor(v1)
                .category(biomedical)
                .quantity(60.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 6, 18))
                .pickupTime(LocalTime.of(11, 30))
                .status(RequestStatus.PICKUP_IN_PROGRESS)
                .vendorCost(new BigDecimal("4200"))
                .platformFee(new BigDecimal("210"))
                .totalAmount(new BigDecimal("4410"))
                .paymentStatus(PaymentStatus.PAID)
                .createdAt(LocalDateTime.of(2026, 6, 18, 11, 30))
                .build());
        createDemoPaymentAndReport(r4, false);

        // REQ-1005: Vendor Review, Unpaid, Jun 23
        PickupRequest r5 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1005")
                .user(u2)
                .vendor(v2)
                .category(paper)
                .quantity(150.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Bengaluru, Karnataka")
                .pickupDate(LocalDate.of(2026, 6, 23))
                .pickupTime(LocalTime.of(16, 0))
                .status(RequestStatus.VENDOR_REVIEW)
                .paymentStatus(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 6, 23, 16, 0))
                .build());
        createDemoPaymentAndReport(r5, false);

        // REQ-1006: Awaiting User Approval, Unpaid, Jun 22
        PickupRequest r6 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1006")
                .user(u1)
                .vendor(v1)
                .category(glass)
                .quantity(40.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 6, 22))
                .pickupTime(LocalTime.of(14, 0))
                .status(RequestStatus.AWAITING_USER_APPROVAL)
                .vendorCost(new BigDecimal("2000"))
                .platformFee(new BigDecimal("100"))
                .totalAmount(new BigDecimal("2100"))
                .paymentStatus(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 6, 22, 14, 0))
                .build());
        createDemoPaymentAndReport(r6, false);

        // REQ-1007: Submitted, Unpaid, Jun 23
        PickupRequest r7 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-1007")
                .user(u3)
                .category(organic)
                .quantity(500.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Chennai, Tamil Nadu")
                .pickupDate(LocalDate.of(2026, 6, 23))
                .pickupTime(LocalTime.of(10, 0))
                .status(RequestStatus.SUBMITTED)
                .paymentStatus(PaymentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 6, 23, 10, 0))
                .build());
        createDemoPaymentAndReport(r7, false);

        // REQ-9100: Closed, Paid, May 23
        PickupRequest r8 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9100")
                .user(u1)
                .vendor(v1)
                .category(plastic)
                .quantity(40.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 5, 23))
                .pickupTime(LocalTime.of(9, 30))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("4793"))
                .platformFee(new BigDecimal("240"))
                .totalAmount(new BigDecimal("5033"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Recycling")
                .disposalFacility("EcoCycle Plastic Shredders")
                .disposalDate(LocalDate.of(2026, 5, 28))
                .createdAt(LocalDateTime.of(2026, 5, 23, 9, 30))
                .build());
        createDemoPaymentAndReport(r8, true);

        // REQ-9103: Closed, Paid, Mar 9
        PickupRequest r9 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9103")
                .user(u1)
                .vendor(v1)
                .category(metal)
                .quantity(61.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 3, 9))
                .pickupTime(LocalTime.of(16, 15))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("2949"))
                .platformFee(new BigDecimal("147"))
                .totalAmount(new BigDecimal("3096"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Smelting & Re-rolling")
                .disposalFacility("Mumbai Metal Foundry")
                .disposalDate(LocalDate.of(2026, 3, 14))
                .createdAt(LocalDateTime.of(2026, 3, 9, 16, 15))
                .build());
        createDemoPaymentAndReport(r9, true);

        // REQ-9106: Closed, Paid, Jan 5, 2026
        PickupRequest r10 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9106")
                .user(u1)
                .vendor(v1)
                .category(biomedical)
                .quantity(85.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 1, 5))
                .pickupTime(LocalTime.of(10, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("5228"))
                .platformFee(new BigDecimal("261"))
                .totalAmount(new BigDecimal("5489"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Incineration")
                .disposalFacility("EcoCycle Waste Treatment Hub")
                .disposalDate(LocalDate.of(2026, 1, 10))
                .createdAt(LocalDateTime.of(2026, 1, 5, 10, 0))
                .build());
        createDemoPaymentAndReport(r10, true);

        // REQ-9109: Closed, Paid, Feb 10, 2026
        PickupRequest r11 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9109")
                .user(u1)
                .vendor(v1)
                .category(glass)
                .quantity(73.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 2, 10))
                .pickupTime(LocalTime.of(12, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("7583"))
                .platformFee(new BigDecimal("379"))
                .totalAmount(new BigDecimal("7962"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Crushing & Glassmaking")
                .disposalFacility("Mumbai Glass Recycling Plant")
                .disposalDate(LocalDate.of(2026, 2, 15))
                .createdAt(LocalDateTime.of(2026, 2, 10, 12, 0))
                .build());
        createDemoPaymentAndReport(r11, true);

        // REQ-9001: Closed, Paid, Jan 15 (Jan 2026)
        PickupRequest r12 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9001")
                .user(u2)
                .vendor(v2)
                .category(plastic)
                .quantity(35.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Bengaluru, Karnataka")
                .pickupDate(LocalDate.of(2026, 1, 15))
                .pickupTime(LocalTime.of(10, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("3333"))
                .platformFee(new BigDecimal("167"))
                .totalAmount(new BigDecimal("3500"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Shredding")
                .disposalFacility("GreenLoop Shredders")
                .disposalDate(LocalDate.of(2026, 1, 18))
                .createdAt(LocalDateTime.of(2026, 1, 15, 10, 0))
                .build());
        createDemoPaymentAndReport(r12, true);

        // REQ-9002: Closed, Paid, Feb 18 (Feb 2026)
        PickupRequest r13 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9002")
                .user(u3)
                .vendor(v3)
                .category(metal)
                .quantity(45.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Chennai, Tamil Nadu")
                .pickupDate(LocalDate.of(2026, 2, 18))
                .pickupTime(LocalTime.of(14, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("5238"))
                .platformFee(new BigDecimal("262"))
                .totalAmount(new BigDecimal("5500"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Smelting")
                .disposalFacility("Chennai Metal Recyclers")
                .disposalDate(LocalDate.of(2026, 2, 21))
                .createdAt(LocalDateTime.of(2026, 2, 18, 14, 0))
                .build());
        createDemoPaymentAndReport(r13, true);

        // REQ-9003: Closed, Paid, Mar 12 (Mar 2026)
        PickupRequest r14 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9003")
                .user(u1)
                .vendor(v1)
                .category(glass)
                .quantity(30.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 3, 12))
                .pickupTime(LocalTime.of(9, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("2857"))
                .platformFee(new BigDecimal("143"))
                .totalAmount(new BigDecimal("3000"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Crushing")
                .disposalFacility("Mumbai Glass Recycling Plant")
                .disposalDate(LocalDate.of(2026, 3, 15))
                .createdAt(LocalDateTime.of(2026, 3, 12, 9, 0))
                .build());
        createDemoPaymentAndReport(r14, false); // No report (stops at 14 total reports)

        // REQ-9004: Closed, Paid, Apr 20 (Apr 2026)
        PickupRequest r15 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9004")
                .user(u2)
                .vendor(v2)
                .category(glass)
                .quantity(95.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Bengaluru, Karnataka")
                .pickupDate(LocalDate.of(2026, 4, 20))
                .pickupTime(LocalTime.of(15, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("9048"))
                .platformFee(new BigDecimal("452"))
                .totalAmount(new BigDecimal("9500"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Melting")
                .disposalFacility("GreenLoop Glass Furnace")
                .disposalDate(LocalDate.of(2026, 4, 23))
                .createdAt(LocalDateTime.of(2026, 4, 20, 15, 0))
                .build());
        createDemoPaymentAndReport(r15, false);

        // REQ-9005: Closed, Paid, May 10 (May 2026)
        PickupRequest r16 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9005")
                .user(u1)
                .vendor(v1)
                .category(biomedical)
                .quantity(50.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Mumbai, Maharashtra")
                .pickupDate(LocalDate.of(2026, 5, 10))
                .pickupTime(LocalTime.of(11, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("3743"))
                .platformFee(new BigDecimal("188"))
                .totalAmount(new BigDecimal("3931"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Autoclaving")
                .disposalFacility("EcoCycle Waste Treatment Hub")
                .disposalDate(LocalDate.of(2026, 5, 13))
                .createdAt(LocalDateTime.of(2026, 5, 10, 11, 0))
                .build());
        createDemoPaymentAndReport(r16, false);

        // REQ-9006: Closed, Paid, Jun 2 (Jun 2026)
        PickupRequest r17 = pickupRequestRepository.save(PickupRequest.builder()
                .requestId("REQ-9006")
                .user(u2)
                .vendor(v2)
                .category(plastic)
                .quantity(100.0)
                .unit(WasteUnit.KILOGRAMS)
                .pickupLocation("Bengaluru, Karnataka")
                .pickupDate(LocalDate.of(2026, 6, 2))
                .pickupTime(LocalTime.of(10, 0))
                .status(RequestStatus.CLOSED)
                .vendorCost(new BigDecimal("4200"))
                .platformFee(new BigDecimal("360"))
                .totalAmount(new BigDecimal("4560"))
                .paymentStatus(PaymentStatus.PAID)
                .disposalMethod("Recycling")
                .disposalFacility("GreenLoop Recyclers Facility")
                .disposalDate(LocalDate.of(2026, 6, 5))
                .createdAt(LocalDateTime.of(2026, 6, 2, 10, 0))
                .build());
        createDemoPaymentAndReport(r17, false);
    }

    private void createDemoPaymentAndReport(PickupRequest request, boolean createReports) {
        requestStatusHistoryRepository.save(RequestStatusHistory.builder()
                .pickupRequest(request)
                .fromStatus(RequestStatus.SUBMITTED)
                .toStatus(request.getStatus())
                .changedBy("system")
                .changedByRole("SYSTEM")
                .remarks("System initialization")
                .createdAt(request.getCreatedAt())
                .build());

        if (request.getPaymentStatus() == PaymentStatus.PAID) {
            paymentRepository.save(Payment.builder()
                    .pickupRequest(request)
                    .vendorAmount(request.getVendorCost())
                    .platformFee(request.getPlatformFee())
                    .totalAmount(request.getTotalAmount())
                    .status(PaymentVerificationStatus.VERIFIED)
                    .verifiedAt(request.getCreatedAt().plusHours(2))
                    .createdAt(request.getCreatedAt().plusMinutes(30))
                    .build());
        }

        if (request.getStatus() == RequestStatus.CLOSED && createReports) {
            String timestamp = request.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            disposalReportRepository.save(DisposalReport.builder()
                    .pickupRequest(request)
                    .reportNumber("DR-" + request.getRequestId() + "-V-" + timestamp)
                    .reportUrl("uploads/reports/disposal_report_" + request.getRequestId() + ".pdf")
                    .role("VENDOR")
                    .createdAt(request.getCreatedAt().plusDays(2))
                    .build());

            disposalReportRepository.save(DisposalReport.builder()
                    .pickupRequest(request)
                    .reportNumber("DR-" + request.getRequestId() + "-U-" + timestamp)
                    .reportUrl("uploads/reports/disposal_report_" + request.getRequestId() + ".pdf")
                    .role("USER")
                    .createdAt(request.getCreatedAt().plusDays(2))
                    .build());
        }
    }

    private void seedAuditLogs() {
        auditLogRepository.deleteAll();

        // 25 Jun 2026, 03:45 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 15, 45, 0))
                .actor("Platform Admin")
                .action("Login")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 03:45 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 15, 45, 0))
                .actor("Apollo Hospital")
                .action("Logout")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 02:25 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 14, 25, 0))
                .actor("Apollo Hospital")
                .action("Login")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 02:25 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 14, 25, 0))
                .actor("Platform Admin")
                .action("Logout")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 03:02 am
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 3, 2, 0))
                .actor("Platform Admin")
                .action("Login")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 03:01 am
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 3, 1, 0))
                .actor("Apollo Hospital")
                .action("Logout")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 01:04 am
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 1, 4, 0))
                .actor("Apollo Hospital")
                .action("Login")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 25 Jun 2026, 01:04 am
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 25, 1, 4, 0))
                .actor("EcoCycle Disposal")
                .action("Logout")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 24 Jun 2026, 11:30 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 24, 23, 30, 0))
                .actor("EcoCycle Disposal")
                .action("Login")
                .entity("—")
                .createdAt(LocalDateTime.now())
                .build());

        // 24 Jun 2026, 06:15 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 24, 18, 15, 0))
                .actor("Platform Admin")
                .action("Verify Payment")
                .entity("REQ-1001")
                .createdAt(LocalDateTime.now())
                .build());

        // 24 Jun 2026, 04:20 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 24, 16, 20, 0))
                .actor("GreenLoop Recyclers")
                .action("Submit Quote")
                .entity("REQ-1002")
                .createdAt(LocalDateTime.now())
                .build());

        // 24 Jun 2026, 02:10 pm
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 24, 14, 10, 0))
                .actor("Genelabs Research")
                .action("Create Request")
                .entity("REQ-1002")
                .createdAt(LocalDateTime.now())
                .build());

        // 24 Jun 2026, 10:05 am
        auditLogRepository.save(AuditLog.builder()
                .time(LocalDateTime.of(2026, 6, 24, 10, 5, 0))
                .actor("ZeroWaste India")
                .action("Accept Request")
                .entity("REQ-1003")
                .createdAt(LocalDateTime.now())
                .build());
    }
}
