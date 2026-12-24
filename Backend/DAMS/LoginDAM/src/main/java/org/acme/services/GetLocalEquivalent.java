package org.acme.services;

import java.math.BigDecimal;

import org.acme.dto.LocalEquivalentrequestDTO;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class GetLocalEquivalent 
{
    public String getlocalequivalent(LocalEquivalentrequestDTO localEquivalentrequestDTO)
    {
        BigDecimal amount = new BigDecimal(localEquivalentrequestDTO.getAmount());
        BigDecimal exg_rate = new BigDecimal(localEquivalentrequestDTO.getExg_rate());

        BigDecimal localEquivalent = amount.multiply(exg_rate);

        return localEquivalent.toString();
    }
}
