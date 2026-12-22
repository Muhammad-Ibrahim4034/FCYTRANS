
package org.acme.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.acme.QueryStore.CurrencyQuery;
import org.acme.database.Datasources;
import org.acme.dto.CurrencyDTO;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class CurrencyService {

    @Inject
    Logger logger;

    @Inject
    Datasources datasource;

    @Inject
    CurrencyQuery currencyQuery;

    public List<CurrencyDTO> GetAllCurrencies() {

        List<CurrencyDTO> currencyList = new ArrayList<>();

        try (Connection connection = datasource.getConnection()) {

            Map<String, String> queryMapObj =
                    currencyQuery.GetAllCurrencies();

            String query = queryMapObj.get("queryString");

            try (PreparedStatement preparedStatement =
                    connection.prepareStatement(query)) {

                try (ResultSet resultSet =
                        preparedStatement.executeQuery()) {

                    while (resultSet.next()) {

                        CurrencyDTO currency = new CurrencyDTO(
                                resultSet.getString("CURRENCY_CODE"),
                                resultSet.getString("CURRENCY_NAME")
                        );

                        currencyList.add(currency);
                    }
                }
            }

        } catch (Exception e) {

            logger.error("Error retrieving currencies", e);
            throw new RuntimeException(e);
        }

        return currencyList;
    }
}
