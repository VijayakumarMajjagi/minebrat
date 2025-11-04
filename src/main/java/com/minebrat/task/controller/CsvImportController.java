package com.minebrat.task.controller;


import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minebrat.task.service.CsvImportService;

@RestController
@RequestMapping("/api/import")
public class CsvImportController {
    private final CsvImportService service;
    public CsvImportController(CsvImportService service) { this.service = service; }

    @PostMapping("/users")
    public ResponseEntity<?> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(service.importCsv(file));
    }
}
