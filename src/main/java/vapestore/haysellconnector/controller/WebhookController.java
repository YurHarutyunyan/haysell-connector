package vapestore.haysellconnector.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vapestore.haysellconnector.dto.HaysellWebhookPayload;
import vapestore.haysellconnector.service.BackendForwarder;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * Haysell pushes to whatever FrontEnd_URL we register, and per dev.haysell.com the docs
 * describe distinct sub-paths per resource, but earlier live traffic hit bare "/" instead.
 * Mapping both means it works no matter which one Haysell's server actually does.
 */
@RestController
@RequiredArgsConstructor
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

//    private final BackendForwarder backendForwarder;
    private final ObjectMapper objectMapper;

    @Value("${haysell.token}")
    private String expectedToken;

    @Value("${haysell.profile-id}")
    private long expectedProfileId;

    @RequestMapping(value = "/**")
    public void receive(@RequestBody(required = false) String rawBody, HttpServletRequest req) {
        System.out.println("URI is : "+ req.getRequestURI());
        System.out.println("rawBody   : " + rawBody);
    }

    private boolean isAuthentic(HaysellWebhookPayload envelope) {
        return expectedToken != null
                && expectedToken.equals(envelope.token())
                && envelope.profileId() != null
                && envelope.profileId() == expectedProfileId;
    }
}
