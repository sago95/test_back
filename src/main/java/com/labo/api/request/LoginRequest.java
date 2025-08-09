package com.labo.api.request;

public class LoginRequest {
	
	private String username;
	private String password;

	public String getUseranme() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
