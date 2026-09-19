package com.unifil.appstore.dto.request;

import com.unifil.appstore.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestRegisterDto {

    @NotBlank(message = "Login é obrigatório")
    @Pattern(
            regexp = "^[A-Za-z0-9._-]{3,20}$",
            message = "O login deve ter entre 3 e 20 caracteres, apenas letras, números, ponto, hífen ou underscore"
    )
    private String login;

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Formato de email inválido")
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @StrongPassword
    private String senha;
}