package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionSelect 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> GetTransactionDetails() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = """
                SELECT TRAN_NO, POST_DATE FROM TRANSACTIONS WHERE 
                INSTRUMENT_NO = ? AND BRANCH_CODE = ? AND TRAN_CODE = ? AND REF_NO = ? AND FTR_ID = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetTransactionVoucher() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = """
                SELECT t.BRANCH_CODE AS BRANCH_CODE, b.BRANCH_NAME AS BRANCH_NAME, t.VOUCHER_NO AS VOUCHER_NO, 
                t.VOUCHER_YEAR AS VOUCHER_YEAR, t.REF_NO AS REF_NO, t.TRAN_CODE AS TRAN_CODE, t.INSTRUMENT_NO AS INSTRUMENT_NO, 
                t.ACCOUNT_TYPE_ID AS ACCOUNT_TYPE_ID, t.CUSTOMER_NO AS CUSTOMER_NO, t.RUN_NO AS RUN_NO, 
                t.CHECK_DIGIT AS CHECK_DIGIT, c.CURRENCY_NAME AS CURRENCY_NAME, t.AMOUNT AS AMOUNT,
                t.POSTER_ID AS POSTER_ID, t.AUTH_ID AS AUTH_ID FROM TRANSACTIONS t
                INNER JOIN BRANCH b ON b.BRANCH_CODE = t.BRANCH_CODE INNER JOIN CURRENCY c ON 
                c.CURRENCY_CODE = t.CURRENCY_CODE WHERE t.FTR_ID = ? AND t.ACCOUNT_TYPE_ID IS NOT NULL
                AND t.TRAN_CODE = 20401;""";
        
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }


    public Map<String, String> GetTransactionMOVoucher() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = """
                SELECT t.BRANCH_CODE AS BRANCH_CODE, b.BRANCH_NAME AS BRANCH_NAME, t.VOUCHER_NO AS VOUCHER_NO, 
                t.VOUCHER_YEAR AS VOUCHER_YEAR, t.REF_NO AS REF_NO, t.TRAN_CODE AS TRAN_CODE, t.INSTRUMENT_NO AS INSTRUMENT_NO, 
                t.MAIN_HD AS MAIN_HD, t.SUB_HD1 AS SUB_HD1, t.SUB_HD2 AS SUB_HD2, t.GL_IDEN AS GL_IDEN, t.GL_RUN_NO AS GL_RUN_NO, 
                t.GL_CHECK_DIGIT AS GL_CHECK_DIGIT,c.CURRENCY_NAME AS CURRENCY_NAME, t.AMOUNT AS AMOUNT,
                t.POSTER_ID AS POSTER_ID, t.AUTH_ID AS AUTH_ID FROM TRANSACTIONS t
                INNER JOIN BRANCH b ON b.BRANCH_CODE = t.BRANCH_CODE 
                INNER JOIN CURRENCY c ON c.CURRENCY_CODE = t.CURRENCY_CODE 
                WHERE t.FTR_ID = ? AND t.ACCOUNT_TYPE_ID IS NULL ORDER BY t.VOUCHER_NO;""";
       
        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }

    public Map<String, String> GetBranchLimit() 
    {

        Map<String, String> queryMapObj = new HashMap<>();
        
        String query = """
                            SELECT SUM(LOCAL_EQUIVALENT) AS TODAY_TRANSACTION FROM TRANSACTIONS 
                            WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ? AND CUSTOMER_NO = ?
                            AND RUN_NO = ? AND CHECK_DIGIT = ? AND POST_DATE = ?
                            AND CURRENCY_CODE = ?;""";

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
