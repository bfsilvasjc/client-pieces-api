package com.chanel.client.pieces.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pieces")
@IdClass(PieceId.class)
public class Piece {

	@Id
	@Column(name = "serial_number", nullable = false)
	private String serialNumber;

	@Id
	@Column(name = "reference", nullable = false)
	private String reference;

	@Id
	@Column(name = "size", nullable = false)
	private String size;

	@Column(name = "type")
	private String type;

	@Column(name = "production_date")
	private LocalDate productionDate;

	@Column(name = "active", nullable = false)
	private Boolean active = true;
}