package app.service.impl;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.config.JwtUtil;
import app.dao.AdminDao;
import app.dto.LoginRequest;
import app.dto.LoginResponse;
import app.entity.Admin;
import app.entity.Auth;
import app.exception.ResourceNotFoundException;
import app.repository.AuthRepository;
import app.service.AuthService;
import app.service.EmailService;
import app.service.OtpService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceimpl implements AuthService {

    // DEPENDENCY INJECTION

    private final AuthRepository authRepository;

    private final JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    private final AdminDao adminDAO;

    private final OtpService otpService;

    // EMAIL VALIDATION PATTERN

    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+"
                    + "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
                    + "@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*"
                    + "\\.[A-Za-z]{2,63}$";

    // OTP CONFIGURATION

    private static final long LOGIN_OTP_COOLDOWN_MILLIS =
            30_000;

    private static final long PASSWORD_RESET_OTP_LIFETIME_MILLIS =
            10 * 60 * 1000;

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final ConcurrentMap<String, PasswordResetChallenge>
            passwordResetChallenges = new ConcurrentHashMap<>();

    private final ConcurrentMap<String, Long>
            loginOtpSentAt = new ConcurrentHashMap<>();

    private final ConcurrentMap<Long, EmailChangeChallenge>
            emailChangeChallenges = new ConcurrentHashMap<>();

    // ==================================================
    // USER AND VENDOR REGISTRATION
    // ==================================================

    @Override
    @Transactional
    public String register(Auth auth) {

        if (auth.getEmail() == null
                || auth.getEmail().trim().isEmpty()) {

            return "Email is required";
        }

        String email = auth.getEmail().trim();

        if (!email.matches(EMAIL_PATTERN)) {

            return "Please enter a valid email address";
        }

        if (isGmailDomainTypo(email)) {

            return "Please check your email domain. "
                    + "Did you mean gmail.com?";
        }

        auth.setEmail(email);

        if (auth.getPassword() == null
                || auth.getPassword().isEmpty()) {

            return "Password is required";
        }

        Auth existingUser =
                authRepository.getByEmail(email);

        if (existingUser != null) {

            if (existingUser.isEmailVerified()
                    || existingUser.getRole() == null
                    || auth.getRole() == null
                    || !existingUser.getRole()
                            .equalsIgnoreCase(auth.getRole())) {

                return "Email already registered";
            }

            String otp = generateOtp();

            while (otp.equals(existingUser.getOtp())) {
                otp = generateOtp();
            }

            int updated =
                    authRepository.updatePendingRegistrationOtp(
                            email,
                            otp
                    );

            if (updated <= 0) {
                return "Email already registered";
            }

            emailService.sendOtp(email, otp);

            return "Registration successful. "
                    + "A new verification OTP was sent to your email.";
        }

        // Encode password using BCrypt

        auth.setPassword(
                passwordEncoder.encode(auth.getPassword())
        );

        // Generate registration OTP

        String otp = generateOtp();

        auth.setOtp(otp);

        auth.setEmailVerified(false);

        // Vendor requires admin approval

        if ("VENDOR".equalsIgnoreCase(auth.getRole())) {

            auth.setStatus("PENDING");

        } else {

            auth.setStatus("APPROVED");
        }

        int result = authRepository.register(auth);

        if (result > 0) {

            emailService.sendOtp(
                    auth.getEmail(),
                    otp
            );

            return "Registration successful. "
                    + "Verification OTP sent to your email.";
        }

        return "Registration failed";
    }

    @Override
    @Transactional
    public String resendRegistrationOtp(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required";
        }

        String normalizedEmail = email.trim();
        if (!normalizedEmail.matches(EMAIL_PATTERN)) {
            return "Please enter a valid email address";
        }

        Auth existingUser = authRepository.getByEmail(normalizedEmail);
        if (existingUser == null) {
            return "No pending registration found for this email";
        }

        if (existingUser.isEmailVerified()) {
            return "This email is already verified. Please sign in instead.";
        }

        String otp = generateOtp();
        while (otp.equals(existingUser.getOtp())) {
            otp = generateOtp();
        }

        int updated = authRepository.updatePendingRegistrationOtp(
                normalizedEmail,
                otp
        );
        if (updated <= 0) {
            return "This email is already verified. Please sign in instead.";
        }

        emailService.sendOtp(normalizedEmail, otp);
        return "A new verification OTP was sent to your email.";
    }

    // ==================================================
    // EMAIL DOMAIN TYPO VALIDATION
    // ==================================================

    private boolean isGmailDomainTypo(String email) {

        int atIndex = email.lastIndexOf('@');

        String domain = email
                .substring(atIndex + 1)
                .toLowerCase(Locale.ROOT);

        String expectedDomain = "gmail.com";

        int[] distances =
                new int[expectedDomain.length() + 1];

        for (int column = 0;
                column <= expectedDomain.length();
                column++) {

            distances[column] = column;
        }

        for (int row = 1;
                row <= domain.length();
                row++) {

            int diagonal = distances[0];

            distances[0] = row;

            for (int column = 1;
                    column <= expectedDomain.length();
                    column++) {

                int previous = distances[column];

                int substitutionCost =
                        domain.charAt(row - 1)
                        == expectedDomain.charAt(column - 1)
                        ? 0 : 1;

                distances[column] = Math.min(
                        Math.min(
                                distances[column] + 1,
                                distances[column - 1] + 1
                        ),
                        diagonal + substitutionCost
                );

                diagonal = previous;
            }
        }

        return !domain.equals(expectedDomain)
                && distances[expectedDomain.length()] <= 2;
    }

    // ==================================================
    // VERIFY REGISTRATION EMAIL OTP
    // ==================================================

    @Override
    public String verifyEmail(String email, String otp) {

        Auth auth = authRepository.getByEmail(email);

        if (auth == null) {

            return "Email not found";
        }

        if (auth.getOtp() == null
                || !auth.getOtp().equals(otp)) {

            return "Invalid OTP";
        }

        int result =
                authRepository.verifyEmail(email, otp);

        if (result > 0) {

            return "Email verified successfully";
        }

        return "Email verification failed";
    }

    // ==================================================
    // REQUEST PASSWORD RESET OTP
    // ==================================================

    @Override
    public String requestPasswordResetOtp(String email) {

        if (email == null || email.isBlank()) {

            return "Email is required";
        }

        String normalizedEmail =
                normalizeEmail(email);

        Auth auth =
                authRepository.getByEmail(normalizedEmail);

        String responseMessage =
                "If an account exists for this email, "
                + "a password reset code has been sent.";

        if (auth == null) {

            return responseMessage;
        }

        String otp = generateOtp();

        PasswordResetChallenge challenge =
                new PasswordResetChallenge(
                        otp,
                        System.currentTimeMillis()
                                + PASSWORD_RESET_OTP_LIFETIME_MILLIS
                );

        passwordResetChallenges.put(
                normalizedEmail,
                challenge
        );

        try {

            emailService.sendPasswordResetOtp(
                    auth.getEmail(),
                    otp
            );

        } catch (RuntimeException exception) {

            passwordResetChallenges.remove(
                    normalizedEmail,
                    challenge
            );

            throw exception;
        }

        return responseMessage;
    }

    // ==================================================
    // VERIFY PASSWORD RESET OTP
    // ==================================================

    @Override
    public boolean verifyPasswordResetOtp(
            String email,
            String otp) {

        PasswordResetChallenge challenge =
                getValidPasswordResetChallenge(
                        email,
                        otp
                );

        if (challenge == null) {

            return false;
        }

        challenge.verified = true;

        return true;
    }

    // ==================================================
    // RESET PASSWORD
    // ==================================================

    @Override
    @Transactional
    public boolean resetPassword(
            String email,
            String otp,
            String newPassword) {

        if (newPassword == null
                || newPassword.isBlank()) {

            return false;
        }

        String normalizedEmail =
                normalizeEmail(email);

        PasswordResetChallenge challenge =
                getValidPasswordResetChallenge(
                        normalizedEmail,
                        otp
                );

        if (challenge == null
                || !challenge.verified) {

            return false;
        }

        String encodedPassword =
                passwordEncoder.encode(newPassword);

        int updated =
                authRepository.updatePassword(
                        normalizedEmail,
                        encodedPassword
                );

        if (updated > 0) {

            passwordResetChallenges.remove(
                    normalizedEmail,
                    challenge
            );

            return true;
        }

        return false;
    }

    // ==================================================
    // USER AND VENDOR LOGIN
    // ==================================================

    @Override
    @Transactional
    public String login(
            String email,
            String password,
            boolean rememberMe) {

        if (email == null || email.isBlank()) {

            return "Email is required";
        }

        if (password == null || password.isBlank()) {

            return "Password is required";
        }

        Auth auth =
                authRepository.getByEmail(email);

        if (auth == null) {

            return "Email not found";
        }

        // Verify password using BCrypt

        if (auth.getPassword() == null
                || !passwordEncoder.matches(
                        password,
                        auth.getPassword()
                )) {

            return "Invalid password";
        }

        // Check email verification

        if (!auth.isEmailVerified()) {

            return "Please verify your email first";
        }

        // Check vendor approval status

        if ("PENDING".equalsIgnoreCase(auth.getStatus())) {

            return "Vendor approval pending";
        }

        // Check blocked or inactive account

        if ("BLOCKED".equalsIgnoreCase(auth.getStatus())
                || "INACTIVE".equalsIgnoreCase(auth.getStatus())
                || "REJECTED".equalsIgnoreCase(auth.getStatus())
                || "SUSPENDED".equalsIgnoreCase(auth.getStatus())) {

            return "Your account is not active";
        }

        String normalizedEmail =
                normalizeEmail(email);

        AtomicBoolean otpSent =
                new AtomicBoolean(false);

        AtomicBoolean updateFailed =
                new AtomicBoolean(false);

        AtomicLong retryAfterSeconds =
                new AtomicLong(0);

        // Prevent repeated OTP requests

        loginOtpSentAt.compute(
                normalizedEmail,
                (key, lastSentAt) -> {

            long now = System.currentTimeMillis();

            if (lastSentAt != null
                    && now - lastSentAt
                    < LOGIN_OTP_COOLDOWN_MILLIS) {

                retryAfterSeconds.set(
                        (
                            LOGIN_OTP_COOLDOWN_MILLIS
                            - (now - lastSentAt)
                            + 999
                        ) / 1000
                );

                return lastSentAt;
            }

            String otp = generateOtp();

            int result =
                    authRepository.updateOtp(
                            auth.getEmail(),
                            otp
                    );

            if (result <= 0) {

                updateFailed.set(true);

                return lastSentAt;
            }

            emailService.sendOtp(
                    auth.getEmail(),
                    otp
            );

            otpSent.set(true);

            return now;
        });

        if (retryAfterSeconds.get() > 0) {

            return "Please wait "
                    + retryAfterSeconds.get()
                    + " seconds before requesting "
                    + "another login OTP.";
        }

        if (!otpSent.get()) {

            return updateFailed.get()
                    ? "Failed to generate login OTP"
                    : "Failed to send login OTP";
        }

        if (rememberMe) {

            return "Login OTP sent to your email. "
                    + "Remember Me enabled.";
        }

        return "Login OTP sent to your email.";
    }

    // ==================================================
    // USER AND VENDOR LOGIN OTP VERIFICATION
    // ==================================================

    @Override
    public LoginResponse verifyLoginOtp(
            String email,
            String otp,
            boolean rememberMe) {

        if (email == null || email.isBlank()) {

            return new LoginResponse(
                    null,
                    null,
                    null,
                    null,
                    "Email is required"
            );
        }

        Auth auth =
                authRepository.getByEmail(email);

        if (auth == null) {

            return new LoginResponse(
                    null,
                    null,
                    null,
                    null,
                    "Email not found"
            );
        }

        if (!auth.isEmailVerified()) {

            return new LoginResponse(
                    null,
                    null,
                    null,
                    null,
                    "Please verify your email first"
            );
        }

        if ("PENDING".equalsIgnoreCase(auth.getStatus())
                || "BLOCKED".equalsIgnoreCase(auth.getStatus())
                || "INACTIVE".equalsIgnoreCase(auth.getStatus())
                || "REJECTED".equalsIgnoreCase(auth.getStatus())
                || "SUSPENDED".equalsIgnoreCase(auth.getStatus())) {

            return new LoginResponse(
                    null,
                    null,
                    null,
                    null,
                    "Your account is not active"
            );
        }

        if (otp == null
                || auth.getOtp() == null
                || !auth.getOtp().equals(otp)) {

            return new LoginResponse(
                    null,
                    null,
                    null,
                    null,
                    "Invalid OTP"
            );
        }

        // Generate JWT token

        String token = jwtUtil.generateToken(
                auth.getEmail(),
                auth.getRole(),
                auth.getId(),
                rememberMe
        );

        return new LoginResponse(
                token,
                auth.getEmail(),
                auth.getRole(),
                auth.getId(),
                "Login successful"
        );
    }

    // ==================================================
    // ADMIN LOGIN
    // ==================================================

    @Override
    public LoginResponse login(LoginRequest request) {

        if (request == null) {

            return new LoginResponse(
                    false,
                    "Login request is required",
                    null,
                    false
            );
        }

        String email = request.getEmail() == null
                ? ""
                : request.getEmail()
                         .trim()
                         .toLowerCase(Locale.ROOT);

        if (email.isBlank()
                || request.getPassword() == null
                || request.getPassword().isBlank()) {

            return new LoginResponse(
                    false,
                    "Email and password are required",
                    null,
                    false
            );
        }

        // Find admin by email

        Optional<Admin> adminOptional =
                adminDAO.findByEmail(email);

        if (adminOptional.isEmpty()) {

            return new LoginResponse(
                    false,
                    "Invalid email or password",
                    null,
                    false
            );
        }

        Admin admin = adminOptional.get();

        // Verify admin password

        boolean passwordMatches =
                admin.getPassword() != null
                && passwordEncoder.matches(
                        request.getPassword(),
                        admin.getPassword()
                );

        if (!passwordMatches) {

            return new LoginResponse(
                    false,
                    "Invalid email or password",
                    null,
                    false
            );
        }

        // Verify admin account status

        if (!"ACTIVE".equalsIgnoreCase(admin.getStatus())) {

            return new LoginResponse(
                    false,
                    "Your account is inactive",
                    null,
                    false
            );
        }

        // Generate and send admin login OTP

        boolean otpSent =
                otpService.generateAndSendOtp(
                        admin.getAdminId(),
                        admin.getEmail(),
                        "LOGIN"
                );

        if (!otpSent) {

            return new LoginResponse(
                    false,
                    "Unable to send OTP. Please try again.",
                    null,
                    false
            );
        }

        return new LoginResponse(
                true,
                "OTP sent successfully. Please verify your email.",
                admin.getEmail(),
                true
        );
    }

    // ==================================================
    // GET PROFILE
    // ==================================================

    @Override
    public Map<String, Object> getProfile(
            Long authId,
            String email) {

        Auth auth =
                resolveAccount(authId, email);

        return buildProfileResponse(auth);
    }

    // ==================================================
    // UPDATE PROFILE
    // ==================================================

    @Override
    @Transactional
    public Map<String, Object> updateProfile(
            Long authId,
            String email,
            Map<String, Object> updates) {

        Auth auth =
                resolveAccount(authId, email);

        if (updates == null) {

            return buildProfileResponse(auth);
        }

        boolean changedBasicFields = false;

        // Update name

        if (updates.containsKey("name")) {

            Object rawName = updates.get("name");

            String name = rawName == null
                    ? ""
                    : String.valueOf(rawName).trim();

            if (name.isEmpty()) {

                throw new IllegalArgumentException(
                        "Name cannot be empty."
                );
            }

            if (name.length() > 100) {

                throw new IllegalArgumentException(
                        "Name must be 100 characters or fewer."
                );
            }

            auth.setName(name);

            changedBasicFields = true;
        }

        // Update phone number

        if (updates.containsKey("phone")) {

            Object rawPhone = updates.get("phone");

            String phone = rawPhone == null
                    ? ""
                    : String.valueOf(rawPhone).trim();

            if (!phone.isEmpty()
                    && !phone.matches("^\\d{10}$")) {

                throw new IllegalArgumentException(
                        "Enter a valid 10-digit phone number."
                );
            }

            auth.setPhone(
                    phone.isEmpty() ? null : phone
            );

            changedBasicFields = true;
        }

        // Update basic profile details

        if (changedBasicFields) {

            authRepository.updateProfile(
                    auth.getId(),
                    auth.getName(),
                    auth.getPhone()
            );
        }

        // Update profile picture

        if (updates.containsKey("profilePicture")) {

            Object rawPicture =
                    updates.get("profilePicture");

            String picture = rawPicture == null
                    ? null
                    : String.valueOf(rawPicture).trim();

            auth.setProfilePicture(picture);

            authRepository.updateProfilePicture(
                    auth.getId(),
                    picture
            );
        }

        return buildProfileResponse(auth);
    }

    // ==================================================
    // REQUEST EMAIL CHANGE OTP
    // ==================================================

    @Override
    public String requestEmailChange(
            Long authId,
            String email,
            String newEmail) {

        Auth currentUser =
                resolveAccount(authId, email);

        String trimmedEmail = newEmail == null
                ? ""
                : newEmail.trim();

        // Validate new email

        if (trimmedEmail.isEmpty()
                || !trimmedEmail.matches(EMAIL_PATTERN)) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (isGmailDomainTypo(trimmedEmail)) {

            throw new IllegalArgumentException(
                    "Please check your email domain. "
                    + "Did you mean gmail.com?"
            );
        }

        // Prevent existing email selection

        if (currentUser.getEmail() != null
                && currentUser.getEmail()
                              .equalsIgnoreCase(trimmedEmail)) {

            throw new IllegalArgumentException(
                    "Enter a different email address "
                    + "from your current email."
            );
        }

        // Check duplicate email

        Auth existing =
                authRepository.getByEmail(trimmedEmail);

        if (existing != null
                && !existing.getId()
                            .equals(currentUser.getId())) {

            throw new IllegalArgumentException(
                    "Email is already registered "
                    + "to another account."
            );
        }

        String otp = generateOtp();

        EmailChangeChallenge challenge =
                new EmailChangeChallenge(
                        trimmedEmail,
                        otp,
                        System.currentTimeMillis()
                                + PASSWORD_RESET_OTP_LIFETIME_MILLIS
                );

        emailChangeChallenges.put(
                currentUser.getId(),
                challenge
        );

        try {

            emailService.sendOtp(
                    trimmedEmail,
                    otp
            );

        } catch (RuntimeException exception) {

            emailChangeChallenges.remove(
                    currentUser.getId(),
                    challenge
            );

            throw exception;
        }

        return "Verification code sent to "
                + trimmedEmail;
    }

    // ==================================================
    // VERIFY EMAIL CHANGE OTP
    // ==================================================

    @Override
    @Transactional
    public Map<String, Object> verifyEmailChange(
            Long authId,
            String email,
            String otp) {

        Auth currentUser =
                resolveAccount(authId, email);

        if (otp == null
                || !otp.trim().matches("^\\d{6}$")) {

            throw new IllegalArgumentException(
                    "Enter the 6-digit verification code."
            );
        }

        EmailChangeChallenge challenge =
                emailChangeChallenges.get(
                        currentUser.getId()
                );

        // Check OTP expiration

        if (challenge == null
                || System.currentTimeMillis()
                >= challenge.expiresAt) {

            if (challenge != null) {

                emailChangeChallenges.remove(
                        currentUser.getId(),
                        challenge
                );
            }

            throw new IllegalArgumentException(
                    "Verification code expired. "
                    + "Please request a new code."
            );
        }

        // Verify OTP

        if (!challenge.otp.equals(otp.trim())) {

            throw new IllegalArgumentException(
                    "Invalid verification code."
            );
        }

        // Check email availability again

        Auth existing =
                authRepository.getByEmail(
                        challenge.newEmail
                );

        if (existing != null
                && !existing.getId()
                            .equals(currentUser.getId())) {

            throw new IllegalArgumentException(
                    "Email is already registered "
                    + "to another account."
            );
        }

        // Update email in database

        authRepository.updateEmail(
                currentUser.getId(),
                challenge.newEmail
        );

        // Remove used OTP challenge

        emailChangeChallenges.remove(
                currentUser.getId(),
                challenge
        );

        currentUser.setEmail(challenge.newEmail);

        // Generate fresh JWT with updated email

        String freshToken =
                jwtUtil.generateToken(
                        currentUser.getEmail(),
                        currentUser.getRole(),
                        currentUser.getId()
                );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "profile",
                buildProfileResponse(currentUser)
        );

        response.put(
                "token",
                freshToken
        );

        return response;
    }

    // ==================================================
    // ADMIN LOGOUT
    // ==================================================

    @Override
    public void logout(
            Long adminId,
            boolean logoutOtherDevices) {

        // JWT session invalidation must be implemented
        // using session management or token revocation.

        // Existing logout method signature retained.
    }

    // ==================================================
    // RESOLVE USER ACCOUNT
    // ==================================================

    private Auth resolveAccount(
            Long authId,
            String email) {

        Auth auth = authId != null
                ? authRepository.getById(authId)
                : null;

        if (auth == null
                && email != null
                && !email.isBlank()) {

            auth = authRepository.getByEmail(
                    email.trim()
            );
        }

        if (auth == null) {

            throw new ResourceNotFoundException(
                    "Account not found."
            );
        }

        return auth;
    }

    // ==================================================
    // BUILD PROFILE RESPONSE
    // ==================================================

    private Map<String, Object> buildProfileResponse(
            Auth auth) {

        Map<String, Object> profile =
                new LinkedHashMap<>();

        profile.put("id", auth.getId());

        profile.put("authId", auth.getId());

        profile.put("name", auth.getName());

        profile.put("email", auth.getEmail());

        profile.put("phone", auth.getPhone());

        profile.put("role", auth.getRole());

        profile.put("status", auth.getStatus());

        profile.put(
                "emailVerified",
                auth.isEmailVerified()
        );

        profile.put(
                "profilePicture",
                auth.getProfilePicture()
        );

        return profile;
    }

    // ==================================================
    // GENERATE SIX-DIGIT OTP
    // ==================================================

    private String generateOtp() {

        return String.valueOf(
                100000 + secureRandom.nextInt(900000)
        );
    }

    // ==================================================
    // VALIDATE PASSWORD RESET CHALLENGE
    // ==================================================

    private PasswordResetChallenge
            getValidPasswordResetChallenge(
                    String email,
                    String otp) {

        String normalizedEmail =
                normalizeEmail(email);

        if (normalizedEmail == null
                || otp == null) {

            return null;
        }

        PasswordResetChallenge challenge =
                passwordResetChallenges.get(
                        normalizedEmail
                );

        if (challenge == null) {

            return null;
        }

        // Check OTP expiration

        if (System.currentTimeMillis()
                >= challenge.expiresAt) {

            passwordResetChallenges.remove(
                    normalizedEmail,
                    challenge
            );

            return null;
        }

        // Check OTP value

        if (!challenge.otp.equals(otp.trim())) {

            return null;
        }

        return challenge;
    }

    // ==================================================
    // NORMALIZE EMAIL
    // ==================================================

    private String normalizeEmail(String email) {

        return email == null || email.isBlank()
                ? null
                : email.trim()
                       .toLowerCase(Locale.ROOT);
    }

    // ==================================================
    // PASSWORD RESET CHALLENGE CLASS
    // ==================================================

    private static final class PasswordResetChallenge {

        private final String otp;

        private final long expiresAt;

        private volatile boolean verified;

        private PasswordResetChallenge(
                String otp,
                long expiresAt) {

            this.otp = otp;

            this.expiresAt = expiresAt;

            this.verified = false;
        }
    }

    // ==================================================
    // EMAIL CHANGE CHALLENGE CLASS
    // ==================================================

    private static final class EmailChangeChallenge {

        private final String newEmail;

        private final String otp;

        private final long expiresAt;

        private EmailChangeChallenge(
                String newEmail,
                String otp,
                long expiresAt) {

            this.newEmail = newEmail;

            this.otp = otp;

            this.expiresAt = expiresAt;
        }
    }
}