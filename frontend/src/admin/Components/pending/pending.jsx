import React, { useEffect, useMemo, useState } from "react";
import "./pending.css";
import { getPENDING } from "../../Api/pending.js";

function Pending() {
  const [bookingData, setBookingData] = useState([]);
  const [summary, setSummary] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [moduleFilter, setModuleFilter] = useState("All Modules");
  const [statusFilter, setStatusFilter] = useState("Pending");
  const [dateFilter, setDateFilter] = useState("All Dates");
  const [currentPage, setCurrentPage] = useState(1);
  const [refreshKey, setRefreshKey] = useState(0);

  const rowsPerPage = 6;

  // Format backend values
  const formatLabel = (value) => {
    if (!value) return "";

    return String(value)
      .toLowerCase()
      .split(/[_\s]+/)
      .map(
        (word) =>
          word.charAt(0).toUpperCase() + word.slice(1)
      )
      .join(" ");
  };

  // Fetch pending bookings from backend
  useEffect(() => {
    const controller = new AbortController();
    const signal = controller.signal;

    const fetchBookings = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await getPENDING(
          { page: 0, size: 20 },
          signal
        );

        if (!Array.isArray(response.items)) {
          throw new Error("Invalid API response format");
        }

        let items = [...response.items];

        // Fetch remaining backend pages
        for (let page = 1; page < response.totalPages; page++) {
          const nextResponse = await getPENDING(
            { page, size: 20 },
            signal
          );

          if (!Array.isArray(nextResponse.items)) {
            throw new Error("Invalid API response format");
          }

          items.push(...nextResponse.items);
        }

        if (signal.aborted) return;

        // Backend to frontend field mapping
        const mappedBookings = items.map((booking) => ({
          id: booking.bookingId,
          module: formatLabel(booking.module),
          type: booking.bookingType,
          user: booking.userName,
          event: booking.subjectName,
          details: booking.subjectDescription,
          date: booking.bookingDate,
          time: booking.bookingTime,
          amount: booking.amount,
          status: formatLabel(booking.bookingStatus),
          pendingReason: booking.pendingReason,
        }));

        setBookingData(mappedBookings);
        setSummary(response.summary || {});

        console.log("Pending Booking Response:", response);

      } catch (err) {
        if (
          err.name !== "AbortError" &&
          err.code !== "ERR_CANCELED" &&
          !signal.aborted
        ) {
          console.error("Pending Booking API Error:", err);

          setError(
            err.response?.data?.message ||
            err.message ||
            "Unable to load pending bookings data"
          );
        }
      } finally {
        if (!signal.aborted) {
          setLoading(false);
        }
      }
    };

    fetchBookings();

    return () => controller.abort();

  }, [refreshKey]);


  const summaryCards = [
    ["Pending Booking", "pending"],
    ["Confirmed Booking", "confirmed"],
    ["Cancelled Booking", "cancelled"],
    ["Completed Booking", "completed"],
    ["Total Booking", "total"],
  ].map(([title, key]) => {
    const count = summary[key];
    const available = !loading && !error && Number.isFinite(count);
    const percent = summary.total > 0 ? Math.round(100 * count / summary.total) : 0;
    return {
      title,
      count: available ? count.toLocaleString("en-IN") : "—",
      description: key === "pending" ? "Awaiting confirmation or payment"
        : available ? `(${percent}%)` : "—",
    };
  });

  // Unique dates for date dropdown
  const uniqueDates = useMemo(
    () => [
      ...new Set(
        bookingData
          .map((booking) => booking.date)
          .filter(Boolean)
      ),
    ],
    [bookingData]
  );


  // Search and filters
  const filteredBookings = useMemo(() => {
    const searchText = search.toLowerCase().trim();

    return bookingData.filter((booking) => {

      const matchesSearch =
        !searchText ||
        String(booking.id ?? "")
          .toLowerCase()
          .includes(searchText) ||
        String(booking.user ?? "")
          .toLowerCase()
          .includes(searchText) ||
        String(booking.event ?? "")
          .toLowerCase()
          .includes(searchText);

      const matchesModule =
        moduleFilter === "All Modules" ||
        booking.module === moduleFilter;

      const matchesStatus =
        statusFilter === "All Status" ||

        (statusFilter === "Pending" &&
          booking.status === "Pending") ||

        (statusFilter === "Awaiting Confirmation" &&
          booking.pendingReason === "AWAITING_CONFIRMATION") ||

        (statusFilter === "Awaiting Payment Review" &&
          booking.pendingReason === "AWAITING_PAYMENT_REVIEW");

      const matchesDate =
        dateFilter === "All Dates" ||
        booking.date === dateFilter;

      return (
        matchesSearch &&
        matchesModule &&
        matchesStatus &&
        matchesDate
      );
    });

  }, [
    bookingData,
    search,
    moduleFilter,
    statusFilter,
    dateFilter,
  ]);


  // Pagination
  const totalPages = Math.max(
    1,
    Math.ceil(filteredBookings.length / rowsPerPage)
  );

  const safePage = Math.min(currentPage, totalPages);

  const startIndex = (safePage - 1) * rowsPerPage;

  const currentBookings = filteredBookings.slice(
    startIndex,
    startIndex + rowsPerPage
  );


  // Search handler
  const handleSearch = (value) => {
    setSearch(value);
    setCurrentPage(1);
  };


  // Refresh handler
  const handleRefresh = () => {
    setCurrentPage(1);
    setRefreshKey((key) => key + 1);
  };


  return (
    <div className="pending-page">

      {/* Page Heading */}
      <div className="pending-heading">
        <h1>Pending</h1>
        <p>
          Bookings awaiting confirmation or payment review.
          Take action to complete the booking process.
        </p>
      </div>


      {/* Summary Cards */}
      <div className="pending-summary">

        {summaryCards.map((card) => (
          <div className="pending-card" key={card.title}>

            <h4>{card.title}</h4>

            <h2>
              {loading || error ? "—" : card.count}
            </h2>

            <p>{card.description}</p>

          </div>
        ))}

      </div>


      {/* Search and Filters */}
      <div className="pending-filters">

        <input
          type="text"
          placeholder="Search by booking ID, user, event..."
          value={search}
          onChange={(e) => handleSearch(e.target.value)}
        />


        {/* Module Filter */}
        <div className="pending-filter-group">

          <label>Modules</label>

          <select
            value={moduleFilter}
            onChange={(e) => {
              setModuleFilter(e.target.value);
              setCurrentPage(1);
            }}
          >
            <option>All Modules</option>
            <option>Events</option>
            <option>Tickets</option>
            <option>Vendor</option>
            <option>Service</option>
          </select>

        </div>


        {/* Status Filter */}
        <div className="pending-filter-group">

          <label>Status</label>

          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setCurrentPage(1);
            }}
          >
            
            <option>Pending</option>
            <option>Awaiting Confirmation</option>
            <option>Awaiting Payment Review</option>
          </select>

        </div>


        {/* Date Filter */}
        <div className="pending-filter-group">

          <label>Date Range</label>

          <select
            value={dateFilter}
            onChange={(e) => {
              setDateFilter(e.target.value);
              setCurrentPage(1);
            }}
          >
            <option>All Dates</option>

            {uniqueDates.map((date) => (
              <option key={date} value={date}>
                {date}
              </option>
            ))}

          </select>

        </div>




      </div>


      {/* Booking Table */}
      <div className="pending-table-container">

        <table className="pending-table">

          <thead>
            <tr>
              <th>Booking ID</th>
              <th>Module</th>
              <th>Type</th>
              <th>User</th>
              <th>Event name</th>
              <th>Date &amp; Time</th>
              <th>Amount</th>
              <th>Status</th>
            </tr>
          </thead>


          <tbody>

            {loading ? (

              <tr>
                <td colSpan="8" className="pending-empty">
                  Loading pending bookings...
                </td>
              </tr>

            ) : error ? (

              <tr>
                <td colSpan="8" className="pending-empty">
                  {error}
                </td>
              </tr>

            ) : currentBookings.length > 0 ? (

              currentBookings.map((booking) => (

                <tr key={booking.id}>

                  {/* Booking ID */}
                  <td className="pending-booking-id">
                    {booking.id}
                  </td>


                  {/* Module */}
                  <td>{booking.module}</td>


                  {/* Booking Type */}
                  <td>
                    <span
                      className={`pending-type ${
                        booking.module?.toLowerCase() || ""
                      }`}
                    >
                      {booking.type}
                    </span>
                  </td>


                  {/* User Name */}
                  <td>{booking.user}</td>


                  {/* Event Name */}
                  <td>

                    <div className="pending-event-name">
                      {booking.event}
                    </div>

                    <div className="pending-event-details">
                      {booking.details}
                    </div>

                  </td>


                  {/* Date and Time */}
                  <td>

                    <div>{booking.date ? new Date(booking.date + "T00:00:00").toLocaleDateString("en-GB", { day: "2-digit", month: "short", year: "numeric" }) : "—"}</div>

                    <div className="pending-event-details">
                      {booking.time ? new Date("2000-01-01T" + booking.time).toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit" }) : ""}
                    </div>

                  </td>


                  {/* Amount */}
                  <td>
                    {booking.amount == null
                      ? "-"
                      : Number(booking.amount).toLocaleString(
                          "en-IN"
                        )}
                  </td>


                  {/* Booking Status / Pending Reason */}
                  <td>

                    <span className="pending-status">

                      {booking.pendingReason ===
                      "AWAITING_CONFIRMATION"

                        ? "Awaiting Confirmation"

                        : booking.pendingReason ===
                          "AWAITING_PAYMENT_REVIEW"

                        ? "Awaiting Payment Review"

                        : booking.status}

                    </span>

                  </td>

                </tr>

              ))

            ) : (

              <tr>
                <td colSpan="8" className="pending-empty">
                  No bookings found
                </td>
              </tr>

            )}

          </tbody>

        </table>

      </div>


      {/* Pagination */}
      <div className="pending-pagination">

        <span>

          Showing{" "}

          {filteredBookings.length === 0
            ? 0
            : startIndex + 1}

          {" - "}

          {Math.min(
            startIndex + rowsPerPage,
            filteredBookings.length
          )}

          {" of "}

          {filteredBookings.length} bookings

        </span>


        <div className="pending-pagination-buttons">
        {/* Refresh Button */}
        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
        >
          {loading ? "Loading..." : "Refresh"}
        </button>

          <button
            disabled={safePage === 1}
            onClick={() => setCurrentPage(safePage - 1)}
          >
            Previous
          </button>

          <span>
            {safePage} / {totalPages}
          </span>

          <button
            disabled={safePage === totalPages}
            onClick={() => setCurrentPage(safePage + 1)}
          >
            Next
          </button>

        </div>

      </div>

    </div>
  );
}

export default Pending;