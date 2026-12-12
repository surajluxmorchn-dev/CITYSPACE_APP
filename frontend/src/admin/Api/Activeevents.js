import Api_host from "./Api_utils";

export const ActiveEventApi = (days = 30) =>
  Api_host.get("/api/admin/active-events", {
    params: { days },
  });