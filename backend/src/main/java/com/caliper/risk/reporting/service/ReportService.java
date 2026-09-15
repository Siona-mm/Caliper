package com.caliper.risk.reporting.service;

import com.caliper.risk.modelgovernance.repository.ModelSummaryRepository;
import com.caliper.risk.reporting.dto.CreateReportRequest;
import com.caliper.risk.reporting.dto.ReportSummaryResponse;
import com.caliper.risk.reporting.model.ReportFile;
import com.caliper.risk.reporting.repository.ReportRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReportService {
    private static final List<String> TYPES = List.of("portfolio_summary", "model_performance");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.US);
    private final ReportRepository repository;
    private final JdbcTemplate jdbcTemplate;
    private final ModelSummaryRepository modelRepository;

    public ReportService(ReportRepository repository, JdbcTemplate jdbcTemplate, ModelSummaryRepository modelRepository) {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
        this.modelRepository = modelRepository;
    }

    public List<ReportSummaryResponse> findAll() { return repository.findAll(); }

    public ReportSummaryResponse create(CreateReportRequest request, String user) {
        String type = request.reportType().trim().toLowerCase(Locale.ROOT);
        if (!TYPES.contains(type)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown report type");
        if (request.dateFrom().isAfter(request.dateTo())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date from must not be after date to");
        String label = type.equals("portfolio_summary") ? "Portfolio Summary" : "Model Performance";
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String fileName = "caliper-" + type.replace('_', '-') + "-" + stamp + ".pdf";
        byte[] pdf = buildPdf(label, type, request.dateFrom(), request.dateTo(), user);
        return repository.save(label, type, request.dateFrom(), request.dateTo(), user, fileName, pdf);
    }

    public ReportSummaryResponse rerun(long reportId, String user) {
        ReportSummaryResponse source = repository.findSummary(reportId);
        return create(new CreateReportRequest(source.reportType(), source.dateFrom(), source.dateTo()), user);
    }

    public ReportFile download(long reportId) { return repository.findFile(reportId); }

    private byte[] buildPdf(String title, String type, LocalDate from, LocalDate to, String user) {
        List<Line> lines = type.equals("portfolio_summary") ? portfolioLines(from, to) : modelLines(from, to);
        StringBuilder content = new StringBuilder();
        content.append("0.157 0.173 0.345 rg 0 770 595 72 re f\n");
        pdfText(content, "F2", 23, 1, 1, 1, 44, 802, "Caliper");
        pdfText(content, "F1", 10, .886, .91, .941, 44, 784, "Macro-adjusted credit-risk intelligence");
        pdfText(content, "F2", 21, .157, .173, .345, 44, 730, title);
        pdfText(content, "F1", 9, .271, .286, .443, 44, 711, "Reporting period: " + DATE.format(from) + " - " + DATE.format(to));
        pdfText(content, "F1", 9, .271, .286, .443, 44, 696,
                "Generated on demand by " + user + " at " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM d, uuuu HH:mm")));
        int y = 650;
        for (Line line : lines) {
            content.append("0.98 0.98 0.98 rg 44 ").append(y - 13).append(" 507 34 re f\n");
            pdfText(content, "F1", 10, .271, .286, .443, 58, y, line.label());
            pdfText(content, "F2", 11, .157, .173, .345, 330, y, line.value());
            y -= 43;
        }
        content.append("0.925 0.933 0.949 RG 44 62 m 551 62 l S\n");
        pdfText(content, "F1", 8, .541, .561, .639, 44, 45, "Caliper Technologies - confidential workspace report");
        pdfText(content, "F1", 8, .541, .561, .639, 516, 45, "Page 1");
        return renderSinglePagePdf(content.toString());
    }

    private List<Line> portfolioLines(LocalDate from, LocalDate to) {
        Map<String, Object> row = jdbcTemplate.queryForMap("""
                select count(*) as total_customers,
                       avg(macro_adjusted_default_probability) as average_pd,
                       count(*) filter (where macro_adjusted_recommendation = 'Approve') as approve_count,
                       count(*) filter (where macro_adjusted_recommendation = 'Review') as review_count,
                       count(*) filter (where macro_adjusted_recommendation = 'Reject') as reject_count,
                       max(macro_snapshot_date) as snapshot_date
                from analytics.fact_customer_risk_prediction
                where macro_snapshot_date between ? and ?
                """, from, to);
        long total = number(row.get("total_customers")).longValue();
        if (total == 0) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No portfolio snapshot is available in the selected date range");
        return List.of(
                new Line("Portfolio customers", String.format("%,d", total)),
                new Line("Average macro-adjusted PD", percent(number(row.get("average_pd")))),
                new Line("Approve", countAndShare(row.get("approve_count"), total)),
                new Line("Review", countAndShare(row.get("review_count"), total)),
                new Line("Reject", countAndShare(row.get("reject_count"), total)),
                new Line("Latest macro snapshot", String.valueOf(row.get("snapshot_date")))
        );
    }

    private List<Line> modelLines(LocalDate from, LocalDate to) {
        var detail = modelRepository.findById("gradient_boosting_tuned");
        LocalDate validated = detail.summary().lastValidatedAt().toLocalDate();
        if (validated.isBefore(from) || validated.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No model validation is available in the selected date range");
        }
        var performance = detail.performance();
        List<Line> lines = new ArrayList<>();
        lines.add(new Line("Model", detail.summary().modelName()));
        lines.add(new Line("Version", detail.summary().version()));
        lines.add(new Line("Status", detail.summary().status()));
        lines.add(new Line("AUC", decimal(performance.rocAuc())));
        lines.add(new Line("Average precision", decimal(performance.averagePrecision())));
        lines.add(new Line("Accuracy", decimal(performance.accuracy())));
        lines.add(new Line("F1 score", decimal(performance.f1())));
        lines.add(new Line("Brier score", decimal(performance.brierScore())));
        lines.add(new Line("Decision threshold", decimal(performance.decisionThreshold())));
        return lines;
    }

    private static BigDecimal number(Object value) { return value instanceof BigDecimal decimal ? decimal : new BigDecimal(String.valueOf(value)); }
    private static String decimal(double value) { return String.format(Locale.US, "%.3f", value); }
    private static String percent(BigDecimal value) { return value.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP) + "%"; }
    private static String countAndShare(Object value, long total) {
        long count = number(value).longValue();
        double share = total == 0 ? 0 : count * 100.0 / total;
        return String.format(Locale.US, "%,d (%.1f%%)", count, share);
    }
    private static void pdfText(StringBuilder content, String font, int size, double red, double green, double blue, int x, int y, String value) {
        content.append("BT /").append(font).append(' ').append(size).append(" Tf ")
                .append(red).append(' ').append(green).append(' ').append(blue).append(" rg ")
                .append(x).append(' ').append(y).append(" Td (").append(pdfEscape(value)).append(") Tj ET\n");
    }

    private static String pdfEscape(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                .replaceAll("[^\\x20-\\x7E]", "-");
    }

    private static byte[] renderSinglePagePdf(String content) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            List<Integer> offsets = new ArrayList<>();
            write(output, "%PDF-1.4\n%Caliper\n");
            writeObject(output, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
            writeObject(output, offsets, 2, "<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
            writeObject(output, offsets, 3, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 5 0 R /F2 6 0 R >> >> /Contents 4 0 R >>");
            byte[] contentBytes = content.getBytes(StandardCharsets.ISO_8859_1);
            offsets.add(output.size());
            write(output, "4 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
            output.write(contentBytes);
            write(output, "endstream\nendobj\n");
            writeObject(output, offsets, 5, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
            writeObject(output, offsets, 6, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");
            int xref = output.size();
            write(output, "xref\n0 7\n0000000000 65535 f \n");
            for (int offset : offsets) write(output, String.format(Locale.US, "%010d 00000 n \n", offset));
            write(output, "trailer\n<< /Size 7 /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate report PDF", exception);
        }
    }

    private static void writeObject(ByteArrayOutputStream output, List<Integer> offsets, int id, String value) throws IOException {
        offsets.add(output.size());
        write(output, id + " 0 obj\n" + value + "\nendobj\n");
    }

    private static void write(ByteArrayOutputStream output, String value) throws IOException {
        output.write(value.getBytes(StandardCharsets.ISO_8859_1));
    }
    private record Line(String label, String value) {}
}
