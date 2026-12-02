package com.tecnm.merida.market.backend.domain.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;

public class LoginRequestDTO {

    @JsonAlias({"username", "id", "correoElectronico"})
    @Schema(description = "Correo electrónico o ID del cliente", example = "lionel@messi.com")
    private String email;

    @Schema(description = "Contraseña en texto plano", example = "1234")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
