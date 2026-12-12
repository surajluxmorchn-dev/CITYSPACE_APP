import Api_host from "./Api_utils";

export const ReportAnalysis = (fromDate, toDate) =>
  Api_host.get("/api/admin/booking-analytics", {
    params: {
     fromDate:fromDate,
      toDate:toDate
    }
  });