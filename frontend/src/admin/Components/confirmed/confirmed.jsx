import React, { useEffect, useMemo, useState } from "react";
import "./confirmed.css";
import { getconfirmed } from "../../Api/confirmed.js";

function ConfirmedBooking() {

    // Booking data and summary
    const [bookingData, setBookingData] = useState([]);
    const [summary, setSummary] = useState({});

    // Loading and error states
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // Search and filter states
    const [search, setSearch] = useState("");
    const [moduleFilter, setModuleFilter] = useState("All Modules");
    const [statusFilter, setStatusFilter] = useState("Confirmed");
    const [dateFilter, setDateFilter] = useState("All Dates");
    const [currentPage, setCurrentPage] = useState(1);

    const [refreshKey, setRefreshKey] = useState(0);

    const rowsPerPage = 5;


    // FETCH CONFIRMED BOOKINGS FROM BACKEND

    useEffect(() => {

        const controller = new AbortController();
        const signal = controller.signal;

        const fetchBookings = async () => {

            try {

                setLoading(true);
                setError("");

                const response = await getconfirmed(
                    {
                        page: 0,
                        size: 20
                    },
                    signal
                );

                if (!Array.isArray(response.items)) {
                    throw new Error("Invalid API response format");
                }

                let items = [...response.items];


                // Fetch remaining backend pages

                for (
                    let page = 1;
                    page < response.totalPages;
                    page++
                ) {

                    const nextResponse = await getconfirmed(
                        {
                            page,
                            size: 20
                        },
                        signal
                    );

                    if (!Array.isArray(nextResponse.items)) {
                        throw new Error("Invalid API response format");
                    }

                    items.push(...nextResponse.items);
                }

                if (signal.aborted) return;


                // Convert uppercase values to frontend format

                const formatLabel = (value) => {

                    if (!value) return "";

                    return value.charAt(0).toUpperCase() +
                        value.slice(1).toLowerCase();
                };


                // Map backend fields to existing frontend fields

                const mappedBookings = items.map((booking) => ({

                    id: booking.bookingId,

                    module: formatLabel(booking.module),

                    type: booking.bookingType,

                    user: booking.userName,

                    event: booking.subjectName,

                    description: booking.subjectDescription,

                    date: booking.bookingDate,

                    time: booking.bookingTime,

                    amount: booking.amount,

                    status: formatLabel(booking.bookingStatus),

                    userId: booking.userId,

                    bookedAt: booking.bookedAt

                }));

                setBookingData(mappedBookings);

                setSummary(response.summary || {});

                console.log("Confirmed Booking Response:", response);

            } catch (err) {

                if (
                    err.name !== "AbortError" &&
                    err.code !== "ERR_CANCELED" &&
                    !signal.aborted
                ) {

                    console.error("Confirmed Booking API Error:", err);

                    setError(
                        err.response?.data?.message ||
                        err.message ||
                        "Unable to load confirmed bookings data"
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


    // AMOUNT FORMATTING

    const formatAmount = (amount) => {

        if (amount == null) return "-";

        return Number(amount).toLocaleString("en-IN");
    };


    // SUMMARY CARDS

    const confirmedCount = summary.confirmed ?? 0;

    const activeCount = summary.activeReservations ?? 0;

    const totalCount = summary.total ?? 0;

    const totalRevenue = summary.totalRevenue ?? 0;

    const summaryCards = [

        {
            title: "Confirmed Booking",
            count: confirmedCount.toLocaleString("en-IN"),
            growth: "—",
        },

        {
            title: "Active Reservation",
            count: activeCount.toLocaleString("en-IN"),
            growth: "—",
        },

        {
            title: "Total Booking",
            count: totalCount.toLocaleString("en-IN"),
            growth: "—",
        },

        {
            title: "Total Revenue",
            count: formatAmount(totalRevenue),
            growth: "—",
        },

    ];


    // UNIQUE DATES FOR DROPDOWN

    const uniqueDates = [
        ...new Set(
            bookingData
                .map((booking) => booking.date)
                .filter(Boolean)
        ),
    ];


    // SEARCH AND FILTERS

    const filteredBookings = useMemo(() => {

        return bookingData.filter((booking) => {

            const searchText = search.trim().toLowerCase();

            const matchesSearch =
                String(booking.id || "")
                    .toLowerCase()
                    .includes(searchText) ||

                String(booking.user || "")
                    .toLowerCase()
                    .includes(searchText) ||

                String(booking.event || "")
                    .toLowerCase()
                    .includes(searchText);

            const matchesModule =
                moduleFilter === "All Modules" ||
                booking.module === moduleFilter;

            const matchesStatus =
                statusFilter === "All Status" ||
                booking.status === statusFilter;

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
        dateFilter
    ]);


    // PAGINATION

    const totalPages = Math.ceil(
        filteredBookings.length / rowsPerPage
    );

    const safePage = Math.min(
        currentPage,
        Math.max(totalPages, 1)
    );

    const startIndex = (safePage - 1) * rowsPerPage;

    const currentBookings = filteredBookings.slice(
        startIndex,
        startIndex + rowsPerPage
    );


    return (

        <div className="confirmed-booking-page">

            {/* Page Heading */}

            <div className="confirmed-booking-heading">

                <h1>Confirmed</h1>

                <p>
                    View and manage all confirmed bookings across all modules.
                    These bookings are Successfully booked and active reservations
                </p>

            </div>


            {/* Summary Cards */}

            <div className="confirmed-booking-summary">

                {summaryCards.map((card, index) => (

                    <div
                        className="confirmed-booking-card"
                        key={index}
                    >

                        <h4>{card.title}</h4>

                        <h2>{card.count}</h2>

                        <div className="confirmed-booking-growth">

                            <span className="growth-arrow">
                                {card.growth === "—" ? "" : "↑"}
                            </span>

                            <span className="growth-value">
                                {card.growth}
                            </span>

                            <span className="growth-label">
                                vs last month
                            </span>

                        </div>

                    </div>

                ))}

            </div>


            {/* Search and Filters */}

            <div className="confirmed-booking-filters">

                <input
                    type="text"
                    placeholder="Search by booking ID, user, event..."
                    value={search}
                    onChange={(e) => {
                        setSearch(e.target.value);
                        setCurrentPage(1);
                    }}
                />


                {/* Module Filter */}

                <div className="confirmed-booking-filter-group">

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

                <div className="confirmed-booking-filter-group">

                    <label>Status</label>

                    <select
                        value={statusFilter}
                        onChange={(e) => {
                            setStatusFilter(e.target.value);
                            setCurrentPage(1);
                        }}
                    >

                        <option>All Status</option>

                        <option>Confirmed</option>

                    </select>

                </div>


                {/* Date Filter */}

                <div className="confirmed-booking-filter-group">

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


                {/* Refresh Button */}

                <button
                    type="button"
                    onClick={() => setRefreshKey(key => key + 1)}
                    disabled={loading}
                >
                    {loading ? "Loading..." : "Refresh"}
                </button>

            </div>


            {/* Booking Table */}

            <div className="confirmed-booking-table-container">

                <table className="confirmed-booking-table">

                    <thead>

                        <tr>

                            <th>Booking ID</th>

                            <th>Module</th>

                            <th>Type</th>

                            <th>User</th>

                            <th>Event name</th>

                            <th>Date & Time</th>

                            <th>Amount</th>

                            <th>Status</th>

                        </tr>

                    </thead>


                    <tbody>

                        {loading ? (

                            <tr>

                                <td
                                    colSpan="8"
                                    className="confirmed-booking-empty"
                                >
                                    Loading confirmed bookings...
                                </td>

                            </tr>

                        ) : error ? (

                            <tr>

                                <td
                                    colSpan="8"
                                    className="confirmed-booking-empty"
                                >
                                    {error}
                                </td>

                            </tr>

                        ) : currentBookings.length > 0 ? (

                            currentBookings.map((booking) => (

                                <tr key={booking.id}>

                                    <td className="confirmed-booking-id">
                                        {booking.id}
                                    </td>

                                    <td>
                                        {booking.module}
                                    </td>

                                    <td>

                                        <span
                                            className={`confirmed-booking-type ${
                                                booking.module.toLowerCase()
                                            }`}
                                        >
                                            {booking.type}
                                        </span>

                                    </td>

                                    <td>
                                        {booking.user}
                                    </td>

                                    <td className="confirmed-booking-event">
                                        {booking.event}
                                    </td>

                                    <td>

                                        <div>
                                            {booking.date || "-"}
                                        </div>

                                        <div className="confirmed-booking-time">
                                            {booking.time || ""}
                                        </div>

                                    </td>

                                    <td>
                                        {formatAmount(booking.amount)}
                                    </td>

                                    <td>

                                        <span className="confirmed-booking-status">
                                            {booking.status}
                                        </span>

                                    </td>

                                </tr>

                            ))

                        ) : (

                            <tr>

                                <td
                                    colSpan="8"
                                    className="confirmed-booking-empty"
                                >
                                    No confirmed bookings found
                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>


            {/* Pagination */}

            <div className="confirmed-booking-pagination">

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


                <div className="confirmed-booking-pagination-buttons">

                    <button
                        disabled={
                            safePage === 1 ||
                            totalPages === 0
                        }
                        onClick={() =>
                            setCurrentPage(
                                Math.max(safePage - 1, 1)
                            )
                        }
                    >
                        Previous
                    </button>

                    <span>

                        {safePage} / {Math.max(totalPages, 1)}

                    </span>

                    <button
                        disabled={
                            totalPages === 0 ||
                            safePage >= totalPages
                        }
                        onClick={() =>
                            setCurrentPage(safePage + 1)
                        }
                    >
                        Next
                    </button>

                </div>

            </div>

        </div>
    );
}

export default ConfirmedBooking;