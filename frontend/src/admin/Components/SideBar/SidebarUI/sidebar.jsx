
import {
  createContext,
  useContext,
  useEffect,
  useState
} from "react";

import "./sidebar.css";
import cityspaceLogo from "../../../../assets/cityspace-logo.png";

const menuItems = [
  "Dashboard",
  "Role Access",
  "Vendor Onboarding",
  "Dashboard",
  "User Management",
  "Vendor Management",
  "Restaurant / Dining Management",
  "Events Management",
  "Activities Management",
  "Turf / Sports Management",
  "Offers & Coupons",
  "Booking Management",
  "Payment Management",
  "Location Management",
  "Content Management",
  "Reviews & Ratings",
  "Notifications",
  "Reports & Analytics",
  "Admin Settings",
];

const bubbles = [
  { left: "7%", size: "9px", duration: "12s", delay: "-3s", drift: "16px" },
  { left: "18%", size: "15px", duration: "16s", delay: "-11s", drift: "-12px" },
  { left: "29%", size: "7px", duration: "10s", delay: "-6s", drift: "10px" },
  { left: "40%", size: "12px", duration: "14s", delay: "-9s", drift: "-18px" },
  { left: "51%", size: "18px", duration: "18s", delay: "-14s", drift: "14px" },
  { left: "63%", size: "8px", duration: "11s", delay: "-2s", drift: "-11px" },
  { left: "75%", size: "14px", duration: "15s", delay: "-12s", drift: "18px" },
  { left: "88%", size: "10px", duration: "13s", delay: "-7s", drift: "-15px" },
  { left: "12%", size: "6px", duration: "9s", delay: "-8s", drift: "-9px" },
  { left: "34%", size: "11px", duration: "13s", delay: "-1s", drift: "13px" },
  { left: "58%", size: "7px", duration: "10s", delay: "-5s", drift: "-14px" },
  { left: "81%", size: "17px", duration: "17s", delay: "-10s", drift: "11px" },
];

const SidebarContext = createContext(null);

const useSidebar = () => {
  const context = useContext(SidebarContext);

  if (!context) {
    throw new Error(
      "Sidebar components must be used inside Sidebar"
    );
  }

  return context;
};

// Main Compound Component
const Sidebar = ({
  children,
  defaultActive = "Role Access",
  onNavigate,
  onLogout
}) => {
  const [activeItem, setActiveItem] = useState(defaultActive);
  const [isOpen, setIsOpen] = useState(false);

  useEffect(() => {
    if (!isOpen) return undefined;

    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    const closeOnEscape = (event) => {
      if (event.key === "Escape") setIsOpen(false);
    };
    window.addEventListener("keydown", closeOnEscape);

    return () => {
      document.body.style.overflow = previousOverflow;
      window.removeEventListener("keydown", closeOnEscape);
    };
  }, [isOpen]);

  const handleNavigate = (item) => {
    setActiveItem(item);
    setIsOpen(false);

    if (onNavigate) {
      onNavigate(item);
    }
  };

  const handleLogout = () => {
    setIsOpen(false);

    if (onLogout) {
      onLogout();
    }
  };

  return (
    <SidebarContext.Provider
      value={{
        activeItem,
        handleNavigate,
        handleLogout,
        isOpen,
        setIsOpen
      }}
    >
      <div className="sidebar-layout">
        <button
          type="button"
          className="mobile-toggle"
          onClick={() => setIsOpen(!isOpen)}
          aria-label={isOpen ? "Close navigation" : "Open navigation"}
          aria-expanded={isOpen}
          aria-controls="admin-sidebar"
        >
          {isOpen ? "×" : "☰"}
        </button>

        {isOpen && (
          <button
            type="button"
            className="sidebar-overlay"
            onClick={() => setIsOpen(false)}
            aria-label="Close navigation"
          />
        )}

        <aside
          id="admin-sidebar"
          aria-label="Admin navigation"
          className={`sidebar ${isOpen ? "sidebar-open" : ""}`}
        >
          <div className="sidebar-bubbles" aria-hidden="true">
            {bubbles.map((bubble, index) => (
              <span
                className="sidebar-bubble"
                key={index}
                style={{
                  "--bubble-left": bubble.left,
                  "--bubble-size": bubble.size,
                  "--bubble-duration": bubble.duration,
                  "--bubble-delay": bubble.delay,
                  "--bubble-drift": bubble.drift,
                }}
              />
            ))}
          </div>
          {children}
        </aside>
      </div>
    </SidebarContext.Provider>
  );
};

// Brand Component
Sidebar.Brand = function Brand() {
  return (
    <div className="sidebar-brand">
      <div className="sidebar-logo">
        <h2>CitySpace</h2>
      </div>

      <p>ADMIN PORTAL</p>
    </div>
  );
};

// Navigation Container
Sidebar.Nav = function Nav({ children }) {
  return (
    <nav className="sidebar-nav">
      {children}
    </nav>
  );
};

Sidebar.Menu = function Menu() {
  return (
    <Sidebar.Nav>
      {menuItems.map((item, index) => (
        <Sidebar.Item key={item} label={item} index={index} />
      ))}
    </Sidebar.Nav>
  );
};

Sidebar.MenuItems = menuItems;

// Navigation Item
Sidebar.Item = function Item({
  label,
  icon,
  onClick,
  index = 0
}) {
  const { activeItem, handleNavigate } = useSidebar();

  const isActive = activeItem === label;

  return (
    <button
      type="button"
      className={`sidebar-item ${
        isActive ? "active" : ""
      }`}
      style={{ animationDelay: `${Math.min(index, 12) * 24}ms` }}
      onClick={() => {
        handleNavigate(label);

        if (onClick) {
          onClick();
        }
      }}
      aria-current={isActive ? "page" : undefined}
    >
      {icon && <span className="item-icon">{icon}</span>}
      <span>{label}</span>
    </button>
  );
};

// Logout Component
Sidebar.Logout = function Logout() {
  const { handleLogout } = useSidebar();

  return (
    <div className="sidebar-logout">
      <button
        type="button"
        onClick={handleLogout}
      >
        <span className="logout-icon">↪</span>
        Logout
      </button>
    </div>
  );
};

export default Sidebar;
