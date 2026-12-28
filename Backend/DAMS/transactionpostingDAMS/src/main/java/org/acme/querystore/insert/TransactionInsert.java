package org.acme.querystore.insert;

import java.util.HashMap;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionInsert 
{
    @Inject
    Logger loggerObj;

    public Map<String, String> InsertTransactionLeg() 
    {

        Map<String, String> queryMapObj = new HashMap<>();

        String query = """
                INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO, INSTRUMENT_YEAR, BRANCH_CODE,
        ACCOUNT_TYPE_ID, CUSTOMER_NO, RUN_NO, CHECK_DIGIT, INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID,
        AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, POST_DATE, REMARKS, MAIN_HD, SUB_HD1,
        SUB_HD2, GL_IDEN, GL_RUN_NO, GL_CHECK_DIGIT, STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE,
        TRAN_CODE, RECIPIENT_ID_TYPE, RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID)
        VALUES (?, ?, ?, '-', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, ?, ?, ?, ?, ?, ?,
        'P40', ?, CURRENT DATE, ?, ?, ?, ?, ?);
                """;

        loggerObj.info("QUERY _____ " + query);

        queryMapObj.put("queryString", query);

        queryMapObj.put("errorMessage",
                "TieUp 201: No Data Found Against Account Number");

        return queryMapObj;
    }
}
