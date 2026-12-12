export const dashboardCategories = [
  "Total Users",
  "Total Vendors",
  "Total Bookings",
  "Total Revenue",
  "Active Events",
  "Active Offers",
  "Reports & Analytics",
];

export function dateOffset(days) {
  const date = new Date();
  date.setDate(date.getDate() - days);
  return new Intl.DateTimeFormat("en", { month: "short", day: "2-digit" }).format(date);
}

export function futureDateOffset(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return new Intl.DateTimeFormat("en", { month: "short", day: "2-digit" }).format(date);
}

export const userRecords = [];

export const vendorRecords = [];

export const bookingRecords = [];

export const managementRecords = {
  users: userRecords,
  vendors: vendorRecords,
  bookings: bookingRecords,
};
