package com.example.demo.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthEntryPoint implements AuthenticationEntryPoint {
	
	private static final Logger logger = LoggerFactory.getLogger(JwtAuthEntryPoint.class);


	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		// TODO Auto-generated method stub
		
		// Log the error message with the exception's details
        logger.error("Unauthorized error: {}", authException.getMessage());
        
        // Set HTTP status code to 401
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        // Set the content type to application/json
        response.setContentType("application/json");
        
        // Create a response message with the exception message or a default message
        String errorMessage = authException.getMessage() != null ? authException.getMessage() : "Unauthorized access.";
        
        // Sending a structured JSON response (you can customize it further)
        String jsonResponse = String.format("{\"error\": \"%s\"}", errorMessage);
        
        // Write the JSON response body
        response.getWriter().write(jsonResponse);
		
		
		//logger.error("Unauthorized error: {}", authException.getMessage());
		//response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage());
		
	}

}
