package com.example;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple Faculty Workload Management System.
 * Records are stored in a CSV file; no database is required.
 */
public class FacultyWorkloadServlet extends HttpServlet {
    private static final String HEADER =
            "facultyName,facultyId,department,subject,hoursPerWeek,semester";

    private Path dataFile;

    @Override
    public void init() throws ServletException {
        String configured = System.getProperty("faculty.workload.data");
        Path folder = configured == null || configured.trim().isEmpty()
                ? Paths.get(System.getProperty("user.home"), "faculty-workload-data")
                : Paths.get(configured);
        try {
            Files.createDirectories(folder);
            dataFile = folder.resolve("workloads.csv");
            if (!Files.exists(dataFile)) {
                Files.write(dataFile, (HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE_NEW);
            }
        } catch (IOException e) {
            throw new ServletException("Could not initialize CSV storage at " + folder, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        StringBuilder json = new StringBuilder("[");
        List<String[]> rows = readRows();
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) json.append(",");
            String[] row = rows.get(i);
            json.append("{")
                .append("\"facultyName\":").append(jsonString(value(row, 0))).append(",")
                .append("\"facultyId\":").append(jsonString(value(row, 1))).append(",")
                .append("\"department\":").append(jsonString(value(row, 2))).append(",")
                .append("\"subject\":").append(jsonString(value(row, 3))).append(",")
                .append("\"hoursPerWeek\":").append(jsonString(value(row, 4))).append(",")
                .append("\"semester\":").append(jsonString(value(row, 5)))
                .append("}");
        }
        json.append("]");
        response.getWriter().write(json.toString());
    }

    private String value(String[] row, int index) {
        return row != null && index < row.length ? row[index] : "";
    }

    private String jsonString(String value) {
        String escaped = value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String facultyName = clean(request.getParameter("facultyName"));
        String facultyId = clean(request.getParameter("facultyId"));
        String department = clean(request.getParameter("department"));
        String subject = clean(request.getParameter("subject"));
        String hours = clean(request.getParameter("hoursPerWeek"));
        String semester = clean(request.getParameter("semester"));

        if (facultyName.isEmpty() || facultyId.isEmpty() || department.isEmpty()
                || subject.isEmpty() || hours.isEmpty() || semester.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please complete all fields.");
            return;
        }

        int weeklyHours;
        try {
            weeklyHours = Integer.parseInt(hours);
            if (weeklyHours < 1 || weeklyHours > 60) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Weekly hours must be a number between 1 and 60.");
            return;
        }

        String line = csv(facultyName) + "," + csv(facultyId) + "," + csv(department) + ","
                + csv(subject) + "," + weeklyHours + "," + csv(semester);
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile, StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        }

        response.sendRedirect(request.getContextPath() + "/workloads");
    }

    private List<String[]> readRows() throws IOException {
        List<String[]> rows = new ArrayList<String[]>();
        try (BufferedReader reader = Files.newBufferedReader(dataFile, StandardCharsets.UTF_8)) {
            String line;
            reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                rows.add(parseCsvLine(line));
            }
        }
        return rows;
    }

    // Handles quoted CSV fields and escaped double quotes.
    private String[] parseCsvLine(String line) {
        List<String> values = new ArrayList<String>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        values.add(value.toString());
        return values.toArray(new String[values.size()]);
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
