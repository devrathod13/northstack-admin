package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
public class PortalController {

    public record LoginRequest(String username, String password) {
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {
        try {
            String body = RestClient.create().post()
                    .uri("http://localhost:18086/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"error\":\"Auth service unavailable\"}");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<String> me(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"error\":\"Missing token\"}");
        }
        try {
            String body = RestClient.create().get()
                    .uri("http://localhost:18086/auth/me")
                    .header("Authorization", authorization)
                    .retrieve()
                    .body(String.class);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(body);
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"error\":\"Auth service unavailable\"}");
        }
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        ResponseEntity<String> me = me(authorization);
        if (!me.getStatusCode().is2xxSuccessful()) {
            return Map.of("error", "Not logged in");
        }
        return Map.of(
                "portal", "test-admin portal",
                "account", fetch("http://localhost:18081/account/hello"),
                "auth", fetch("http://localhost:18086/auth/hello"));
    }

    private String fetch(String url) {
        try {
            return RestClient.create().get().uri(url).retrieve().body(String.class);
        } catch (Exception e) {
            return "DOWN";
        }
    }
}