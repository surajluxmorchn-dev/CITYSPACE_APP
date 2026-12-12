
import { useEffect, useMemo, useState } from "react";
import Navbar from "../../../NavBar/Navbar/navbar.jsx";
import {
  bookingRecords,
  dashboardCategories,
  vendorRecords,
} from "../managementData.js";
import { getTotalUsersOverview } from "../../../../Api/TotalUsersApi.js";
import "./UserDashboard.css";

const categoryScreens = {
  "Total Vendors": {
    description: "Vendor onboarding and activity across the platform.",
    stats: [
      { title: "Approved vendors", value: "0" },
      { title: "Pending approval", value: "0" },
      { title: "New this month", value: "0" },
    ],
    rows: vendorRecords,
  },
  "Total Bookings": {
    description: "Recent booking activity and fulfillment status.",
    stats: [
      { title: "Confirmed", value: "0" },
      { title: "Pending", value: "0" },
      { title: "Completed", value: "0" },
    ],
    rows: bookingRecords,
  },
  "Active Events": {
    description: "Published events and their current activity.",
    stats: [
      { title: "Published", value: "0" },
      { title: "Upcoming", value: "0" },
      { title: "Event bookings", value: "0" },
    ],
    rows: [],
  },
  "Active Offers": {
    description: "Offers available to customers and recent redemptions.",
    stats: [
      { title: "Available now", value: "0" },
      { title: "Scheduled", value: "0" },
      { title: "Redeemed this month", value: "0" },
    ],
    rows: [],
  },
  "Reports & Analytics": {
    description: "Key platform growth indicators and reporting metrics.",
    stats: [
      { title: "User growth", value: "0%" },
      { title: "Booking conversion", value: "0%" },
      { title: "Revenue growth", value: "0%" },
    ],
    rows: [],
  },
};

function OverviewHeading({ title, description, range, setRange, onExport }) {
  return (
    <div className="overview-heading">
      <div>
        <h2>{title}</h2>
        {description && <p className="overview-description">{description}</p>}
      </div>
      <div className="overview-tools">
        {setRange && (
          <div className="range-selector" aria-label="Select report period">
            {["7 days", "30 days", "90 days"].map((item) => (
              <button
                type="button"
                key={item}
                className={range === item ? "selected" : ""}
                aria-pressed={range === item}
                onClick={() => setRange(item)}
              >
                {item}
              </button>
            ))}
          </div>
        )}
        {onExport && <button className="export-button" type="button" onClick={onExport}>Export CSV</button>}
      </div>
    </div>
  );
}

function UserChart({ data, range }) {
  return (
    <section className="chart-card">
      <div className="chart-info">
        <h3>Total Users</h3>
        <h1>{data.totalUsers}</h1>
        <span>New users per day</span>
      </div>

      <div className="growth-badge">
        {data.growth !== "N/A"
          ? `▲ ${data.growth} vs. previous ${range}`
          : "Growth data unavailable"}
      </div>

      <div className="chart-area">
        <div className="chart-grid">
          <span />
          <span />
          <span />
        </div>

        <div className="chart-bars">
          {data.chart.map((height, index) => (
            <div className="bar-column" key={index}>
              <div
                className="chart-bar"
                style={{ height: `${height}%`, "--bar-index": index }}
                title={`User activity: ${height}%`}
              />
            </div>
          ))}
        </div>
      </div>

      <div className="chart-labels">
        <span>{range === "7 days" ? "7 Days ago" : range === "30 days" ? "30 Days ago" : "90 Days ago"}</span>
        <span>Today</span>
      </div>
    </section>
  );
}

function StatCard({ title, value }) {
  return (
    <article className="stat-card">
      <h3>{title}</h3>
      <p>{value}</p>
    </article>
  );
}

function StatsSection({ data }) {
  return (
    <section className="stats-grid">
      <StatCard title="New Users" value={data.newUsers} />
      <StatCard title="Active users" value={data.activeUsers} />
      <StatCard title="Returning rate" value={data.returningRate} />
    </section>
  );
}

function ProgressItem({ name, value, index }) {
  return (
    <div className="progress-item">
      <div className="progress-details">
        <span>{name}</span>
        <strong>{value}%</strong>
      </div>

      <div
        className="progress-track"
        role="progressbar"
        aria-valuenow={value}
        aria-valuemin={0}
        aria-valuemax={100}
        aria-label={`${name}: ${value}%`}
      >
        <div
          className="progress-fill"
          style={{ width: `${value}%`, "--chart-index": index }}
        />
      </div>
    </div>
  );
}

function ProgressPanel({ title, items, search }) {
  const filteredItems = useMemo(
    () =>
      items.filter((item) =>
        item.name.toLowerCase().includes(search.toLowerCase())
      ),
    [items, search]
  );

  return (
    <section className="progress-panel">
      <h3>{title}</h3>

      <div className="progress-list">
        {filteredItems.length > 0 ? (
          filteredItems.map((item, index) => (
            <ProgressItem
              key={item.name}
              name={item.name}
              value={item.value}
              index={index}
            />
          ))
        ) : (
          <p className="no-results">No matching results found.</p>
        )}
      </div>
    </section>
  );
}

function stringifySearchValue(value) {
  return String(value ?? "").toLowerCase();
}

