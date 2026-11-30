package com.yichacha.module.auth.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private Long userId;
    private Long merchantId;
    private String merchantName;
    private String username;
    private String nickname;
    private String role;
}
