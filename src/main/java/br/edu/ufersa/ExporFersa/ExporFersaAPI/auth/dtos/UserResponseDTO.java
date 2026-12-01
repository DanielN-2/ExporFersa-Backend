package br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.dtos;

import br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.Auth;
import br.edu.ufersa.ExporFersa.ExporFersaAPI.auth.AuthRole;

import java.util.UUID;

public record UserResponseDTO (
    UUID id,
    String email,
    String username,
    AuthRole role,
    String imageURL
) {
    public UserResponseDTO(Auth auth) {
        this(auth.getId(), auth.getEmail(), auth.getName(), auth.getRole(), auth.getImageURL());
    }
}
