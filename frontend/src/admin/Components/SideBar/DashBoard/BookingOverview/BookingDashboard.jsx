import { useState } from "react";
import Navbar from "../../../NavBar/Navbar/navbar.jsx";
import { dashboardCategories } from "../managementData.js";
import "./BookingDashboard.css";

const EMPTY_RANGE = {
  total: 0,
  change: "0%",
  summary: { confirmed: 0, cancelled: 0, perDay: 0 },
  bars: [],
};

const RANGE_DATA = {
  "7 days": EMPTY_RANGE,
  "30 days": EMPTY_RANGE,
  "90 days": EMPTY_RANGE,
};

const vendorData = [];

const statusData = [];

function RangeSelector({ value, onChange }) {
  return (
    <div className="range-selector">
      {Object.keys(RANGE_DATA).map((range) => (
        <button
          type="button"
          key={range}
          className={value === range ? "selected" : ""}
          aria-pressed={value === range}
          onClick={() => onChange(range)}
        >
          {range}
        </button>
      ))}
    </div>
  );
}

function Legend() {
  return (
    <div className="chart-legend">
      <span><i className="legend-confirmed" /> Confirmed</span>
      <span><i className="legend-cancelled" /> Cancelled</span>
      <span><i className="legend-pending" /> Pending</span>
    </div>
  );
}

function BookingChart({ data, range }) {
  const [hovered, setHovered] = useState(null);
  const maxBarTotal = Math.max(1, ...data.bars.map((bar) => bar.reduce((sum, value) => sum + value, 0)));

  return (
    <section className="booking-chart">
      <div className="chart-heading">
        <div>
          <h2>Total Booking</h2>
          <p>Bookings per day</p>
          <strong className="total-number">
            {data.total.toLocaleString()}
          </strong>
        </div>

        <span className="change-pill">
          ▲ {data.change} vs previous {range}
        </span>
      </div>

      <div className="chart-plot">
        <div className="grid-lines">
          <span />
          <span />
          <span />
        </div>

        <div className="bars">
          {data.bars.map((bar, index) => (
            <div
              className="bar-column"
              key={index}
              style={{ "--bar-index": index }}
              tabIndex={0}
              onMouseEnter={() => setHovered(index)}
              onMouseLeave={() => setHovered(null)}
              onFocus={() => setHovered(index)}
              onBlur={() => setHovered(null)}
            >
              {hovered === index && (
                <div className="bar-tooltip">
                  <strong>{range === "7 days" ? `Day ${index + 1}` : `Period ${index + 1}`}</strong>
                  <span>Confirmed: {bar[0]}</span>
                  <span>Cancelled: {bar[1]}</span>
                  <span>Pending: {bar[2]}</span>
                </div>
              )}

              <div className="bar-stack">
                <span
                  className="bar-segment confirmed"
                  style={{ height: `${(bar[0] / maxBarTotal) * 85}%` }}
                />
                <span
                  className="bar-segment cancelled"
                  style={{ height: `${(bar[1] / maxBarTotal) * 85}%` }}
                />
                <span
                  className="bar-segment pending"
                  style={{ height: `${(bar[2] / maxBarTotal) * 85}%` }}
                />
              </div>
            </div>
          ))}
        </div>

        <div className="axis-labels">
          <span>{range === "7 days" ? "7 Days ago" : `Start of ${range}`}</span>
          <span>Today</span>
        </div>
      </div>
    </section>
  );
}

function StatCard({ title, value, description }) {
  return (
    <article className="stat-card">
      <h3>{title}</h3>
      <strong>{value.toLocaleString()}</strong>
      <p>{description}</p>
    </article>
  );
}

function ProgressRow({ name, value, index }) {
  return (
    <div className="progress-row">
      <span>{name}</span>

      <div
        className="progress-track"
        role="progressbar"
        aria-valuenow={value}
        aria-valuemin="0"
        aria-valuemax="100"
      >
        <span style={{ width: `${value}%`, "--chart-index": index }} />
      </div>

      <strong>{value}%</strong>
    </div>
  );
}

function ProgressPanel({ title, items }) {
  return (
    <section className="progress-panel">
      <h3>{title}</h3>

      <div className="progress-list">
        {items.map((item, index) => (
          <ProgressRow key={item.name} {...item} index={index} />
        ))}
      </div>
    </section>
  );
}

function DashboardContent({ range, data, onRangeChange }) {
  return (
    <>
      <div className="page-title-row">
        <div>
          <h1>Bookings Overview</h1>
          <p>Every booking made by customers</p>
        </div>

        <RangeSelector
          value={range}
          onChange={onRangeChange}
        />
      </div>

      <Legend />

      <BookingChart key={range} data={data} range={range} />

      <section className="stats-grid">
        <StatCard
          title="Confirmed"
          value={data.summary.confirmed}
          description="Vendor accepted and paid"
        />

        <StatCard
          title="Cancelled"
          value={data.summary.cancelled}
          description="Cancelled by customer or vendor"
        />

        <StatCard
          title="Per day"
          value={data.summary.perDay}
          description="Vendor accepted and paid"
        />
      </section>

      <section className="bottom-grid">
        <ProgressPanel
          key={range}
          title="All vendors by status"
          items={vendorData}
        />

        <ProgressPanel
          key={range}
          title="Booking Status"
          items={statusData}
        />
      </section>
    </>
  );
}

export default function BookingDashboard({ email = "", onSelectCategory, onLogout }) {
  const [range, setRange] = useState("7 days");
  const [search, setSearch] = useState("");
  const data = RANGE_DATA[range];

  return (
    <div className="app-shell booking-dashboard">
      <Navbar
        email={email}
        categories={dashboardCategories}
        activeCategory="Total Bookings"
        searchValue={search}
        suggestions={dashboardCategories}
        onSearchChange={setSearch}
        onSelectCategory={onSelectCategory}
        onLogout={onLogout}
      />
      <main className="dashboard-main">
        <DashboardContent
          range={range}
          data={data}
          onRangeChange={setRange}
        />
      </main>
    </div>
  );
}