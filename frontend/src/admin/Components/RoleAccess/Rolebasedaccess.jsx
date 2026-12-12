import { useMemo, useState } from "react";
import NotificationsNoneIcon from "@mui/icons-material/NotificationsNone";
import LogoutIcon from "@mui/icons-material/Logout";
import AddIcon from "@mui/icons-material/Add";
import SearchIcon from "@mui/icons-material/Search";
import VerifiedUserIcon from "@mui/icons-material/VerifiedUser";
import PersonIcon from "@mui/icons-material/Person";
import CloseIcon from "@mui/icons-material/Close";

const Bell = ({ size = 18, ...props }) => <NotificationsNoneIcon sx={{ fontSize: size }} {...props} />;
const LogOut = ({ size = 18, ...props }) => <LogoutIcon sx={{ fontSize: size }} {...props} />;
const Plus = ({ size = 18, ...props }) => <AddIcon sx={{ fontSize: size }} {...props} />;
const Search = ({ size = 18, ...props }) => <SearchIcon sx={{ fontSize: size }} {...props} />;
const ShieldCheck = ({ size = 18, ...props }) => <VerifiedUserIcon sx={{ fontSize: size }} {...props} />;
const UserRound = ({ size = 18, ...props }) => <PersonIcon sx={{ fontSize: size }} {...props} />;
const X = ({ size = 18, ...props }) => <CloseIcon sx={{ fontSize: size }} {...props} />;
import "./Rolebasedaccess.css";

const modules = [
  "User Management",
  "Vendor Management",
  "Booking Management",
  "Payments & Refunds",
  "Analytics & Reports",
  "Security Settings",
];

const defaultRoles = [
  { id: "super", name: "Super Admin", permissions: modules.map(() => true) },
  { id: "operations", name: "Operations Admin", permissions: [true, true, true, false, true, false] },
  { id: "finance", name: "Finance Admin", permissions: [false, false, false, true, true, false] },
  { id: "support", name: "Support Admin", permissions: [true, false, true, false, false, false] },
];

const defaultAdmins = [];

function Modal({ title, onClose, children }) {
  return (
    <div
      className="rba-overlay"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose();
      }}
    >
      <section className="rba-modal" role="dialog" aria-modal="true" aria-label={title}>
        <div className="rba-modal-head">
          <h2>{title}</h2>
          <button type="button" className="rba-icon-btn" onClick={onClose} aria-label="Close dialog">
            <X size={18} />
          </button>
        </div>
        {children}
      </section>
    </div>
  );
}

