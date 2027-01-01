
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.acme.database.Datasources;
import org.acme.dto.*;
import org.acme.exceptions.TransactionPostingException;
import org.acme.querystore.insert.TransactionExceptionInsert;
import org.acme.querystore.insert.TransactionInsert;
import org.acme.querystore.insert.TransactionPurposeInsert;
import org.acme.querystore.select.PurposeSelect;
import org.acme.querystore.select.SystemSelect;
import org.acme.querystore.select.TransactionSelect;
import org.acme.querystore.update.AccountUpdate;
import org.acme.querystore.update.BatchUpdate;
import org.acme.querystore.update.ChequeBookUpdate;
import org.acme.querystore.update.GLUpdate;
import org.acme.utils.AccountUtils;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TransactionWriter {

    @Inject
    Datasources datasource;

    @Inject
    ExecuteBatch executeBatch;

    @Inject 
    AccountUtils accountUtils;

    @Inject 
    Logger logger;

    @Inject 
    TransactionInsert transactionInsert;

    @Inject 
    SystemSelect systemSelect;

    @Inject 
    TransactionExceptionInsert transactionExceptionInsert;

    @Inject 
    TransactionPurposeInsert transactionPurposeInsert;

    @Inject 
    ChequeBookUpdate chequeBookUpdate;

    @Inject 
    AccountUpdate accountUpdate;

    @Inject 
    GLUpdate glUpdate;

    @Inject 
    BatchUpdate batchUpdateobj;

    @Inject 
    PurposeSelect purposeSelect;

    @Inject 
    TransactionSelect transactionSelect;

    @Transactional(rollbackOn = Exception.class)
    public void postWrites(TransactionPostingRequestDTO transactionPostingRequestDTO, SplitAccNo accNo, String refNo1, String refNo2,
            String ftrID, String insNo, GLDTO gl1, GLDTO gl2,GLDTO gl3) 
    {

        try (Connection connection = datasource.getConnection()) 
        {

            transactionPosted(transactionPostingRequestDTO, connection, accNo, refNo1, refNo2, ftrID, insNo, gl1, gl2, gl3);

        } catch (Exception e) {
            throw new RuntimeException("Transaction posting failed", e);
        }
    }


    public void transactionPosted(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, 
                                        SplitAccNo accNo, String refNo1, String refNo2, String ftrID, String insNo,
                                        GLDTO gl1, GLDTO gl2,GLDTO gl3)
    {
        try
        {
        // String leg1 = """
        //         INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO , INSTRUMENT_YEAR, BRANCH_CODE, ACCOUNT_TYPE_ID, CUSTOMER_NO, RUN_NO,
        //         CHECK_DIGIT, INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID, AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, POST_DATE, REMARKS, 
        //         STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE, TRAN_CODE, RECIPIENT_ID_TYPE, RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID)
        //         VALUES (VARCHAR(NEXT VALUE FOR voucher_No_B1_Sequence), ?, ?, '-', ?, 
        //         ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, 'P40', 'CUSTOMER', CURRENT DATE, 20401, ?, ?, ?, ?);""";
        

        Map<String, String> queryMapObj = null;

        queryMapObj = transactionInsert.InsertTransactionLeg();

        String query = queryMapObj.get("queryString");

        String voucherYear = String.valueOf(LocalDate.now().getYear());

        String instrumentYear = accountUtils.extractYear(transactionPostingRequestDTO.getInsDate());

        double amount = Double.parseDouble(transactionPostingRequestDTO.getAmount()) * -1;

        double exchangeRate = Double.parseDouble(transactionPostingRequestDTO.getexg_rate());

        double localEquivalent = Double.parseDouble(transactionPostingRequestDTO.getLocalEQ());


        // LEG 1 - CUSTOMER ACCOUNT DEBIT

        String seq1 = generateSequence(connection, "voucher_No_B1_Sequence");

        String seq2 = generateSequence(connection, "voucher_No_B2_Sequence");

        logger.info(transactionPostingRequestDTO.getIdType());
        logger.info(transactionPostingRequestDTO.getIdNo());

        logger.info("========== DTO VALUES ==========");
logger.info("ID Type: " + transactionPostingRequestDTO.getIdType());
logger.info("ID No: " + transactionPostingRequestDTO.getIdNo());
logger.info("Customer Name: " + transactionPostingRequestDTO.getCustomer_name());
logger.info("================================");
        
        Query query1 = new Query(query, seq1,
                                    voucherYear,
                                    "A" + refNo1,
                                    instrumentYear,
                                    accNo.getBranchCode(),
                                    accNo.getAccountType(),
                                    accNo.getCustomerNo(),
                                    accNo.getRunNo(),
                                    accNo.getCheckDigit(),
                                    transactionPostingRequestDTO.getInsNo(),
                                    transactionPostingRequestDTO.getCc(),
                                    transactionPostingRequestDTO.getBatchID(),
                                    amount,
                                    exchangeRate,
                                    localEquivalent,
                                    transactionPostingRequestDTO.getUserID(),
                                    transactionPostingRequestDTO.getRemarks(),
                                    null, null, null, null, null, null,
                                    "CUSTOMER",
                                    20401,
                                    transactionPostingRequestDTO.getIdType(),
                                    transactionPostingRequestDTO.getIdNo(),
                                    transactionPostingRequestDTO.getCustomer_name(),
                                    ftrID);


        String refNo1_2 = String.valueOf(Integer.parseInt(refNo1) + 1);

        if (gl1 == null)
        {
            throw new TransactionPostingException("GL account not found");
        }


        // LEG 2 - BRANCH 1 GL CREDIT

        Query query2 = new Query(query, seq1,
                                    voucherYear,
                                    "A" + refNo1_2,
                                    instrumentYear,
                                    accNo.getBranchCode(),
                                    null, null, null, null,
                                    insNo,
                                    transactionPostingRequestDTO.getCc(),
                                    transactionPostingRequestDTO.getBatchID(),
                                    amount * -1,
                                    exchangeRate,
                                    localEquivalent,
                                    transactionPostingRequestDTO.getUserID(),
                                    transactionPostingRequestDTO.getRemarks(),
                                    gl1.getMainHD(),
                                    gl1.getSubHD1(),
                                    gl1.getSubHD2(),
                                    gl1.getIden(),
                                    gl1.getRunNo(),
                                    gl1.getCheckDigit(),
                                    "GL",
                                    40999,
                                    transactionPostingRequestDTO.getIdType(),
                                    transactionPostingRequestDTO.getIdNo(),
                                    transactionPostingRequestDTO.getCustomer_name(),
                                    ftrID);


        if (gl2 == null)
        {
            throw new TransactionPostingException("GL account not found");
        }


        // LEG 3 - BRANCH 2 GL DEBIT

        Query query3 = new Query(query, seq2,
                                    voucherYear,
                                    "A" + refNo2,
                                    instrumentYear,
                                    transactionPostingRequestDTO.getBranchCD(),
                                    null, null, null, null,
                                    insNo,
                                    transactionPostingRequestDTO.getCc(),
                                    transactionPostingRequestDTO.getBatchID(),
                                    amount,
                                    exchangeRate,
                                    localEquivalent,
                                    transactionPostingRequestDTO.getUserID(),
                                    transactionPostingRequestDTO.getRemarks(),
                                    gl2.getMainHD(),
                                    gl2.getSubHD1(),
                                    gl2.getSubHD2(),
                                    gl2.getIden(),
                                    gl2.getRunNo(),
                                    gl2.getCheckDigit(),
                                    "GL",
                                    20999,
                                    transactionPostingRequestDTO.getIdType(),
                                    transactionPostingRequestDTO.getIdNo(),
                                    transactionPostingRequestDTO.getCustomer_name(),
                                    ftrID);


        String refNo2_2 = String.valueOf(Integer.parseInt(refNo2) + 1);

        if (gl3 == null)
        {
            throw new TransactionPostingException("GL account not found");
        }


        // LEG 4 - BRANCH 2 GL CREDIT

        Query query4 = new Query(query, seq2,
                                    voucherYear,
                                    "A" + refNo2_2,
                                    instrumentYear,
                                    transactionPostingRequestDTO.getBranchCD(),
                                    null, null, null, null,
                                    transactionPostingRequestDTO.getInsNo(),
                                    transactionPostingRequestDTO.getCc(),
                                    transactionPostingRequestDTO.getBatchID(),
                                    amount * -1,
                                    exchangeRate,
                                    localEquivalent,
                                    transactionPostingRequestDTO.getUserID(),
                                    transactionPostingRequestDTO.getRemarks(),
                                    gl3.getMainHD(),
                                    gl3.getSubHD1(),
                                    gl3.getSubHD2(),
                                    gl3.getIden(),
                                    gl3.getRunNo(),
                                    gl3.getCheckDigit(),
                                    "GL",
                                    40401,
                                    transactionPostingRequestDTO.getIdType(),
                                    transactionPostingRequestDTO.getIdNo(),
                                    transactionPostingRequestDTO.getCustomer_name(),
                                    ftrID);    
                                           
    QueryBatch qb1 = new QueryBatch();

    qb1.AddQuery(query1);
    qb1.AddQuery(query2);
    qb1.AddQuery(query3);
    qb1.AddQuery(query4);

    executeBatch.executeQueries(qb1, connection);

    updateChequeStatus(transactionPostingRequestDTO, connection, accNo);

    updateAvailableBalance(transactionPostingRequestDTO, connection, accNo);

    updateGLBalance(transactionPostingRequestDTO, connection, accNo.getBranchCode(), gl1, gl2, gl3);

    updateBatch(transactionPostingRequestDTO, connection);

    addTransactionExceptions(transactionPostingRequestDTO, connection, accNo.getBranchCode(), refNo1, ftrID);
                                    
    addTransactionPurpose(transactionPostingRequestDTO, connection, accNo.getBranchCode(), refNo1, ftrID); 

    }
    catch(Exception e)
    {
        throw new RuntimeException(e);            
    }
    }
    
    public String generateSequence(Connection connection, String name) 
    {

        Map<String, String> queryMapObj = null;

        queryMapObj = systemSelect.GetSequenceValue(name);

        String query = queryMapObj.get("queryString");

        try (PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getString(1);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate REF_NO", e);
        }

        throw new RuntimeException("Unable to generate REF_NO");
    }

    public Boolean updateChequeStatus(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo account)
    {

        String chequeNo = transactionPostingRequestDTO.getInsNo();
        String chequeBookNo = chequeNo.substring(0, chequeNo.length() - 1);
        String individualChequeNo = chequeNo.substring(chequeNo.length() - 1);

        //System.out.println(chequeBookNo);       // 10000
        //System.out.println(individualChequeNo); // 7


        Map<String, String> queryMapObj = null;

        queryMapObj = chequeBookUpdate.UpdateChequeStatus(individualChequeNo);

        String query = queryMapObj.get("queryString"); 

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, chequeBookNo);
            preparedStatement.setString(2, account.getBranchCode());
            preparedStatement.setString(3, account.getAccountType());
            preparedStatement.setString(4, account.getCustomerNo());
            preparedStatement.setString(5, account.getRunNo());
            preparedStatement.setString(6, account.getCheckDigit());

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) 
            {
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            throw new RuntimeException(e);           
        }
    }

    public Boolean updateAvailableBalance(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo)
    {

        Map<String, String> queryMapObj = null;

        queryMapObj = accountUpdate.UpdateAvailableBalance();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(2, accNo.getBranchCode());
            preparedStatement.setString(3, accNo.getAccountType());
            preparedStatement.setString(4, accNo.getCustomerNo());
            preparedStatement.setString(5, accNo.getRunNo());
            preparedStatement.setString(6, accNo.getCheckDigit());
            preparedStatement.setString(7, transactionPostingRequestDTO.getAmount());

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) 
            {
                return true;
            }
            return false;
            
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while updating available balance" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }

    public void updateGLBalance(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD,
                                GLDTO gl_leg2, GLDTO gl_leg3, GLDTO gl_leg4)
    {
        try
        {
        if (gl_leg2 == null || gl_leg3 == null || gl_leg4 == null) 
        {
            throw new TransactionPostingException("One or more GL accounts were not found");
        }
        
        Map<String, String> queryMapObj1 = null;

        queryMapObj1 = glUpdate.UpdateGL("CR");

        String queryLeg2_4 = queryMapObj1.get("queryString");

        Query query1 = new Query(queryLeg2_4, transactionPostingRequestDTO.getAmount(),
                                            gl_leg2.getMainHD(), gl_leg2.getSubHD1(), gl_leg2.getSubHD2(),
                                            gl_leg2.getIden(), gl_leg2.getRunNo(), gl_leg2.getCheckDigit(), branchCD);

        
        Map<String, String> queryMapObj2 = null;

        queryMapObj2 = glUpdate.UpdateGL("DR");

        String queryLeg3 = queryMapObj2.get("queryString");
        
        Query query2 = new Query(queryLeg3, transactionPostingRequestDTO.getAmount(),
                                            gl_leg3.getMainHD(), gl_leg3.getSubHD1(), gl_leg3.getSubHD2(),
                                            gl_leg3.getIden(), gl_leg3.getRunNo(), gl_leg3.getCheckDigit(), 
                                            transactionPostingRequestDTO.getBranchCD());

        
        Query query3 = new Query(queryLeg2_4, transactionPostingRequestDTO.getAmount(),
                                            gl_leg4.getMainHD(), gl_leg4.getSubHD1(), gl_leg4.getSubHD2(),
                                            gl_leg4.getIden(), gl_leg4.getRunNo(), gl_leg4.getCheckDigit(), 
                                            transactionPostingRequestDTO.getBranchCD());

        QueryBatch qb = new QueryBatch();

        qb.AddQuery(query1);
        qb.AddQuery(query2);
        qb.AddQuery(query3);

        executeBatch.executeQueries(qb, connection);
    }
    catch (Exception e) 
    {
        logger.error("Unexpected error occurred while updating available balance" + transactionPostingRequestDTO.toString(), e);
        throw new RuntimeException(e);          
    }
    }

    public Boolean updateBatch(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = batchUpdateobj.UpdateBatchBalance();

        String query = queryMapObj.get("queryString");
        
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(2, transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(3, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setString(4, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(5, transactionPostingRequestDTO.getBranchCD());

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) 
            {
                return true;
            }
            return false;    
            
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while updating batch" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }


    public Boolean addTransactionExceptions(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        logger.info("Instrument No: " + transactionPostingRequestDTO.getInsNo());
        logger.info("Branch Code: " + transactionPostingRequestDTO.getBranchCD());
        List<String> tran = getTransaction(transactionPostingRequestDTO, connection, branchCD, "A"+refNo, ftrID);

        if (tran == null) 
        {
            throw new TransactionPostingException("Transaction not found");
        }


        Map<String, String> queryMapObj = null;

        queryMapObj = transactionExceptionInsert.InsertTransactionException();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, ftrID);
            preparedStatement.setString(2, tran.get(0));
            preparedStatement.setString(3, transactionPostingRequestDTO.getBranchCD());
            preparedStatement.setString(4, tran.get(1));     
            
            int rowsUpdated = preparedStatement.executeUpdate();
                        
            if (rowsUpdated > 0) 
            {
                return true;
            } 
            else 
            {
                //can not add transaction exception
                return false;
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while adding transaction exception" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }


    public Boolean addTransactionPurpose(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        String purposeID = getPurposeID(transactionPostingRequestDTO, connection);
        List<String> tran = getTransaction(transactionPostingRequestDTO, connection, branchCD, "A"+refNo, ftrID);

        Map<String, String> queryMapObj = null;

        queryMapObj = transactionPurposeInsert.InsertTransactionPurpose();

        String query = queryMapObj.get("queryString");

        if(purposeID == null || tran == null)
        {
            return false;
        }
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, purposeID);
            preparedStatement.setString(2, "A"+refNo);
            preparedStatement.setString(3, tran.get(0));
            preparedStatement.setString(4, transactionPostingRequestDTO.getBranchCD());
            preparedStatement.setString(5, tran.get(1));
            preparedStatement.setString(6, transactionPostingRequestDTO.getOtherpurpose());

            int rowsUpdated = preparedStatement.executeUpdate();

            if(rowsUpdated > 0)
            {
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while adding transaction purpose" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);              
        }
    }

    public String getPurposeID(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = purposeSelect.GetPurpose();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getPurpose());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    return resultSet.getString("PURPOSE_ID");
                }
                else
                {
                    return null;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while fetching purpose ID" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }


    public List<String> getTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        
        Map<String, String> queryMapObj = null;

        queryMapObj = transactionSelect.GetTransactionDetails();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(2, branchCD);
            preparedStatement.setInt(3, 20401);
            preparedStatement.setString(4, refNo);
            preparedStatement.setString(5, ftrID);

            logger.info("Searching transaction:");
logger.info("Instrument No: " + transactionPostingRequestDTO.getInsNo());
logger.info("Branch Code: " + branchCD);
logger.info("REF_NO: " + refNo);
logger.info("FTR_ID: " + ftrID);

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    List<String> tran = new ArrayList<>();

                    tran.add(resultSet.getString("TRAN_NO"));
                    tran.add(resultSet.getString("POST_DATE"));

                    return tran;
                }
                else
                {
                    return null;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while getting transaction" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);   
        }
    }
}
