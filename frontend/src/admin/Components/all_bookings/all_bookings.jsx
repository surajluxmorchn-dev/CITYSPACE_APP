import React, { useEffect, useState } from "react";
import "./all_bookings.css";
import { getAllBookings } from "../../Api/allBookings.js";

function AllBookings() {

    const [bookingData, setBookingData] = useState([]);
    const [summary, setSummary] = useState({});
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [search, setSearch] = useState("");
    const [moduleFilter, setModuleFilter] = useState("ALL");
    const [statusFilter, setStatusFilter] = useState("ALL");

    const [dateRange, setDateRange] = useState("All Dates");
    const [startDate, setStartDate] = useState("");
    const [endDate, setEndDate] = useState("");

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const recordsPerPage = 5;

    // Fetch bookings from backend
    const fetchBookings = async () => {
        try {
            setLoading(true);
            setError("");

            const params = {
                page: currentPage - 1,
                size: recordsPerPage,
                search: search.trim(),
                module: moduleFilter,
                status: statusFilter
            };

            if (startDate) {
                params.startDate = startDate;
            }

            if (endDate) {
                params.endDate = endDate;
            }

            const response = await getAllBookings(params);

            setBookingData(response.items || []);
            setSummary(response.summary || {});
            setTotalPages(response.totalPages || 0);
            setTotalElements(response.totalElements || 0);

        } catch (err) {
            console.error("Booking API Error:", err);
            setError("Unable to load bookings");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchBookings();
    }, [
        currentPage,
        search,
        moduleFilter, 
        statusFilter,
        startDate,
        endDate
    ]);


    // Summary cards
    const summaryCards = [
        {
            title: "Events Booking",
            value: summary.events ?? 0
        },
        {
            title: "Ticket Booking",
            value: summary.tickets ?? 0
        },
        {
            title: "Vendor Booking",
            value: summary.vendor ?? 0
        },
        {
            title: "Service Booking",
            value: summary.service ?? 0
        },
        {
            title: "Total Booking",
            value: summary.total ?? 0
        }
    ];

    // Convert date to yyyy-MM-dd
    const getDateString = (date) => {
        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, "0");
        const day = String(date.getDate()).padStart(2, "0");

        return `${year}-${month}-${day}`;
    };

    // Date range filter
    const handleDateRange = (value) => {

        setDateRange(value);
        setCurrentPage(1);

        if (value === "Last 7 Days" || value === "Last 30 Days") {

            const today = new Date();
            const fromDate = new Date();

            const days = value === "Last 7 Days" ? 7 : 30;

            fromDate.setDate(today.getDate() - days + 1);

            setStartDate(getDateString(fromDate));
            setEndDate(getDateString(today));

        } else {
            setStartDate("");
            setEndDate("");
        }
    };

    // Date formatting
    const formatDate = (date) => {

        if (!date) return "-";

        return new Date(`${date}T00:00:00`)
            .toLocaleDateString("en-GB", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            });
    };

    const startIndex = (currentPage - 1) * recordsPerPage;

    return (
        <div className="all-bookings-page">

            {/* Heading */}
            <div className="booking-heading">
                <h1>All Bookings</h1>

                <p>
                    View and manage all bookings across all modules
                    in one place.
                </p>
            </div>

            {/* Summary Cards */}
            <div className="booking-summary">

                {summaryCards.map((card) => (
                    <div className="summary-card" key={card.title}>
                        <h4>{card.title}</h4>
                        <h2>{card.value}</h2>
                    </div>
                ))}

            </div>

            {/* Search and Filters */}
            <div className="booking-filters">

                <input
                    type="text"
                    className="booking-search"
                    placeholder="Search by booking ID, user, event..."
                    value={search}
                    onChange={(e) => {
                        setSearch(e.target.value);
                        setCurrentPage(1);
                    }}
                />

                {/* Module Filter */}
                <div className="filter-group">

                    <label>Modules</label>

                    <select
                        value={moduleFilter}
                        onChange={(e) => {
                            setModuleFilter(e.target.value);
                            setCurrentPage(1);
                        }}
                    >
                        <option value="ALL">All Modules</option>
                        <option value="EVENTS">Events</option>
                        <option value="TICKETS">Tickets</option>
                        <option value="VENDOR">Vendor</option>
                        <option value="SERVICE">Service</option>
                    </select>

                </div>

                {/* Status Filter */}
                <div className="filter-group">

                    <label>Status</label>

                    <select
                        value={statusFilter}
                        onChange={(e) => {
                            setStatusFilter(e.target.value);
                            setCurrentPage(1);
                        }}
                    >
                        <option value="ALL">All Status</option>
                        <option value="CONFIRMED">Confirmed</option>
                        <option value="PENDING">Pending</option>
                        <option value="CANCELLED">Cancelled</option>
                        <option value="COMPLETED">Completed</option>
                    </select>

                </div>

                {/* Date Range */}
                <div className="filter-group">

                    <label>Date Range</label>

                    <select
                        value={dateRange}
                        onChange={(e) => handleDateRange(e.target.value)}
                    >
                        <option>All Dates</option>
                        <option>Last 7 Days</option>
                        <option>Last 30 Days</option>
                        <option>Custom</option>
                    </select>

                    {dateRange === "Custom" && (

                        <div className="custom-dates">

                            <input
                                type="date"
                                value={startDate}
                                max={endDate || undefined}
                                onChange={(e) => {
                                    setStartDate(e.target.value);
                                    setCurrentPage(1);
                                }}
                            />

                            <input
                                type="date"
                                value={endDate}
                                min={startDate || undefined}
                                onChange={(e) => {
                                    setEndDate(e.target.value);
                                    setCurrentPage(1);
                                }}
                            />

                        </div>
                    )}

                </div>

                <button
                    type="button"
                    onClick={fetchBookings}
                    disabled={loading}
                >
                    {loading ? "Loading..." : "Refresh"}
                </button>

            </div>

            {/* Booking Table */}
            <div className="booking-table-container">

                <table className="booking-table">

                    <thead>
                        <tr>
                            <th>Booking ID</th>
                            <th>Module</th>
                            <th>Type</th>
                            <th>User</th>
                            <th>Event Name</th>
                            <th>Date & Time</th>
                            <th>Amount</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                        {loading ? (

                            <tr>
                                <td colSpan="8" className="no-bookings">
                                    Loading bookings...
                                </td>
                            </tr>

                        ) : error ? (

                            <tr>
                                <td colSpan="8" className="no-bookings">
                                    {error}
                                </td>
                            </tr>

                        ) : bookingData.length > 0 ? (

                            bookingData.map((booking) => (

                                <tr key={booking.bookingId}>

                                    <td className="booking-id">
                                        {booking.bookingId}
                                    </td>

                                    <td>{booking.module}</td>

                                    <td>
                                        <span
                                            className={`booking-type ${
                                                booking.module?.toLowerCase() || ""
                                            }`}
                                        >
                                            {booking.bookingType}
                                        </span>
                                    </td>

                                    <td>{booking.userName}</td>

                                    <td>
                                        <div className="event-name">
                                            {booking.subjectName}
                                        </div>

                                        <small>
                                            {booking.subjectDescription}
                                        </small>
                                    </td>

                                    <td>
                                        <div>
                                            {formatDate(booking.bookingDate)}
                                        </div>

                                        <small>
                                            {booking.bookingTime || "-"}
                                        </small>
                                    </td>

                                    <td>
                                        {booking.amount == null
                                            ? "-"
                                            : Number(booking.amount)
                                                .toLocaleString("en-IN")}
                                    </td>

                                    <td>
                                        <span
                                            className={`booking-status ${
                                                booking.bookingStatus?.toLowerCase() || ""
                                            }`}
                                        >
                                            {booking.bookingStatus}
                                        </span>
                                    </td>

                                </tr>

                            ))

                        ) : (

                            <tr>
                                <td colSpan="8" className="no-bookings">
                                    No bookings found
                                </td>
                            </tr>

                        )}

                    </tbody>

                </table>

            </div>

            {/* Pagination */}
            <div className="booking-pagination">

                <span>
                    Showing {totalElements === 0 ? 0 : startIndex + 1}
                    {" - "}
                    {Math.min(startIndex + recordsPerPage, totalElements)}
                    {" of "}
                    {totalElements} bookings
                </span>

                <div className="pagination-buttons">

                    <button
                        disabled={currentPage <= 1 || loading}
                        onClick={() => setCurrentPage(currentPage - 1)}
                    >
                        Previous
                    </button>

                    <span>
                        Page {totalPages === 0 ? 0 : currentPage}
                        {" of "}
                        {totalPages}
                    </span>

                    <button
                        disabled={currentPage >= totalPages || loading}
                        onClick={() => setCurrentPage(currentPage + 1)}
                    >
                        Next
                    </button>

                </div>

            </div>

        </div>
    );
}

export default AllBookings;