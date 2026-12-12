import { useContext, useEffect } from "react";
import {
  UserManagementRouterContext,
  useNavigate,
} from "./UserManagementRouterContext.js";

export function UserManagementRouterProvider({ value, children }) {
  return (
    <UserManagementRouterContext.Provider value={value}>
      {children}
    </UserManagementRouterContext.Provider>
  );
}

export function Outlet({ context, children }) {
  const router = useContext(UserManagementRouterContext);

  return (
    <UserManagementRouterContext.Provider value={{ ...router, outletContext: context }}>
      {children}
    </UserManagementRouterContext.Provider>
  );
}

export function Navigate({ to, replace = false }) {
  const navigate = useNavigate();

  useEffect(() => {
    navigate(to, { replace });
  }, [navigate, replace, to]);

  return null;
}

export function NavLink({ to, className, children, end = false }) {
  const { pathname, navigate } = useContext(UserManagementRouterContext);
  const isActive = end ? pathname === to : pathname.startsWith(to);
  const resolvedClassName =
    typeof className === "function" ? className({ isActive }) : className;

  return (
    <a
      aria-current={isActive ? "page" : undefined}
      className={resolvedClassName}
      href={to}
      onClick={(event) => {
        event.preventDefault();
        navigate(to);
      }}
    >
      {children}
    </a>
  );
}
