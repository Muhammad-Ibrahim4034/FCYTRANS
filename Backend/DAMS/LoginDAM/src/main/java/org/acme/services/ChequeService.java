package org.acme.services;

import org.acme.database.Datasources;
import org.acme.dto.AccountDetailRequestDTO;
import org.acme.dto.AccountDetailResponseDTO;
import org.acme.utils.SplitAccNo;
import org.jboss.logging.Logger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped 
public class ChequeService {
    @Inject 
    Logger loggerObj;

    @Inject 
    Datasources datasource;

    @Inject 
    SplitAccNo splitAcc;

    public AccountDetailResponseDTO getAccountDetails(AccountDetailRequestDTO accountDetailRequestDTO)
    {
        SplitAccNo account = splitAcc.splitAccNo(accountDetailRequestDTO.getAccNo());

        
        

    }

}
