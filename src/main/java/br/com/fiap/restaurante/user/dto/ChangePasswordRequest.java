package br.com.fiap.restaurante.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * ChangePasswordRequest
 */
public record ChangePasswordRequest(@NotBlank @Size(min = 8, max = 20) String currentPassword, @NotBlank @Size(min = 8, max = 20) String newPassword) {
}
