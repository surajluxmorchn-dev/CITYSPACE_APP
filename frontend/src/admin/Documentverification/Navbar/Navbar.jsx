import './Navbar.css';
import { IconUser } from '../icons/Icons';

export const Navbar = ({ activeTab = 'Documents Verification', onTabChange }) => {
  const navItems = [
    'Documents Verification',
    'Block / Unblock Vendor',
    'Vendor Performance',
    'Content Management'
  ];

  return (
    <header className="navbar-container">
      <nav className="navbar-nav">
        {navItems.map((item) => {
          const isActive = activeTab === item;
          return (
            <button
              key={item}
              className={`navbar-item ${isActive ? 'active' : ''}`}
              onClick={() => onTabChange && onTabChange(item)}
            >
              {item}
            </button>
          );
        })}
      </nav>
      <div className="navbar-user">
        <button className="navbar-user-btn" aria-label="User Profile" title="Admin Profile">
          <IconUser size={18} />
        </button>
      </div>
    </header>
  );
};

export default Navbar;
