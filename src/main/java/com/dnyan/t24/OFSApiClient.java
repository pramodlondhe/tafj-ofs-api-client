package com.dnyan.t24;

import com.dnyan.t24.config.ApiClientException;
import com.dnyan.t24.config.ConfigManager;
import com.dnyan.t24.config.Injectable;
import com.dnyan.t24.domain.RequestBody;
import com.dnyan.t24.domain.ResponseBody;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.inject.Inject;
import com.google.inject.Singleton;

/**
 * A clean, reusable, thread-safe REST API client for executing POST calls.
 * This class reads configuration from environment variables (with properties fallback),
 * sends a JSON body, and returns the parsed 'ofsResponse' string from the server.
 */
@Slf4j
@Singleton
public class OFSApiClient extends Injectable {

    private final ObjectMapper mapper;
    private final ConfigManager configManager;
    private final HttpClient httpClient;

    @Inject
    public OFSApiClient(ConfigManager configManager) {
        this.configManager = configManager;
        this.mapper = new ObjectMapper();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }


    /**
     * Executes a POST request with JSON body and returns the OFS response string.
     *
     * @param serializedInput String input to be wrapped in JSON {"requestOfs": "<input>"}
     * @return ofsResponse from API response
     * @throws ApiClientException if any network, parsing, or server error occurs
     */
    public String send(String serializedInput) {

        if (serializedInput == null || serializedInput.isBlank()) {
            throw new ApiClientException("Invalid input: request ofs input cannot be null or blank");
        }

        try {
            HttpRequest request = buildHttpRequest(serializedInput);
            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return handleResponse(response);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Error while calling REST API", e);
            throw new ApiClientException("API call failed: " + e.getMessage(), e);
        }
    }

    private HttpRequest buildHttpRequest(String requestInput) throws IOException {
        String url = configManager.get("tafj_url");
        if (url == null || url.isBlank()) {
            throw new ApiClientException("Missing tafj configuration: URL");
        }

        String jsonBody = mapper.writeValueAsString(new RequestBody(requestInput));

        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Authorization", "Basic " + java.util.Base64.getEncoder()
                        .encodeToString((configManager.get("tafj_username") + ":" + configManager.get("tafj_user_password")).getBytes()))
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
    }

    private String handleResponse(HttpResponse<String> response) throws IOException {
        int status = response.statusCode();

        log.debug("Received HTTP status: {}", status);

        if (status == 200) {
            ResponseBody body = mapper.readValue(response.body(), ResponseBody.class);
            return body.getOfsResponse();
        }

        String errorMessage = String.format(
                "API call failed with HTTP %d. Response: %s", status, response.body());

        log.error(errorMessage);
        throw new ApiClientException(errorMessage);
    }
}

