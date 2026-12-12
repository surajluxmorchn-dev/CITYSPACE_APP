
import { useState, useEffect, useRef } from "react";
import AdminLogin from "../LogIn/login.jsx";
import {
  requestPasswordReset,
  resendAdminOtp,
  verifyAdminOtp,
} from "../../../Api/adminApi.js";
import "./otp.css";

const OTP_EXPIRY_SECONDS = 300;
const RESEND_COOLDOWN_SECONDS = 30;

const OTPVerification = ({ children }) => {
  return <div className="otp-page">{children}</div>;
};

// Breadcrumb
OTPVerification.Breadcrumb = () => (
  <div className="otp-breadcrumb">
    <span>Admin</span>
    <span>/</span>
    <strong>Authentication &amp; Security</strong>
  </div>
);

// Email Badge
OTPVerification.EmailBadge = ({ email }) => {
  const [name, domain] = (email || "").split("@");
  const maskedEmail = `${name?.slice(0, 1)}***@${domain || ""}`;

  return (
    <div className="otp-email-badge">
      <span>✉</span>
      <strong>{maskedEmail}</strong>
    </div>
  );
};

// OTP Inputs
OTPVerification.Inputs = ({ otp, setOtp, inputRefs, disabled }) => {
  const handleChange = (value, index) => {
    if (!/^\d?$/.test(value)) return;

    const updated = [...otp];
    updated[index] = value;
    setOtp(updated);

    if (value && index < 5) {
      inputRefs.current[index + 1]?.focus();
    }
  };

  const handleKeyDown = (e, index) => {
    if (e.key === "Backspace" && !otp[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  const handlePaste = (e) => {
    e.preventDefault();

    const pasted = e.clipboardData
      .getData("text")
      .replace(/\D/g, "")
      .slice(0, 6);

    if (!pasted) return;

    const updated = Array(6).fill("");

    pasted.split("").forEach((digit, index) => {
      updated[index] = digit;
    });

    setOtp(updated);
    inputRefs.current[Math.min(pasted.length, 5)]?.focus();
  };

  return (
    <div className="otp-input-container">
      {otp.map((digit, index) => (
        <input
          key={index}
          ref={(el) => (inputRefs.current[index] = el)}
          type="text"
          inputMode="numeric"
          autoComplete={index === 0 ? "one-time-code" : "off"}
          maxLength={1}
          value={digit}
          disabled={disabled}
          onChange={(e) => handleChange(e.target.value, index)}
          onKeyDown={(e) => handleKeyDown(e, index)}
          onPaste={handlePaste}
          aria-label={`OTP digit ${index + 1}`}
        />
      ))}
    </div>
  );
};

// OTP Expiry Timer
OTPVerification.Timer = ({ seconds }) => {
  const minutes = Math.floor(seconds / 60);
  const remaining = seconds % 60;

  return (
    <p className="otp-timer">
      Code expires in{" "}
      <strong>
        {String(minutes).padStart(2, "0")}:
        {String(remaining).padStart(2, "0")}
      </strong>
    </p>
  );
};

// Security Message
OTPVerification.SecurityMessage = () => (
  <div className="otp-security-message">
    <span className="security-icon">♢</span>
    <span className="security-divider"></span>
    <p>Never share your verification code.</p>
  </div>
);

// OTP Form
OTPVerification.Form = function OTPForm({
  email = "",
  demoMode = false,
  onVerify,
  onResend,
  onChangeEmail,
  onBack,
  backLabel = "Back to forgot password",
  allowChangeEmail = true,
}) {
  const [otp, setOtp] = useState(Array(6).fill(""));

  // OTP expires after 5 minutes
  const [seconds, setSeconds] = useState(OTP_EXPIRY_SECONDS);

  // Resend button has its own 30-second cooldown
  const [resendSeconds, setResendSeconds] = useState(
    RESEND_COOLDOWN_SECONDS
  );

  const [loading, setLoading] = useState(false);
  const [resending, setResending] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [editEmail, setEditEmail] = useState(false);
  const [currentEmail, setCurrentEmail] = useState(email);
  const [newEmail, setNewEmail] = useState(email);

  const inputRefs = useRef([]);

  // OTP expiry countdown
  useEffect(() => {
    if (seconds <= 0) return;

    const timer = setTimeout(() => {
      setSeconds((prev) => Math.max(prev - 1, 0));
    }, 1000);

    return () => clearTimeout(timer);
  }, [seconds]);

  // Resend cooldown countdown
  useEffect(() => {
    if (resendSeconds <= 0) return;

    const timer = setTimeout(() => {
      setResendSeconds((prev) => Math.max(prev - 1, 0));
    }, 1000);

    return () => clearTimeout(timer);
  }, [resendSeconds]);

  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, []);

  // Verify OTP
  const handleVerify = async (e) => {
    e.preventDefault();

    setError("");
    setSuccess("");

    if (otp.join("").length !== 6) {
      setError("Please enter the complete 6-digit OTP.");
      return;
    }

    if (seconds === 0) {
      setError("OTP expired. Please resend a new code.");
      return;
    }

    setLoading(true);

    try {
      if (onVerify) {
        await onVerify(otp.join(""), currentEmail);
      } else {
        await verifyAdminOtp(currentEmail, otp.join(""));
      }

      setSuccess("OTP verified successfully!");
    } catch (err) {
      setError(err.message || "Invalid OTP. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  // Resend OTP
  const handleResend = async () => {
    if (resendSeconds > 0 || resending) return;

    setError("");
    setSuccess("");
    setResending(true);

    try {
      const response = onResend
        ? await onResend(currentEmail)
        : await resendAdminOtp(currentEmail);

      // Handle backend cooldown response
      if (response?.success === false) {
        const backendRemaining =
          Number(response?.remainingSeconds) || RESEND_COOLDOWN_SECONDS;

        setResendSeconds(Math.max(backendRemaining, 1));

        throw new Error(
          response?.message || "Please wait before requesting another OTP."
        );
      }

      setOtp(Array(6).fill(""));
      setSeconds(OTP_EXPIRY_SECONDS);
      setResendSeconds(RESEND_COOLDOWN_SECONDS);

      inputRefs.current[0]?.focus();

      setSuccess("A new verification code has been sent.");
    } catch (err) {
      setError(err.message || "Unable to resend OTP.");
    } finally {
      setResending(false);
    }
  };

  // Change Email
  const handleChangeEmail = async (e) => {
    e.preventDefault();

    setError("");
    setSuccess("");

    const normalizedEmail = newEmail.trim().toLowerCase();

    if (!AdminLogin.validateEmailAddress(normalizedEmail)) {
      setError("Please enter a valid email address.");
      return;
    }

    try {
      setResending(true);

      if (onChangeEmail) {
        await onChangeEmail(normalizedEmail);
      } else {
        await requestPasswordReset(normalizedEmail);
      }

      setEditEmail(false);
      setCurrentEmail(normalizedEmail);
      setOtp(Array(6).fill(""));
      setSeconds(OTP_EXPIRY_SECONDS);
      setResendSeconds(RESEND_COOLDOWN_SECONDS);

      setSuccess("Verification code sent to your new email.");
    } catch (err) {
      setError(err.message || "Unable to change email.");
    } finally {
      setResending(false);
    }
  };

  return (
    <section className="otp-card">
      <button
        type="button"
        className="otp-back-button"
        onClick={onBack}
      >
        ← {backLabel}
      </button>

      <div className="otp-heading">
        <h1>OTP Verification</h1>
        <p>Enter the 6-digit code sent to your email.</p>
      </div>

      <OTPVerification.EmailBadge email={currentEmail} />

      {demoMode && (
        <p className="otp-demo-notice" role="note">
          Development demo: the code is printed in the browser console.
        </p>
      )}

      {editEmail ? (
        <form className="otp-email-edit" onSubmit={handleChangeEmail}>
          <label htmlFor="new-email">New email address</label>

          <input
            id="new-email"
            type="email"
            value={newEmail}
            onChange={(e) => setNewEmail(e.target.value)}
            required
          />

          <div className="otp-email-actions">
            <button
              type="button"
              onClick={() => setEditEmail(false)}
              disabled={resending}
            >
              Cancel
            </button>

            <button type="submit" disabled={resending}>
              {resending ? "Sending..." : "Update Email"}
            </button>
          </div>
        </form>
      ) : (
        <>
          <form onSubmit={handleVerify}>
            <OTPVerification.Inputs
              otp={otp}
              setOtp={(value) => {
                setOtp(value);
                setError("");
                setSuccess("");
              }}
              inputRefs={inputRefs}
              disabled={loading}
            />

            <OTPVerification.Timer seconds={seconds} />

            {error && <p className="otp-error">{error}</p>}
            {success && <p className="otp-success">{success}</p>}

            <button
              type="submit"
              className="otp-verify-button"
              disabled={loading || seconds === 0}
            >
              {loading ? "Verifying..." : "Verify Code"}
            </button>
          </form>

          <div className="otp-resend-section">
            <p>
              Didn’t receive the code?{" "}

              <button
                type="button"
                className="otp-resend-link"
                disabled={resendSeconds > 0 || resending}
                onClick={handleResend}
              >
                {resending
                  ? "Sending..."
                  : resendSeconds > 0
                    ? `Resend code (${resendSeconds}s)`
                    : "Resend code"}
              </button>
            </p>

            {allowChangeEmail && (
              <button
                type="button"
                className="change-email-link"
                disabled={resending}
                onClick={() => {
                  setEditEmail(true);
                  setError("");
                  setSuccess("");
                }}
              >
                Change email address
              </button>
            )}
          </div>
        </>
      )}

      <OTPVerification.SecurityMessage />
    </section>
  );
};

// Content
OTPVerification.Content = ({ children }) => (
  <main className="otp-main-content">
    <OTPVerification.Breadcrumb />
    {children}
  </main>
);

export default OTPVerification;
