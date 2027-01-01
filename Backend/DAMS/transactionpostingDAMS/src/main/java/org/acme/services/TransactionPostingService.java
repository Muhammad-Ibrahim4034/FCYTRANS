package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import org.acme.database.Datasources;
import org.acme.dto.GLDTO;
import org.acme.dto.TransactionPostingRequestDTO;
import org.acme.dto.TransactionPostingResponseDTO;
import org.acme.exceptions.TransactionPostingException;
import org.acme.querystore.select.AccountTypeSelect;
import org.acme.querystore.select.BranchSelect;
import org.acme.querystore.select.GLSelect;
import org.acme.querystore.select.SystemSelect;
import org.acme.querystore.select.TransactionExceptionSelect;
import org.acme.querystore.select.UserSelect;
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

    @Inject 
    ExecuteBatch executeBatch;

    @Inject
    TransactionWriter transactionWriter;

    @Inject 
    BranchSelect branchSelect;

    @Inject 
    UserSelect userSelect;

    @Inject 
    AccountTypeSelect accountTypeSelect;

    @Inject 
    GLSelect glSelect;

    @Inject 
    SystemSelect systemSelect;

    @Inject 
    TransactionExceptionSelect transactionExceptionSelect;

    public TransactionPostingResponseDTO postTransaction(TransactionPostingRequestDTO transactionPostingRequestDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            logger.info("========== POST TRANSACTION REQUEST ==========");
logger.info("DTO: " + transactionPostingRequestDTO);
logger.info("ID Type: " + transactionPostingRequestDTO.getIdType());
logger.info("ID No: " + transactionPostingRequestDTO.getIdNo());
logger.info("Customer Name: " + transactionPostingRequestDTO.getCustomer_name());
logger.info("==============================================");
            SplitAccNo accNo = splitAccNo.splitAccNo(transactionPostingRequestDTO.getAccNo());

            String refNo1 = generateSequence(connection, "FCYTRANSACTION.REF_NO_SEQUENCE_2_1");
            String refNo2 = generateSequence(connection, "FCYTRANSACTION.REF_NO_SEQUENCE_2_2");
            String ftrID = generateSequence(connection, "FCYTRANSACTION.FTR_ID_SEQUENCE");

            String ins = generateSequence(connection, "Mo_instrument_no");
            logger.info("INS Test 1 = " + ins);

                                    //transactionPosted(transactionPostingRequestDTO, connection, accNo, refNo1, refNo2, ftrID, ins);
                                    
            GLDTO gl1 = getGL(transactionPostingRequestDTO.getCc(), connection, 
                                accNo.getBranchCode(), "M");

            GLDTO gl2 = getGL(transactionPostingRequestDTO.getCc(), connection, 
                                transactionPostingRequestDTO.getBranchCD(), "M");

            GLDTO gl3 = getGL(transactionPostingRequestDTO.getCc(), connection, 
                                transactionPostingRequestDTO.getBranchCD(), "A");

            transactionWriter.postWrites(transactionPostingRequestDTO, accNo, refNo1, refNo2, ftrID, ins, gl1, gl2, gl3);
                                    
            List<String> exp = getException(ftrID, connection);

            String exceptionID = null;
            String exceptionMessage = null;

            if (exp != null && exp.size() >= 2) 
            {
                exceptionID = exp.get(0);
                exceptionMessage = exp.get(1);
            }                                                                
            return new TransactionPostingResponseDTO("Transaction Successfull", ftrID);                          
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

    public GLDTO getGL(String cc, Connection connection, String branchCD, String Iden)
    {
        
        Map<String, String> queryMapObj = null;

        queryMapObj = glSelect.GetGLAcc();

        String query = queryMapObj.get("queryString");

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

    public List<String> getException(String ftrID, Connection connection)
    {
        Map<String, String> queryMapObj = null;

        queryMapObj = transactionExceptionSelect.GetException();

        String query = queryMapObj.get("queryString");

        List<String> exp = new ArrayList<>();
        try(PreparedStatement preparedStatement = connection.prepareStatement(query))
        {
            preparedStatement.setString(1, ftrID);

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

}