function DataTable({ rows, search, category }) {
  const filteredRows = rows.filter((row) =>
    Object.values(row).some((value) =>
      stringifySearchValue(value).includes(search.trim().toLowerCase())
    )
  );

  return (
    <section className="data-table-panel">
      <div className="data-table-heading">
        <div>
          <h3>Recent {category}</h3>
          <p>Platform dashboard records</p>
        </div>
        <span>{filteredRows.length} records</span>
      </div>
      <div className="data-table-scroll">
        <table>
          <thead>
            <tr>
              <th>{category === "Reports & Analytics" ? "Report" : "Name / ID"}</th>
              <th>Details</th>
              <th>Status</th>
              <th>Value</th>
            </tr>
          </thead>
          <tbody>
            {filteredRows.map((row) => (
              <tr key={row.name}>
                <td>{row.name}</td>
                <td>{row.detail}</td>
                <td><span className={`status-pill status-${row.status.toLowerCase().replace(/[^a-z]+/g, "-")}`}>{row.status}</span></td>
                <td>{row.value}</td>
              </tr>
            ))}
            {!filteredRows.length && (
              <tr><td className="table-empty" colSpan="4">No matching records found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}

// Main dashboard page
export default function UsersDashboardPage({
  email = "",
  activeCategory = "Total Users",
  onSelectCategory,
  onLogout,
}) {
  const [range, setRange] = useState("7 days");
  const [localActiveTab, setLocalActiveTab] = useState(activeCategory);
  const [search, setSearch] = useState("");
  const [result, setResult] = useState(null);
  const activeTab = onSelectCategory ? activeCategory : localActiveTab;

  useEffect(() => {
    if (activeTab !== "Total Users") return undefined;

    const controller = new AbortController();

    getTotalUsersOverview(range, { signal: controller.signal })
      .then((responseData) => {
        if (!controller.signal.aborted) {
          setResult({ range, data: responseData, error: "" });
        }
      })
      .catch((requestError) => {
        if (!controller.signal.aborted) {
          setResult({
            range,
            data: null,
            error: requestError.message || "Unable to load user dashboard data.",
          });
        }
      });

    return () => controller.abort();
  }, [activeTab, range]);

  const data = result?.range === range ? result.data : null;
  const loading = activeTab === "Total Users" && result?.range !== range;
  const error = result?.range === range ? result.error : "";

  const selectCategory = (category) => {
    if (!onSelectCategory) setLocalActiveTab(category);
    onSelectCategory?.(category);
  };

  const categoryScreen = categoryScreens[activeTab];
  const userRows = data?.users || [];
  const searchSuggestions = [
    ...dashboardCategories,
    ...userRows.flatMap((row) => [row.name, row.detail]),
    ...Object.values(categoryScreens).flatMap((screen) =>
      screen.rows.flatMap((row) => [row.name, row.detail])
    ),
  ];

  const exportRows = activeTab === "Total Users" ? userRows : categoryScreen.rows;
  const exportReport = () => {
    const filteredRows = exportRows.filter((row) =>
      Object.values(row).some((value) =>
        stringifySearchValue(value).includes(search.trim().toLowerCase())
      )
    );
    const csv = [
      ["Name / ID", "Details", "Status", "Value"],
      ...filteredRows.map((row) => [row.name, row.detail, row.status, row.value]),
    ]
      .map((row) =>
        row.map((value) => `"${String(value ?? '').replaceAll('"', '""')}"`).join(",")
      )
      .join("\n");
    const url = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8" }));
    const link = document.createElement("a");
    link.href = url;
    link.download = `${activeTab.toLowerCase().replace(/[^a-z0-9]+/g, "-")}.csv`;
    link.click();
    window.setTimeout(() => URL.revokeObjectURL(url), 1000);
  };

  return (
    <div className="dashboard-app">
      <Navbar
        email={email}
        location="Chennai, Tamil Nadu"
        categories={dashboardCategories}
        activeCategory={activeTab}
        searchValue={search}
        suggestions={searchSuggestions}
        onSearchChange={setSearch}
        onSelectCategory={selectCategory}
        onLogout={onLogout}
      />

      <main className="dashboard-container" key={activeTab}>
        {activeTab === "Total Users" ? (
          <>
            <OverviewHeading
              title="Total Users Overview"
              description="User registrations, activity, and acquisition breakdown."
              range={range}
              setRange={setRange}
              onExport={data ? exportReport : undefined}
            />
            {loading && <p className="api-state-message" role="status">Loading user dashboard...</p>}
            {error && <p className="api-state-message api-state-error" role="alert">{error}</p>}
            {data && !error && (
              <>
                <UserChart key={range} data={data} range={range} />
                <StatsSection data={data} />
                <section className="bottom-grid">
                  {/* <ProgressPanel title="Where users sign up from" items={data.signupSources} search={search} /> */}
                  <ProgressPanel title="Top locations" items={data.locations} search={search} />
                </section>
                <DataTable rows={userRows} search={search} category="Users" />
              </>
            )}
          </>
        ) : (
          <>
            <OverviewHeading
              title={`${activeTab} Overview`}
              description={categoryScreen.description}
              onExport={exportReport}
            />
            <section className="stats-grid category-stats-grid">
              {categoryScreen.stats.map((stat) => (
                <StatCard key={stat.title} title={stat.title} value={stat.value} />
              ))}
            </section>
            <DataTable rows={categoryScreen.rows} search={search} category={activeTab} />
          </>
        )}
      </main>
    </div>
  );
}
