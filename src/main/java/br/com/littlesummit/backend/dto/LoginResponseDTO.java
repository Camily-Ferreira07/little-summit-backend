package br.com.littlesummit.backend.dto;

import br.com.littlesummit.backend.model.Role;
import br.com.littlesummit.backend.model.User;

public record LoginResponseDTO(
        Long id,
        String name,
        String username,
        Role role,
        Boolean active
) {
    public static LoginResponseDTO from(User user) {
        return new LoginResponseDTO(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getRole(),
                user.getActive()
        );
    }
}