package com.integra.customermgmt.infrastructure.services;

import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.integra.common.infrastrure.exception.customException.UpstreamServerException;
import com.integra.customermgmt.config.infrastructure.service.BankContext;
import com.integra.customermgmt.domain.model.KYC.BankDetails.Account;
import com.integra.customermgmt.domain.model.KYC.BankDetails.BankDetailsService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RestBankDetailsService implements BankDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(RestBankDetailsService.class);

    private WebClient.Builder webClientBuilder;
    private BankContext bankContext;

    public RestBankDetailsService(WebClient.Builder webClientBuilder, BankContext bankContext) {
        this.webClientBuilder = webClientBuilder;
        this.bankContext = bankContext;
    }

    public List<Map<String, String>> getBankDetails(String mobileNumber) {
        String path = bankContext.getBankEndpoint();
        path = path.replace("{mobileNumber}", mobileNumber);
        String url = bankContext.getHost() + path;

        try {
            List<Map<String, String>> response = webClientBuilder.build()
                    .post()
                    .uri(url)
                    .bodyValue(Map.of("mobile_number", mobileNumber))
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();

            return response;
        } catch (WebClientResponseException ex) {
            String errorMessage = ex.getResponseBodyAsString();

            String descriptionString = errorMessage.replaceAll(
                    "^\\{.?\"error_description\"\\s:\\s\"(.?)\".*}$",
                    "$1");
            throw new UpstreamServerException(descriptionString);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    private List<Account> parseAllAccounts(List<Map<String, String>> bankDetailsList) {
        List<Account> allAccounts = new ArrayList<>();
        for (Map<String, String> detailsMap : bankDetailsList) {
            allAccounts.addAll(parseAccounts(detailsMap));
        }
        return allAccounts;
    }

    private List<Account> parseAccounts(Map<String, String> bankDetailsMap) {
        List<Account> accounts = new ArrayList<>();
        String accountNumbers = bankDetailsMap.get("AccountNumber");
        String ifscCodes = bankDetailsMap.get("IFSCCode");

        if (accountNumbers != null && ifscCodes != null) {
            String[] accountNumberArr = accountNumbers.split(",");
            String[] ifscCodeArr = ifscCodes.split(",");
            int len = Math.min(accountNumberArr.length, ifscCodeArr.length);
            for (int i = 0; i < len; i++) {
                accounts.add(new Account(accountNumberArr[i].trim(), ifscCodeArr[i].trim()));
            }
        }

        return accounts;
    }

    @Override
    public List<Account> getListOfAccounts(String mobileNumber) {
        List<Map<String, String>> bankDetails = getBankDetails(mobileNumber);
        return parseAllAccounts(bankDetails);
    }
}