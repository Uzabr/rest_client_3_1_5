package org.example.rest_client_3_1_5.controller;

import org.example.rest_client_3_1_5.service.SessionCodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/task")
public class TaskController {

    private final SessionCodeService service;

    public TaskController(SessionCodeService service) {
        this.service = service;
    }

    @GetMapping("/code")
    public ResponseEntity<String> getCode() {
        String code = service.getFinaleCode();
        return ResponseEntity.ok("Final (" + code.length() + "): " + code);
    }
}
