package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.acme.database.Datasources;
import org.acme.dto.GLDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionPostingResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.utils.AccountUtils;
import org.acme.utils.SplitAccNo;


@ApplicationScoped 
public class TransactionPostingService 
{
    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;

    @Inject 
    SplitAccNo splitAccNo;

    @Inject 
    AccountUtils accountUtils;

    @Transactional(rollbackOn = Exception.class)
    public TransactionPostingResponseDTO postTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            SplitAccNo accNo = splitAccNo.splitAccNo(transactionPostingRequestDTO.getAccNo());

            String refNo1 = generateRefNo1(connection);
            String refNo2 = generateRefNo2(connection);
            String ftrID = generateFTRID(connection);

            if(IsBranchAD(transactionPostingRequestDTO, connection))
            {
                if(Double.parseDouble(transactionPostingRequestDTO.getAmount()) < 10000000)
                {
                    if(IsBranchLimit(transactionPostingRequestDTO, connection).equals("Clear"))
                    {
                        if(IsPostingLimit(transactionPostingRequestDTO, connection))
                        {
                            if(IsAccountLimit(transactionPostingRequestDTO, connection, accNo))
                            {
                                if (AreFundsAvailable(transactionPostingRequestDTO, connection, accNo)) 
                                {
                                    String popupmessage = null;
                                    if (Double.parseDouble(transactionPostingRequestDTO.getAmount()) > 3000000) 
                                    {
                                        popupmessage = "Amount greater than 3 million";
                                    }
                                    if(transactionPosted(transactionPostingRequestDTO, connection, accNo, refNo1, refNo2, ftrID))
                                    {
                                        if(updateChequeStatus(transactionPostingRequestDTO, connection, accNo))
                                        {
                                            if(updateAvailableBalance(transactionPostingRequestDTO, connection, accNo))
                                            {
                                                //Updating GL Balance
                                                String message = updateGLBalance(transactionPostingRequestDTO, connection, accNo.getBranchCode());
                                                if(message.equals("All Clear"))
                                                {
                                                    if(updateBatch(transactionPostingRequestDTO, connection))
                                                    {
                                                        if(addTransactionExceptions(transactionPostingRequestDTO, connection, accNo.getBranchCode(), refNo1, ftrID))
                                                        {
                                                            if(addTransactionPurpose(transactionPostingRequestDTO, connection, accNo.getBranchCode(), refNo1, ftrID))
                                                            {
                                                                List<String> exp = getException(refNo1, connection);

                                                                String exceptionID = null;
                                                                String exceptionMessage = null;

                                                                if (exp != null && exp.size() >= 2) {
                                                                    exceptionID = exp.get(0);
                                                                    exceptionMessage = exp.get(1);
                                                                }                                                                
                                                                return new TransactionPostingResponseDTO("Transaction Successfull", 
                                                                                                            popupmessage, 
                                                                                                            exceptionID, 
                                                                                                            exceptionMessage, 
                                                                                                            "Requires Authorization",
                                                                                                            refNo1);
                                                            }
                                                            else
                                                            {
                                                                // can not update purpose
                                                                throw new TransactionPostingException("Can not update purpose");
                                                                //return new TransactionPostingResponseDTO("Can not update purpose", null);
                                                            }
                                                        }
                                                        else
                                                        {
                                                            // error adding transaction exception
                                                            throw new TransactionPostingException("Error adding transaction exception");
                                                            //return new TransactionPostingResponseDTO("Error adding transaction exception", null);
                                                        }
                                                    }
                                                    else
                                                    {
                                                        //batch update problem
                                                        throw new TransactionPostingException("Error Updating Batch");
                                                        //return new TransactionPostingResponseDTO("Error Updating Batch", null);
                                                    }
                                                }
                                                else
                                                {
                                                    //error during gl update
                                                    throw new TransactionPostingException(message);
                                                    //return new TransactionPostingResponseDTO(message, popupmessage);
                                                }

                                            }
                                            else
                                            {
                                                //can not update available balance
                                                throw new TransactionPostingException("Error Updating available balance");
                                                //return new TransactionPostingResponseDTO("Error Updating available balance", null);
                                            }
                                        }
                                        else
                                        {
                                            //Can not update cheque status
                                            throw new TransactionPostingException("Error updating cheque status");
                                            //return new TransactionPostingResponseDTO("Error updating cheque status", null);
                                        }
                                    }
                                    else
                                    {
                                        throw new TransactionPostingException("Transaction posting failed");
                                        //throw new RuntimeException("Transaction posting failed");
                                        //return new TransactionPostingResponseDTO("Transaction Failed", popupmessage);
                                    }
                                }
                                else
                                {
                                    // insufficiant funds
                                    throw new TransactionPostingException("Insufficiant Funds");
                                    //return new TransactionPostingResponseDTO("Insufficiant Funds", null);
                                }
                            }
                            else
                            {
                                //Account debit limit exceed
                                throw new TransactionPostingException("Account debit limit exceed");
                                //return new TransactionPostingResponseDTO("Account debit limit exceed", null);
                            }
                        }
                        else
                        {
                            //User posting limit violates
                            throw new TransactionPostingException("User Posting limit exceed");
                            //return new TransactionPostingResponseDTO("User Posting limit exceed", null);
                        }
                    }
                    else
                    {
                        // branch limit violates
                        throw new TransactionPostingException("Branch debit limit exceed");
                        //return new TransactionPostingResponseDTO("Branch debit limit exceed", null);
                    }
                }
                else
                {
                    // transaction above 10 million
                    throw new TransactionPostingException("Transaction above 10 million");
                    //return new TransactionPostingResponseDTO("Transaction above 10 million", null);
                }
            }
            else
            {
                // branch not AD
                throw new TransactionPostingException("Branch not AD");
                //return new TransactionPostingResponseDTO("Branch not AD", null);
            }
        } 
        catch (TransactionPostingException e) 
        {
            throw e;
        }
        catch (Exception e) 
        {
            logger.error("Unexpected error while posting transaction", e);
            throw new TransactionPostingException("Unexpected error occurred while posting transaction", e);
        }
    }

    public Boolean IsBranchAD(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        String query = """
                SELECT BRANCH_AD FROM BRANCH WHERE BRANCH_CODE = ?;
                """;
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if((resultSet.next()) && (resultSet.getBoolean("BRANCH_AD")))
                {
                    return true;
                }
                else
                {
                    return false;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while Branch AD" + transactionPostingRequestDTO.toString(), e);
            throw new TransactionPostingException("Unexpected error occurred while Branch AD");
            //throw new RuntimeException(e);        
        }
    }

    public Boolean IsPostingLimit(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        String query = """
                    SELECT POSTING_LIMIT_DR FROM USERS WHERE USER_ID = ? AND BRANCH_CODE = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(2, transactionPostingRequestDTO.getBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if((resultSet.next()) && 
                ((resultSet.getDouble("POSTING_LIMIT_DR")) > Double.parseDouble(transactionPostingRequestDTO.getAmount())))
                {
                    return true;
                }
                else
                {
                    return false;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while getting posting limit" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);        
        }
    }

    public Boolean IsAccountLimit(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo)
    {
        String query = """
                SELECT DR_ACCOUNT_LIMIT FROM ACCOUNT_TYPE WHERE ACCOUNT_TYPE_ID = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, accNo.getAccountType());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if((resultSet.next()) && 
                ((resultSet.getDouble("DR_ACCOUNT_LIMIT")) > Double.parseDouble(transactionPostingRequestDTO.getAmount())))
                {
                    return true;
                }
                else
                {
                    return false;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while Branch AD" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);        
        }
    }
    
    public String IsBranchLimit(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        String query = "SELECT BRANCH_LIMIT_DR FROM BRANCH WHERE BRANCH_CODE = ?;";
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    Double branchDRLimit = resultSet.getDouble("BRANCH_LIMIT_DR");
                    if(branchDRLimit > Double.parseDouble(transactionPostingRequestDTO.getAmount()))
                    {
                        String query2 = "SELECT BRANCH_TRANSACTION_LIMIT_DR FROM BRANCH WHERE BRANCH_CODE = ?;";

                        try(PreparedStatement preparedStatement2 = connection.prepareStatement(query2))
                        {
                            preparedStatement2.setString(1, transactionPostingRequestDTO.getBranchCD());

                            try(ResultSet resultSet2 = preparedStatement2.executeQuery())
                            {
                                if(resultSet2.next())
                                {
                                    Double branchTransactionDRLimit = resultSet2.getDouble("BRANCH_TRANSACTION_LIMIT_DR");

                                    if(branchTransactionDRLimit > Double.parseDouble(transactionPostingRequestDTO.getAmount()))
                                    {
                                        return "Clear";
                                    }
                                    else
                                    {
                                        return "Amount Exceed Branch per Transaction Debit Limit";
                                    }
                                }
                            }
                        }

                    }
                    else
                    {
                        return "Amount Exceed Branch Debit Limit";
                    }
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while branch limits validation" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
        return "Error checking branch limit";
    }

    public Boolean AreFundsAvailable(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo)
    {
        try 
        {
            if(accountUtils.getAvailableBalance(transactionPostingRequestDTO, connection, accNo) >= Double.parseDouble(transactionPostingRequestDTO.getAmount()))
            {
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while cheque validation" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);         
        }
    }

    public Boolean transactionPosted(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo, String refNo1, String refNo2, String ftrID)
    {

        if (transactionLeg1(transactionPostingRequestDTO, connection, accNo, refNo1, ftrID)) 
        {
            String refNo1_2 = String.valueOf(Integer.parseInt(refNo1) + 1);
            if(transactionLeg2(transactionPostingRequestDTO, connection, accNo.getBranchCode(), refNo1_2, ftrID))
            {
                if(transactionLeg3(transactionPostingRequestDTO, connection, refNo2, ftrID))
                {
                    String refNo2_2 = String.valueOf(Integer.parseInt(refNo2) + 1);

                    if(transactionLeg4(transactionPostingRequestDTO, connection, refNo2_2, ftrID))
                    {
                        //update GL
                        return true;
                    }
                    else
                    {
                        // leg 4 failed
                    }
                }
                else
                {
                    // leg 3 failed
                }
            }
            else
            {
                //leg 2 failed
            }
        }
        else
        {
            //leg 1 failed
        }
        return false;
    } 
    

    public Boolean transactionLeg1(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo, String refNo, String ftrID)
    {
        String leg1 = """
                INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO , INSTRUMENT_YEAR, BRANCH_CODE, ACCOUNT_TYPE_ID, CUSTOMER_NO, RUN_NO,
                CHECK_DIGIT, INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID, AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, POST_DATE, REMARKS, 
                STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE, TRAN_CODE, RECIPIENT_ID_TYPE, RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID)
                VALUES (VARCHAR(NEXT VALUE FOR voucher_No_B1_Sequence), ?, ?, '-', ?, 
                ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, 'P40', 'CUSTOMER', CURRENT DATE, 20401, ?, ?, ?, ?);""";
        try(PreparedStatement preparedStatement = connection.prepareStatement(leg1))
        {
            double amount = Double.parseDouble(transactionPostingRequestDTO.getAmount()) * -1;
            preparedStatement.setString(1, String.valueOf(LocalDate.now().getYear()));
            preparedStatement.setString(2, "A"+refNo);
            preparedStatement.setString(3, accountUtils.extractYear(transactionPostingRequestDTO.getInsDate()));
            preparedStatement.setString(4, accNo.getBranchCode());
            preparedStatement.setString(5, accNo.getAccountType());
            preparedStatement.setString(6, accNo.getCustomerNo());
            preparedStatement.setString(7, accNo.getRunNo());
            preparedStatement.setString(8, accNo.getCheckDigit());
            preparedStatement.setString(9, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(10, transactionPostingRequestDTO.getCc());
            preparedStatement.setString(11, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setDouble(12, amount);
            preparedStatement.setDouble(13, Double.parseDouble(transactionPostingRequestDTO.getexg_rate()));
            preparedStatement.setDouble(14, Double.parseDouble(transactionPostingRequestDTO.getLocalEQ()));
            preparedStatement.setString(15, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(16, transactionPostingRequestDTO.getRemarks());
            preparedStatement.setString(17, transactionPostingRequestDTO.getID_type());
            preparedStatement.setString(18, transactionPostingRequestDTO.getID_No());
            preparedStatement.setString(19, transactionPostingRequestDTO.getCustomer_name());
            preparedStatement.setString(20, ftrID);

            int rowsUpdated = preparedStatement.executeUpdate();
                        
            if (rowsUpdated > 0) 
            {
                return true;
            } 
            else 
            {
                //first leg failed
                return false;
            }

        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while making leg 1 of transaction" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }
    
    public Boolean transactionLeg2(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        //Get GL Info
        GLDTO gl = getGL(transactionPostingRequestDTO.getCc(), connection, branchCD, "M");

        if (gl == null) 
        {
            throw new TransactionPostingException("GL account not found");
        }

        String leg2 = """
                        INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO, INSTRUMENT_YEAR, BRANCH_CODE, 
                        INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID, AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, 
                        POST_DATE, REMARKS, MAIN_HD, SUB_HD1, SUB_HD2, GL_IDEN, GL_RUN_NO, 
                        GL_CHECK_DIGIT, STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE, TRAN_CODE, RECIPIENT_ID_TYPE, 
                        RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID) VALUES (varchar(PREVIOUS VALUE FOR voucher_No_B1_Sequence), ?, 
                        ?, '-', ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, ?, ?, ?, ?, ?, 
                        ?, 'P40', 'GL', CURRENT DATE, 40999, ?, ?, ?, ?);""";


        try(PreparedStatement preparedStatement = connection.prepareStatement(leg2))
        {
            double amount = Double.parseDouble(transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(1, String.valueOf(LocalDate.now().getYear()));
            preparedStatement.setString(2, "A"+refNo);
            preparedStatement.setString(3, accountUtils.extractYear(transactionPostingRequestDTO.getInsDate()));
            preparedStatement.setString(4, branchCD);
            preparedStatement.setString(5, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(6, transactionPostingRequestDTO.getCc());
            preparedStatement.setString(7, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setDouble(8, amount);
            preparedStatement.setDouble(9, Double.parseDouble(transactionPostingRequestDTO.getexg_rate()));
            preparedStatement.setDouble(10, Double.parseDouble(transactionPostingRequestDTO.getLocalEQ()));
            preparedStatement.setString(11, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(12, transactionPostingRequestDTO.getRemarks());
            preparedStatement.setString(13, gl.getMainHD());
            preparedStatement.setString(14, gl.getSubHD1());
            preparedStatement.setString(15, gl.getSubHD2());
            preparedStatement.setString(16, gl.getIden());
            preparedStatement.setString(17, gl.getRunNo());
            preparedStatement.setString(18, gl.getCheckDigit());
            preparedStatement.setString(19, transactionPostingRequestDTO.getID_type());
            preparedStatement.setString(20, transactionPostingRequestDTO.getID_No());
            preparedStatement.setString(21, transactionPostingRequestDTO.getCustomer_name());
            preparedStatement.setString(22, ftrID);

            int rowsUpdated = preparedStatement.executeUpdate();
                        
            if (rowsUpdated > 0) 
            {
                return true;
            } 
            else 
            {
                //2nd leg failed
                return false;
            }

        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while making leg 2 of transaction" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }

    public Boolean transactionLeg3(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String refNo, String ftrID)
    {
        //Get GL Info
        GLDTO gl = getGL(transactionPostingRequestDTO.getCc(), connection, transactionPostingRequestDTO.getBranchCD(), "M");

        if (gl == null) 
        {
            throw new TransactionPostingException("GL account not found");
        }

        String leg3 = """
                        INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO, INSTRUMENT_YEAR, BRANCH_CODE, 
                        INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID, AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, 
                        POST_DATE, REMARKS, MAIN_HD, SUB_HD1, SUB_HD2, GL_IDEN, GL_RUN_NO, 
                        GL_CHECK_DIGIT, STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE, TRAN_CODE, RECIPIENT_ID_TYPE, 
                        RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID)
                        VALUES (varchar(NEXT VALUE FOR voucher_No_B2_Sequence), ?, ?,
                        '-', ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, ?, ?, ?, ?, ?, 
                        ?, 'P40', 'GL', CURRENT DATE, 20999, ?, ?, ?, ?);""";


        try(PreparedStatement preparedStatement = connection.prepareStatement(leg3))
        {
            double amount = Double.parseDouble(transactionPostingRequestDTO.getAmount()) * -1;
            preparedStatement.setString(1, String.valueOf(LocalDate.now().getYear()));
            preparedStatement.setString(2, "A"+refNo);
            preparedStatement.setString(3, accountUtils.extractYear(transactionPostingRequestDTO.getInsDate()));
            preparedStatement.setString(4, transactionPostingRequestDTO.getBranchCD());
            preparedStatement.setString(5, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(6, transactionPostingRequestDTO.getCc());
            preparedStatement.setString(7, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setDouble(8, amount);
            preparedStatement.setDouble(9, Double.parseDouble(transactionPostingRequestDTO.getexg_rate()));
            preparedStatement.setDouble(10, Double.parseDouble(transactionPostingRequestDTO.getLocalEQ()));
            preparedStatement.setString(11, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(12, transactionPostingRequestDTO.getRemarks());
            preparedStatement.setString(13, gl.getMainHD());
            preparedStatement.setString(14, gl.getSubHD1());
            preparedStatement.setString(15, gl.getSubHD2());
            preparedStatement.setString(16, gl.getIden());
            preparedStatement.setString(17, gl.getRunNo());
            preparedStatement.setString(18, gl.getCheckDigit());
            preparedStatement.setString(19, transactionPostingRequestDTO.getID_type());
            preparedStatement.setString(20, transactionPostingRequestDTO.getID_No());
            preparedStatement.setString(21, transactionPostingRequestDTO.getCustomer_name());
            preparedStatement.setString(22, ftrID);

            int rowsUpdated = preparedStatement.executeUpdate();
                        
            if (rowsUpdated > 0) 
            {
                return true;
            } 
            else 
            {
                //3rd leg failed
                return false;
            }

        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while making leg 3 of transaction" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }

    public Boolean transactionLeg4(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String refNO, String ftrID)
    {
        //Get GL Info
        GLDTO gl = getGL(transactionPostingRequestDTO.getCc(), connection, transactionPostingRequestDTO.getBranchCD(), "A");

        if (gl == null) 
        {
            throw new TransactionPostingException("GL account not found");
        }

        String leg4 = """
                        INSERT INTO TRANSACTIONS (VOUCHER_NO, VOUCHER_YEAR, REF_NO, TRAN_NO, INSTRUMENT_YEAR, BRANCH_CODE, 
                        INSTRUMENT_NO, CURRENCY_CODE, BATCH_ID, AMOUNT, EXCHANGE_RATE, LOCAL_EQUIVALENT, POSTER_ID, 
                        POST_DATE, REMARKS, MAIN_HD, SUB_HD1, SUB_HD2, GL_IDEN, GL_RUN_NO, 
                        GL_CHECK_DIGIT, STATUS_CODE, TRAN_IDEN, TRANSACTION_DATE, TRAN_CODE, RECIPIENT_ID_TYPE, 
                        RECIPIENT_ID_NO, RECIPIENT_NAME, FTR_ID)
                        VALUES (varchar(previous VALUE FOR voucher_No_B2_Sequence), ?, ?,
                        '-', ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT DATE, ?, ?, ?, ?, ?, 
                        ?, ?, 'P40', 'GL', CURRENT DATE, 40401, ?, ?, ?, ?);""";


        try(PreparedStatement preparedStatement = connection.prepareStatement(leg4))
        {
            double amount = Double.parseDouble(transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(1, String.valueOf(LocalDate.now().getYear()));
            preparedStatement.setString(2, "A"+refNO);
            preparedStatement.setString(3, accountUtils.extractYear(transactionPostingRequestDTO.getInsDate()));
            preparedStatement.setString(4, transactionPostingRequestDTO.getBranchCD());
            preparedStatement.setString(5, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(6, transactionPostingRequestDTO.getCc());
            preparedStatement.setString(7, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setDouble(8, amount);
            preparedStatement.setDouble(9, Double.parseDouble(transactionPostingRequestDTO.getexg_rate()));
            preparedStatement.setDouble(10, Double.parseDouble(transactionPostingRequestDTO.getLocalEQ()));
            preparedStatement.setString(11, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(12, transactionPostingRequestDTO.getRemarks());
            preparedStatement.setString(13, gl.getMainHD());
            preparedStatement.setString(14, gl.getSubHD1());
            preparedStatement.setString(15, gl.getSubHD2());
            preparedStatement.setString(16, gl.getIden());
            preparedStatement.setString(17, gl.getRunNo());
            preparedStatement.setString(18, gl.getCheckDigit());
            preparedStatement.setString(19, transactionPostingRequestDTO.getID_type());
            preparedStatement.setString(20, transactionPostingRequestDTO.getID_No());
            preparedStatement.setString(21, transactionPostingRequestDTO.getCustomer_name());
            preparedStatement.setString(22, ftrID);

            int rowsUpdated = preparedStatement.executeUpdate();
                        
            if (rowsUpdated > 0) 
            {
                return true;
            } 
            else 
            {
                //4th leg failed
                return false;
            }

        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while making leg 3 of transaction" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);          
        }
    }

    public GLDTO getGL(String cc, Connection connection, String branchCD, String Iden)
    {
        String query = """
                SELECT IDEN, MAIN_HD, SUB_HD1, SUB_HD2, RUN_NO, CHECK_DIGIT FROM GENERAL_LEDGER
                WHERE BRANCH_CODE = ? AND CURRENCY_CODE = ? AND IDEN = ?;
                """;

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, branchCD);
            preparedStatement.setString(2, cc);
            preparedStatement.setString(3, Iden);
            System.out.println(preparedStatement);
            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    return new GLDTO(resultSet.getString("IDEN"), resultSet.getString("MAIN_HD"),
                                    resultSet.getString("SUB_HD1"), resultSet.getString("SUB_HD2"),
                                    resultSet.getString("RUN_NO"), resultSet.getString("CHECK_DIGIT"));
                }
                else
                {
                    return null;
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while finding GL " + e);
            throw new RuntimeException(e);            
        }
    }

    public Boolean updateChequeStatus(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo account)
    {

        String chequeNo = transactionPostingRequestDTO.getInsNo();
        String chequeBookNo = chequeNo.substring(0, chequeNo.length() - 1);
        String individualChequeNo = chequeNo.substring(chequeNo.length() - 1);

        //System.out.println(chequeBookNo);       // 10000
        //System.out.println(individualChequeNo); // 7

        String query = "UPDATE CHEQUE_BOOK SET CHEQUE_"+individualChequeNo+" = 'PAID' WHERE CB_NO = ? AND BRANCH_CODE  = ? AND ACCOUNT_TYPE_ID  = ? AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ?;";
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
            logger.error("Unexpected error occurred while updating cheque status" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);           
        }
    }

    public Boolean updateAvailableBalance(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, SplitAccNo accNo)
    {
        String query = """       
                    UPDATE ACCOUNT SET AVAILABLE_BALANCE = AVAILABLE_BALANCE - ? WHERE BRANCH_CODE = ? AND ACCOUNT_TYPE_ID = ?
                    AND CUSTOMER_NO = ? AND RUN_NO = ? AND CHECK_DIGIT = ? AND AVAILABLE_BALANCE >= ?;""";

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

    public String updateGLBalance(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD)
    {
        GLDTO gl_leg2 = getGL(transactionPostingRequestDTO.getCc(), connection, branchCD, "M");

        GLDTO gl_leg3 = getGL(transactionPostingRequestDTO.getCc(), connection, transactionPostingRequestDTO.getBranchCD(), "M");

        GLDTO gl_leg4 = getGL(transactionPostingRequestDTO.getCc(), connection, transactionPostingRequestDTO.getBranchCD(), "A");

        if (gl_leg2 == null || gl_leg3 == null || gl_leg4 == null) 
        {
            throw new TransactionPostingException("One or more GL accounts were not found");
        }

        if(updateGL(transactionPostingRequestDTO, connection, gl_leg2, branchCD, 2))
        {
            if(updateGL(transactionPostingRequestDTO, connection, gl_leg3, transactionPostingRequestDTO.getBranchCD(), 3))
            {
                if(updateGL(transactionPostingRequestDTO, connection, gl_leg4, transactionPostingRequestDTO.getBranchCD(), 4))
                {
                    return "All Clear";
                }
                else
                {
                    //can not update gl 4;
                    return "Error updating GL 4";
                }
            }
            else
            {
                // can not update gl 3
                return "Error updating GL 3";
            }
        }
        else
        {
            // can not update gl 2
            return "Error updating GL 2";
        }

    }


    public Boolean updateGL(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, GLDTO gl, String branchCD, int leg)
    {
        String queryLeg3 = """
                UPDATE GENERAL_LEDGER SET SHADOW_DR = SHADOW_DR + ? WHERE 
                MAIN_HD = ? AND SUB_HD1 = ? AND SUB_HD2 = ? AND IDEN = ? AND RUN_NO = ? AND CHECK_DIGIT = ?
                AND BRANCH_CODE = ?;""";
        
        String queryLeg2_4 = """
                UPDATE GENERAL_LEDGER SET SHADOW_CR = SHADOW_CR + ? WHERE 
                MAIN_HD = ? AND SUB_HD1 = ? AND SUB_HD2 = ? AND IDEN = ? AND RUN_NO = ? AND CHECK_DIGIT = ?
                AND BRANCH_CODE = ?;""";

        String query = null;
        if(leg == 2 || leg == 4)
        {
            query = queryLeg2_4;
        }
        else if(leg == 3)
        {
            query = queryLeg3;
        }

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {

            preparedStatement.setString(1, transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(2, gl.getMainHD());
            preparedStatement.setString(3, gl.getSubHD1());
            preparedStatement.setString(4, gl.getSubHD2());
            preparedStatement.setString(5, gl.getIden());
            preparedStatement.setString(6, gl.getRunNo());
            preparedStatement.setString(7, gl.getCheckDigit());
            preparedStatement.setString(8, branchCD);

            int rowsUpdated = preparedStatement.executeUpdate();
            if (rowsUpdated > 0) 
            {
                return true;
            }
            return false;    
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while updating GL" + transactionPostingRequestDTO.toString(), e);
            throw new RuntimeException(e);            
        }
    }

    public String generateRefNo1(Connection connection) 
    {

        String query = """
                SELECT NEXT VALUE FOR FCYTRANSACTION.REF_NO_SEQUENCE_2_1
                FROM SYSIBM.SYSDUMMY1
                """;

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

    public String generateRefNo2(Connection connection) 
    {

        String query = """
                SELECT NEXT VALUE FOR FCYTRANSACTION.REF_NO_SEQUENCE_2_2
                FROM SYSIBM.SYSDUMMY1
                """;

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


    public List<String> getException(String refNo, Connection connection)
    {
        String query = "SELECT E_ID, EXCEPTION_MESSAGE FROM TRANSACTION_EXCEPTION WHERE TRANSACTION_REF_NO = ?;";

        List<String> exp = new ArrayList<>();
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, "A"+refNo);

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    exp.add(resultSet.getString("E_ID"));
                    exp.add(resultSet.getString("EXCEPTION_MESSAGE"));
                    return exp;
                }
            }
            return null;
        } 
        catch (Exception e) 
        {
            throw new RuntimeException("Unable to generate REF_NO", e);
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

        String query = """
                INSERT INTO TRANSACTION_EXCEPTION (TRANSACTION_REF_NO, TRANSACTION_TRAN_NO, TRANSACTION_BRANCH_CODE, 
                TRANSACTION_POST_DATE, E_ID, EXCEPTION_MESSAGE)
                VALUES (?, ?, ?, ?, '122', 'Inter Branch Transaction');""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, "A"+refNo);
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

    public List<String> getTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        String query = """
                SELECT TRAN_NO, POST_DATE FROM TRANSACTIONS WHERE 
                INSTRUMENT_NO = ? AND BRANCH_CODE = ? AND TRAN_CODE = 20401 AND REF_NO = ? AND FTR_ID = ?;""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getInsNo());
            preparedStatement.setString(2, branchCD);
            preparedStatement.setString(3, refNo);
            preparedStatement.setString(4, ftrID);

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

    public Boolean updateBatch(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        String query = """
                UPDATE BATCH SET DR_AMOUNT = DR_AMOUNT + ? 
                WHERE BATCH_ID = ? AND USER_ID = ? AND BRANCH_CODE = ? AND BATCH_STATUS = 'OPEN';""";

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionPostingRequestDTO.getAmount());
            preparedStatement.setString(2, transactionPostingRequestDTO.getBatchID());
            preparedStatement.setString(3, transactionPostingRequestDTO.getUserID());
            preparedStatement.setString(4, transactionPostingRequestDTO.getBranchCD());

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

    public String getPurposeID(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection)
    {
        String query = "SELECT PURPOSE_ID FROM PURPOSE WHERE PURPOSE_NAME = ?;";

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

    public Boolean addTransactionPurpose(TransactionPostingRequestDTO transactionPostingRequestDTO, Connection connection, String branchCD, String refNo, String ftrID)
    {
        String purposeID = getPurposeID(transactionPostingRequestDTO, connection);
        List<String> tran = getTransaction(transactionPostingRequestDTO, connection, branchCD, "A"+refNo, ftrID);
        String query = """
                INSERT INTO TRANSACTION_PURPOSE (PURPOSE_ID, REF_NO, TRAN_NO, BRANCH_CODE, POST_DATE, OTHER_PURPOSE)
                VALUES (?, ?, ?, ?, ?, ?)""";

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

    public String generateFTRID(Connection connection)
    {
        String query = """
            SELECT NEXT VALUE FOR FCYTRANSACTION.FTR_ID_SEQUENCE
            FROM SYSIBM.SYSDUMMY1;
        """;

        try (
            PreparedStatement ps = connection.prepareStatement(query);
            ResultSet rs = ps.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getString(1);
            }
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to generate FTR_ID", e);
        }

        throw new RuntimeException("Unable to generate FTR_ID");
    }
}


