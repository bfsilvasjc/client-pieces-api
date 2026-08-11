package com.chanel.client.pieces.api.exception;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException ex) {
		Map<String, Object> body = Map.of(
			"timestamp", LocalDateTime.now(),
			"status", ex.getStatusCode().value(),
			"error", ex.getReason() != null ? ex.getReason() : "Erro desconhecido"
		);
		return new ResponseEntity<>(body, ex.getStatusCode());
	}
}
