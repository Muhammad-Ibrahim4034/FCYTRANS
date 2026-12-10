package org.acme.services;

import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import org.acme.database.Datasources;
import org.acme.dto.BatchOpenRequestDTO;


@ApplicationScoped 
public class MainService {
    @Inject 
    Logger logger;

    @Inject 
    Datasources datasource;

    public String OpenBatch(BatchOpenRequestDTO batchOpenRequestDTO)
    {
        try(Connection connection = datasource.getConnection())
        {
            String query = ""
        }
        return null;
    }
    
}


