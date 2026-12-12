import React, { useEffect, useMemo, useState } from "react";
import "./cancelled_booking.css";
import { getcancelled_bookings } from "../../Api/cancelledBookings.js";

function CancelledBooking() {

    // Booking data and summary
    const [bookingData, setBookingData] = useState([]);
    const [summary, setSummary] = useState({});

    // Loading and error states
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // Search and filter states
    const [search, setSearch] = useState("");
    const [moduleFilter, setModuleFilter] = useState("All Modules");
    const [statusFilter, setStatusFilter] = useState("Cancelled");
    const [dateFilter, setDateFilter] = useState("All Dates");
    const [currentPage, setCurrentPage] = useState(1);

    const [refreshKey, setRefreshKey] = useState(0);

    const rowsPerPage = 5;

    // FETCH BOOKING DATA FROM BACKEND
    useEffect(() => {

        const controller = new AbortController();
        const signal = controller.signal;

        const fetchBookings = async () => {

            try {

                setLoading(true);
                setError("");

                const response = await getcancelled_bookings(
                    {
                        page: 0,
                        size: 10
                    },
                    signal
                );

                if (!Array.isArray(response.items)) {
                    throw new Error("Invalid API response format");
                }

                let items = [...response.items];

                // Fetch remaining backend pages
                for (let page = 1; page < response.totalPages; page++) {

                    const nextResponse = await getcancelled_bookings(
                        {
                            page,
                            size: 10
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

                    bookingDate: booking.bookingDate,

                    cancelledOn:
                        booking.cancelledAt?.split("T")[0] || "-",

                    cancelledTime:
                        booking.cancelledAt?.split("T")[1] || "",

                    reason: booking.cancellationReason,

                    amount: booking.amount,

                    refund: booking.refundAmount,

                    refundStatus: booking.refundStatus,

                    status: formatLabel(booking.bookingStatus)

                }));

                setBookingData(mappedBookings);

                setSummary(response.summary || {});

                console.log("Cancelled Booking Response:", response);

            } catch (err) {

                if (
                    err.name !== "AbortError" &&
                    err.code !== "ERR_CANCELED" &&
                    !signal.aborted
                ) {

                    console.error("Cancelled Booking API Error:", err);

                    setError(
                        err.response?.data?.message ||
                        err.message ||
                        "Failed to fetch booking data"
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


    // SEARCH AND FILTER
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
                booking.bookingDate === dateFilter;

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


    // SUMMARY CARDS

    const cancelledCount = summary.cancelled ?? 0;

    const cancelledRevenue = summary.totalCancelledRevenue ?? 0;

    const totalRefund = summary.totalRefundAmount ?? 0;

    const totalBookings = summary.total ?? 0;

    const cancellationRate = summary.cancellationRatePercent ?? 0;

    const summaryCards = [

        {
            title: "Cancelled Booking",
            count: cancelledCount.toLocaleString("en-IN"),
            description: `${cancellationRate}% of total booking`,
        },

        {
            title: "Total Revenue(cancelled)",
            count: cancelledRevenue.toLocaleString("en-IN"),
            description: "(Cancelled booking value)",
        },

        {
            title: "Total Refund amount",
            count: totalRefund.toLocaleString("en-IN"),
            description: cancelledRevenue
                ? `(${Math.round(
                    (totalRefund / cancelledRevenue) * 100
                )}% of cancelled revenue)`
                : "(Refunded)",
        },

        {
            title: "Cancellation Rate",
            count: `${cancellationRate}%`,
            description: `(${cancelledCount}/${totalBookings})`,
        },

    ];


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


    // UNIQUE BOOKING DATES

    const bookingDates = [
        ...new Set(
            bookingData
                .map((booking) => booking.bookingDate)
                .filter(Boolean)
        ),
    ];


    return (

        <div className="cancelled-booking-page">

            {/* HEADING */}

            <div className="cancelled-booking-heading">

                <h1>Cancelled Booking</h1>

                <p>
                    View and manage all cancelled bookings with
                    cancellation reasons and timestamps
                </p>

                <button
                    type="button"
                    onClick={() => setRefreshKey(key => key + 1)}
                    disabled={loading}
                >
                    Refresh Data
                </button>

            </div>


            {/* SUMMARY CARDS */}

            <div className="cancelled-booking-summary">

                {summaryCards.map((card) => (

                    <div
                        className="cancelled-booking-card"
                        key={card.title}
                    >

                        <h4>{card.title}</h4>

                        <h2>{card.count}</h2>

                        <p>{card.description}</p>

                    </div>

                ))}

            </div>


            {/* SEARCH AND FILTERS */}

            <div className="cancelled-booking-filters">

                <input
                    type="text"
                    placeholder="Search by booking ID, user, event..."
                    value={search}
                    onChange={(e) => {
                        setSearch(e.target.value);
                        setCurrentPage(1);
                    }}
                />


                {/* MODULE FILTER */}

                <div className="cancelled-booking-filter-group">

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


                {/* STATUS FILTER */}

                <div className="cancelled-booking-filter-group">

                    <label>Status</label>

                    <select
                        value={statusFilter}
                        onChange={(e) => {
                            setStatusFilter(e.target.value);
                            setCurrentPage(1);
                        }}
                    >

                        <option>All Status</option>

                        <option>Cancelled</option>

                        <option>Confirmed</option>

                        <option>Pending</option>

                    </select>

                </div>


                {/* DATE FILTER */}

                <div className="cancelled-booking-filter-group">

                    <label>Date Range</label>

                    <select
                        value={dateFilter}
                        onChange={(e) => {
                            setDateFilter(e.target.value);
                            setCurrentPage(1);
                        }}
                    >

                        <option>All Dates</option>

                        {bookingDates.map((date) => (

                            <option key={date} value={date}>
                                {date}
                            </option>

                        ))}

                    </select>

                </div>

            </div>


            {/* BOOKING TABLE */}

            <div className="cancelled-booking-table-container">

                <table className="cancelled-booking-table">

                    <thead>

                        <tr>

                            <th>Booking ID</th>

                            <th>Module</th>

                            <th>Type</th>

                            <th>User</th>

                            <th>Event name</th>

                            <th>Date (Booking)</th>

                            <th>Cancelled on</th>

                            <th>Cancellation Reason</th>

                            <th>Refund Amount</th>

                            <th>Status</th>

                        </tr>

                    </thead>


                    <tbody>

                        {loading ? (

                            <tr>

                                <td
                                    colSpan="10"
                                    className="cancelled-booking-empty"
                                >
                                    Loading bookings...
                                </td>

                            </tr>

                        ) : error ? (

                            <tr>

                                <td
                                    colSpan="10"
                                    className="cancelled-booking-empty"
                                >
                                    {error}
                                </td>

                            </tr>

                        ) : currentBookings.length > 0 ? (

                            currentBookings.map((booking) => (

                                <tr key={booking.id}>

                                    <td className="cancelled-booking-id">
                                        {booking.id}
                                    </td>

                                    <td>
                                        {booking.module}
                                    </td>

                                    <td>

                                        <span
                                            className={`cancelled-booking-type ${String(
                                                booking.module || ""
                                            ).toLowerCase()}`}
                                        >
                                            {booking.type}
                                        </span>

                                    </td>

                                    <td>
                                        {booking.user}
                                    </td>

                                    <td className="cancelled-booking-event">
                                        {booking.event}
                                    </td>

                                    <td>
                                        {booking.bookingDate}
                                    </td>

                                    <td>

                                        <div>
                                            {booking.cancelledOn || "-"}
                                        </div>

                                        <div className="cancelled-booking-time">
                                            {booking.cancelledTime || ""}
                                        </div>

                                    </td>

                                    <td className="cancelled-booking-reason">
                                        {booking.reason || "-"}
                                    </td>

                                    <td>

                                        {booking.refund == null
                                            ? "-"
                                            : Number(
                                                booking.refund
                                            ).toLocaleString("en-IN")
                                        }

                                    </td>

                                    <td>

                                        <span className="cancelled-booking-status">
                                            {booking.status}
                                        </span>

                                    </td>

                                </tr>

                            ))

                        ) : (

                            <tr>

                                <td
                                    colSpan="10"
                                    className="cancelled-booking-empty"
                                >
                                    No bookings found
                                </td>

                            </tr>

                        )}

                    </tbody>

                </table>

            </div>


            {/* PAGINATION */}

            <div className="cancelled-booking-pagination">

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


                <div className="cancelled-booking-pagination-buttons">

                    <button
                        disabled={safePage === 1}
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

export default CancelledBooking;