export default function RoleBasedAccess({ onLogout }) {
  const [roles, setRoles] = useState(defaultRoles);
  const [admins, setAdmins] = useState(defaultAdmins);
  const [activeTab, setActiveTab] = useState("roles");
  const [search, setSearch] = useState("");
  const [modal, setModal] = useState("");
  const [roleName, setRoleName] = useState("");
  const [rolePermissions, setRolePermissions] = useState([]);
  const [adminName, setAdminName] = useState("");
  const [adminEmail, setAdminEmail] = useState("");
  const [adminRole, setAdminRole] = useState(defaultRoles[0].name);
  const [notice, setNotice] = useState("");
  const [audit, setAudit] = useState([]);
  const [notificationsOpen, setNotificationsOpen] = useState(false);

  const filteredRoles = useMemo(
    () => roles.filter((role) => role.name.toLowerCase().includes(search.trim().toLowerCase())),
    [roles, search],
  );
  const filteredAdmins = useMemo(
    () => admins.filter((admin) =>
      `${admin.name} ${admin.email} ${admin.role}`.toLowerCase().includes(search.trim().toLowerCase()),
    ),
    [admins, search],
  );
  const filteredAudit = useMemo(
    () => audit.filter((entry) => entry.toLowerCase().includes(search.trim().toLowerCase())),
    [audit, search],
  );

  const addAuditEntry = (message) => {
    setAudit((entries) => [message, ...entries].slice(0, 20));
  };

  const togglePermission = (roleId, permissionIndex) => {
    setRoles((currentRoles) => currentRoles.map((role) => {
      if (role.id !== roleId || role.id === "super") return role;
      const permissions = [...role.permissions];
      permissions[permissionIndex] = !permissions[permissionIndex];
      return { ...role, permissions };
    }));
    const role = roles.find((item) => item.id === roleId);
    addAuditEntry(`Permissions updated for ${role?.name || "role"}`);
  };

  const createRole = (event) => {
    event.preventDefault();
    const normalizedName = roleName.trim();
    if (!normalizedName) {
      setNotice("Enter a role name.");
      return;
    }
    if (roles.some((role) => role.name.toLowerCase() === normalizedName.toLowerCase())) {
      setNotice("A role with that name already exists.");
      return;
    }
    setRoles((currentRoles) => [
      ...currentRoles,
      {
        id: `role-${Date.now()}`,
        name: normalizedName,
        permissions: modules.map((_, index) => rolePermissions.includes(index)),
      },
    ]);
    addAuditEntry(`Role created: ${normalizedName}`);
    setRoleName("");
    setRolePermissions([]);
    setNotice("");
    setModal("");
  };

  const createAdmin = (event) => {
    event.preventDefault();
    const normalizedEmail = adminEmail.trim().toLowerCase();
    if (!adminName.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(normalizedEmail)) {
      setNotice("Enter a name and a valid email address.");
      return;
    }
    if (admins.some((admin) => admin.email.toLowerCase() === normalizedEmail)) {
      setNotice("An administrator with that email already exists.");
      return;
    }
    setAdmins((currentAdmins) => [
      ...currentAdmins,
      {
        id: Date.now(),
        name: adminName.trim(),
        email: normalizedEmail,
        role: adminRole,
        active: true,
      },
    ]);
    addAuditEntry(`Administrator invited: ${normalizedEmail}`);
    setAdminName("");
    setAdminEmail("");
    setNotice("");
    setModal("");
  };

  const toggleAdmin = (admin) => {
    setAdmins((currentAdmins) => currentAdmins.map((item) =>
      item.id === admin.id ? { ...item, active: !item.active } : item,
    ));
    addAuditEntry(`${admin.name} ${admin.active ? "deactivated" : "activated"}`);
  };

  const deleteAdmin = (admin) => {
    setAdmins((currentAdmins) => currentAdmins.filter((item) => item.id !== admin.id));
    addAuditEntry(`Administrator removed: ${admin.email}`);
  };

  return (
    <main className="rba-app">
      <header className="rba-topbar">
        <div className="rba-breadcrumb"><span>Admin Portal</span><b>/</b><strong>Role Access</strong></div>
        <div className="rba-top-actions">
          <label className="rba-search rba-global-search">
            <Search size={15} aria-hidden="true" />
            <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search roles and admins" />
          </label>
          <div className="rba-pop-wrap">
            <button type="button" className="rba-icon-btn rba-bell" onClick={() => setNotificationsOpen((open) => !open)} aria-label="Notifications" aria-expanded={notificationsOpen}>
              <Bell size={18} />
            </button>
            {notificationsOpen && <div className="rba-popover"><b>Notifications</b><p>You’re all caught up.</p></div>}
          </div>
          <span className="rba-profile"><span className="rba-profile-avatar"><UserRound size={18} /></span><b>Admin</b></span>
          <button type="button" className="rba-icon-btn" onClick={onLogout} aria-label="Sign out" title="Sign out"><LogOut size={17} /></button>
        </div>
      </header>

      <div className="rba-heading-row">
        <div><h1>Role Access</h1><p>Manage administrator roles and permissions.</p></div>
        <div className="rba-heading-actions">
          <button type="button" className="rba-btn rba-btn-outline" onClick={() => { setNotice(""); setModal("admin"); }}><UserRound size={15} /> Invite Admin</button>
          <button type="button" className="rba-btn rba-btn-primary" onClick={() => { setNotice(""); setModal("role"); }}><Plus size={16} /> Create Role</button>
        </div>
      </div>

      <section className="rba-stats" aria-label="Access statistics">
        {[
          ["Roles", roles.length],
          ["Administrators", admins.length],
          ["Active admins", admins.filter((admin) => admin.active).length],
          ["Modules", modules.length],
        ].map(([label, value]) => (
          <article className="rba-stat" key={label}>
            <span className="rba-stat-icon mint"><ShieldCheck size={18} /></span>
            <div><small>{label}</small><strong>{value}</strong></div>
          </article>
        ))}
      </section>

      <nav className="rba-tabs" aria-label="Access management views">
        {[["roles", "Roles & Permissions"], ["admins", "Admin Users"], ["audit", "Audit Log"]].map(([id, label]) => (
          <button type="button" key={id} className={activeTab === id ? "active" : ""} aria-current={activeTab === id ? "page" : undefined} onClick={() => setActiveTab(id)}>
            {label}
          </button>
        ))}
      </nav>

      {notice && <p className="rba-notice" role="status">{notice}</p>}

      {activeTab === "roles" && (
        <section className="rba-panel">
          <div className="rba-panel-head"><h2>Role permissions</h2><p>Select permissions to update the role.</p></div>
          <div className="rba-table-scroll">
            <table className="rba-table rba-permission-table">
              <thead><tr><th>Role</th>{modules.map((module) => <th key={module}>{module}</th>)}</tr></thead>
              <tbody>
                {filteredRoles.map((role) => (
                  <tr key={role.id}>
                    <td><strong>{role.name}</strong></td>
                    {modules.map((module, index) => (
                      <td key={module}>
                        <button
                          type="button"
                          className={`rba-permission ${role.permissions[index] ? "granted" : "denied"}`}
                          aria-label={`${role.permissions[index] ? "Revoke" : "Grant"} ${module} for ${role.name}`}
                          aria-pressed={role.permissions[index]}
                          disabled={role.id === "super"}
                          onClick={() => togglePermission(role.id, index)}
                        >
                          {role.permissions[index] ? "✓" : "—"}
                        </button>
                      </td>
                    ))}
                  </tr>
                ))}
                {!filteredRoles.length && <tr><td colSpan={modules.length + 1} className="rba-empty">No matching roles.</td></tr>}
              </tbody>
            </table>
          </div>
          <p className="rba-hint">Super Admin permissions are fixed to protect administrator access.</p>
        </section>
      )}

      {activeTab === "admins" && (
        <section className="rba-panel rba-admin-panel">
          <div className="rba-panel-head"><h2>Administrator accounts</h2><button type="button" className="rba-btn rba-btn-primary" onClick={() => { setNotice(""); setModal("admin"); }}><Plus size={14} /> Invite Admin</button></div>
          <div className="rba-table-scroll">
            <table className="rba-table">
              <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {filteredAdmins.map((admin) => (
                  <tr key={admin.id}>
                    <td>{admin.name}</td><td className="rba-muted">{admin.email}</td><td>{admin.role}</td>
                    <td><span className={`rba-status${admin.active ? "" : " inactive"}`}><i />{admin.active ? "Active" : "Inactive"}</span></td>
                    <td className="rba-admin-actions">
                      <button type="button" onClick={() => toggleAdmin(admin)}>{admin.active ? "Deactivate" : "Activate"}</button>
                      <button type="button" onClick={() => deleteAdmin(admin)}>Remove</button>
                    </td>
                  </tr>
                ))}
                {!filteredAdmins.length && <tr><td colSpan="5" className="rba-empty">No matching administrators.</td></tr>}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {activeTab === "audit" && (
        <section className="rba-panel">
          <div className="rba-panel-head"><h2>Recent activity</h2><span>{filteredAudit.length} events</span></div>
          {filteredAudit.length ? (
            <ol className="rba-audit-list">{filteredAudit.map((entry, index) => <li key={`${entry}-${index}`}>{entry}</li>)}</ol>
          ) : (
            <p className="rba-empty">No matching activity.</p>
          )}
        </section>
      )}

      {modal === "role" && (
        <Modal title="Create role" onClose={() => setModal("")}>
          <form className="rba-form" onSubmit={createRole}>
            <label>Role name<input autoFocus maxLength={60} value={roleName} onChange={(event) => setRoleName(event.target.value)} required /></label>
            <fieldset><legend>Permissions</legend>{modules.map((module, index) => <label className="rba-checkbox" key={module}><input type="checkbox" checked={rolePermissions.includes(index)} onChange={(event) => setRolePermissions((current) => event.target.checked ? [...current, index] : current.filter((value) => value !== index))} />{module}</label>)}</fieldset>
            {notice && <p className="rba-notice" role="alert">{notice}</p>}
            <button type="submit" className="rba-btn rba-btn-primary">Create role</button>
          </form>
        </Modal>
      )}

      {modal === "admin" && (
        <Modal title="Invite administrator" onClose={() => setModal("")}>
          <form className="rba-form" onSubmit={createAdmin}>
            <label>Full name<input autoFocus maxLength={100} value={adminName} onChange={(event) => setAdminName(event.target.value)} required /></label>
            <label>Email address<input type="email" maxLength={254} value={adminEmail} onChange={(event) => setAdminEmail(event.target.value)} required /></label>
            <label>Role<select value={adminRole} onChange={(event) => setAdminRole(event.target.value)}>{roles.map((role) => <option key={role.id}>{role.name}</option>)}</select></label>
            {notice && <p className="rba-notice" role="alert">{notice}</p>}
            <button type="submit" className="rba-btn rba-btn-primary">Add administrator</button>
          </form>
        </Modal>
      )}
    </main>
  );
}
