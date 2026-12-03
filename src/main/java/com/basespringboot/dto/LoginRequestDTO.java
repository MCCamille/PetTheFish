package com.basespringboot.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Body sent to /api/auth/login.
 */
@Getter
@Setter
public class LoginRequestDTO {

    private String username;

    private String password;
}
