
import axiosClient from "./axios.js";

const backendOrigin = new URL(
  import.meta.env.VITE_ADMIN_API_URL ||
  "http://localhost:8080/api/admin",
  window.location.origin
).origin;

const API_URL = `${backendOrigin}/api/total-vendors`;

export async function getTotalVendorsOverview(period, { signal } = {}) {

  const days = Number.parseInt(period, 10);

  if (![7, 30, 90].includes(days)) {
    throw new Error("Invalid period selected.");
  }

  const [
    totalResponse,
    newResponse,
    activeResponse,
    pendingResponse,
    categoryResponse,
    cityResponse,
    statusResponse
  ] = await Promise.all([

    axiosClient.get(`${API_URL}/count`, { signal }),

    axiosClient.get(`${API_URL}/new`, {
      params: { days },
      signal
    }),

    axiosClient.get(`${API_URL}/active`, { signal }),

    axiosClient.get(`${API_URL}/pending`, { signal }),

    axiosClient.get(`${API_URL}/by-category`, { signal }),

    axiosClient.get(`${API_URL}/by-city`, { signal }),

    axiosClient.get(`${API_URL}/by-status`, { signal })

  ]);

  const total = totalResponse.data;

  const categories = categoryResponse.data.map(item => ({
    name: item.category || "Unknown",
    value: Number(item.vendor_count) || 0,
    percent: total > 0
      ? ((Number(item.vendor_count) || 0) / total) * 100
      : 0
  }));

  const cities = cityResponse.data.map(item => ({
    name: item.city || "Unknown",
    value: Number(item.vendor_count) || 0
  }));

  const statuses = statusResponse.data.map(item => ({
    name: item.status || "Unknown",
    value: Number(item.vendor_count) || 0,
    percent: total > 0
      ? ((Number(item.vendor_count) || 0) / total) * 100
      : 0
  }));

  return {
    total: Number(total) || 0,
    newVendors: Number(newResponse.data) || 0,
    activeVendors: Number(activeResponse.data) || 0,
    pending: Number(pendingResponse.data) || 0,

    // Growth API is not available in the current backend.
    growth: null,

    categories,
    cities,
    statuses
  };
}
