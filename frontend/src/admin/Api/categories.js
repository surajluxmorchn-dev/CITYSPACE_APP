
import Api_host from "./Api_utils";


export const CreateCategoryApi = (data) =>
  Api_host.post("/api/admin/categories", data);

export const GetAllCategoriesApi = () =>
  Api_host.get("/api/admin/categories");


export const GetCategoryByIdApi = (id) =>
  Api_host.get(`/api/admin/categories/${id}`);


export const UpdateCategoryApi = (id, data) =>
  Api_host.put(`/api/admin/categories/${id}`, data);


export const DeleteCategoryApi = (id) =>
  Api_host.delete(`/api/admin/categories/${id}`);


export const GetCategoryHierarchyApi = () =>
  Api_host.get("/api/admin/categories/hierarchy");

export const GetCategoriesPaginationApi = (page = 0, size = 10) =>
  Api_host.get("/api/admin/categories", {
    params: { page, size },
  });

export const CreateSubcategoryApi = (id, data) =>
  Api_host.post(`/api/admin/categories/${id}/subcategories`, data);

export const GetSubcategoriesApi = (id) =>
  Api_host.get(`/api/admin/categories/${id}/subcategories`);
