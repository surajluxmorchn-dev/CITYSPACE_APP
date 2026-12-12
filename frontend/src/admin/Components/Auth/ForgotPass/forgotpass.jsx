
import { useState } from "react";
import AdminLogin from "../LogIn/login.jsx";
import "./forgotpass.css";

// Main Component
const ForgotPassword = ({ children }) => {
  return <div className="forgot-page">{children}</div>;
};

// Breadcrumb Component
ForgotPassword.Breadcrumb = () => {
  return ( 
    <div className="fp-breadcrumb">
      <span>Admin</span>
      <span>/</span>
      <span className="breadcrumb-active">
        Authentication &amp; Security
      </span>
    </div>
  );
};

// Forgot Password Form Component
ForgotPassword.Form = function ForgotPasswordForm({
  onBack,
  onSubmit,
  onSuccess,
  demoMode = false,
}) {
  const [email, setEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("idle");
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();

    setError("");
    setStatus("idle");

    if (!email.trim()) {
      setError("Please enter your registered email address.");
      return;
    }

    const normalizedEmail = email.trim().toLowerCase();
    if (!AdminLogin.validateEmailAddress(normalizedEmail)) {
      setError("Please enter a valid email address.");
      return;
    }

    setLoading(true);

    try {
      if (!onSubmit) {
        throw new Error("The password reset service is not configured.");
      }

      await onSubmit(normalizedEmail);
      setStatus("success");
      onSuccess?.(normalizedEmail);
    } catch (err) {
      setError(
        err?.message || "Unable to send reset link. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="fp-card">

      {/* Back to Login */}
      <button
        type="button"
        className="back-to-login"
        onClick={onBack || (() => window.history.back())}
      >
        <span className="back-arrow">←</span>
        Back to login
      </button>

      {/* Heading */}
      <div className="fp-heading">
        <h1>Forgot Password?</h1>
        <p>Enter your registered email to reset your password.</p>
      </div>
      {demoMode && (
        <p className="fp-demo-notice" role="note">
          Development demo: the one-time code will be printed in the browser console.
        </p>
      )}

      {/* Form */}
      <form onSubmit={handleSubmit} className="fp-form">

        <div className="fp-input-group">
          <label htmlFor="reset-email">
            Email address <span>*</span>
          </label>

          <div className="fp-input-wrapper">
            <span className="email-icon">
              <svg
                width="19"
                height="19"
                viewBox="0 0 24 24"
                fill="none"
              >
                <rect
                  x="3"
                  y="5"
                  width="18"
                  height="14"
                  rx="1"
                  stroke="currentColor"
                  strokeWidth="1.5"
                />
                <path
                  d="M4 6L12 13L20 6"
                  stroke="currentColor"
                  strokeWidth="1.5"
                />
              </svg>
            </span>

            <input
              id="reset-email"
              type="email"
              placeholder="Enter your email address"
              value={email}
              onChange={(e) => {
                setEmail(e.target.value);
                setError("");
                setStatus("idle");
              }}
              autoComplete="email"
              maxLength={254}
              required
            />
          </div>
        </div>

        {/* Error Message */}
        {error && (
          <div className="fp-error">
            {error}
          </div>
        )}

        {/* Success Message */}
        {status === "success" && (
          <div className="fp-success-message" role="status">
            <span className="success-icon">✓</span>
            <span>
              A verification code has been sent. Please check your inbox.
            </span>
          </div>
        )}

        {/* Submit Button */}
        <button
          type="submit"
          className="send-reset-button"
          disabled={loading}
        >
          {loading ? "Sending..." : "Send Verification Code"}

          {!loading && (
            <span className="submit-arrow">→</span>
          )}
        </button>
      </form>

      {/* Information Message */}
      <div className="fp-info-message">
        <span className="info-icon">ⓘ</span>
        <span>
          Check your inbox for the verification code.
        </span>
      </div>

      {/* Divider */}
      <div className="fp-divider"></div>

      {/* Support */}
      <div className="fp-support">
        <span className="support-icon">ⓘ</span>
        <span>Need help?</span>
        <button
          type="button"
          onClick={() => {
            window.location.href = "mailto:support@cityspace.in";
          }}
        >
          Contact support
        </button>
      </div>
    </section>
  );
};

// Main Content Component
ForgotPassword.Content = ({ children }) => {
  return (
    <main className="fp-main-content">
      <ForgotPassword.Breadcrumb />
      {children}
    </main>
  );
};

// Export Component
export default ForgotPassword;
