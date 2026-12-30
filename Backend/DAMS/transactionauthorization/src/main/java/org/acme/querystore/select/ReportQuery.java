package org.acme.querystore.select;

import java.util.HashMap;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReportQuery {

    private final Map<String, String> queryMapObj = new HashMap<>();

    public ReportQuery() {

        String query = """
                SELECT
                    B.FTR_ID,

                    C.BRANCH_CODE AS BRANCH_CODE,
                    BR.BRANCH_NAME AS BRANCH_NAME,

                    AC.ACCOUNT_TITLE AS ACCOUNT_TITLE,

                    TRIM(C.BRANCH_CODE) || '-' ||
                    TRIM(C.ACCOUNT_TYPE_ID) || '-' ||
                    TRIM(C.CUSTOMER_NO) || '-' ||
                    TRIM(C.RUN_NO) || '-' ||
                    TRIM(C.CHECK_DIGIT) AS ACCOUNT_NUMBER,

                    C.ACCOUNT_TYPE_ID,
                    C.CUSTOMER_NO,
                    C.RUN_NO,
                    C.CHECK_DIGIT,

                    B.CURRENCY_CODE,
                    B.AMOUNT,

                    P.NAME AS POSTER_NAME,
                    B.POSTER_ID,

                    A.NAME AS AUTHORIZER_NAME,
                    B.AUTH_ID AS AUTHORIZER_ID

                FROM TRANSACTIONS B

                INNER JOIN TRANSACTIONS C
                    ON B.FTR_ID = C.FTR_ID
                    AND B.GL_IDEN = 'A'
                    AND C.CUSTOMER_NO IS NOT NULL
                    AND TRIM(C.CUSTOMER_NO) <> ''

                LEFT JOIN USERS P
                    ON B.POSTER_ID = P.USER_ID

                LEFT JOIN USERS A
                    ON B.AUTH_ID = A.USER_ID

                LEFT JOIN BRANCH BR
                    ON C.BRANCH_CODE = BR.BRANCH_CODE

                LEFT JOIN ACCOUNT AC
                    ON C.BRANCH_CODE = AC.BRANCH_CODE
                    AND C.ACCOUNT_TYPE_ID = AC.ACCOUNT_TYPE_ID
                    AND C.CUSTOMER_NO = AC.CUSTOMER_NO
                    AND C.RUN_NO = AC.RUN_NO
                    AND C.CHECK_DIGIT = AC.CHECK_DIGIT

                WHERE B.BRANCH_CODE = ?
                    AND B.POSTER_ID = ?
                    AND B.POST_DATE >= ?
                    AND B.POST_DATE <= ?
                    AND (
                        B.CUSTOMER_NO IS NULL
                        OR TRIM(B.CUSTOMER_NO) = ''
                    )
                    AND B.AUTH_ID IS NOT NULL
                """;

        queryMapObj.put("GET_REPORT", query);
    }

    public String getQuery(String key) {
        return queryMapObj.get(key);
    }
}