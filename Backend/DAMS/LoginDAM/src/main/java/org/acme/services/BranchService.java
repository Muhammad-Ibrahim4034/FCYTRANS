
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.acme.QueryStore.BranchQuery;
import org.acme.database.Datasources;
import org.acme.dto.BranchDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class BranchService {

    @Inject
    Logger logger;

    @Inject
    Datasources datasource;

    @Inject
    BranchQuery branchQuery;

    public List<BranchDTO> GetAllBranches() {

        List<BranchDTO> branchList = new ArrayList<>();

        try (Connection connection = datasource.getConnection()) {

            Map<String, String> queryMapObj =
                    branchQuery.GetAllBranches();

            String query = queryMapObj.get("queryString");

            try (PreparedStatement preparedStatement =
                    connection.prepareStatement(query)) {

                try (ResultSet resultSet =
                        preparedStatement.executeQuery()) {

                    while (resultSet.next()) {

                        BranchDTO branch = new BranchDTO(
                                resultSet.getString("BRANCH_NAME"),
                                resultSet.getString("BRANCH_CODE"),
                                resultSet.getBoolean("BRANCH_AD")
                        );

                        branchList.add(branch);
                    }
                }
            }

        } catch (Exception e) {

            logger.error("Error retrieving branches", e);
            throw new RuntimeException(e);
        }

        return branchList;
    }
}
