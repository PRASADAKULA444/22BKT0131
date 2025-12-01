package com.example.demo;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RegistrationResponse {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("webhook_url")
    private String webhookUrl;

    public String getAccessToken() {
        return accessToken;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }
}
