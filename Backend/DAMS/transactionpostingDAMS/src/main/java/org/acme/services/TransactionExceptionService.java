package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import org.acme.database.Datasources;
import org.acme.dto.GLDTO;
import org.acme.dto.TransactionExceptionReqeustDTO;
import org.acme.dto.TransactionExceptionResponseDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionPostingResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.querystore.select.AccountTypeSelect;
import org.acme.querystore.select.BranchSelect;
import org.acme.querystore.select.TransactionSelect;
import org.acme.querystore.select.UserSelect;
import org.acme.utils.AccountUtils;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class TransactionExceptionService 
{
    @Inject 
    Datasources datasource;

    @Inject 
    SplitAccNo splitAccNo;

    @Inject 
    Logger logger;

    @Inject 
    BranchSelect branchSelect;

    @Inject 
    UserSelect userSelect;

    @Inject 
    AccountTypeSelect accountTypeSelect;

    @Inject 
    TransactionSelect transactionSelect;

    @Inject 
    AccountUtils accountUtils;
    
    public TransactionExceptionResponseDTO getTransactionException(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            SplitAccNo accNo = splitAccNo.splitAccNo(transactionExceptionReqeustDTO.getAccNo());


            if(IsBranchAD(transactionExceptionReqeustDTO, connection))
            {
                if(AreFundsAvailable(transactionExceptionReqeustDTO, connection, accNo))
                {
                    if(Double.parseDouble(transactionExceptionReqeustDTO.getLocalEQ()) < 10000000)
                    {
                        if(IsAccountLimit(transactionExceptionReqeustDTO, connection, accNo))
                        {
                            String message = IsBranchLimit(transactionExceptionReqeustDTO, connection, accNo);
                                if(message.equals("Clear"))
                                {
                                    if(IsPostingLimit(transactionExceptionReqeustDTO, connection))
                                    {    
                                        String popupmessage = null;
                                        if (Double.parseDouble(transactionExceptionReqeustDTO.getLocalEQ()) >= 3000000) 
                                        {
                                            popupmessage = "Amount greater than or equal to 3 million";
                                        }                                                             
                                        return new TransactionExceptionResponseDTO("Transaction Successfull", 
                                                                                        popupmessage, 
                                                                                        "122", 
                                                                                        "Inter Branch Transaction", 
                                                                                        "Requires Authorization");            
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
                                    throw new TransactionPostingException(message);
                                    //return new TransactionPostingResponseDTO("Branch debit limit exceed", null);
                                }
                        }
                        else
                        {
                            throw new TransactionPostingException("Account debit limit exceed");
                        }
                    }
                    else
                    {
                        throw new TransactionPostingException("Transaction above 10 million");
                    }

                    
                }
                else
                {
                    throw new TransactionPostingException("Insufficiant Funds");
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
    
    
    public Boolean IsBranchAD(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = branchSelect.GetAD();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionExceptionReqeustDTO.getBranchCD());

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
            logger.error("Unexpected error occurred while Branch AD" + transactionExceptionReqeustDTO.toString(), e);
            throw new TransactionPostingException("Unexpected error occurred while Branch AD");
            //throw new RuntimeException(e);        
        }
    }

    public Boolean IsPostingLimit(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection)
    {

        Map<String, String> queryMapObj = null;

        queryMapObj = userSelect.GetPostingLimit();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionExceptionReqeustDTO.getUserID());
            preparedStatement.setString(2, transactionExceptionReqeustDTO.getBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if((resultSet.next()) && 
                ((resultSet.getDouble("POSTING_LIMIT_DR")) > Double.parseDouble(transactionExceptionReqeustDTO.getAmount())))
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
            logger.error("Unexpected error occurred while getting posting limit" + transactionExceptionReqeustDTO.toString(), e);
            throw new RuntimeException(e);        
        }
    }

    public Boolean IsAccountLimit(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection, SplitAccNo accNo)
    {

        Map<String, String> queryMapObj = null;

        queryMapObj = accountTypeSelect.GetDrAccountLimit();

        String query = queryMapObj.get("queryString");

        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, accNo.getAccountType());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if((resultSet.next()) && 
                ((resultSet.getDouble("DR_ACCOUNT_LIMIT")) >= Double.parseDouble(transactionExceptionReqeustDTO.getLocalEQ())))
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
            logger.error("Unexpected error occurred while Branch AD" + transactionExceptionReqeustDTO.toString(), e);
            throw new RuntimeException(e);        
        }
    }
    
    public String IsBranchLimit(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection, SplitAccNo accNo)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = branchSelect.GetBranchLimitDR();

        String query = queryMapObj.get("queryString");


        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, accNo.getBranchCode());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    Map<String, String> queryMapObj2 = null;

                    queryMapObj2 = transactionSelect.GetBranchLimit();

                    String query2 = queryMapObj2.get("queryString");

                    LocalDate today = LocalDate.now(ZoneId.of("Asia/Karachi"));

                    LocalDateTime todayTimestamp = today.atStartOfDay();                    
                    try(PreparedStatement preparedStatement2 = connection.prepareStatement(query2))
                    {
                        preparedStatement2.setString(1, accNo.getBranchCode());
                        preparedStatement2.setString(2, accNo.getAccountType());
                        preparedStatement2.setString(3, accNo.getCustomerNo());
                        preparedStatement2.setString(4, accNo.getRunNo());
                        preparedStatement2.setString(5, accNo.getCheckDigit());
                        preparedStatement2.setTimestamp(6, java.sql.Timestamp.valueOf(todayTimestamp));
                        preparedStatement2.setString(7, transactionExceptionReqeustDTO.getCc());

                        try(ResultSet resultSet2 = preparedStatement2.executeQuery())
                        {
                            if(resultSet2.next())
                            {
                                Double branchDRLimit = resultSet.getDouble("BRANCH_LIMIT_DR");
                                if(branchDRLimit > Double.parseDouble(resultSet2.getString("TODAY_TRANSACTION")))
                                {
                                    //String query2 = "SELECT BRANCH_TRANSACTION_LIMIT_DR FROM BRANCH WHERE BRANCH_CODE = ?;";
                                    
                                    Double branchTransactionDRLimit = resultSet.getDouble("BRANCH_TRANSACTION_LIMIT_DR");
                                    logger.info(branchTransactionDRLimit);
                                    if(branchTransactionDRLimit > Double.parseDouble(transactionExceptionReqeustDTO.getLocalEQ()))
                                    {
                                        return "Clear";
                                    }
                                    else
                                    {
                                        return "Amount Exceed Branch per Transaction Debit Limit";
                                    }       

                                }
                                else
                                {
                                    return "Amount Exceed Branch Debit Limit";
                                }
                            }
                        }
                    }  
                }
            }
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while branch limits validation" + transactionExceptionReqeustDTO.toString(), e);
            throw new RuntimeException(e);          
        }
        return "Error checking branch limit";
    }

    public Boolean AreFundsAvailable(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection, SplitAccNo accNo)
    {
        try 
        {
            if(accountUtils.getAvailableBalance(transactionExceptionReqeustDTO.getCc(), connection, accNo) >= Double.parseDouble(transactionExceptionReqeustDTO.getLocalEQ()))
            {
                return true;
            }
            return false;
        } 
        catch (Exception e) 
        {
            logger.error("Unexpected error occurred while cheque validation" + transactionExceptionReqeustDTO.toString(), e);
            throw new RuntimeException(e);         
        }
    }

}
