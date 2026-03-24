package com.example.reference_manager.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Y1 FIX: Shared RBAC utility for reference-manager controllers.
 * Checks X-Role header forwarded by API Gateway.
 */
public final class RoleGuard {

    private RoleGuard() {
    }

    /**
     * Requires the user to have one of the specified roles.
     * Throws 403 if not authorized.
     */
    public static void requireRole(String xRole, String... allowedRoles) {
        String role = (xRole != null) ? xRole : "ROLE_VIEWER";
        for (String allowed : allowedRoles) {
            if (role.equals(allowed))
                return;
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Bu işlem için yetkiniz yok. Gerekli rol: " + String.join(" veya ", allowedRoles));
    }
}
