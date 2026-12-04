package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.entity.User;
import com.ngo.nbfcms.enums.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/** Safe user representation — never exposes password hash. */
@Data
@Builder
public class UserDTO {

    private Long id;
    private String username;
    private String fullName;
    private String email;
    private UserRole role;
    private boolean enabled;
    private LocalDateTime createdAt;

    public static UserDTO from(User u) {
        return UserDTO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .role(u.getRole())
                .enabled(u.isEnabled())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
