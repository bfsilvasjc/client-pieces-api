package com.chanel.client.pieces.api.dto;

import java.time.LocalDate;

public record PieceRequestDTO(
	String serialNumber,
	String reference,
	String size,
	String type,
	LocalDate productionDate
) {}
