
package app.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.DispatcherType;

@Configuration
public class SecurityConfig {

    @Value("${CITYSPACE_ADMIN_USERNAME:}")
    private String adminUsername;

    @Value("${CITYSPACE_ADMIN_PASSWORD:}")
    private String adminPassword;

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    // ==================================================
    // SECURITY CONTEXT REPOSITORY
    // ==================================================

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    // ==================================================
    // PASSWORD ENCODER
    // ==================================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==================================================
    // ADMIN SECURITY FILTER CHAIN
    // ==================================================

    @Bean
    @Order(1)
    public SecurityFilterChain adminSecurityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .securityMatcher(
                new OrRequestMatcher(
                    new AntPathRequestMatcher("/api/admin/**"),
                    new AntPathRequestMatcher(
                        "/api/vendors/withdrawals/*/status",
                        "PATCH"
                    )
                )
            )

            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    org.springframework.security.web.csrf
                        .CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            )

            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
                .requireExplicitSave(true)
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    HttpMethod.OPTIONS, "/**"
                ).permitAll()

                .anyRequest().hasRole("ADMIN")
            )

            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    // ==================================================
    // AUTHENTICATION SECURITY FILTER CHAIN
    // ==================================================

    @Bean
    @Order(2)
    public SecurityFilterChain authSecurityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .securityMatcher("/api/auth/**")

            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
                .requireExplicitSave(true)
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            );

        return http.build();
    }

    // ==================================================
    // USER AND VENDOR SECURITY FILTER CHAIN
    // ==================================================

    @Bean
    @Order(3)
    public SecurityFilterChain applicationSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(Customizer.withDefaults())

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            .authorizeHttpRequests(auth -> auth

                // ERROR DISPATCH
                .dispatcherTypeMatchers(
                    DispatcherType.ERROR
                ).permitAll()

                // OPTIONS REQUESTS
                .requestMatchers(
                    HttpMethod.OPTIONS, "/**"
                ).permitAll()

                // ======================================
                // PUBLIC ACTIVITIES
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/activities",
                    "/api/activities/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/home/banners",
                    "/api/home/banners/**"
                ).permitAll()

                // ======================================
                // PUBLIC EVENTS
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/events",
                    "/api/events/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/artists",
                    "/api/artists/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/event-artists",
                    "/api/event-artists/**"
                ).permitAll()

                // ======================================
                // SPORTS AND PLAY
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/sports-categories",
                    "/api/sports-categories/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/play-venues",
                    "/api/play-venues/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/play-events",
                    "/api/play-events/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/time-slots",
                    "/api/time-slots/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/play/courts/list",
                    "/api/play/time-slots/list"
                ).permitAll()

                // ======================================
                // BANNERS AND GAMES
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/banners",
                    "/api/banners/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/games",
                    "/api/games/**"
                ).permitAll()

                // ======================================
                // BOOKING APIs
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/booking-members",
                    "/api/booking-members/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/booking-confirmations",
                    "/api/booking-confirmations/**"
                ).permitAll()

                .requestMatchers(
                    "/api/play-bookings",
                    "/api/play-bookings/**"
                ).permitAll()

                // ======================================
                // PUBLIC USER APIs
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/home"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/search"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/category"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/list"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/{id}"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/diningevent/**"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/dining/**"
                ).permitAll()

                .requestMatchers(
                    "/api/user/booking/dining/**"
                ).permitAll()

                // ======================================
                // USER STORE APIs
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/store/cart/**"
                ).authenticated()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/store/booking/history/**"
                ).authenticated()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/store/**"
                ).permitAll()

                // ======================================
                // REVIEW APIs
                // ======================================

                .requestMatchers(
                    "/api/user/store/review",
                    "/api/user/store/review/**",
                    "/api/user/review",
                    "/api/user/review/**",
                    "/api/user/reviews/**"
                ).permitAll()

                // ======================================
                // COUPON AND WISHLIST
                // ======================================

                .requestMatchers(
                    "/api/user/coupon/**"
                ).permitAll()

                .requestMatchers(
                    "/api/user/wishlist/**"
                ).permitAll()

                // ======================================
                // NOTIFICATIONS
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user/notifications",
                    "/api/user/notifications/**"
                ).permitAll()

                // ======================================
                // USER SETTINGS
                // ======================================

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/user-settings/about",
                    "/api/user-settings/terms",
                    "/api/user-settings/privacy"
                ).permitAll()

                // ======================================
                // HELP AND SUPPORT
                // ======================================

                .requestMatchers(
                    "/api/help-support",
                    "/api/help-support/**"
                ).permitAll()

                // ======================================
                // VENDOR AUTHENTICATION AND PASSWORD RESET
                // ======================================

                // All vendor authentication endpoints:
                // register, login, OTP, resend OTP,
                // forgot password and reset password.
                .requestMatchers(
                    "/api/vendor/auth/**"
                ).permitAll()

                // ======================================
                // REMAINING APIs REQUIRE AUTHENTICATION
                // ======================================

                .anyRequest().authenticated()
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );

        return http.build();
    }

    // ==================================================
    // ADMIN BASIC AUTHENTICATION
    // ==================================================

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        InMemoryUserDetailsManager manager =
            new InMemoryUserDetailsManager();

        if (adminUsername != null
                && !adminUsername.isBlank()
                && adminPassword != null
                && !adminPassword.isBlank()) {

            UserDetails admin = User
                .withUsername(adminUsername)
                .password(
                    passwordEncoder.encode(adminPassword)
                )
                .roles("ADMIN")
                .build();

            manager.createUser(admin);
        }

        return manager;
    }

    // ==================================================
    // CORS CONFIGURATION
    // ==================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
            new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "http://127.0.0.1:5173"
        ));

        configuration.setAllowedMethods(List.of(
            "GET",
            "POST",
            "PUT",
            "PATCH",
            "DELETE",
            "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));

        configuration.setAllowCredentials(true);

        configuration.setExposedHeaders(
            List.of("Content-Disposition")
        );

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;
    }
}
