package org.acme.services;

import org.acme.database.Datasources;
import org.acme.dto.TransactionVoucher;
import org.acme.dto.TransactionVoucherRequestDTO;
import org.acme.dto.TransactionVoucherResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.utils.AccountUtils;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import com.ibm.db2.jcc.am.ch;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped 
public class TransactionVoucherService 
{
    @Inject 
    Datasources datasource;

    @Inject 
    Logger logger;

    @Inject 
    AccountUtils accountUtils;

    @Inject 
    SplitAccNo splitAccNo;

    @Transactional(rollbackOn = Exception.class)
    public TransactionVoucherResponseDTO GenerateTransactionVoucher(TransactionVoucherRequestDTO transactionVoucherRequestDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            List<TransactionVoucher> vouchers = new ArrayList<>();

            SplitAccNo accNo = splitAccNo.splitAccNo(transactionVoucherRequestDTO.getAccNo());

            vouchers.add(getLeg1(transactionVoucherRequestDTO, connection, accNo));
            vouchers.addAll(getMOLegs(transactionVoucherRequestDTO, connection, accNo.getBranchCode()));

            return new TransactionVoucherResponseDTO(vouchers);
        } 
        catch (TransactionPostingException e) 
        {
            throw e;
        }
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting transaction", e);
            throw new TransactionPostingException("Unexpected error occurred while getting transaction", e);
        }
    }

    public TransactionVoucher getLeg1(TransactionVoucherRequestDTO transactionVoucherRequestDTO, Connection connection, SplitAccNo accNo)
    {
        String query = """
                SELECT t.BRANCH_CODE AS BRANCH_CODE, b.BRANCH_NAME AS BRANCH_NAME, t.VOUCHER_NO AS VOUCHER_NO, 
                t.VOUCHER_YEAR AS VOUCHER_YEAR, t.REF_NO AS REF_NO, t.TRAN_CODE AS TRAN_CODE, t.INSTRUMENT_NO AS INSTRUMENT_NO, 
                t.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID, t.CUSTOMER_NO AS CUSTOMER_NO, t.RUN_NO AS RUN_NO, 
                t.CHECK_DIGIT AS CHECK_DIGIT, c.CURRENCY_NAME AS CURRENCY_NAME, t.AMOUNT AS AMOUNT,
                t.POSTER_ID AS POSTER_ID, t.AUTH_ID AS AUTH_ID FROM TRANSACTIONS t
                INNER JOIN BRANCH b ON b.BRANCH_CODE = t.BRANCH_CODE INNER JOIN CURRENCY c ON 
                c.CURRENCY_CODE = t.CURRENCY_CODE WHERE t.FTR_ID = ? AND t.ACCOUNT_TYPE_ID IS NOT NULL
                AND t.TRAN_CODE = 20401;""";
        
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionVoucherRequestDTO.getFtrID());

            logger.info("FTR_ID: " + transactionVoucherRequestDTO.getFtrID());
            logger.info("POSTER_ID: " + transactionVoucherRequestDTO.getPosterID());
            logger.info("BRANCH_ID: " + transactionVoucherRequestDTO.getBranchID());
            logger.info("POST_DATE: " + transactionVoucherRequestDTO.getPostdate());
            logger.info("BATCH_ID: " + transactionVoucherRequestDTO.getBatchID());
            logger.info("CC: " + transactionVoucherRequestDTO.getCc());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    String acc_No = accountUtils.AddDashes(accountUtils.CombineAccNo(accNo.getBranchCode(), 
                                                                                    accNo.getAccountType(), 
                                                                                    accNo.getCustomerNo(), 
                                                                                    accNo.getRunNo(), 
                                                                                    accNo.getCheckDigit()));

                    logger.info("Account details:");
                    logger.info("Branch: " + resultSet.getString("BRANCH_CODE"));
                    logger.info("Account Type: " + resultSet.getString("ACCOUNT_TYPE_ID"));
                    logger.info("Customer No: " + resultSet.getString("CUSTOMER_NO"));
                    logger.info("Run No: " + resultSet.getString("RUN_NO"));
                    logger.info("Check Digit: " + resultSet.getString("CHECK_DIGIT"));

                    String title = getTitle(accNo.getBranchCode(), 
                                            accNo.getAccountType(), 
                                            accNo.getCustomerNo(), 
                                            accNo.getRunNo(), 
                                            accNo.getCheckDigit(),
                                            connection);

                    
                    //branchName = resultSet.getString("BRANCH_NAME");
                    String amount = resultSet.getString("AMOUNT");
                    amount = amount.replace("-", "");

                    String postBy = null;
                    String authBy = null;
                    String voucherType = null;
                    String voucherStatus = null;
                    String ftrID_Year = null;

                    if(transactionVoucherRequestDTO.getFlag().equals("auth"))
                    {
                        postBy = resultSet.getString("POSTER_ID");
                        authBy = resultSet.getString("AUTH_ID");
                        voucherType = "INTER BRANCH FCY VOUCHER";
                        voucherStatus = "UNAUTHORIZED";
                        ftrID_Year = transactionVoucherRequestDTO.getFtrID()+"/"+resultSet.getString("VOUCHER_YEAR");
                    }
                        
                    return new TransactionVoucher(resultSet.getString("BRANCH_NAME")+"-"+resultSet.getString("BRANCH_CODE"), 
                                                    resultSet.getString("VOUCHER_NO")+"/"+resultSet.getString("VOUCHER_YEAR"), 
                                                    resultSet.getString("REF_NO"), 
                                                    resultSet.getString("TRAN_CODE"), 
                                                    resultSet.getString("INSTRUMENT_NO"), 
                                                    acc_No, 
                                                    title,    
                                                    resultSet.getString("CURRENCY_NAME"),
                                                    amount,
                                                    null,
                                                    postBy,
                                                    authBy,
                                                    voucherType,
                                                    voucherStatus,
                                                    ftrID_Year);
                }
                else
                {
                    throw new TransactionPostingException("Error Fetching Leg 1 details");
                }
            }
        } 
        catch (TransactionPostingException e) {
    throw e;
}
catch (Exception e) {
    logger.error("Unexpected error while getting leg 1 details", e);
    throw new TransactionPostingException(
        "Unexpected error occurred while Fetching Leg 1 details", e
    );
}
    }

    public String getTitle(String branchCD, String accID, String cusNo, String runNo, String checkDigit, Connection connection)
    {
        String query = """
                SELECT ACCOUNT_TITLE FROM ACCOUNT
                WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;""";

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
                    throw new TransactionPostingException("Error Fetching account title");
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting account title", e);
            throw new TransactionPostingException("Unexpected error occurred while Fetching account title", e);       
        }
    }

    public List<TransactionVoucher> getMOLegs(TransactionVoucherRequestDTO transactionVoucherRequestDTO, Connection connection, String branchCD)
    {
        String query = """
                SELECT t.BRANCH_CODE AS BRANCH_CODE, b.BRANCH_NAME AS BRANCH_NAME, t.VOUCHER_NO AS VOUCHER_NO, 
                t.VOUCHER_YEAR AS VOUCHER_YEAR, t.REF_NO AS REF_NO, t.TRAN_CODE AS TRAN_CODE, t.INSTRUMENT_NO AS INSTRUMENT_NO, 
                t.MAIN_HD AS MAIN_HD, t.SUB_HD1 AS SUB_HD1, t.SUB_HD2 AS SUB_HD2, t.GL_IDEN AS GL_IDEN, t.GL_RUN_NO AS GL_RUN_NO, 
                t.GL_CHECK_DIGIT AS GL_CHECK_DIGIT,c.CURRENCY_NAME AS CURRENCY_NAME, t.AMOUNT AS AMOUNT,
                t.POSTER_ID AS POSTER_ID, t.AUTH_ID AS AUTH_ID FROM TRANSACTIONS t
                INNER JOIN BRANCH b ON b.BRANCH_CODE = t.BRANCH_CODE 
                INNER JOIN CURRENCY c ON c.CURRENCY_CODE = t.CURRENCY_CODE 
                WHERE t.FTR_ID = ? AND t.ACCOUNT_TYPE_ID IS NULL ORDER BY t.VOUCHER_NO;""";

        List<TransactionVoucher> vouchers = new ArrayList<>();

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionVoucherRequestDTO.getFtrID());

            try(ResultSet resultset = preparedStatement.executeQuery())
            {
                while(resultset.next())
                {
                    String accNo = resultset.getString("BRANCH_CODE")+"-"+
                                    resultset.getString("GL_IDEN")+"-"+
                                    resultset.getString("MAIN_HD")+"-"+
                                    resultset.getString("SUB_HD1")+"-"+
                                    resultset.getString("SUB_HD2")+"-"+
                                    resultset.getString("GL_RUN_NO")+"-"+
                                    resultset.getString("GL_CHECK_DIGIT");

                    String title = getGLTitle(resultset.getString("BRANCH_CODE"),
                                                resultset.getString("GL_IDEN"),
                                                resultset.getString("MAIN_HD"),
                                                resultset.getString("SUB_HD1"),
                                                resultset.getString("SUB_HD2"),
                                                resultset.getString("GL_RUN_NO"),
                                                resultset.getString("GL_CHECK_DIGIT"),
                                                connection);
                    String cr = null;
                    String dr = null;
                    String branchCode = resultset.getString("BRANCH_CODE");
                    String branch_Name = resultset.getString("BRANCH_NAME");
                    String tranCode = resultset.getString("TRAN_CODE");
                    if("20999".equals(tranCode))
                    {
                        //branchCode = resultset.getString("BRANCH_CODE");
                        //branch_Name = resultset.getString("BRANCH_NAME");
                        dr = resultset.getString("AMOUNT");
                        dr = dr.replace("-", "");
                    }
                    else if("40401".equals(tranCode) || "40999".equals(tranCode))
                    {
                        // branchCode = branchCD;
                        // branch_Name = branchName;
                        cr = resultset.getString("AMOUNT");
                    }


                    String postBy = null;
                    String authBy = null;
                    String voucherType = null;
                    String voucherStatus = null;
                    String ftrID_Year = null;

                    if(transactionVoucherRequestDTO.getFlag().equals("auth"))
                    {
                        postBy = resultset.getString("POSTER_ID");
                        authBy = resultset.getString("AUTH_ID");
                        voucherType = "INTER BRANCH FCY VOUCHER";
                        voucherStatus = "UNAUTHORIZED";
                        ftrID_Year = transactionVoucherRequestDTO.getFtrID()+"/"+resultset.getString("VOUCHER_YEAR");
                    }
                        
                    TransactionVoucher voucher = new TransactionVoucher(branch_Name+"-"+branchCode, 
                                                    resultset.getString("VOUCHER_NO")+"/"+resultset.getString("VOUCHER_YEAR"), 
                                                    resultset.getString("REF_NO"), 
                                                    resultset.getString("TRAN_CODE"), 
                                                    resultset.getString("INSTRUMENT_NO"), 
                                                    accNo, 
                                                    title,    
                                                    resultset.getString("CURRENCY_NAME"),
                                                    dr,
                                                    cr,
                                                    postBy,
                                                    authBy,
                                                    voucherType,
                                                    voucherStatus,
                                                    ftrID_Year);

                    // TransactionVoucher voucher = new TransactionVoucher(branch_Name+"-"+branchCode, 
                    //                                                     resultset.getString("VOUCHER_NO")+"/"+resultset.getString("VOUCHER_YEAR"), 
                    //                                                     resultset.getString("REF_NO"), 
                    //                                                     resultset.getString("TRAN_CODE"), 
                    //                                                     resultset.getString("INSTRUMENT_NO"), 
                    //                                                     accNo, 
                    //                                                     title, 
                    //                                                     resultset.getString("CURRENCY_NAME"), 
                    //                                                     dr, 
                    //                                                     cr);
                    vouchers.add(voucher);
                }
                return vouchers;
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting GL details", e);
            throw new TransactionPostingException("Unexpected error occurred while Fetching GL details", e);          
        }

        
    }

    public String getGLTitle(String branchCD, String glIden, String mainHD, String subHD1, String subHD2, String runNo, String checkDigit, Connection connection)
    {
        String query = """
                SELECT GL_NAME FROM GENERAL_LEDGER WHERE IDEN = ? AND MAIN_HD = ? AND 
                SUB_HD1 = ? AND SUB_HD2 = ? AND BRANCH_CODE = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query)) 
        {
            preparedStatement.setString(1, glIden);
            preparedStatement.setString(2, mainHD);
            preparedStatement.setString(3, subHD1);
            preparedStatement.setString(4, subHD2);
            preparedStatement.setString(5, branchCD);
            preparedStatement.setString(6, runNo);
            preparedStatement.setString(7, checkDigit);

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    return resultSet.getString("GL_NAME");
                }
            }
            throw new TransactionPostingException("Error Getting GL Name");
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error while getting GL title", e);
            throw new TransactionPostingException("Unexpected error occurred while Fetching GL title", e);        
        }
    }
}
