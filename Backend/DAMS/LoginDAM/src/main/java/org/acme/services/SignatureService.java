
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import javax.sql.DataSource;

import org.acme.QueryStore.SignatureQuery;
import org.acme.dto.SignatureRequestDTO;
import org.acme.exceptions.BatchExceptions;
import org.acme.querystore.select.AccountSelect;
import org.acme.utils.AccountUtils;
import org.acme.dto.CustomerSignatureDTO;
import org.acme.dto.ApiResponse;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class SignatureService {

    @Inject
    Logger loggerObj;

    @Inject
    SignatureQuery signatureQuery;

    @Inject
    DataSource dataSource;

    @Inject 
    AccountUtils accountUtils;

    public ApiResponse GetCustomerSignature(SignatureRequestDTO request) {

        try {

            // 1. Validate request
            if (request == null) {
                return new ApiResponse(null, "Invalid Request", false);
            }

            // 2. Identify account-based input
            boolean accountInput =
                    isNotEmpty(request.getAccountNumber()) ||
                    isNotEmpty(request.getAccountTitle());

            // 3. Identify transaction-based input
            boolean transactionInput =
                    isNotEmpty(request.getRefNo()) ||
                    isNotEmpty(request.getInstrumentNo()) ||
                    isNotEmpty(request.getBranchCode()) ||
                    isNotEmpty(request.getCustomerNo());

            // 4. Reject mixed input
            if (accountInput && transactionInput) {
                return new ApiResponse(
                        null,
                        "Provide either Account Details or Transaction Details, not both",
                        false
                );
            }

            // 5. Account-based search
            if (accountInput) {

                String accountNumber = request.getAccountNumber();
                String accountTitle = request.getAccountTitle();

                if (!isNotEmpty(accountNumber) ||
                    !isNotEmpty(accountTitle)) {

                    return new ApiResponse(
                            null,
                            "Account Number and Account Title are required",
                            false
                    );
                }

                accountNumber = accountNumber.trim();
                accountTitle = accountTitle.trim();

                // Validate account number format
                String regex = "^\\d{4}-\\d{4}-\\d{6}-\\d{2}-\\d$";

                if (!accountNumber.matches(regex)) {
                    return new ApiResponse(
                            null,
                            "Invalid Account Number Format",
                            false
                    );
                }

                // Split account number
                String[] parts = accountNumber.split("-");

                String branchCode = parts[0];
                String accountTypeId = parts[1];
                String customerNo = parts[2];
                String runNo = parts[3];
                String checkDigit = parts[4];

                // Execute account query
                Map<String, String> queryMapObj =
                        signatureQuery.GetSignatureByAccount();

                String query = queryMapObj.get("queryString");

                try (Connection con = dataSource.getConnection();
                     PreparedStatement ps = con.prepareStatement(query)) {

                    ps.setString(1, branchCode);
                    ps.setString(2, accountTypeId);
                    ps.setString(3, customerNo);
                    ps.setString(4, runNo);
                    ps.setString(5, checkDigit);
                    ps.setString(6, accountTitle);
                    

                    loggerObj.info("Executing Account Signature Query");

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            CustomerSignatureDTO signature = new CustomerSignatureDTO(accountNumber, 
                                                                                        accountTypeId, 
                                                                                        accountTitle, 
                                                                                        rs.getString("SIGNATURE"), 
                                                                                        rs.getString("CAPTURED_BY"), 
                                                                                        rs.getString("CERTIFIED_BY"), 
                                                                                        rs.getString("AUTHORIZED_BY"), 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "S", 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "0", 
                                                                                        "YES", 
                                                                                        "NO", 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "Account Holder");
                            

                            return new ApiResponse(
                                    signature,
                                    "Customer Signature Fetched Successfully",
                                    true
                            );
                        }
                    }
                }

                return new ApiResponse(
                        null,
                        "No Signature Found Against Account Details",
                        false
                );
            }

            // 6. Transaction-based search
            if (transactionInput) {

                String refNo = request.getRefNo();
                String instrumentNo = request.getInstrumentNo();
                String branchCode = request.getBranchCode();
                String customerNo = request.getCustomerNo();

                if (!isNotEmpty(refNo) ||
                    !isNotEmpty(instrumentNo) ||
                    !isNotEmpty(branchCode) ||
                    !isNotEmpty(customerNo)) {

                    return new ApiResponse(
                            null,
                            "REF_NO, INSTRUMENT_NO, BRANCH_CODE and CUSTOMER_NO are required",
                            false
                    );
                }

                refNo = refNo.trim();
                instrumentNo = instrumentNo.trim();
                branchCode = branchCode.trim();
                customerNo = customerNo.trim();

                // Execute transaction query
                Map<String, String> queryMapObj =
                        signatureQuery.GetSignatureByTransaction();

                String query = queryMapObj.get("queryString");

                try (Connection con = dataSource.getConnection();
                     PreparedStatement ps = con.prepareStatement(query)) {

                    loggerObj.info(refNo);
                    loggerObj.info(instrumentNo);
                    loggerObj.info(branchCode);
                    loggerObj.info(customerNo);
                    ps.setString(1, refNo);
                    ps.setString(2, instrumentNo);
                    ps.setString(3, branchCode);
                    ps.setString(4, customerNo);

                    loggerObj.info("Executing Transaction Signature Query");

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {

                            String accountNumber = accountUtils.AddDashes(accountUtils.CombineAccNo(rs.getString("BRANCH_CODE"), 
                                                                                                    rs.getString("ACCOUNT_TYPE_ID"), 
                                                                                                    rs.getString("CUSTOMER_NO"), 
                                                                                                    rs.getString("RUN_NO"), 
                                                                                                    rs.getString("CHECK_DIGIT")));
                            String accountTitle = getTitle(rs.getString("BRANCH_CODE"), 
                                                            rs.getString("ACCOUNT_TYPE_ID"), 
                                                            rs.getString("CUSTOMER_NO"), 
                                                            rs.getString("RUN_NO"), 
                                                            rs.getString("CHECK_DIGIT"), con);
                                                            
                            CustomerSignatureDTO signature = new CustomerSignatureDTO(accountNumber, 
                                                                                        rs.getString("ACCOUNT_TYPE_ID"), 
                                                                                        accountTitle, 
                                                                                        rs.getString("SIGNATURE"), 
                                                                                        rs.getString("CAPTURED_BY"), 
                                                                                        rs.getString("CERTIFIED_BY"), 
                                                                                        rs.getString("AUTHORIZED_BY"), 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "S", 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "0", 
                                                                                        "YES", 
                                                                                        "NO", 
                                                                                        rs.getString("CATEGORY"), 
                                                                                        "Account Holder");
                            

                            return new ApiResponse(
                                    signature,
                                    "Customer Signature Fetched Successfully",
                                    true
                            );
                        }
                    }
                }

                return new ApiResponse(
                        null,
                        "No Signature Found Against Transaction Details",
                        false
                );
            }

            // 7. No valid input provided
            return new ApiResponse(
                    null,
                    "Please provide Account Details or Transaction Details",
                    false
            );

        } catch (Exception ex) {

            loggerObj.error("Error fetching customer signature", ex);

            return new ApiResponse(
                    null,
                    "Internal Server Error",
                    false
            );
        }
    }

    private boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    @Inject 
    AccountSelect accountSelect;

    public String getTitle(String branchCD, String accID, String cusNo, String runNo, String checkDigit, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = accountSelect.GetAccountTitle();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query);)
        {
            preparedStatement.setString(1, branchCD);
            preparedStatement.setString(2, accID);
            preparedStatement.setString(3, cusNo);
            preparedStatement.setString(4, runNo);
            preparedStatement.setString(5, checkDigit);

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    return resultSet.getString("ACCOUNT_TITLE");
                }
                else
                {
                    throw new BatchExceptions("Error Fetching account title");
                }
            }
        } 
        catch (Exception e) 
        {
            loggerObj.error("Unexpected error while getting account title", e);
            throw new BatchExceptions("Unexpected error occurred while Fetching account title", e);       
        }
    }

}
