
package app.config;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import app.security.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authenticateWithJwtUtil(token, request)
                && !authenticateWithVendorTokenProvider(token, request)) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private boolean authenticateWithJwtUtil(
            String token,
            HttpServletRequest request) {
        try {
            String email = jwtUtil.extractEmail(token);
            if (email == null || email.isBlank()
                    || jwtUtil.isTokenExpired(token)) {
                return false;
            }

            String role = jwtUtil.extractRole(token);
            if (role == null || role.isBlank()) {
                return false;
            }

            Long authId = jwtUtil.extractAuthId(token);
            setAuthentication(email, role);

            request.setAttribute("email", email);
            request.setAttribute("role", role);
            request.setAttribute("authId", authId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean authenticateWithVendorTokenProvider(
            String token,
            HttpServletRequest request) {
        try {
            if (!jwtTokenProvider.validateToken(token)) {
                return false;
            }

            String vendorId = jwtTokenProvider.getVendorIdFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);
            if (vendorId == null || vendorId.isBlank()
                    || role == null || role.isBlank()) {
                return false;
            }

            String username = jwtTokenProvider.getUsernameFromToken(token);
            setAuthentication(vendorId, role);

            request.setAttribute("vendorId", vendorId);
            request.setAttribute("username", username);
            request.setAttribute("role", role);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void setAuthentication(String principal, String role) {
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            return;
        }

        String normalizedRole = role.startsWith("ROLE_")
                ? role.substring(5)
                : role;

        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority("ROLE_" + normalizedRole);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        Collections.singletonList(authority)
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
