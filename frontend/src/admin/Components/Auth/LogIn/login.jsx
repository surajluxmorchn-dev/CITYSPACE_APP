
import { useEffect, useRef, useState } from "react";
import "./login.css";

function validateEmailAddress(value) {
  const email = value.trim();
  const [localPart, domain, ...extraParts] = email.split("@");

  if (
    email.length > 254 ||
    !localPart ||
    !domain ||
    extraParts.length > 0 ||
    localPart.length > 64 ||
    localPart.startsWith(".") ||
    localPart.endsWith(".") ||
    localPart.includes("..") ||
    !/^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+$/.test(localPart)
  ) {
    return false;
  }

  const labels = domain.split(".");

  return (
    domain.length <= 253 &&
    labels.length > 1 &&
    labels.at(-1).length >= 2 &&
    labels.every(
      (label) =>
        label.length <= 63 &&
        /^[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?$/.test(label)
    )
  );
}

// Main Admin Login Component
const AdminLogin = ({ children }) => {
  return <div className="admin-login-page">{children}</div>;
};

AdminLogin.validateEmailAddress = validateEmailAddress;

// Left Branding Panel
AdminLogin.Branding = () => {
  return (
    <aside className="branding-panel">
      <div className="brand-logo">cityspace</div>

      <div className="branding-content">
        <p className="portal-label">Admin Portal</p>

        <h1>
          Secure access
          <br />
          to cityspace
        </h1>

        <p className="branding-description">
          Manage your city platform with confidence.
        </p>

        <div className="security-points">
          {[
            "Protected admin access",
            "Verified identity",
            "Secure sessions",
          ].map((item) => (
            <div className="security-item" key={item}>
              <span className="check-circle">✓</span>
              <span>{item}</span>
            </div>
          ))}
        </div>
      </div>

      <div className="city-illustration">
        <svg viewBox="0 0 350 260" fill="none">
          <path
            d="M0 220 L350 220"
            stroke="#76C7B9"
            strokeWidth="1.5"
          />

          {/* Buildings */}
          <path d="M35 220 V160 H65 V220" stroke="#76C7B9" />
          <path d="M42 160 V115 L58 100 V160" stroke="#76C7B9" />
          <path d="M72 220 V100 L94 80 V220" stroke="#76C7B9" />
          <path d="M94 220 V145 H130 V220" stroke="#76C7B9" />
          <path d="M130 220 V115 L155 95 V220" stroke="#76C7B9" />
          <path d="M155 220 V150 H180 V220" stroke="#76C7B9" />
          <path d="M185 220 V135 H215 V220" stroke="#76C7B9" />
          <path d="M215 220 V110 L235 110 V220" stroke="#76C7B9" />

          {/* Windows */}
          {[175, 185, 195].map((y) => (
            <g key={y} stroke="#76C7B9">
              <path d={`M80 ${y} H90`} />
              <path d={`M100 ${y} H120`} />
              <path d={`M165 ${y} H175`} />
              <path d={`M195 ${y} H210`} />
            </g>
          ))}

          {/* Security Shield */}
          <path
            d="M265 20 Q300 42 335 20 V90 Q330 135 265 165 Q200 135 195 90 V20 Q230 42 265 20Z"
            stroke="#76C7B9"
            strokeWidth="1.5"
          />

          <path
            d="M265 35 Q295 52 320 35 V88 Q315 125 265 148 Q215 125 210 88 V35 Q240 52 265 35Z"
            stroke="#76C7B9"
          />

          {/* Lock */}
          <rect
            x="244"
            y="83"
            width="42"
            height="35"
            rx="5"
            stroke="#76C7B9"
            strokeWidth="1.5"
          />

          <path
            d="M253 83 V72 A12 12 0 0 1 277 72 V83"
            stroke="#76C7B9"
            strokeWidth="1.5"
          />

          <circle cx="265" cy="99" r="3" stroke="#76C7B9" />
          <path d="M265 102 V108" stroke="#76C7B9" />

          {/* Ground */}
          <path
            d="M0 225 Q60 200 120 225 T240 225 T350 225"
            stroke="#76C7B9"
          />
        </svg>
      </div>
    </aside>
  );
};

// Breadcrumb
AdminLogin.Breadcrumb = () => (
  <div className="breadcrumb">
    <span>Admin</span>
    <span>/</span>
    <span className="active-breadcrumb">
      Authentication &amp; Security
    </span>
  </div>
);

// Login Form
AdminLogin.Form = function LoginForm({
  onForgot,
  onLogin,
  demoMode,
  authNotice,
}) {
  const [email, setEmail] = useState(() => {
    try {
      return localStorage.getItem("cityspace-admin-email") || "";
    } catch {
      return "";
    }
  });

  const [password, setPassword] = useState("");

  const [rememberMe, setRememberMe] = useState(() => {
    try {
      return Boolean(localStorage.getItem("cityspace-admin-email"));
    } catch {
      return false;
    }
  });

  const [error, setError] = useState("");
  const [storageWarning, setStorageWarning] = useState("");
  const [loading, setLoading] = useState(false);
  const [passwordVisible, setPasswordVisible] = useState(false);
  const [showRecentInput, setShowRecentInput] = useState(false);

  const revealTimeout = useRef(null);

  useEffect(
    () => () => window.clearTimeout(revealTimeout.current),
    []
  );

  const handleRememberEmailChange = (checked) => {
    setRememberMe(checked);
    setStorageWarning("");

    if (!checked) {
      try {
        localStorage.removeItem("cityspace-admin-email");
      } catch {
        setStorageWarning(
          "This browser could not update the saved email preference."
        );
      }
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (!email.trim()) {
      setError("Please enter your email address.");
      return;
    }

    if (!validateEmailAddress(email)) {
      setError("Please enter a valid email address.");
      return;
    }

    if (!password.trim()) {
      setError("Please enter your password.");
      return;
    }

    if (password.length < 8 || password.length > 128) {
      setError("Password must be between 8 and 128 characters.");
      return;
    }

    setLoading(true);

    try {
      const normalizedEmail = email.trim().toLowerCase();

      try {
        if (rememberMe) {
          localStorage.setItem(
            "cityspace-admin-email",
            normalizedEmail
          );
        } else {
          localStorage.removeItem("cityspace-admin-email");
        }
      } catch {
        setStorageWarning(
          "This browser could not update the saved email preference."
        );
      }

      await onLogin(normalizedEmail, password);
    } catch (loginError) {
      setError("Invalid email id or password");
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="login-card">
      <div className="login-heading">
        <h2>Admin Login</h2>
        <p>Sign in to your administrator account.</p>
      </div>

      {authNotice && (
        <p
          className={
            authNotice.toLowerCase().includes("password changed successfully")
              ? "form-success"
              : "form-error"
          }
          role="status"
        >
          {authNotice}
        </p>
      )}

      <form
        className="login-form"
        onSubmit={handleSubmit}
        autoComplete="off"
      >
        {storageWarning && (
          <p className="form-error" role="status">
            {storageWarning}
          </p>
        )}

        <div className="form-group">
          <label htmlFor="email">Email address</label>

          <input
            id="email"
            type="email"
            placeholder="Enter your email"
            value={email}
            onChange={(e) => {
              setEmail(e.target.value);
              setError("");
            }}
            autoComplete="off"
            maxLength={254}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? "login-error" : undefined}
            required
          />
        </div>

        <div className="form-group password-group">
          <label htmlFor="password">Password</label>

          <div className="password-input-wrapper">
            <input
              id="password"
              type={
                passwordVisible || showRecentInput
                  ? "text"
                  : "password"
              }
              placeholder="Enter your password"
              value={password}
              onChange={(e) => {
                setPassword(e.target.value);
                setError("");
                setShowRecentInput(true);

                window.clearTimeout(revealTimeout.current);

                revealTimeout.current = window.setTimeout(
                  () => setShowRecentInput(false),
                  500
                );
              }}
              autoComplete="new-password"
              minLength={8}
              maxLength={128}
              aria-invalid={Boolean(error)}
              aria-describedby={error ? "login-error" : undefined}
              required
            />

            <button
              type="button"
              className="password-visibility-toggle"
              onClick={() => {
                if (passwordVisible) {
                  setPasswordVisible(false);
                  setShowRecentInput(false);
                  window.clearTimeout(revealTimeout.current);
                } else {
                  setPasswordVisible(true);
                }
              }}
              aria-label={
                passwordVisible ? "Hide password" : "Show password"
              }
              aria-pressed={passwordVisible}
            >
              {passwordVisible ? (
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M3 3l18 18M10.6 10.6a2 2 0 002.8 2.8" />
                  <path d="M9.9 5.2A10.7 10.7 0 0112 5c5.5 0 9 7 9 7a15.4 15.4 0 01-3 3.8M6.2 6.2C3.9 7.8 3 12 3 12s3.5 7 9 7a9.9 9.9 0 004.1-.9" />
                </svg>
              ) : (
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M3 12s3.5-7 9-7 9 7 9 7-3.5 7-9 7-9-7-9-7z" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              )}
            </button>
          </div>

          <small className="password-hint">
            Use 8–128 characters. Newly typed characters show for 0.5 seconds.
          </small>
        </div>

        <div className="form-options">
          <label className="remember-option">
            <input
              type="checkbox"
              checked={rememberMe}
              onChange={(e) =>
                handleRememberEmailChange(e.target.checked)
              }
            />

            <span>Remember email on this device</span>
          </label>

          <button
            type="button"
            className="forgot-link"
            onClick={onForgot}
          >
            Forgot Password
          </button>
        </div>

        {error && (
          <p
            id="login-error"
            className="form-error"
            role="alert"
          >
            {error}
          </p>
        )}

        <button
          type="submit"
          className="sign-in-button"
          disabled={loading}
        >
          {loading ? <span className="button-spinner" /> : null}
          {loading ? "Signing in..." : "Sign in"}
        </button>
      </form>

      {demoMode && (
        <p className="demo-notice" role="note">
          Development demo: sign-in is simulated until an admin API is configured.
        </p>
      )}

      <p className="authorized-text">
        Only authorized administrators can sign in.
      </p>

      <div className="secure-access">
        <svg
          width="28"
          height="30"
          viewBox="0 0 28 30"
          fill="none"
        >
          <path
            d="M14 2L24 6V14C24 21 19 26 14 28C9 26 4 21 4 14V6L14 2Z"
            stroke="currentColor"
            strokeWidth="2"
          />

          <path
            d="M9 14L12 17L19 10"
            stroke="currentColor"
            strokeWidth="2"
          />
        </svg>

        <span>Secure admin access</span>
      </div>
    </section>
  );
};

// Main Content
AdminLogin.Content = ({
  onForgot,
  onLogin,
  demoMode,
  authNotice,
}) => (
  <main className="login-content">
    <AdminLogin.Breadcrumb />

    <AdminLogin.Form
      onForgot={onForgot}
      onLogin={onLogin}
      demoMode={demoMode}
      authNotice={authNotice}
    />
  </main>
);

// Complete Layout
export default AdminLogin;
