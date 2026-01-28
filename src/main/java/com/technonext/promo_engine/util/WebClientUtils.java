package com.technonext.promo_engine.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.promo_engine.config.ExternalServiceProperties;
import com.technonext.promo_engine.exception.ExternalServiceUnavailableException;
import com.technonext.promo_engine.exception.ForbiddenException;
import com.technonext.promo_engine.exception.NotFoundException;
import com.technonext.promo_engine.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import com.technonext.promo_engine.exception.*;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import static com.technonext.promo_engine.util.statusdictionary.GlobalErrorStatusDictionary.*;

import java.net.URI;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebClientUtils {

    private final WebClient.Builder webClientBuilder;
    private final ExternalServiceProperties externalServiceProperties;

    public <T> T request(
            String serviceName,
            String endpointKey,
            Map<String, String> pathVariables,
            Map<String, String> queryParams,
            Object requestBody,
            HttpMethod method,
            ParameterizedTypeReference<T> responseType,
            String token) {
        try {
            URI uri = buildUri(serviceName, endpointKey, pathVariables, queryParams);
            log.info("Request URI for {}: {}", serviceName, uri);
            WebClient.RequestBodySpec requestSpec = webClientBuilder.build()
                    .method(method)
                    .uri(uri)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Secret-Key", externalServiceProperties.getServices().get(serviceName).getSecretKey());

            if (token != null && !token.isEmpty()) {
                requestSpec = requestSpec.header("Authorization", token);
            }

            WebClient.ResponseSpec responseSpec = (method == HttpMethod.GET || requestBody == null)
                    ? requestSpec.retrieve()
                    : requestSpec.bodyValue(requestBody).retrieve();

            return responseSpec.bodyToMono(responseType).block();

        } catch (WebClientResponseException.BadRequest e) {
            throw new BadRequestAlertException(
                    BAD_REQUEST.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString()),
                    "promo-engine",
                    BAD_REQUEST.getStatusCode()
            );
        } catch (WebClientResponseException.Unauthorized e) { // 401
            throw new UnauthorizedException(
                    UNAUTHORIZED.getStatusCode(),
                    UNAUTHORIZED.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.Forbidden e) { // 403
            throw new ForbiddenException(
                    FORBIDDEN.getStatusCode(),
                    FORBIDDEN.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.NotFound e) {
            throw new NotFoundException(
                    DATA_NOT_FOUND.getStatusCode(),
                    DATA_NOT_FOUND.getMessage()
                            + ". Endpoint: " + endpointKey
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        } catch (WebClientResponseException.InternalServerError e) { //500
            throw new ExternalServiceUnavailableException(
                    SERVICE_UNAVAILABLE.getStatusCode(),
                    SERVICE_UNAVAILABLE.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getResponseBodyAsString())
            );
        }  catch (HttpMessageNotReadableException e) {
            throw new BadRequestAlertException(
                    BAD_REQUEST.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getMessage()),
                    "promo-engine",
                    BAD_REQUEST.getStatusCode()
            );
        } catch (Exception e) {
            throw new ExternalServiceUnavailableException(
                    EXTERNAL_SERVICE_UNAVAILABLE_ERROR.getStatusCode(),
                    EXTERNAL_SERVICE_UNAVAILABLE_ERROR.getMessage()
                            + ". Service: " + serviceName
                            + ". Ex: " + extractErrorMessage(e.getMessage())
            );
        }

    }

    private URI buildUri(
            String serviceName,
            String endpointKey,
            Map<String, String> pathVariables,
            Map<String, String> queryParams
    ) {

        String endpoint = externalServiceProperties.getFullUrl(serviceName, endpointKey);

        if (pathVariables != null) {
            for (Map.Entry<String, String> entry : pathVariables.entrySet()) {
                endpoint = endpoint.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(endpoint);

        if (queryParams != null && !queryParams.isEmpty()) {
            queryParams.forEach(builder::queryParam);
        }

        return builder.build().toUri();
    }

    private String extractErrorMessage(String rawMessage) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawMessage);
            if (root.has("message")) {
                return root.get("message").asText();
            }
        } catch (Exception ignore) {
        }

        return rawMessage;
    }
}
