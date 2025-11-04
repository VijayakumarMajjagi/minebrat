package com.minebrat.task.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressDto(Long id, @NotBlank String line1, String city, String state, String country,
		String postalCode) {
}
