package vapestore.haysellconnector.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Top-level envelope fields common to every Haysell webhook event.
 * The rest of the body (items/data/balance/categories/...) varies per {@code type}
 * and is read separately from the raw request body for pass-through to the backend.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HaysellWebhookPayload(
        String type,
        String token,
        @JsonProperty("profile_id") Long profileId
) {
}
