import axios from "axios";

const baseURL = (
  import.meta.env.VITE_ADMIN_API_URL || "http://localhost:8080/api/admin"
).replace(/\/+$/, "");

const axiosClient = axios.create({
  baseURL,
  withCredentials: true,
  headers: {
    Accept: "application/json",
    "Content-Type": "application/json",
  },
});

axiosClient.interceptors.response.use(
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

export default axiosClient;
