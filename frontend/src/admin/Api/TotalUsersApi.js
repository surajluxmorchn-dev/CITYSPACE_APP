
import axiosClient from "./axios.js";

const backendOrigin = new URL(
  import.meta.env.VITE_ADMIN_API_URL ||
  "http://localhost:8080/api/admin",
  window.location.origin
).origin;

const API_URL = `${backendOrigin}/api/total-users`;

export async function getTotalUsersOverview(period, { signal } = {}) {
  const days = Number.parseInt(period, 10);

  if (![7, 30, 90].includes(days)) {
    throw new Error("Invalid period selected.");
  }

  const [
    totalResponse,
    newResponse,
    activeResponse,
    dailyResponse,
    usersResponse,
    returningResponse
  ] = await Promise.all([
    axiosClient.get(`${API_URL}/count`, { signal }),

    axiosClient.get(`${API_URL}/new`, {
      params: { days },
      signal
    }),

    axiosClient.get(`${API_URL}/active`, { signal }),

    axiosClient.get(`${API_URL}/daily`, {
      params: { days },
      signal
    }),

    axiosClient.get(API_URL, { signal }),

    // Returning Rate API
    axiosClient.get(`${API_URL}/returning-rate`, { signal })
  ]);

  const totalUsers = Number(totalResponse.data) || 0;

  const dailyRecords = dailyResponse.data || [];

  const maxCount = Math.max(
    0,
    ...dailyRecords.map(item => Number(item.count) || 0)
  );

  const chart = dailyRecords.map(item =>
    maxCount > 0
      ? ((Number(item.count) || 0) / maxCount) * 100
      : 0
  );

  const users = (usersResponse.data || []).map(user => ({
    name: user.userName || user.userId || "Unknown",
    detail: [
      user.email,
      user.userLocation
    ].filter(Boolean).join(" · "),
    status: user.status || "Unknown",
    value: user.role || "User"
  }));

  const locationCounts = {};

  (usersResponse.data || []).forEach(user => {
    const location = user.userLocation;

    if (location) {
      locationCounts[location] =
        (locationCounts[location] || 0) + 1;
    }
  });

  const locations = Object.entries(locationCounts).map(
    ([name, value]) => ({
      name,
      value: totalUsers > 0
        ? (value / totalUsers) * 100
        : 0
    })
  );

  return {
    totalUsers,
    newUsers: Number(newResponse.data) || 0,
    activeUsers: Number(activeResponse.data) || 0,

    returningRate: `${Number(returningResponse.data).toFixed(2)}%`,
    growth: "N/A",

    chart,
    signupSources: [],
    locations,
    users
  };
}
