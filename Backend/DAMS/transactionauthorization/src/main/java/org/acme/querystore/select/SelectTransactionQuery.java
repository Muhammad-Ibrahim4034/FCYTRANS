
package org.acme.querystore.select;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SelectTransactionQuery {

    public final String selectCustomerTransaction = """
            SELECT AMOUNT,
                   BRANCH_CODE,
                   ACCOUNT_TYPE_ID,
                   CUSTOMER_NO,
                   RUN_NO,
                   CHECK_DIGIT
            FROM TRANSACTIONS
            WHERE FTR_ID = ?
              AND TRAN_IDEN = 'CUSTOMER'
            """;

    public final String selectTransactionInfo = """
            SELECT T.REF_NO,
                   T.VOUCHER_NO,
                   T.VOUCHER_YEAR,
                   T.FTR_ID,
                   T.GL_IDEN,
                   T.BRANCH_CODE,
                   B.BRANCH_NAME,
                   T.INSTRUMENT_NO,
                   T.TRAN_NO
            FROM TRANSACTIONS T
            INNER JOIN BRANCH B
                ON T.BRANCH_CODE = B.BRANCH_CODE
            WHERE T.FTR_ID = ?
            """;

    public final String getTransactionsQuery = """
            SELECT UNIQUE(FTR_ID) AS FTR_ID,
                   VOUCHER_YEAR
            FROM TRANSACTIONS
            WHERE POSTER_ID = ?
              AND AUTH_ID IS NULL
              AND AUTH_DATE IS NULL
              AND TRAN_NO = '-'
            """;

    public final String getPostersQuery = """
            SELECT UNIQUE(POSTER_ID) AS POSTER_ID
            FROM TRANSACTIONS
            WHERE GL_IDEN = 'A'
              AND BRANCH_CODE = ?
            """;
}
