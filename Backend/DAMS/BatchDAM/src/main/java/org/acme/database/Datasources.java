
package org.acme.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.logging.Logger;

import io.agroal.api.AgroalDataSource;

@ApplicationScoped  
public class Datasources {

    @Inject
    AgroalDataSource conventionalDataSource;

    @Inject
    Logger logger;

    public Connection getConnection() throws SQLException {
        if (conventionalDataSource == null) {
            logger.error("Database source is not available.");
            throw new SQLException("AgroalDataSource is null. Database connection cannot be established.");
        }
        

        Connection connection = conventionalDataSource.getConnection();
        
        if (connection == null) {
            logger.error("Failed to retrieve a database connection.");
            throw new SQLException("Failed to retrieve a database connection.");
        }
        try (PreparedStatement schemaStatement =
             connection.prepareStatement(
                 "SET CURRENT SCHEMA = 'FCYTRANSACTION'")) {

        schemaStatement.execute();
    }

        return connection;
    }


}





