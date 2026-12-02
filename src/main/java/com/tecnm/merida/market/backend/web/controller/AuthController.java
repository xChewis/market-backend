package com.tecnm.merida.market.backend.web.controller;

import com.tecnm.merida.market.backend.domain.Client;
import com.tecnm.merida.market.backend.domain.dto.LoginRequestDTO;
import com.tecnm.merida.market.backend.domain.dto.LoginResponseDTO;
import com.tecnm.merida.market.backend.domain.service.ClientService;
import com.tecnm.merida.market.backend.web.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authenticate clients and generate JWT tokens")
public class AuthController {

    private final ClientService clientService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(ClientService clientService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.clientService = clientService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Authenticate client",
            description = "Validate the plain password against the BCrypt hash in the database and return a JWT token")
    @ApiResponse(responseCode = "200", description = "Successful authentication, JWT token returned")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {
        if (request.getEmail() == null || request.getPassword() == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return clientService.getByEmail(request.getEmail())
                .or(() -> clientService.getClient(request.getEmail()))
                .filter(client -> client.getPassword() != null
                        && passwordEncoder.matches(request.getPassword(), client.getPassword()))
                .map(this::createLoginResponse)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private ResponseEntity<LoginResponseDTO> createLoginResponse(Client client) {
        String email = client.getEmail();
        String subject = email != null && !email.isBlank() ? email : client.getClientId();
        String token = jwtUtil.generateToken(subject);
        return ResponseEntity.ok(new LoginResponseDTO(token));
    }
}
