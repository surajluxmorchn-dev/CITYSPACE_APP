import apiHost from "./apiutils";

export const getcancelled_bookings = async (params = {}, signal) => {
    const response = await apiHost.get(
        "/api/admin/bookings/cancelled",
        {
            params,
            signal
        }
    );

    return response.data;
};