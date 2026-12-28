package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
    AccountUtils accountUtils;
    
    public TransactionExceptionResponseDTO getTransactionException(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            SplitAccNo accNo = splitAccNo.splitAccNo(transactionExceptionReqeustDTO.getAccNo());


            if(IsBranchAD(transactionExceptionReqeustDTO, connection))
            {
                if(Double.parseDouble(transactionExceptionReqeustDTO.getAmount()) < 10000000)
                {
                    if(IsBranchLimit(transactionExceptionReqeustDTO, connection).equals("Clear"))
                    {
                        if(IsPostingLimit(transactionExceptionReqeustDTO, connection))
                        {
                            if(IsAccountLimit(transactionExceptionReqeustDTO, connection, accNo))
                            {
                                if (AreFundsAvailable(transactionExceptionReqeustDTO, connection, accNo)) 
                                {
                                    String popupmessage = null;
                                    if (Double.parseDouble(transactionExceptionReqeustDTO.getAmount()) > 3000000) 
                                    {
                                        popupmessage = "Amount greater than 3 million";
                                    }                                                             
                                    return new TransactionExceptionResponseDTO("Transaction Successfull", 
                                                                            popupmessage, 
                                                                            "122", 
                                                                            "Inter Branch Transaction", 
                                                                            "Requires Authorization");           
                                    
                                    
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
                ((resultSet.getDouble("DR_ACCOUNT_LIMIT")) > Double.parseDouble(transactionExceptionReqeustDTO.getAmount())))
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
    
    public String IsBranchLimit(TransactionExceptionReqeustDTO transactionExceptionReqeustDTO, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = branchSelect.GetBranchLimitDR();

        String query = queryMapObj.get("queryString");


        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, transactionExceptionReqeustDTO.getBranchCD());

            try(ResultSet resultSet = preparedStatement.executeQuery())
            {
                if(resultSet.next())
                {
                    Double branchDRLimit = resultSet.getDouble("BRANCH_LIMIT_DR");
                    if(branchDRLimit > Double.parseDouble(transactionExceptionReqeustDTO.getAmount()))
                    {
                        //String query2 = "SELECT BRANCH_TRANSACTION_LIMIT_DR FROM BRANCH WHERE BRANCH_CODE = ?;";

                        
                        Double branchTransactionDRLimit = resultSet.getDouble("BRANCH_TRANSACTION_LIMIT_DR");

                        if(branchTransactionDRLimit > Double.parseDouble(transactionExceptionReqeustDTO.getAmount()))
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
            if(accountUtils.getAvailableBalance(transactionExceptionReqeustDTO.getCc(), connection, accNo) >= Double.parseDouble(transactionExceptionReqeustDTO.getAmount()))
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
