package com.example.hiring.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hiring")
public class HiringProperties {
	private String name;
	private String regNo;
	private String email;
	/**
	 * If provided, this finalQuery will be used instead of computed one.
	 */
	private String finalQueryOverride;
	/**
	 * Persist solution locally to this path (optional). Defaults to target/solution.json
	 */
	private String persistPath = "target/solution.json";

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRegNo() {
		return regNo;
	}

	public void setRegNo(String regNo) {
		this.regNo = regNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getFinalQueryOverride() {
		return finalQueryOverride;
	}

	public void setFinalQueryOverride(String finalQueryOverride) {
		this.finalQueryOverride = finalQueryOverride;
	}

	public String getPersistPath() {
		return persistPath;
	}

	public void setPersistPath(String persistPath) {
		this.persistPath = persistPath;
	}
}


