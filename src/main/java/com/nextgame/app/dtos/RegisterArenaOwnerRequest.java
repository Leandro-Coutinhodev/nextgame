package com.nextgame.app.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterArenaOwnerRequest {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    private String email;

    @NotBlank(message = "CPF é obrigatório")
    @Size(max = 14)
    private String cpf;

    @NotBlank(message = "Telefone é obrigatório")
    @Size(max = 20)
    private String phone;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
    private String password;
}
