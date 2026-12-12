import { createContext, useContext } from "react";

export const UserManagementRouterContext = createContext(null);

function useUserManagementRouter() {
  const context = useContext(UserManagementRouterContext);

  if (!context) {
    throw new Error("User management navigation must be used inside its layout.");
  }

  return context;
}

export function useNavigate() {
  return useUserManagementRouter().navigate;
}

export function useParams() {
  return useUserManagementRouter().params;
}

export function useOutletContext() {
  return useUserManagementRouter().outletContext;
}
