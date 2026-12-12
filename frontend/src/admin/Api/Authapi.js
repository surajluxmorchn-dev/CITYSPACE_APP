import Api_host from "./Api_utils";

const AUTH_API_PATH = "/api/auth";

async function postAuthRequest(endpoint, data = {}, config = {}) {
    const response = await Api_host.post(`${AUTH_API_PATH}/${endpoint}`, data, config);
    return response.data;
}

export const login = (data) => postAuthRequest("login", data);
export const verifyOtp = (data) => postAuthRequest("verify-otp", data);
export const resendOtp = (data) => postAuthRequest("resend-otp", data);
export const logout = (data = {}, accessToken = "") =>
    postAuthRequest(
        "logout",
        data,
        accessToken
            ? { headers: { Authorization: `Bearer ${accessToken}` } }
            : {}
    );
export const forgotPassword = (data) => postAuthRequest("forgot-password", data);
export const changePassword = (data) => postAuthRequest("change-password", data);