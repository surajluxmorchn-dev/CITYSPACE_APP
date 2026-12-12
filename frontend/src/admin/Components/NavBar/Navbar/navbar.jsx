import { useMemo, useRef, useState } from "react";
import NotificationsNoneIcon from "@mui/icons-material/NotificationsNone";
import LogoutIcon from "@mui/icons-material/Logout";
import "./navbar.css";

function Navbar({
  email = "",
  location = "Chennai, Tamil Nadu",
  categories = [],
  activeCategory,
  searchValue = "",
  suggestions = [],
  onSearchChange,
  onSelectCategory,
  onLogout,
}) {
  const [activeSuggestion, setActiveSuggestion] = useState(-1);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [avatarImage, setAvatarImage] = useState(
    () => {
      try {
        return sessionStorage.getItem("admin-profile-image") || "";
      } catch {
        return "";
      }
    }
  );
  const [avatarMessage, setAvatarMessage] = useState("");
  const avatarInputRef = useRef(null);
  const avatarInitial = email.trim().split("@")[0]?.charAt(0).toUpperCase() || "A";
  const matchingSuggestions = useMemo(
    () => suggestions
      .filter((suggestion) =>
        suggestion.toLowerCase().includes(searchValue.trim().toLowerCase())
      )
      .slice(0, 6),
    [searchValue, suggestions]
  );
  const showSuggestions = searchValue.trim() && activeSuggestion !== -1;

  const handleAvatarUpload = (event) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;

    if (!file.type.startsWith("image/")) {
      setAvatarMessage("Choose an image file.");
      return;
    }

    if (file.size > 1024 * 1024) {
      setAvatarMessage("Choose an image smaller than 1 MB.");
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result !== "string") {
        setAvatarMessage("Could not read that image. Please try another.");
        return;
      }

      try {
        sessionStorage.setItem("admin-profile-image", reader.result);
        setAvatarImage(reader.result);
        setAvatarMessage("Profile image updated.");
      } catch {
        setAvatarMessage("Could not save that image. Choose a smaller image.");
      }
    };
    reader.onerror = () => setAvatarMessage("Could not read that image. Please try another.");
    reader.readAsDataURL(file);
  };

  const selectSuggestion = (suggestion) => {
    const isCategory = categories.includes(suggestion);
    onSearchChange?.(isCategory ? "" : suggestion);
    if (isCategory) onSelectCategory?.(suggestion);
    setActiveSuggestion(-1);
  };

  const handleSearchKeyDown = (event) => {
    if (event.key === "Escape") {
      setActiveSuggestion(-1);
    } else if (matchingSuggestions.length && event.key === "ArrowDown") {
      event.preventDefault();
      setActiveSuggestion((active) => (active + 1) % matchingSuggestions.length);
    } else if (matchingSuggestions.length && event.key === "ArrowUp") {
      event.preventDefault();
      setActiveSuggestion((active) =>
        active <= 0 ? matchingSuggestions.length - 1 : active - 1
      );
    } else if (event.key === "Enter" && activeSuggestion >= 0) {
      const selected = matchingSuggestions[activeSuggestion];
      if (selected) {
        event.preventDefault();
        selectSuggestion(selected);
      }
    }
  };

  return (
    <header className="admin-navbar">
      <div className="admin-navbar-top">
        <div className="admin-navbar-location">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M20 10c0 5-8 12-8 12S4 15 4 10a8 8 0 1 1 16 0Z" />
            <circle cx="12" cy="10" r="2.5" />
          </svg>
          <span>{location}</span>
        </div>

        <div className="admin-navbar-tools">
          <div className="admin-navbar-search-wrap">
            <label className="admin-navbar-search">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <circle cx="10.8" cy="10.8" r="6.8" />
                <path d="m16 16 4.5 4.5" />
              </svg>
              <span className="visually-hidden">Search dashboard data</span>
              <input
                type="search"
                placeholder="Search"
                value={searchValue}
                role="combobox"
                aria-autocomplete="list"
                aria-expanded={Boolean(showSuggestions && matchingSuggestions.length)}
                aria-controls="admin-navbar-suggestions"
                aria-activedescendant={
                  activeSuggestion >= 0
                    ? `admin-navbar-suggestion-${activeSuggestion}`
                    : undefined
                }
                onFocus={() => setActiveSuggestion(0)}
                onChange={(event) => {
                  onSearchChange?.(event.target.value);
                  setActiveSuggestion(0);
                }}
                onKeyDown={handleSearchKeyDown}
              />
            </label>
            {showSuggestions && matchingSuggestions.length > 0 && (
              <div
                className="admin-navbar-suggestions"
                id="admin-navbar-suggestions"
                role="listbox"
              >
                {matchingSuggestions.map((suggestion, index) => (
                  <button
                    type="button"
                    role="option"
                    aria-selected={index === activeSuggestion}
                    id={`admin-navbar-suggestion-${index}`}
                    className="admin-navbar-suggestion"
                    key={suggestion}
                    onMouseDown={(event) => event.preventDefault()}
                    onClick={() => selectSuggestion(suggestion)}
                  >
                    {suggestion}
                  </button>
                ))}
              </div>
            )}
          </div>
          <div className="admin-navbar-notification-wrap">
            <button
              type="button"
              className="admin-navbar-notification"
              aria-label="Notifications"
              aria-expanded={notificationsOpen}
              aria-haspopup="dialog"
              onClick={() => setNotificationsOpen((open) => !open)}
            >
              <NotificationsNoneIcon sx={{ fontSize: 18 }} aria-hidden="true" />
            </button>
            {notificationsOpen && (
              <section
                className="admin-navbar-notifications"
                role="dialog"
                aria-label="Notifications"
              >
                <strong>Notifications</strong>
                <p>No live alerts are available until a notification service is connected.</p>
              </section>
            )}
          </div>
          <input
            ref={avatarInputRef}
            className="admin-navbar-avatar-input"
            type="file"
            accept="image/*"
            aria-label="Upload profile image"
            onChange={handleAvatarUpload}
          />
          <button
            type="button"
            className={`admin-navbar-avatar${avatarImage ? " has-image" : ""}`}
            aria-label="Upload profile image"
            title="Upload profile image"
            onClick={() => avatarInputRef.current?.click()}
          >
            {avatarImage ? (
              <img src={avatarImage} alt="" />
            ) : (
              avatarInitial
            )}
          </button>
          <span className="visually-hidden" role="status" aria-live="polite">
            {avatarMessage}
          </span>
          {onLogout && (
            <button
              type="button"
              className="admin-navbar-logout"
              onClick={onLogout}
              aria-label="Sign out"
              title="Sign out"
            >
              <LogoutIcon sx={{ fontSize: 17 }} aria-hidden="true" />
            </button>
          )}
        </div>
      </div>

      <nav className="admin-navbar-categories" aria-label="Dashboard categories">
        {categories.map((category) => (
          <button
            type="button"
            key={category}
            className={`admin-navbar-category${category === activeCategory ? " is-active" : ""}`}
            aria-current={category === activeCategory ? "page" : undefined}
            onClick={() => {
              onSelectCategory?.(category);
              onSearchChange?.("");
              setActiveSuggestion(-1);
            }}
          >
            {category}
          </button>
        ))}
      </nav>
    </header>
  );
}

export default Navbar;
