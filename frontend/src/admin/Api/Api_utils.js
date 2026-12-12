
import axios from "axios";

const baseURL = (
    import.meta.env.VITE_AUTH_API_URL ||
    import.meta.env.VITE_ADMIN_API_URL?.replace(/\/api\/admin\/?$/, "") ||
    "http://localhost:8080"
).replace(/\/+$/, "");

const Api_host = axios.create({
    baseURL,
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
        Accept: "application/json",
    },
});

Api_host.interceptors.response.use(
    (response) => response,
    (error) => {
        const responseData = error.response?.data;
        const message =
            responseData?.detail ||
            responseData?.message ||
            responseData?.error;

        if (typeof message === "string" && message) {
            return Promise.reject(new Error(message));
        }

        return Promise.reject(error);
    }
);

export default Api_host;
