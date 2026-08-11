package com.chanel.client.pieces.api.controller;

import com.chanel.client.pieces.api.dto.PieceRequestDTO;
import com.chanel.client.pieces.api.model.Piece;
import com.chanel.client.pieces.api.model.PieceId;
import com.chanel.client.pieces.api.service.PieceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/pieces")
public class PieceController {

	private final PieceService pieceService;

	public PieceController(PieceService pieceService) {
		this.pieceService = pieceService;
	}

	@GetMapping
	public ResponseEntity<List<Piece>> getPieces(
		@RequestParam(required = false) String serialNumber,
		@RequestParam(required = false) String reference,
		@RequestParam(required = false) String size) {

		List<Piece> pieces = pieceService.findPieces(serialNumber, reference, size);
		log.info("serialNumber {}, reference {}, type {}, pieces {}", serialNumber, reference, size, pieces);
		return ResponseEntity.ok(pieces);
	}

	@PostMapping
	public ResponseEntity<Piece> create(@RequestBody PieceRequestDTO request) {
		Piece savedPiece = pieceService.save(request);
		log.info("savedPiece {}", savedPiece);
		return ResponseEntity.status(201).body(savedPiece);
	}

	@DeleteMapping("/{serialNumber}/{reference}/{size}")
	public ResponseEntity<Void> deactivate(
		@PathVariable String serialNumber,
		@PathVariable String reference,
		@PathVariable String size) {

		log.info("DELETE request received (soft delete) /pieces/{}/{}/{}", serialNumber, reference, size);

		pieceService.deactivate(serialNumber, reference, size);

		log.info("Send response HTTP 204 No Content after deactivation.");
		return ResponseEntity.noContent().build();
	}
}
