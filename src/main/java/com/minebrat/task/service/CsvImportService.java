package com.minebrat.task.service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.minebrat.task.entity.AddressEntity;
import com.minebrat.task.entity.UserEntity;
import com.minebrat.task.repositories.UserRepository;

@Service
public class CsvImportService {
	private final UserRepository userRepository;

	public CsvImportService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional
	public Map<String, Object> importCsv(MultipartFile file) throws IOException {
		List<String> errors = new ArrayList<>();
		int successCount = 0;

		try (Reader in = new InputStreamReader(file.getInputStream())) {
			var parser = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(in);
			for (CSVRecord r : parser) {
				String username = r.get("username");
				String email = r.get("email");

				if (email == null || userRepository.existsByEmail(email)) {
					errors.add("Duplicate or missing email at line " + r.getRecordNumber());
					continue;
				}

				UserEntity u = new UserEntity();
				u.setUsername(username);
				u.setEmail(email);
				AddressEntity a = new AddressEntity();
				a.setLine1(r.get("line1"));
				a.setCity(r.get("city"));
				a.setState(r.get("state"));
				a.setCountry(r.get("country"));
				a.setPostalCode(r.get("postalCode"));
				u.addAddress(a);

				userRepository.save(u);
				successCount++;
			}
		}

		return Map.of("successCount", successCount, "errors", errors);
	}
}
