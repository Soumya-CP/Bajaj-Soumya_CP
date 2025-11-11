package com.example.hiring.startup;

import com.example.hiring.config.HiringProperties;
import com.example.hiring.http.ApiModels.GenerateWebhookResponse;
import com.example.hiring.service.SqlSolutionService;
import com.example.hiring.service.WebhookService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements ApplicationRunner {

	private final HiringProperties props;
	private final SqlSolutionService sqlSolutionService;
	private final WebhookService webhookService;

	public StartupRunner(HiringProperties props, SqlSolutionService sqlSolutionService, WebhookService webhookService) {
		this.props = props;
		this.sqlSolutionService = sqlSolutionService;
		this.webhookService = webhookService;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		System.out.println("Starting Hiring SQL Webhook flow...");

		GenerateWebhookResponse resp = webhookService.generateWebhook();
		if (resp == null || resp.getAccessToken() == null) {
			throw new IllegalStateException("Failed to generate webhook or access token is missing.");
		}
		System.out.println("Webhook generated. Submitting to: " + resp.getWebhook());

		String finalQuery = sqlSolutionService.determineFinalQuery(props.getRegNo(), props.getFinalQueryOverride());
		System.out.println("Final SQL query prepared: " + finalQuery);

		webhookService.persistSolution(finalQuery, resp);

		ResponseEntity<String> submitResp = webhookService.submitSolution(finalQuery, resp.getAccessToken());
		System.out.println("Submission status: " + submitResp.getStatusCode());
		System.out.println("Submission response: " + submitResp.getBody());
	}
}


