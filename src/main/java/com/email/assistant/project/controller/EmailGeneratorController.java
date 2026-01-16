package com.email.assistant.project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.email.assistant.project.model.EmailRequest;
import com.email.assistant.project.service.EmailRequestService;

import lombok.NoArgsConstructor;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class EmailGeneratorController {
	
	private final EmailRequestService emailRequestService;

    public EmailGeneratorController(EmailRequestService emailRequestService) {
        this.emailRequestService = emailRequestService;
    }
	
    @PostMapping("/generate")
	public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest) {
    	String response = emailRequestService.generateEmailReply(emailRequest);
		return ResponseEntity.ok(response);
	}
	
}
