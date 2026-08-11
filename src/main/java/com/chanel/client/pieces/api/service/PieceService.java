package com.chanel.client.pieces.api.service;

import com.chanel.client.pieces.api.dto.PieceRequestDTO;
import com.chanel.client.pieces.api.model.Piece;
import com.chanel.client.pieces.api.model.PieceId;
import com.chanel.client.pieces.api.repository.PieceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Slf4j
public class PieceService {

	private final PieceRepository pieceRepository;

	public PieceService(PieceRepository pieceRepository) {
		this.pieceRepository = pieceRepository;
	}

	public List<Piece> findPieces(String serialNumber, String reference, String size) {
		return pieceRepository.findByFilters(serialNumber, reference, size);
	}

	public Piece save(PieceRequestDTO request) {
		log.info("Check if the piece already exists - serialNumber: {}, reference: {}, size: {}",
			request.serialNumber(), request.reference(), request.size());

		// Monta o ID composto para checar a existência exata na base
		PieceId id = new PieceId(request.serialNumber(), request.reference(), request.size());

		if (pieceRepository.existsById(id)) {
			log.warn("Conflict: Piece already registered in the system with this composite key.");
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Peça já cadastrada com esses identificadores.");
		}

		log.info("Creating new Piece instance for saving.");
		Piece piece = new Piece();
		piece.setSerialNumber(request.serialNumber());
		piece.setReference(request.reference());
		piece.setSize(request.size());
		piece.setType(request.type());
		piece.setProductionDate(request.productionDate());
		piece.setActive(true);

		Piece savedPiece = pieceRepository.save(piece);
		log.info("Piece successfully saved in the database.");

		return savedPiece;
	}

	public void deactivate(String serialNumber, String reference, String size) {
		log.info("Starting inactivation process (soft delete) for the piece with serialNumber: {}, reference: {}, size: {}",
			serialNumber, reference, size);

		PieceId pieceId = new PieceId(serialNumber, reference, size);

		Piece piece = pieceRepository.findById(pieceId)
			.orElseThrow(() -> {
				log.warn("Inactivation attempt failed: Piece not found for the provided composite ID.");
				return new ResponseStatusException(HttpStatus.NOT_FOUND, "Piece not found.");
			});

		if (Boolean.FALSE.equals(piece.getActive())) {
			log.warn("The specified piece is already inactive.");
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The specified piece is already inactive.");
		}

		piece.setActive(false);
		pieceRepository.save(piece);

		log.info("Piece successfully marked as inactive (soft delete) in the database.");
	}
}
