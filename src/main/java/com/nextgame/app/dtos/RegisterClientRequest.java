package com.nextgame.app.dtos;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterClientRequest {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 150)
    private String name;

    @Size(max = 150)
    private String socialName;

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "E-mail inválido")
    private String email;

    @Size(max = 20)
    private String phone;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 6, message = "Senha deve ter pelo menos 6 caracteres")
    private String password;
}
