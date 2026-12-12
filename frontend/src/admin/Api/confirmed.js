import apiHost from "./apiutils";

export const getconfirmed = async (params = {}) => {
  const response = await apiHost.get("/api/admin/bookings/confirmed", {
    params,
  });

  return response.data;
};