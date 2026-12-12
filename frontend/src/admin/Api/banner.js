
import Api_host from "./Api_utils";


export const getBanners = () =>
  Api_host.get("/api/admin/banners");


export const getBannerById = (id) =>
  Api_host.get(`/api/admin/banners/${id}`);


export const createBanner = (data) =>
  Api_host.post("/api/admin/banners", data);


export const updateBanner = (id, data) =>
  Api_host.put(`/api/admin/banners/${id}`, data);


export const deleteBanner = (id) =>
  Api_host.delete(`/api/admin/banners/${id}`);


export const updateBannerStatus = (id, status) =>
  Api_host.patch(`/api/admin/banners/${id}/status`, { status });


export const searchBanners = (keyword) =>
  Api_host.get("/api/admin/banners/search", {
    params: { keyword },
  });

export const exportBannerCSV = () =>
  Api_host.get("/api/admin/banners/export/csv", {
    responseType: "blob",
  });


export const exportBannerExcel = () =>
  Api_host.get("/api/admin/banners/export/excel", {
    responseType: "blob",
  });


export const getPublicBanners = () =>
  Api_host.get("/api/banners");
