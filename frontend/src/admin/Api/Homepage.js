
// import Api_host from "./Api_utils";

// // Get all homepage sections
// export const getHomepageSections = () =>
//   Api_host.get("/api/admin/homepage/sections");

// // Get homepage section by ID
// export const getHomepageSectionById = (id) =>
//   Api_host.get(`/api/admin/homepage/sections/${id}`);

// // Create homepage section
// export const createHomepageSection = (data) =>
//   Api_host.post("/api/admin/homepage/sections", data);

// // Update homepage section
// export const updateHomepageSection = (id, data) =>
//   Api_host.put(`/api/admin/homepage/sections/${id}`, data);

// // Enable or disable homepage section
// export const updateHomepageSectionStatus = (id, enabled) =>
//   Api_host.patch(`/api/admin/homepage/sections/${id}/status`, null, {
//     params: { enabled },
//   });

// // Reorder homepage sections
// export const reorderHomepageSections = (sectionIds) =>
//   Api_host.put("/api/admin/homepage/sections/reorder", {
//     sectionIds,
//   });

// // Update homepage section configuration
// export const updateHomepageSectionConfiguration = (id, data) =>
//   Api_host.put(
//     `/api/admin/homepage/sections/${id}/configuration`,
//     data
//   );

// // Get public APP homepage sections
// export const getPublicAppHomepageSections = () =>
//   Api_host.get("/api/public/homepage/sections", {
//     params: { platform: "APP" },
//   });

// // Get public WEB homepage sections
// export const getPublicWebHomepageSections = () =>
//   Api_host.get("/api/public/homepage/sections", {
//     params: { platform: "WEB" },
//   });



// import Api_host from "./Api_utils";

// // Get all homepage sections
// export const getHomepageSections = () =>
//   Api_host.get("/api/admin/homepage/sections");

// // Get homepage section by ID
// export const getHomepageSectionById = (id) =>
//   Api_host.get(`/api/admin/homepage/sections/${id}`);

// // Create homepage section
// export const createHomepageSection = (data) =>
//   Api_host.post("/api/admin/homepage/sections", data);

// // Update homepage section
// export const updateHomepageSection = (id, data) =>
//   Api_host.put(`/api/admin/homepage/sections/${id}`, data);

// // Enable or disable homepage section
// export const updateHomepageSectionStatus = (id, enabled) =>
//   Api_host.patch(
//     `/api/admin/homepage/sections/${id}/status?enabled=${enabled}`
//   );

// // Reorder homepage sections
// export const reorderHomepageSections = (sectionIds) =>
//   Api_host.put("/api/admin/homepage/sections/reorder", {
//     sectionIds,
//   });

// // Update homepage section configuration
// export const updateHomepageSectionConfiguration = (id, data) =>
//   Api_host.put(
//     `/api/admin/homepage/sections/${id}/configuration`,
//     data
//   );

// // Get public APP homepage sections
// export const getPublicAppHomepageSections = () =>
//   Api_host.get("/api/public/homepage/sections", {
//     params: { platform: "APP" },
//   });

// // Get public WEB homepage sections
// export const getPublicWebHomepageSections = () =>
//   Api_host.get("/api/public/homepage/sections", {
//     params: { platform: "WEB" },
//   });


import Api_host from "./Api_utils";

// Get all homepage sections
export const getHomepageSections = () =>
  Api_host.get("/api/admin/homepage/sections");

// Get homepage section by ID
export const getHomepageSectionById = (id) =>
  Api_host.get(`/api/admin/homepage/sections/${id}`);

// Create homepage section
export const createHomepageSection = (data) =>
  Api_host.post("/api/admin/homepage/sections", data);

// Update homepage section
export const updateHomepageSection = (id, data) =>
  Api_host.put(`/api/admin/homepage/sections/${id}`, data);

// Enable or disable homepage section
export const updateHomepageSectionStatus = (id, enabled) =>
  Api_host.patch(
    `/api/admin/homepage/sections/${id}/status`,
    null,
    {
      params: { enabled },
    }
  );

// Reorder homepage sections
export const reorderHomepageSections = (sectionIds) =>
  Api_host.put("/api/admin/homepage/sections/reorder", {
    sectionIds,
  });

// Update homepage section configuration
export const updateHomepageSectionConfiguration = (id, data) =>
  Api_host.put(
    `/api/admin/homepage/sections/${id}/configuration`,
    data
  );

// Get public APP homepage sections
export const getPublicAppHomepageSections = () =>
  Api_host.get("/api/public/homepage/sections", {
    params: { platform: "APP" },
  });

// Get public WEB homepage sections
export const getPublicWebHomepageSections = () =>
  Api_host.get("/api/public/homepage/sections", {
    params: { platform: "WEB" },
  });

