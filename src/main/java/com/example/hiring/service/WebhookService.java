package com.example.hiring.service;

import com.example.hiring.config.HiringProperties;
import com.example.hiring.http.ApiModels.GenerateWebhookRequest;
import com.example.hiring.http.ApiModels.GenerateWebhookResponse;
import com.example.hiring.http.ApiModels.SubmitSolutionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

@Service
public class WebhookService {
	private static final String GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
	private static final String SUBMIT_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final HiringProperties props;

	public WebhookService(RestTemplate restTemplate, HiringProperties props) {
		this.restTemplate = restTemplate;
		this.props = props;
	}

	public GenerateWebhookResponse generateWebhook() {
		GenerateWebhookRequest body = new GenerateWebhookRequest(props.getName(), props.getRegNo(), props.getEmail());
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(body, headers);
		ResponseEntity<GenerateWebhookResponse> response = restTemplate.exchange(
				GENERATE_URL, HttpMethod.POST, entity, GenerateWebhookResponse.class);
		return response.getBody();
	}

	public void persistSolution(String finalQuery, GenerateWebhookResponse genResp) {
		try {
			String path = StringUtils.hasText(props.getPersistPath()) ? props.getPersistPath() : "target/solution.json";
			File out = new File(path);
			out.getParentFile().mkdirs();
			Map<String, Object> payload = Map.of(
					"name", props.getName(),
					"regNo", props.getRegNo(),
					"email", props.getEmail(),
					"finalQuery", finalQuery,
					"webhook", genResp != null ? genResp.getWebhook() : null,
					"accessToken", genResp != null ? genResp.getAccessToken() : null
			);
			byte[] bytes = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(payload);
			Files.write(out.toPath(), bytes);
		} catch (Exception e) {
			// Log to console; no controller available
			System.err.println("Failed to persist solution: " + e.getMessage());
		}
	}

	public ResponseEntity<String> submitSolution(String finalQuery, String jwtToken) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", jwtToken);
		SubmitSolutionRequest body = new SubmitSolutionRequest(finalQuery);
		HttpEntity<SubmitSolutionRequest> entity = new HttpEntity<>(body, headers);
		return restTemplate.exchange(SUBMIT_URL, HttpMethod.POST, entity, String.class);
	}
}


