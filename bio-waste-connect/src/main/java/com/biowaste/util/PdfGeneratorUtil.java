package com.biowaste.util;

import com.biowaste.model.entity.PickupRequest;
import com.biowaste.model.entity.User;
import com.biowaste.model.entity.Vendor;
import com.biowaste.model.entity.VendorSubscription;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates branded, industry-standard PDF documents for the BioWaste Connect platform.
 * All documents share a common professional header band, section styling and footer so
 * the look stays consistent across reports, request slips, user/vendor profiles and
 * subscription invoices.
 */
@Component
public class PdfGeneratorUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    // Brand palette
    private static final Color BRAND = new DeviceRgb(13, 148, 136);       // teal-600
    private static final Color BRAND_DARK = new DeviceRgb(15, 118, 110);  // teal-700
    private static final Color INK = new DeviceRgb(30, 41, 59);           // slate-800
    private static final Color MUTED = new DeviceRgb(100, 116, 139);      // slate-500
    private static final Color LIGHT = new DeviceRgb(241, 245, 249);      // slate-100
    private static final Color WHITE = new DeviceRgb(255, 255, 255);
    private static final Color ROW_ALT = new DeviceRgb(248, 250, 252);    // slate-50

    // ----------------------------------------------------------------------------------
    // Public document builders
    // ----------------------------------------------------------------------------------

    public byte[] generateUserReport(PickupRequest request, String reportNumber) {
        return disposalReport(request, reportNumber, "Disposal Certificate", false);
    }

    public byte[] generateVendorReport(PickupRequest request, String reportNumber) {
        return disposalReport(request, reportNumber, "Disposal Report — Vendor Copy", true);
    }

    /** Detailed slip describing a single pickup request (used by download buttons). */
    public byte[] generateRequestDetails(PickupRequest r) {
        return build("Pickup Request Details", "REQ-" + r.getRequestId(), (doc) -> {
            sectionTitle(doc, "Request Summary");
            Table t = kvTable();
            kv(t, "Request ID", r.getRequestId());
            kv(t, "Status", pretty(r.getStatus() != null ? r.getStatus().name() : "—"));
            kv(t, "Created", r.getCreatedAt() != null ? r.getCreatedAt().format(FMT) : "—");
            kv(t, "Pickup Date", r.getPickupDate() != null ? r.getPickupDate().toString() : "—");
            kv(t, "Pickup Time", r.getPickupTime() != null ? r.getPickupTime().toString() : "—");
            kv(t, "Payment Status", r.getPaymentStatus() != null ? r.getPaymentStatus().name() : "—");
            doc.add(t);

            sectionTitle(doc, "Parties");
            Table p = kvTable();
            kv(p, "Generator", r.getUser() != null ? r.getUser().getName() : "—");
            kv(p, "Generator Contact", r.getUser() != null ? r.getUser().getMobile() : "—");
            kv(p, "Vendor", r.getVendor() != null ? r.getVendor().getName() : "—");
            kv(p, "Vendor Contact", r.getVendor() != null ? r.getVendor().getContact() : "—");
            kv(p, "Pickup Location", r.getPickupLocation());
            doc.add(p);

            sectionTitle(doc, "Waste Details");
            Table w = kvTable();
            kv(w, "Category", r.getCategory() != null ? r.getCategory().getName() : "—");
            if (r.getSubCategory() != null) kv(w, "Sub-Category", r.getSubCategory());
            kv(w, "Quantity", r.getQuantity() + " " + (r.getUnit() != null ? r.getUnit().name() : ""));
            kv(w, "Hazardous", (r.getHazardous() != null && r.getHazardous()) ? "Yes" : "No");
            if (r.getSpecialInstructions() != null) kv(w, "Special Instructions", r.getSpecialInstructions());
            doc.add(w);

            financialSummary(doc, r, false);
        });
    }

    public byte[] generateUserProfilePdf(User u) {
        return build("User Profile", "USR-" + u.getId(), (doc) -> {
            sectionTitle(doc, "Account");
            Table t = kvTable();
            kv(t, "Name", u.getName());
            kv(t, "Email", u.getEmail());
            kv(t, "Mobile", u.getMobile());
            kv(t, "Company", u.getCompany());
            kv(t, "Status", u.isActive() ? "Active" : "Suspended");
            kv(t, "Joined", u.getCreatedAt() != null ? u.getCreatedAt().format(DATE_FMT) : "—");
            doc.add(t);

            sectionTitle(doc, "Location");
            Table l = kvTable();
            kv(l, "State", u.getState() != null ? u.getState().getName() : "—");
            kv(l, "District", u.getDistrict() != null ? u.getDistrict().getName() : "—");
            kv(l, "City", u.getCity() != null ? u.getCity().getName() : "—");
            kv(l, "Pincode", u.getPincode());
            doc.add(l);
        });
    }

    public byte[] generateVendorProfilePdf(Vendor v) {
        return build("Vendor Profile", "VEN-" + v.getId(), (doc) -> {
            sectionTitle(doc, "Account");
            Table t = kvTable();
            kv(t, "Name", v.getName());
            kv(t, "Email", v.getEmail());
            kv(t, "Contact", v.getContact());
            kv(t, "Company", v.getCompany());
            kv(t, "Status", v.isActive() ? "Active" : "Suspended");
            kv(t, "Joined", v.getCreatedAt() != null ? v.getCreatedAt().format(DATE_FMT) : "—");
            doc.add(t);

            sectionTitle(doc, "Subscription & Performance");
            Table s = kvTable();
            kv(s, "Subscription", v.getSubscriptionStatus() != null ? v.getSubscriptionStatus().name() : "—");
            kv(s, "Valid Until", v.getSubscriptionExpiry() != null ? v.getSubscriptionExpiry().format(DATE_FMT) : "—");
            kv(s, "Rating", v.getRating() != null ? v.getRating().toString() : "0.0");
            kv(s, "Completed Pickups", v.getCompletedPickups() != null ? v.getCompletedPickups().toString() : "0");
            kv(s, "Service Area", v.getServiceArea());
            doc.add(s);

            sectionTitle(doc, "Location");
            Table l = kvTable();
            kv(l, "State", v.getState() != null ? v.getState().getName() : "—");
            kv(l, "District", v.getDistrict() != null ? v.getDistrict().getName() : "—");
            kv(l, "City", v.getCity() != null ? v.getCity().getName() : "—");
            kv(l, "Pincode", v.getPincode());
            doc.add(l);
        });
    }

    public byte[] generateSubscriptionPdf(VendorSubscription sub, String planName) {
        return build("Subscription Invoice", "SUB-" + sub.getId(), (doc) -> {
            sectionTitle(doc, "Subscription");
            Table t = kvTable();
            kv(t, "Vendor", sub.getVendor() != null ? sub.getVendor().getName() : "—");
            kv(t, "Plan", planName != null ? planName : "Professional");
            kv(t, "Status", sub.getStatus() != null ? sub.getStatus().name() : "—");
            kv(t, "Amount", "Rs. " + (sub.getAmount() != null ? sub.getAmount() : BigDecimal.ZERO));
            kv(t, "Submitted", sub.getCreatedAt() != null ? sub.getCreatedAt().format(FMT) : "—");
            kv(t, "Valid From", sub.getValidFrom() != null ? sub.getValidFrom().format(DATE_FMT) : "—");
            kv(t, "Valid Until", sub.getValidUntil() != null ? sub.getValidUntil().format(DATE_FMT) : "—");
            doc.add(t);
        });
    }

    // ----------------------------------------------------------------------------------
    // Shared report body
    // ----------------------------------------------------------------------------------

    private byte[] disposalReport(PickupRequest request, String reportNumber, String subtitle, boolean vendorCopy) {
        return build(subtitle, reportNumber, (doc) -> {
            sectionTitle(doc, "Request Identification");
            Table id = kvTable();
            kv(id, "Request ID", request.getRequestId());
            kv(id, "Request Date", request.getCreatedAt() != null ? request.getCreatedAt().format(FMT) : "—");
            kv(id, "Pickup Date", request.getPickupDate() != null ? request.getPickupDate().toString() : "—");
            kv(id, "Status", pretty(request.getStatus().name()));
            doc.add(id);

            sectionTitle(doc, vendorCopy ? "Generator Details" : "User Details");
            Table u = kvTable();
            kv(u, "Name", request.getUser().getName());
            kv(u, "Contact", request.getUser().getMobile());
            kv(u, "Pickup Location", request.getPickupLocation());
            doc.add(u);

            sectionTitle(doc, "Vendor Details");
            Table v = kvTable();
            kv(v, "Name", request.getVendor() != null ? request.getVendor().getName() : "—");
            kv(v, "Contact", request.getVendor() != null ? request.getVendor().getContact() : "—");
            doc.add(v);

            sectionTitle(doc, "Waste Details");
            Table w = kvTable();
            kv(w, "Category", request.getCategory().getName());
            if (request.getSubCategory() != null) kv(w, "Sub-Category", request.getSubCategory());
            kv(w, "Quantity", request.getQuantity() + " " + request.getUnit());
            kv(w, "Hazardous", (request.getHazardous() != null && request.getHazardous()) ? "Yes" : "No");
            doc.add(w);

            sectionTitle(doc, "Disposal Details");
            Table d = kvTable();
            if (request.getDisposalFacility() != null) kv(d, "Facility", request.getDisposalFacility());
            if (request.getDisposalDate() != null) kv(d, "Disposal Date", request.getDisposalDate().toString());
            if (request.getDisposalMethod() != null) kv(d, "Method", request.getDisposalMethod());
            doc.add(d);

            if (request.getDisposalEvidencePath() != null) {
                try {
                    ImageData imageData = ImageDataFactory.create(request.getDisposalEvidencePath());
                    Image img = new Image(imageData);
                    img.setMaxWidth(260);
                    img.setMaxHeight(180);
                    img.setBorder(new SolidBorder(LIGHT, 1));
                    doc.add(new Paragraph("Disposal Evidence").setFontSize(9).setFontColor(MUTED).setMarginTop(6));
                    doc.add(img);
                } catch (Exception ignored) { }
            }

            financialSummary(doc, request, vendorCopy);

            if (!vendorCopy) {
                doc.add(new Paragraph("Sustainability Impact")
                        .setBold().setFontSize(11).setFontColor(BRAND_DARK).setMarginTop(14));
                doc.add(new Paragraph("This waste has been responsibly diverted from improper disposal, "
                        + "contributing to environmental sustainability and circular-economy goals.")
                        .setFontSize(9).setFontColor(MUTED));
            }
        });
    }

    private void financialSummary(Document doc, PickupRequest request, boolean vendorCopy) {
        sectionTitle(doc, "Financial Summary");
        BigDecimal vendorAmount = request.getVendorCost() != null ? request.getVendorCost() : BigDecimal.ZERO;
        BigDecimal platformFee = request.getPlatformFee() != null ? request.getPlatformFee() : BigDecimal.ZERO;
        BigDecimal total = request.getTotalAmount() != null ? request.getTotalAmount() : BigDecimal.ZERO;

        Table table = new Table(UnitValue.createPercentArray(new float[]{3, 2}));
        table.setWidth(UnitValue.createPercentValue(60));
        moneyRow(table, "Vendor Amount", "Rs. " + vendorAmount, false);
        moneyRow(table, "Platform Fee (5%)", "Rs. " + platformFee, false);
        if (vendorCopy) {
            moneyRow(table, "Net Settlement", "Rs. " + vendorAmount.subtract(platformFee), true);
        } else {
            moneyRow(table, "Total Paid", "Rs. " + total, true);
        }
        doc.add(table);
    }

    // ----------------------------------------------------------------------------------
    // Layout primitives
    // ----------------------------------------------------------------------------------

    private interface Body { void fill(Document doc); }

    private byte[] build(String subtitle, String docNumber, Body body) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfDocument pdf = new PdfDocument(new PdfWriter(baos));
        Document doc = new Document(pdf, PageSize.A4);
        doc.setMargins(36, 40, 48, 40);

        header(doc, subtitle, docNumber);
        body.fill(doc);
        footer(doc, docNumber);

        doc.close();
        return baos.toByteArray();
    }

    private void header(Document doc, String subtitle, String docNumber) {
        Table band = new Table(UnitValue.createPercentArray(new float[]{2, 1}));
        band.setWidth(UnitValue.createPercentValue(100));

        Cell left = new Cell()
                .add(new Paragraph("BioWaste Connect")
                        .setFontSize(20).setBold().setFontColor(WHITE).setMargin(0))
                .add(new Paragraph(subtitle)
                        .setFontSize(11).setFontColor(new DeviceRgb(204, 251, 241)).setMargin(0))
                .setBorder(Border.NO_BORDER)
                .setBackgroundColor(BRAND)
                .setPadding(14)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        Cell right = new Cell()
                .add(new Paragraph("Document #")
                        .setFontSize(8).setFontColor(new DeviceRgb(204, 251, 241)).setMargin(0)
                        .setTextAlignment(TextAlignment.RIGHT))
                .add(new Paragraph(docNumber)
                        .setFontSize(10).setBold().setFontColor(WHITE).setMargin(0)
                        .setTextAlignment(TextAlignment.RIGHT))
                .add(new Paragraph("Generated " + LocalDateTime.now().format(FMT))
                        .setFontSize(8).setFontColor(new DeviceRgb(204, 251, 241)).setMargin(0)
                        .setTextAlignment(TextAlignment.RIGHT))
                .setBorder(Border.NO_BORDER)
                .setBackgroundColor(BRAND)
                .setPadding(14)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        band.addCell(left);
        band.addCell(right);
        doc.add(band);
        doc.add(new Paragraph().setMarginBottom(6));
    }

    private void sectionTitle(Document doc, String title) {
        doc.add(new Paragraph(title.toUpperCase())
                .setFontSize(10).setBold().setFontColor(BRAND_DARK)
                .setMarginTop(14).setMarginBottom(2));
        LineSeparator sep = new LineSeparator(new SolidLine(0.6f));
        sep.setStrokeColor(LIGHT);
        sep.setMarginBottom(6);
        doc.add(sep);
    }

    private Table kvTable() {
        Table t = new Table(UnitValue.createPercentArray(new float[]{1, 2}));
        t.setWidth(UnitValue.createPercentValue(100));
        return t;
    }

    private void kv(Table t, String key, String value) {
        if (value == null || value.isBlank()) value = "—";
        t.addCell(new Cell()
                .add(new Paragraph(key).setFontSize(9).setFontColor(MUTED).setMargin(0))
                .setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(LIGHT, 0.5f))
                .setPadding(6));
        t.addCell(new Cell()
                .add(new Paragraph(value).setFontSize(9).setFontColor(INK).setMargin(0))
                .setBorder(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(LIGHT, 0.5f))
                .setPadding(6));
    }

    private void moneyRow(Table t, String label, String amount, boolean emphasize) {
        Color bg = emphasize ? LIGHT : WHITE;
        Paragraph pLabel = new Paragraph(label).setFontSize(9).setFontColor(emphasize ? INK : MUTED).setMargin(0);
        if (emphasize) {
            pLabel.setBold();
        }
        Cell l = new Cell().add(pLabel)
                .setBackgroundColor(bg).setBorder(new SolidBorder(LIGHT, 0.5f)).setPadding(6);

        Paragraph pAmount = new Paragraph(amount).setFontSize(9).setFontColor(INK).setMargin(0).setTextAlignment(TextAlignment.RIGHT);
        if (emphasize) {
            pAmount.setBold();
        }
        Cell r = new Cell().add(pAmount)
                .setBackgroundColor(bg).setBorder(new SolidBorder(LIGHT, 0.5f)).setPadding(6);
        t.addCell(l);
        t.addCell(r);
    }

    private void footer(Document doc, String docNumber) {
        doc.add(new Paragraph().setMarginTop(18));
        LineSeparator sep = new LineSeparator(new SolidLine(0.6f));
        sep.setStrokeColor(LIGHT);
        doc.add(sep);
        Paragraph foot = new Paragraph()
                .add(new Text("BioWaste Connect").setBold().setFontColor(BRAND_DARK))
                .add(new Text("  •  System-generated document  •  Ref: " + docNumber).setFontColor(MUTED))
                .setFontSize(8).setMarginTop(4)
                .setTextAlignment(TextAlignment.CENTER);
        doc.add(foot);
        doc.add(new Paragraph("Verify authenticity at biowasteconnect.com/verify")
                .setFontSize(8).setFontColor(MUTED).setTextAlignment(TextAlignment.CENTER));
    }

    private String pretty(String raw) {
        if (raw == null) return "—";
        String s = raw.replace('_', ' ').toLowerCase();
        StringBuilder sb = new StringBuilder();
        boolean cap = true;
        for (char c : s.toCharArray()) {
            if (cap && Character.isLetter(c)) { sb.append(Character.toUpperCase(c)); cap = false; }
            else sb.append(c);
            if (c == ' ') cap = true;
        }
        return sb.toString();
    }
}
