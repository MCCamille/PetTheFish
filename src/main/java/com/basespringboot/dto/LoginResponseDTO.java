package com.basespringboot.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Body returned by /api/auth/login: the JWT to put in the "Authorization: Bearer" header.
 */
@Getter
@AllArgsConstructor
public class LoginResponseDTO {

    private String token;
}
