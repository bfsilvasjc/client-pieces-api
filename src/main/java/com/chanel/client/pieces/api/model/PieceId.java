package com.chanel.client.pieces.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PieceId implements Serializable {
	private String serialNumber;
	private String reference;
	private String size;
}
