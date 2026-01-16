package com.email.assistant.project.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.email.assistant.project.model.EmailRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class EmailRequestService {
	
	private final WebClient webClient;
	
	@Value("${gemini.api.url}")
	private String geminiUrl;
	
	@Value("${gemini.api.key}")
	private String geminiApiKey;
	
	public EmailRequestService(WebClient.Builder webClientBuilder) {
		this.webClient = webClientBuilder.build();
	}

	public String generateEmailReply(EmailRequest emailRequest) {
		String prompt = buildPrompt(emailRequest);

		Map<String, Object> requestBody = Map.of(
				"contents", new Object[] { 
						Map.of("parts", new Object[] { 
							Map.of("text", prompt) 
						}) 
				});
		String response = webClient.post()
				.uri(geminiUrl)
				.header("x-goog-api-key", geminiApiKey)
				.contentType(MediaType.APPLICATION_JSON)
				.bodyValue(requestBody)
				.retrieve()
				.bodyToMono(String.class)
				.block();
		
		return extractResponseContent(response);
	}

	private String buildPrompt(EmailRequest emailRequest) {
		StringBuilder prompt = new StringBuilder();
		prompt.append(
				"Generate a professional email reply for the following email content. Please do not include any subjectline ");

		if (emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
			prompt.append("Use a ").append(emailRequest.getTone()).append(" tone.");
		}
		prompt.append("\nOriginal Email: \n").append(emailRequest.getEmailContent());
		return prompt.toString();
	}
	
	private String extractResponseContent(String response) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode rootNode = mapper.readTree(response);
			return rootNode.path("candidates").get(0)
					.path("content")
					.path("parts").get(0)
					.path("text")
					.asText();
		} catch (Exception e) {
			return "Error Processing request: "+ e.getMessage();
		}
	}
}
