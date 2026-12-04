package com.ngo.nbfcms.dto;

import com.ngo.nbfcms.enums.UserRole;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String   token;
    private String   username;
    private String   fullName;
    private UserRole role;
}
