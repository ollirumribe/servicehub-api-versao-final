package com.servicehub.servicehub_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Info", description = "Informações públicas da API")
@RestController
@RequestMapping("/api/v1/info")
public class InfoController {

    @Operation(summary = "Confere se a API está no ar")
    @GetMapping
    public Map<String, String> info() {
        return Map.of(
                "status", "OK",
                "name", "ServiceHub API",
                "version", "1.0.0"
        );
    }
}
