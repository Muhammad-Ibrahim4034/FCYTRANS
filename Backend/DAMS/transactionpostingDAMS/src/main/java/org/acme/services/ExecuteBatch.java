package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;


import org.acme.dto.Query;
import org.acme.dto.QueryBatch;
import org.jboss.logging.Logger;

import com.ibm.db2.jcc.am.BatchUpdateException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class ExecuteBatch 
{

    @Inject 
    Logger logger;
    
    public void executeQueries(QueryBatch queryBatch, Connection con) 
    {

        try
        {

            PreparedStatement ps = null;
            String currentSql = null;

            try 
            {
                for (Query query : queryBatch.getQueries()) 
                {

                    if (query == null || query.getQueryString() == null || query.getQueryString().isBlank()) 
                    {
                        throw new IllegalArgumentException("Invalid query");
                    }

                    if (!query.getQueryString().equals(currentSql)) 
                    {

                        if (ps != null) 
                        {
                            executeBatchAndValidate(ps);
                            ps.close();
                        }

                        currentSql = query.getQueryString();
                        ps = con.prepareStatement(currentSql);
                    }

                    ps.clearParameters();

                    List<Object> params = query.getParams();

                    for (int i = 0; i < params.size(); i++) 
                    {
                        ps.setObject(i + 1, params.get(i));
                    }

                    ps.addBatch();
                }

                if (ps != null) 
                {
                    executeBatchAndValidate(ps);
                }

            } 
            finally 
            {
                if (ps != null) 
                {
                    ps.close();
                }
            }

        } 
        catch (SQLException e)
        {
            logger.error("Batch execution failed: " + e.getMessage(), e);

            SQLException next = e.getNextException();

            while (next != null)
            {
                logger.error("DB2 Batch Error: " + next.getMessage(), next);
                next = next.getNextException();
            }

            throw new IllegalStateException("Batch execution failed", e);
        }
    }

    private void executeBatchAndValidate(PreparedStatement ps) throws SQLException
    {
        try
        {
            int[] results = ps.executeBatch();

            for (int i = 0; i < results.length; i++)
            {
                logger.info("Batch item " + (i + 1) + " result: " + results[i]);
            }
        }
        catch (BatchUpdateException e)
        {
            int[] results = e.getUpdateCounts();

            for (int i = 0; i < results.length; i++)
            {
                logger.error("Batch item " + (i + 1) + " result: " + results[i]);
            }

            throw e;
        }
    }

}
