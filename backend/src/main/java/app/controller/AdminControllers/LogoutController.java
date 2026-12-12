package app.controller.AdminControllers;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.session.Session;
import org.springframework.session.FindByIndexNameSessionRepository;

import org.springframework.web.bind.annotation.*;

import app.dto.ApiResponseDto;
import app.dto.LogoutRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LogoutController {

    private final FindByIndexNameSessionRepository<? extends Session>
            sessionRepository;

    // ==========================================
    // ADMIN LOGOUT
    // ==========================================

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Map<String, Boolean>>> logout(
            @RequestBody LogoutRequest request,
            HttpServletRequest httpRequest) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        // Validate authentication

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(
                            ApiResponseDto.failure(
                                    401,
                                    "Admin is not logged in"
                            )
                    );
        }

        String adminEmail = authentication.getName();

        // ==========================================
        // LOGOUT FROM ALL DEVICES
        // ==========================================

        if (request.isLogoutOtherDevices()) {

            Map<String, ? extends Session> sessions =
                    sessionRepository.findByPrincipalName(adminEmail);

            for (String sessionId : sessions.keySet()) {
                sessionRepository.deleteById(sessionId);
            }

            invalidateCurrentSession(httpRequest);

            return ResponseEntity.ok(
                    ApiResponseDto.success(
                            200,
                            "Logged out from all devices successfully",
                            Map.of("logoutOtherDevices", true)
                    )
            );
        }

        // ==========================================
        // LOGOUT FROM CURRENT DEVICE
        // ==========================================

        invalidateCurrentSession(httpRequest);

        return ResponseEntity.ok(
                ApiResponseDto.success(
                        200,
                        "Logged out successfully",
                        Map.of("logoutOtherDevices", false)
                )
        );
    }

    // ==========================================
    // INVALIDATE CURRENT SESSION
    // ==========================================

    private void invalidateCurrentSession(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
    }
}