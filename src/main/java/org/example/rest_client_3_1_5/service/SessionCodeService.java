package org.example.rest_client_3_1_5.service;

import org.example.rest_client_3_1_5.model.User;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class SessionCodeService {

    private final String URL = "http://94.198.50.185:7081/api/users";

    private final RestTemplate restTemplate;

    public SessionCodeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }



    public String getFinaleCode() {
        ResponseEntity<String> getResp = restTemplate.exchange(
                URL,
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                String.class
        );

        String jsessionCookie = extractJsessionId(getResp.getHeaders());
        if (jsessionCookie == null) {
            throw new IllegalStateException("not found jsession cookie");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.COOKIE, jsessionCookie);
        headers.setContentType(MediaType.APPLICATION_JSON);

        User user = new User(3L, "James", "Brown", (byte) 25);

        ResponseEntity<String> postResp = restTemplate.exchange(
                URL,
                HttpMethod.POST,
                new HttpEntity<>(user, headers),
                String.class
        );
        String code1 = postResp.getBody();

        // 3) PUT update user -> часть кода #2
        user.setName("Thomas");
        user.setLastName("Shelby");

        ResponseEntity<String> putResp = restTemplate.exchange(
                URL,
                HttpMethod.PUT,
                new HttpEntity<>(user, headers),
                String.class
        );
        String code2 = putResp.getBody();

        ResponseEntity<String> delResp = restTemplate.exchange(
                URL + "/{id}",
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                String.class,
                Map.of("id", 3)
        );
        String code3 = delResp.getBody();

        return safe(code1) + safe(code2) + safe(code3);
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String extractJsessionId(HttpHeaders headers) {
        List<String> setCookies = headers.get(HttpHeaders.SET_COOKIE);
        if (setCookies == null || setCookies.isEmpty()) return null;

        for (String sc : setCookies) {
            String firstPart = sc.split(";", 2)[0]; // "JSESSIONID=xxxx"
            if (firstPart.startsWith("JSESSIONID=")) return firstPart;
        }
        return null;
    }
}
