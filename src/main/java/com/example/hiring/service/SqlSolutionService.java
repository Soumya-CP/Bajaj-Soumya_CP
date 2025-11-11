package com.example.hiring.service;

import org.springframework.stereotype.Service;

@Service
public class SqlSolutionService {

	public String determineFinalQuery(String regNo, String overrideIfAny) {
		if (overrideIfAny != null && !overrideIfAny.isBlank()) {
			return normalizeWhitespace(overrideIfAny);
		}
		boolean isOdd = isLastTwoDigitsOdd(regNo);
		// Placeholder queries; replace with real solution for your assigned question.
		if (isOdd) {
			// Question 1 placeholder
			return "SELECT 1 AS answer";
		} else {
			// Question 2 placeholder
			return "SELECT 2 AS answer";
		}
	}

	private boolean isLastTwoDigitsOdd(String regNo) {
		if (regNo == null || regNo.isBlank()) return false;
		String digits = regNo.replaceAll("\\D", "");
		if (digits.length() == 0) return false;
		String lastTwo = digits.length() >= 2 ? digits.substring(digits.length() - 2) : digits;
		try {
			int value = Integer.parseInt(lastTwo);
			return (value % 2) == 1;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private String normalizeWhitespace(String s) {
		return s.trim().replaceAll("\\s+", " ");
	}
}


