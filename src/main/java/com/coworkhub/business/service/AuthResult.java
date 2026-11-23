
package com.coworkhub.business.service;

public record AuthResult(
        String token,
        String username,
        String role
) {}

