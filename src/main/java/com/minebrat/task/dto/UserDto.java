package com.minebrat.task.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record UserDto(Long id, @NotBlank String username, @Email @NotBlank String email, List<AddressDto> addresses) {
}
