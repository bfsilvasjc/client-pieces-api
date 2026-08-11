package com.chanel.client.pieces.api.repository;

import com.chanel.client.pieces.api.model.Piece;
import com.chanel.client.pieces.api.model.PieceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PieceRepository extends JpaRepository<Piece, PieceId> {

	@Query("SELECT p FROM Piece p WHERE " +
		"(:serialNumber IS NULL OR p.serialNumber = :serialNumber) AND " +
		"(:reference IS NULL OR p.reference = :reference) AND " +
		"(:size IS NULL OR p.size = :size) AND " +
		"(p.active = true)")
	List<Piece> findByFilters(
		@Param("serialNumber") String serialNumber,
		@Param("reference") String reference,
		@Param("size") String size
	);

	@Query("SELECT COUNT(p) > 0 FROM Piece p WHERE " +
		"p.serialNumber = :serialNumber AND " +
		"p.reference = :reference AND " +
		"p.size = :size AND " +
		"p.active = true")
	boolean existsActiveById(
		@Param("serialNumber") String serialNumber,
		@Param("reference") String reference,
		@Param("size") String size
	);
}