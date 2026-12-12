import axiosClient from "./axios.js";

const SESSION_KEY = "cityspace-admin-session";

function getStoredAccessToken() {
  try {
    const session = JSON.parse(sessionStorage.getItem(SESSION_KEY) || "null");
    return session?.accessToken || "";
  } catch {
    return "";
  }
}

function withAuthToken(accessToken) {
  return accessToken
    ? { headers: { Authorization: `Bearer ${accessToken}` } }
    : {};
}

export async function loginAdmin(credentials) {
  const response = await axiosClient.post("auth/login", credentials);
  return response.data;
}

export async function requestPasswordReset(email) {
  const response = await axiosClient.post("auth/forgot-password", { email });
  return response.data;
}

export async function verifyAdminOtp(email, otp) {
  const response = await axiosClient.post("auth/verify-otp", { email, otp });
  return response.data;
}

export async function resendAdminOtp(email) {
  const response = await axiosClient.post("auth/resend-otp", { email });
  return response.data;
}

export async function logoutAdmin(accessToken = getStoredAccessToken()) {
  const backendOrigin = new URL(
    axiosClient.defaults.baseURL || "http://localhost:8080/api/admin",
    window.location.origin
  ).origin;
  const response = await axiosClient.post(
    `${backendOrigin}/api/auth/logout`,
    {},
    withAuthToken(accessToken)
  );
  return response.data;
}
