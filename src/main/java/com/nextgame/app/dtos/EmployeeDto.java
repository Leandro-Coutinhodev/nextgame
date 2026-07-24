package com.nextgame.app.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

public class EmployeeDto {

    @Data
    public static class EmployeeRequest {
        @NotBlank(message = "Nome é obrigatório")
        private String name;

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        private String email;

        @NotBlank(message = "CPF é obrigatório")
        private String cpf;

        @NotBlank(message = "Telefone é obrigatório")
        private String phone;

        @NotBlank(message = "Senha é obrigatória")
        @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
        private String password;

        @NotNull(message = "Arena é obrigatória")
        private UUID arenaId;
    }

    @Data
    public static class AssignRequest {
        @NotNull(message = "Arena é obrigatória")
        private UUID arenaId;
    }
}
