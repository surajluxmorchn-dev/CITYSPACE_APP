import { useState } from "react";
import Navbar from "../../../NavBar/Navbar/navbar.jsx";
import { dashboardCategories } from "../managementData.js";
import "./RevenueDashboard.css";

const EMPTY_REVENUE_PERIOD = {
  total: 0,
  average: 0,
  growth: "0%",
  commission: "₹0",
  refunded: "₹0",
  chart: [],
};

const revenueByPeriod = {
  "7 days": EMPTY_REVENUE_PERIOD,
  "30 days": EMPTY_REVENUE_PERIOD,
  "90 days": EMPTY_REVENUE_PERIOD,
};

const paymentMethods = [];

const transactions = [];

const monthlyRevenue = [];

function PeriodFilter({ period, onChange }) {
  return (
    <div className="revenue-period-filter" aria-label="Select report period">
      {Object.keys(revenueByPeriod).map((item) => (
        <button
          type="button"
          key={item}
          className={period === item ? "selected" : ""}
          aria-pressed={period === item}
          onClick={() => onChange(item)}
        >
          {item}
        </button>
      ))}
    </div>
  );
}

function RevenueChart({ period, data }) {
  return (
    <section className="revenue-card" aria-label="Revenue chart">
      <div className="revenue-header">
        <div>
          <h3>Total Revenue</h3>
          <strong>{data.total.toLocaleString("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 })}</strong>
        </div>
        <span className="revenue-growth">▲ {data.growth} vs previous {period}</span>
      </div>

      <div className="revenue-chart-area">
        <div className="revenue-grid-lines" aria-hidden="true">
          {[0, 1, 2, 3, 4].map((line) => <span key={line} />)}
        </div>
        <span className="revenue-average">
          Average {data.average.toLocaleString("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 })}
        </span>
        <div className="revenue-bars">
          {data.chart.map((value, index) => (
            <div className="revenue-bar-column" key={`${period}-${index}`}>
              <span
                className="revenue-bar"
                style={{ height: `${value}%`, "--bar-index": index }}
                title={`Revenue activity: ${value}%`}
              />
            </div>
          ))}
        </div>
      </div>
      <div className="revenue-chart-labels">
        <span>Start of {period}</span>
        <span>Today</span>
      </div>
    </section>
  );
}

function SummaryCards({ period, data }) {
  const summaries = [
    { title: "Average transaction", value: "₹0", description: "Revenue per successful transaction" },
    { title: "Daily average", value: data.average.toLocaleString("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }), description: `Average daily earnings · ${period}` },
    { title: "Platform commission", value: data.commission, description: "Commission during this period" },
    { title: "Refunded", value: data.refunded, description: "Refunds during this period" },
  ];

  return (
    <section className="revenue-summary-grid" aria-label="Revenue summary">
      {summaries.map((item) => (
        <article className="revenue-summary-card" key={item.title}>
          <h3>{item.title}</h3>
          <strong>{item.value}</strong>
          <p>{item.description}</p>
        </article>
      ))}
    </section>
  );
}

function ProgressPanel({ title, items, valueKey, label }) {
  return (
    <section className="revenue-bottom-card">
      <h3>{title}</h3>
      <div className="revenue-progress-list">
        {items.map((item, index) => (
          <div className="revenue-progress-row" key={item.name}>
            <span>{item.name}</span>
            <div
              className="revenue-progress-track"
              role="progressbar"
              aria-label={`${item.name} ${label}`}
              aria-valuenow={item.share}
              aria-valuemin={0}
              aria-valuemax={100}
            >
              <span
                style={{ width: `${item.share}%`, "--chart-index": index }}
              />
            </div>
            <small>{item[valueKey]}</small>
          </div>
        ))}
      </div>
    </section>
  );
}

function MonthlyRevenue() {
  return (
    <section className="revenue-bottom-card monthly-card">
      <h3>Monthly revenue · last 6 months</h3>
      <div className="monthly-chart">
        {monthlyRevenue.map((item, index) => (
          <div className="month-column" key={item.month}>
            <small>{item.amount}</small>
            <span
              className="month-bar"
              style={{ height: `${item.height}%`, "--bar-index": index }}
            />
            <span>{item.month}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

export default function RevenueDashboard({ email = "", onSelectCategory, onLogout }) {
  const [period, setPeriod] = useState("30 days");
  const [search, setSearch] = useState("");
  const data = revenueByPeriod[period];

  return (
    <div className="revenue-dashboard">
      <Navbar
        email={email}
        categories={dashboardCategories}
        activeCategory="Total Revenue"
        searchValue={search}
        suggestions={dashboardCategories}
        onSearchChange={setSearch}
        onSelectCategory={onSelectCategory}
        onLogout={onLogout}
      />
      <main className="revenue-main">
        <header className="revenue-heading">
          <div>
            <h1>Revenue Overview</h1>
            <p>Revenue summaries and payment activity</p>
          </div>
          <PeriodFilter period={period} onChange={setPeriod} />
        </header>
        <RevenueChart period={period} data={data} />
        <SummaryCards period={period} data={data} />
        <div className="revenue-bottom-grid">
          <ProgressPanel title="Revenue by payment method" items={paymentMethods} valueKey="amount" label="share" />
          <ProgressPanel title="Transactions by status" items={transactions} valueKey="count" label="share" />
          <MonthlyRevenue />
        </div>
      </main>
    </div>
  );
}
