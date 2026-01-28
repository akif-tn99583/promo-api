package com.technonext.promo_engine.clientService.walletService;

import com.technonext.promo_engine.clientService.walletService.request.TransactionRequest;
import com.technonext.promo_engine.clientService.walletService.response.TransactionResponse;
import com.technonext.promo_engine.model.common.ApiResponse;
import com.technonext.promo_engine.util.WebClientUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.technonext.promo_engine.util.Constant.*;

@Component
@RequiredArgsConstructor
@Log4j2
public class WalletServiceClient {

    private final WebClientUtils webClientUtils;

    public TransactionResponse createTransaction(
            TransactionRequest transactionRequest,
            String authToken
    ) {

        ParameterizedTypeReference<ApiResponse<TransactionResponse>> typeRef = new ParameterizedTypeReference<>() {
        };

        return webClientUtils.request(
                WALLET_SERVICE,
                CREATE_TRANSACTION,
                null,
                null,
                List.of(transactionRequest),
                HttpMethod.POST,
                typeRef,
                authToken
        ).getData();
    }

}
