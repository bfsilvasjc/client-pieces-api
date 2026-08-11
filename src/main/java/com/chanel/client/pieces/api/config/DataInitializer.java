package com.chanel.client.pieces.api.config;

import com.chanel.client.pieces.api.model.Piece;
import com.chanel.client.pieces.api.repository.PieceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class DataInitializer implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
	private final PieceRepository pieceRepository;

	public DataInitializer(PieceRepository pieceRepository) {
		this.pieceRepository = pieceRepository;
	}

	@Override
	public void run(String... args) throws Exception {
		if (pieceRepository.count() > 0) {
			log.info("The database already contains records. Initial data loading skipped.");
			return;
		}

		// Points to the root of the project
		Path path = Paths.get("docs", "piece_details.csv");

		if (!Files.exists(path)) {
			log.error("CSV file not found in path: {}", path.toAbsolutePath());
			return;
		}

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		int totalCarregados = 0;
		int totalErros = 0;

		try (BufferedReader br = Files.newBufferedReader(path)) {
			String line;
			boolean primeiraLinha = true;

			while ((line = br.readLine()) != null) {
				if (primeiraLinha) {
					primeiraLinha = false;
					continue;
				}

				// Try-catch block per line to isolate inconsistencies
				try {
					String[] campos = line.split(",");
					if (campos.length >= 5) {
						Piece piece = new Piece();
						piece.setSerialNumber(campos[0].trim());
						piece.setReference(campos[1].trim());
						piece.setSize(campos[2].trim());
						piece.setType(campos[3].trim());
						piece.setProductionDate(LocalDate.parse(campos[4].trim(), formatter));
						piece.setActive(true);

						pieceRepository.save(piece);
						totalCarregados++;
					} else {
						log.warn("Line ignored due to invalid format (less than 5 columns): {}", line);
						totalErros++;
					}
				} catch (Exception linhaEx) {
					totalErros++;
					log.error("Error processing CSV line [{}]: {}. The line has been ignored.", line, linhaEx.getMessage());
				}
			}
			log.info(">>> Initial CSV loading finished! Successfully saved records: {}, Errors/Ignored lines: {}", totalCarregados, totalErros);
		} catch (Exception e) {
			log.error("Critical error while reading the CSV file: {}", e.getMessage(), e);
		}
	}
}