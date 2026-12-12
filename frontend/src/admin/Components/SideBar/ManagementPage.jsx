import { useMemo, useState } from "react";
import Navbar from "../NavBar/Navbar/navbar.jsx";
import { dashboardCategories, managementRecords } from "./DashBoard/managementData.js";
import "./ManagementPage.css";

const pageConfig = {
  "User Management": {
    key: "users",
    category: "Total Users",
    description: "Review user accounts and their current activity.",
    itemLabel: "users",
    valueLabel: "Joined",
  },
  "Vendor Management": {
    key: "vendors",
    category: "Total Vendors",
    description: "Review vendor profiles, approval status, and revenue.",
    itemLabel: "vendors",
    valueLabel: "Revenue",
  },
  "Booking Management": {
    key: "bookings",
    category: "Total Bookings",
    description: "Review recent bookings and their fulfillment status.",
    itemLabel: "bookings",
    valueLabel: "Total",
  },
};

function stringifyCell(value) {
  return String(value ?? "");
}

function exportRecords(rows, section) {
  const csv = [
    ["Name / ID", "Details", "Status", pageConfig[section].valueLabel],
    ...rows.map((row) => [row.name, row.detail, row.status, row.value]),
  ]
    .map((row) =>
      row
        .map((value) => `"${stringifyCell(value).replaceAll('"', '""')}"`)
        .join(",")
    )
    .join("\n");
  const url = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8" }));
  const link = document.createElement("a");
  link.href = url;
  link.download = `${section.toLowerCase().replace(/[^a-z0-9]+/g, "-")}.csv`;
  link.click();
  window.setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export default function ManagementPage({ section, email, onSelectCategory, onLogout }) {
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState("All statuses");
  const config = pageConfig[section];
  const records = managementRecords[config.key];
  const statuses = useMemo(
    () => [...new Set(records.map((record) => record.status))],
    [records]
  );
  const filteredRecords = useMemo(() => {
    const query = search.trim().toLowerCase();
    return records.filter((record) => {
      const matchesSearch = !query || Object.values(record).some((value) =>
        String(value ?? "").toLowerCase().includes(query)
      );
      return matchesSearch &&
        (statusFilter === "All statuses" || record.status === statusFilter);
    });
  }, [records, search, statusFilter]);
  const suggestions = useMemo(
    () => [
      ...dashboardCategories,
      ...records.flatMap((record) => [record.name, record.detail]),
    ],
    [records]
  );

  return (
    <div className="management-app">
      <Navbar
        email={email}
        categories={dashboardCategories}
        activeCategory={config.category}
        searchValue={search}
        suggestions={suggestions}
        onSearchChange={setSearch}
        onSelectCategory={onSelectCategory}
        onLogout={onLogout}
      />
      <main className="management-container">
        <header className="management-heading">
          <div>
            <p className="management-eyebrow">ADMIN PORTAL / {section.toUpperCase()}</p>
            <h1>{section}</h1>
            <p>{config.description}</p>
          </div>
          <div className="management-actions">
            <label className="management-filter">
              <span className="visually-hidden">Filter by status</span>
              <select
                value={statusFilter}
                onChange={(event) => setStatusFilter(event.target.value)}
              >
                <option>All statuses</option>
                {statuses.map((status) => <option key={status}>{status}</option>)}
              </select>
            </label>
            <button type="button" onClick={() => exportRecords(filteredRecords, section)}>
              Export CSV
            </button>
          </div>
        </header>

        <section className="management-summary" aria-live="polite">
          <strong>{filteredRecords.length}</strong>
          <span>
            {filteredRecords.length === 1 ? config.itemLabel.replace(/s$/, "") : config.itemLabel}
            {search || statusFilter !== "All statuses" ? " found" : " shown"}
          </span>
        </section>

        <section className="management-table-panel" aria-label={`${section} records`}>
          <div className="management-table-scroll">
            <table>
              <thead>
                <tr>
                  <th>{section === "Booking Management" ? "Booking ID" : section === "Vendor Management" ? "Vendor" : "User ID"}</th>
                  <th>Details</th>
                  <th>Status</th>
                  <th>{config.valueLabel}</th>
                </tr>
              </thead>
              <tbody>
                {filteredRecords.map((record) => (
                  <tr key={record.name}>
                    <td className="management-record-name">{record.name}</td>
                    <td>{record.detail}</td>
                    <td>
                      <span className={`management-status status-${record.status.toLowerCase().replace(/[^a-z]+/g, "-")}`}>
                        {record.status}
                      </span>
                    </td>
                    <td>{record.value}</td>
                  </tr>
                ))}
                {!filteredRecords.length && (
                  <tr>
                    <td className="management-empty" colSpan="4">No matching records found.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      </main>
    </div>
  );
}
