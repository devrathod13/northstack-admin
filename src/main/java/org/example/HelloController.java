package org.example;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
public class HelloController {

    static final String VERSION = "test-admin v1";

    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;

    public HelloController(JdbcTemplate jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from test-admin";
    }

    @GetMapping("/hello/version")
    public String version() {
        return VERSION;
    }

    @GetMapping("/hello/info")
    public Map<String, Object> info() {
        return Map.of(
                "service", "test-admin",
                "version", VERSION,
                "java", System.getProperty("java.version"),
                "port", 18087);
    }

    @GetMapping("/hello/db")
    public String db() {
        try {
            String message = jdbc.queryForObject(
                    "SELECT message FROM hello_message ORDER BY id LIMIT 1",
                    String.class);
            return "From database: " + message;
        } catch (Exception e) {
            return "Database error: " + e.getMessage();
        }
    }

    @GetMapping("/hello/cache")
    public String cache() {
        String cached = redis.opsForValue().get("hello_message");
        if (cached != null) {
            return "From Redis cache: " + cached;
        }
        String fromDb = db();
        redis.opsForValue().set("hello_message", fromDb, Duration.ofSeconds(60));
        return "From database, now cached in Redis for 60s: " + fromDb;
    }

    @GetMapping("/hello/services")
    public String services() {
        return "test-admin: Hello from test-admin (" + VERSION + ")\n"
                + "test-account: " + fetch("http://localhost:18081/account/hello")
                + " (" + fetch("http://localhost:18081/account/hello/version") + ")\n"
                + "test-auth: " + fetch("http://localhost:18086/auth/hello")
                + " (" + fetch("http://localhost:18086/auth/hello/version") + ")";
    }

    private String fetch(String url) {
        try {
            return RestClient.create().get().uri(url).retrieve().body(String.class);
        } catch (Exception e) {
            return "DOWN";
        }
    }
}