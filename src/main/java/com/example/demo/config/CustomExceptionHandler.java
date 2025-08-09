package com.example.demo.config;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class CustomExceptionHandler {

	private String messageTitleString = "access_denied_reason";

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleSecurityException(Exception ex) {
		ProblemDetail errorDetail = null;
		if (ex instanceof BadCredentialsException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(401), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "Authentication Failure");
		}

		if (ex instanceof AccessDeniedException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "not_authorized!");

		}

		if (ex instanceof MissingServletRequestPartException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(206), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "Required part file is not present");

		}

		if (ex instanceof DisabledException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "not_authorized!");

		}

		if (ex instanceof SignatureException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "JWT Signature not valid");
		}
		if (ex instanceof ExpiredJwtException) {
			errorDetail = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(403), ex.getMessage());
			errorDetail.setProperty(messageTitleString, "JWT Token already expired !");
		}

		return errorDetail;
	}

	@ExceptionHandler(HttpMessageNotWritableException.class)
	public ResponseEntity<String> handleSerializationError(HttpMessageNotWritableException ex) {
		ex.printStackTrace();
		return ResponseEntity.status(500).body("Erreur Jackson : " + ex.getMessage());
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationError(MethodArgumentNotValidException ex) {
        return new ResponseEntity<>("Erreur de validation : vérifiez que tous les champs numériques contiennent bien des nombres.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleTypeMismatch(HttpMessageNotReadableException ex) {
        return new ResponseEntity<>("Format JSON invalide ou valeur non numérique pour un champ attendu.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return new ResponseEntity<>("Type invalide pour le champ : " + ex.getName(), HttpStatus.BAD_REQUEST);
    }

}
