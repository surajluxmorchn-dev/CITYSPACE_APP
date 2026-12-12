
import { useEffect, useState } from "react";
import Navbar from "../../../NavBar/Navbar/navbar.jsx";
import "./VendorDashboard.css";
import { dashboardCategories } from "../managementData.js";
import { getTotalVendorsOverview } from "../../../../Api/TotalVendorsApi.js";

// Compound Dashboard Component
function Dashboard({ children }) {
  return <div className="vendor-dashboard">{children}</div>;
}

// Page title and date filter
Dashboard.Title = function Title({ period, setPeriod }) {
  return (
    <div className="vd-title-section">
      <div>
        <h1>Total Vendors Overview</h1>
        <p>Total number of approved and active vendors</p>
      </div>

      <div className="period-filter">
        {["7 days", "30 days", "90 days"].map((item) => (
          <button
            type="button"
            key={item}
            className={period === item ? "selected" : ""}
            aria-pressed={period === item}
            onClick={() => setPeriod(item)}
          >
            {item}
          </button>
        ))}
      </div>
    </div>
  );
};

// Vendor category overview
Dashboard.VendorOverview = function VendorOverview({ data, search, period }) {
  const filteredCategories = data.categories.filter((item) =>
    item.name.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <section className="vendor-overview panel">
      <div className="overview-heading">
        <div>
          <h3>Total Vendors</h3>
          <h2>{data.total}</h2>
        </div>
          <span className="growth-badge">
            {data.growth !== null
              ? `▲ ${data.growth} vs. previous ${period}`
              : "Growth data unavailable"}
          </span>
      </div>

      <h4>Vendors by category</h4>

      <div className="category-list">
        {filteredCategories.length > 0 ? (
          filteredCategories.map((item, index) => (
            <div className="category-row" key={item.name}>
              <span className="category-name">{item.name}</span>
              <div className="progress-track">
                <div
                  className="progress-fill"
                  style={{ width: `${item.percent}%`, "--chart-index": index }}
                />
              </div>
              <strong>{item.value}</strong>
            </div>
          ))
        ) : (
          <p className="no-results">No matching categories found.</p>
        )}
      </div>
    </section>
  );
};

// KPI Cards
Dashboard.Stats = function Stats({ data }) {
  const stats = [
    { title: "New Vendors", value: data.newVendors },
    { title: "Active vendors", value: data.activeVendors },
    { title: "Pending approvals", value: data.pending },
  ];

  return (
    <section className="stats-grid">
      {stats.map((item) => (
        <div className="stat-card" key={item.title}>
          <h3>{item.title}</h3>
          <h2>{item.value}</h2>
        </div>
      ))}
    </section>
  );
};

// City bar chart
Dashboard.CityChart = function CityChart({ cities }) {
  return (
    <section className="chart-panel panel">
      <h3>Approved and active vendors by city</h3>

      <div className="city-chart">
        {cities.map((city, index) => (
          <div className="city-column" key={city.name}>
            <strong className="city-value">{city.value}</strong>

            <div className="city-bar-area">
              <div
                className="city-bar"
                style={{
                  height: "100%",
                  "--bar-index": index,
                }}
                title={`${city.name}: ${city.value}`}
              />
            </div>

            <span>{city.name}</span>
          </div>
        ))}
      </div>
    </section>
  );
};

// Vendor status chart
Dashboard.StatusChart = function StatusChart({ statuses }) {
  return (
    <section className="chart-panel status-panel panel">
      <h3>All vendors by status</h3>

      <div className="status-chart">
        {statuses.map((item, index) => (
          <div className="status-item" key={item.name}>
            <span>{item.name}</span>

            <div className="status-progress-row">
              <div className="status-track">
                <div
                  className="status-fill"
                  style={{ width: `${item.percent}%`, "--chart-index": index }}
                />
              </div>

              <strong>{item.value.toLocaleString("en-IN")}</strong>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
};

// Main Application
export default function VendorDashboard({
  email = "",
  onSelectCategory,
  onLogout,
}) {
  const [period, setPeriod] = useState("7 days");
  const [search, setSearch] = useState("");
  const [result, setResult] = useState(null);

  useEffect(() => {
    const controller = new AbortController();

    getTotalVendorsOverview(period, { signal: controller.signal })
      .then((responseData) => {
        if (!controller.signal.aborted) {
          setResult({ period, data: responseData, error: "" });
        }
      })
      .catch((requestError) => {
        if (!controller.signal.aborted) {
          setResult({
            period,
            data: null,
            error: requestError.message || "Unable to load vendor dashboard data.",
          });
        }
      });

    return () => controller.abort();
  }, [period]);

  const data = result?.period === period ? result.data : null;
  const loading = result?.period !== period;
  const error = result?.period === period ? result.error : "";

  return (
    <Dashboard>
      <Navbar
        email={email}
        categories={dashboardCategories}
        activeCategory="Total Vendors"
        searchValue={search}
        suggestions={[
          ...dashboardCategories,
          ...(data?.categories || []).map((category) => category.name),
        ]}
        onSearchChange={setSearch}
        onSelectCategory={onSelectCategory}
        onLogout={onLogout}
      />

      <main className="vd-main">
        <Dashboard.Title
          period={period}
          setPeriod={setPeriod}
        />

        {loading && <p className="api-state-message" role="status">Loading vendor dashboard...</p>}
        {error && <p className="api-state-message api-state-error" role="alert">{error}</p>}
        {data && !error && (
          <>
            <Dashboard.VendorOverview
              key={period}
              data={data}
              search={search}
              period={period}
            />

            <Dashboard.Stats data={data} />

            <div className="charts-grid">
              <Dashboard.CityChart key={period} cities={data.cities} />
              <Dashboard.StatusChart key={period} statuses={data.statuses} />
            </div>
          </>
        )}
      </main>
    </Dashboard>
  );
}
