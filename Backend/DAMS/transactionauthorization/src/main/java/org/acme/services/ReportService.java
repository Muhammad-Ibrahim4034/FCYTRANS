package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.acme.querystore.select.ReportQuery;
import org.acme.database.Datasources;
import org.acme.dto.ReportRequestDTO;
import org.acme.dto.ReportResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ReportService {

    @Inject
    Datasources datasource;

    @Inject
    ReportQuery reportQuery;

    @Inject
    Logger logger;

    @Inject
    ReportFileGenerator fileGenerator;  
    
    public List<ReportResponseDTO> getReportData(
            ReportRequestDTO request) {

        // 1. Validate request
        if (request == null) {
            throw new TransactionPostingException("Invalid Request");
        }

        // 2. Get request values
        String userId = request.getLoggedInUserID();
        String branchCode = request.getLoggedInBranchCD();

        // 3. Validate user ID
        if (userId == null || userId.trim().isEmpty()) {
            throw new TransactionPostingException(
                    "Logged in user ID is required");
        }

        // 4. Validate branch code
        if (branchCode == null || branchCode.trim().isEmpty()) {
            throw new TransactionPostingException(
                    "Logged in branch code is required");
        }

        userId = userId.trim();
        branchCode = branchCode.trim();

        List<ReportResponseDTO> reportList = new ArrayList<>();

        try (Connection connection = datasource.getConnection()) {

            // 5. Get query from QueryStore
            String query = reportQuery.getQuery("GET_REPORT");

            if (query == null) {
                throw new TransactionPostingException(
                        "Report query not found");
            }

            // 6. Execute query
            try (PreparedStatement ps =
                    connection.prepareStatement(query)) {

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate fromDate = LocalDate.parse(request.getDateFrom(), formatter);
                LocalDate toDate = LocalDate.parse(request.getDateTo(), formatter);

                ps.setString(1, branchCode);
                ps.setString(2, userId);
                ps.setTimestamp(3, Timestamp.valueOf(fromDate.atStartOfDay()));
                ps.setTimestamp(4,Timestamp.valueOf(toDate.atStartOfDay()));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        ReportResponseDTO response =
                                new ReportResponseDTO(

                                rs.getString("FTR_ID"),

                                rs.getString("BRANCH_CODE"),

                                rs.getString("BRANCH_NAME"),

                                rs.getString("ACCOUNT_TITLE"),

                                rs.getString("ACCOUNT_NUMBER"),

                                rs.getString("CURRENCY_CODE"),

                                rs.getBigDecimal("AMOUNT"),

                                rs.getString("POSTER_NAME"),

                                rs.getString("POSTER_ID"),

                                rs.getString("AUTHORIZER_NAME"),

                                rs.getString("AUTHORIZER_ID")
                        );

                        reportList.add(response);
                    }
                }
            }

            // 7. Check report results
            if (reportList.isEmpty()) {
                throw new TransactionPostingException(
                        "No transactions found");
            }

            logger.info(
                    "Report fetched successfully for USER_ID: "
                            + userId + ", BRANCH_CODE: " + branchCode);

            return reportList;

        } catch (TransactionPostingException e) {

            throw e;

        } catch (Exception e) {

            logger.error("Error while fetching report", e);

            throw new TransactionPostingException(
                    "Unexpected error occurred while fetching report",
                    e
            );
        }
    }

    public byte[] getReport(ReportRequestDTO request) 
    {

        List<ReportResponseDTO> reports = getReportData(request);

        String format = request.getFormat();

        if (format == null) {
            throw new TransactionPostingException(
                    "Report format is required");
        }

        switch (format.trim().toUpperCase()) {

            case "EXCEL":
                try {
                    return fileGenerator.generateExcel(reports, request);
                } catch (Exception e) {
                    logger.error("Excel generation failed", e);
                    throw new TransactionPostingException(
                            "Unable to generate Excel report", e);
                }


            case "PDF":
                try {
                    return fileGenerator.generatePdf(reports, request);
                } catch (Exception e) {
                    logger.error("PDF generation failed", e);
                    throw new TransactionPostingException(
                            "Unable to generate PDF report", e);
                }

            default:
                throw new TransactionPostingException(
                        "Invalid report format. Use EXCEL or PDF");
        }
    }
}