import { useEffect, useState } from "react";
import Box from "@mui/material/Box";
import Grid from "@mui/material/Grid";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";

import { ActiveEventApi } from "../../Api/Activeevents";

import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  Legend,
} from "recharts";

// Date Format
function getLocalDateString(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

// Calculate Days
function getDaysFromToday(dateString) {
  const today = new Date();
  today.setHours(0, 0, 0, 0);

  const date = new Date(`${dateString}T00:00:00`);

  return Math.round((date - today) / 86400000);
}

function ActiveEvent() {

  // States
  const [ongoingEvents, setOngoingEvents] = useState([]);
  const [scheduledEvents, setScheduledEvents] = useState([]);
  const [guest, setGuest] = useState([]);
  const [approvedEvents, setApprovedEvents] = useState([]);

  const [range, setRange] = useState(30);
  const [error, setError] = useState("");

  const ranges = [7, 30, 90];

  const weekDays = [
    "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"
  ];

  const ActiveEventAnalysis=async()=>{
    try{
        const activeEvent=await ActiveEventApi()

        console.log(activeEvent.data.data);

        const eventData=activeEvent.data.data
        setOngoingEvents(eventData.ongoingEvents || []);
      setScheduledEvents(eventData.scheduledEvents || []);
      setGuest(eventData.guest || []);
      setApprovedEvents(eventData.approvedEvents || []);
        
    }
    catch(err){
      console.log(err);
      
    }
  }

  // Fetch JSON Data
  useEffect(() => {
    // fetch("/Data/eventDashboardArrays.json")
    //   .then((res) => {
    //     if (!res.ok) {
    //       throw new Error("Unable to load event dashboard data");
    //     }

    //     return res.json();
    //   })
    //   .then((data) => {

    //     if (
    //       !Array.isArray(data.ongoingEvents) ||
    //       !Array.isArray(data.scheduledEvents) ||
    //       !Array.isArray(data.guest) ||
    //       !Array.isArray(data.approvedEvents)
    //     ) {
    //       throw new Error("Event dashboard data is incomplete");
    //     }

    //     setOngoingEvents(data.ongoingEvents);
    //     setScheduledEvents(data.scheduledEvents);
    //     setGuest(data.guest);
    //     setApprovedEvents(data.approvedEvents);

    //   })
    //   .catch((error) => setError(error.message));
          ActiveEventAnalysis()
  }, []);

  // Today's Date
  const today = getLocalDateString(new Date());

  // Upcoming Events
  const upcomingEvents = scheduledEvents.filter((item) => {
    const days = getDaysFromToday(item.eventDate);

    return days >= 0 && days < range;
  });

  // Starting In Seven Days
  const startingInSevenDays = scheduledEvents.filter((item) => {
    const days = getDaysFromToday(item.eventDate);

    return days >= 0 && days <= 7;
  }).length;

  // Pending Guests
  const pendingGuests = guest.filter(
    (item) => item.attendanceStatus === "Pending"
  ).length;

  // Active Events Trend Chart Data
  const trendBuckets = Array.from({ length: 14 }, (_, index) => {

    const bucketStart = Math.floor((index * range) / 14);
    const bucketEnd = Math.floor(((index + 1) * range) / 14);

    const count = upcomingEvents.filter((item) => {

      const days = getDaysFromToday(item.eventDate);

      return days >= bucketStart && days < bucketEnd;

    }).length;

    return {
      label: `+${bucketStart + 1}`,
      count: count
    };

  });

  // Active Events By City
  const cityCounts = [...ongoingEvents, ...upcomingEvents].reduce(
    (counts, item) => {

      counts[item.city] = (counts[item.city] || 0) + 1;

      return counts;

    },
    {}
  );

  const cities = Object.entries(cityCounts)
    .sort((a, b) => b[1] - a[1])
    .map(([city, count]) => ({
      city: city,
      count: count
    }));

  // Upcoming Events By Weekday
  const weekdayCounts = weekDays.map((day) => {

    const count = upcomingEvents.filter((item) => {

      const date = new Date(`${item.eventDate}T00:00:00`);

      const weekday = weekDays[(date.getDay() + 6) % 7];

      return weekday === day;

    }).length;

    return {
      day: day,
      count: count
    };

  });

  // Guest Confirmation Data
  const attendanceCounts = [
    {
      name: "Confirmed",
      count: guest.length - pendingGuests
    },
    {
      name: "Pending",
      count: pendingGuests
    },
    {
      name: "Approved events",
      count: approvedEvents.length
    }
  ];

  // Error Message
  if (error) {
    return (
      <Typography color="error" sx={{ p: 2 }}>
        {error}
      </Typography>
    );
  }

  // Loading Message
  if (!ongoingEvents.length && !scheduledEvents.length) {
    return (
      <Typography sx={{ p: 2 }}>
        Loading active events...
      </Typography>
    );
  }

  return (

    <Box sx={{ p: { xs: 1, sm: 2, md: 3 }, backgroundColor: "#f7f8fa" }}>

      {/* Page Heading */}
      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          flexWrap: "wrap",
          gap: 2,
          mb: 3,
        }}
      >

        <Typography variant="h5" fontWeight="bold">
          Active Events
        </Typography>

        {/* Date Range Buttons */}
        <Box sx={{ display: "flex", gap: 1 }}>

          {ranges.map((days) => (

            <Button
              key={days}
              variant={range === days }
              onClick={() => setRange(days)}
              sx={{
                borderRadius: 2,
                textTransform: "none",
                backgroundColor:'lightgreen'
              }}
            >
              {days} days
            </Button>

          ))}

        </Box>

      </Box>

      {/* Active Events Trend */}
      <Card sx={{ mb: 2, borderRadius: 3,
        backgroundColor:'beige'
       }}>
        <CardContent>

          <Box
            sx={{
              display: "flex",
              justifyContent: "space-between",
              alignItems: "center",
              flexWrap: "wrap",
              gap: 2,
            }}
          >

            <Typography variant="h6" fontWeight="bold">
              Active Events
            </Typography>

            <Typography
              sx={{
                backgroundColor: "#e8f5e9",
                color: "#2e7d32",
                borderRadius: 5,
                px: 2,
                py: 0.7,
                fontSize: 13
              }}
            >
              {ongoingEvents.length} ongoing right now
            </Typography>

          </Box>

          <Typography
            variant="h3"
            fontWeight="bold"
            sx={{ mt: 3 }}
          >
            {upcomingEvents.length}
          </Typography>

          <Typography color="text.secondary" sx={{ mb: 2 }}>
            Upcoming events in the next {range} days
          </Typography>

          {/* Trend Chart */}
          <Box sx={{ width: "100%", height: 220 }}>

            <ResponsiveContainer width="100%" height="100%">

              <BarChart
                data={trendBuckets}
                margin={{ top: 10, right: 15, left: 0, bottom: 5 }}
              >

                <CartesianGrid strokeDasharray="3 3" />

                <XAxis dataKey="label" />

                <YAxis allowDecimals={false} />

                <Tooltip />

                <Bar
                  dataKey="count"
                  name="Upcoming Events"
                  fill="#4caf50"
                  radius={[5, 5, 0, 0]}
                  barSize={25}
                  isAnimationActive={true}
                  animationDuration={800}
                />

              </BarChart>

            </ResponsiveContainer>

          </Box>

          <Typography
            fontSize={11}
            color="text.secondary"
            textAlign="right"
          >
            In {range} days
          </Typography>

        </CardContent>
      </Card>

      {/* Summary Cards */}
      <Grid container spacing={2} sx={{ mb: 2 }}>

        {/* Ongoing Events */}
        <Grid size={{ xs: 6, md: 3 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
            backgroundColor:'lightgreen'
           }}>
            <CardContent>

              <Typography color="text.secondary" fontSize={13}>
                Ongoing now
              </Typography>

              <Typography variant="h4" fontWeight="bold" sx={{ mt: 1 }}>
                {ongoingEvents.length}
              </Typography>

              <Typography fontSize={12} color="text.secondary">
                Happening today
              </Typography>

            </CardContent>
          </Card>
        </Grid>

        {/* Starting In Seven Days */}
        <Grid size={{ xs: 6, md: 3 }}>
          <Card sx={{ height: "100%", borderRadius: 3 ,
            backgroundColor:'lightgreen'
          }}>
            <CardContent>

              <Typography color="text.secondary" fontSize={13}>
                Starting in 7 days
              </Typography>

              <Typography variant="h4" fontWeight="bold" sx={{ mt: 1 }}>
                {startingInSevenDays}
              </Typography>

              <Typography fontSize={12} color="text.secondary">
                Scheduled this week
              </Typography>

            </CardContent>
          </Card>
        </Grid>

        {/* Guest Registrations */}
        <Grid size={{ xs: 6, md: 3 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
            backgroundColor:'lightgreen'
           }}>
            <CardContent>

              <Typography color="text.secondary" fontSize={13}>
                Guest registrations
              </Typography>

              <Typography variant="h4" fontWeight="bold" sx={{ mt: 1 }}>
                {guest.length}
              </Typography>

              <Typography fontSize={12} color="text.secondary">
                Across event bookings
              </Typography>

            </CardContent>
          </Card>
        </Grid>

        {/* Pending Guests */}
        <Grid size={{ xs: 6, md: 3 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
            backgroundColor:'lightgreen'
           }}>
            <CardContent>

              <Typography color="text.secondary" fontSize={13}>
                Pending guest confirmations
              </Typography>

              <Typography variant="h4" fontWeight="bold" sx={{ mt: 1 }}>
                {pendingGuests}
              </Typography>

              <Typography fontSize={12} color="text.secondary">
                Needs follow-up
              </Typography>

            </CardContent>
          </Card>
        </Grid>

      </Grid>

      {/* Detail Charts */}
      <Grid container spacing={2}>

        {/* Guest Confirmations */}
        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
          backgroundColor:'beige'
           }}>
            <CardContent>

              <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                Guest confirmations
              </Typography>

              <ResponsiveContainer width="100%" height={230}>

                <BarChart
                  data={attendanceCounts}
                  layout="vertical"
                  margin={{ top: 5, right: 15, left: 5, bottom: 5 }}
                >

                  <CartesianGrid strokeDasharray="3 3" />

                  <XAxis type="number" allowDecimals={false} />

                  <YAxis
                    type="category"
                    dataKey="name"
                    width={100}
                  />

                  <Tooltip />

                  <Bar
                    dataKey="count"
                    name="Guests / Events"
                    fill="#4caf50"
                    radius={[0, 5, 5, 0]}
                    barSize={20}
                    isAnimationActive={true}
                    animationDuration={800}
                  />

                </BarChart>

              </ResponsiveContainer>

            </CardContent>
          </Card>
        </Grid>

        {/* Active Events By City */}
        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
            backgroundColor:'beige'
           }}>
            <CardContent>

              <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                Active events by city
              </Typography>

              <ResponsiveContainer width="100%" height={230}>

                <BarChart
                  data={cities}
                  layout="vertical"
                  margin={{ top: 5, right: 15, left: 5, bottom: 5 }}
                >

                  <CartesianGrid strokeDasharray="3 3" />

                  <XAxis type="number" allowDecimals={false} />

                  <YAxis
                    type="category"
                    dataKey="city"
                    width={85}
                  />

                  <Tooltip />

                  <Bar
                    dataKey="count"
                    name="Events"
                    fill="#2196f3"
                    radius={[0, 5, 5, 0]}
                    barSize={20}
                    isAnimationActive={true}
                    animationDuration={800}
                  />

                </BarChart>

              </ResponsiveContainer>

            </CardContent>
          </Card>
        </Grid>

        {/* Upcoming Events By Weekday */}
        <Grid size={{ xs: 12, md: 4 }}>
          <Card sx={{ height: "100%", borderRadius: 3,
            backgroundColor:'beige'
          }}>
            <CardContent>

              <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                Upcoming events by weekday
              </Typography>

              <ResponsiveContainer width="100%" height={230}>

                <BarChart
                  data={weekdayCounts}
                  margin={{ top: 10, right: 10, left: 0, bottom: 5 }}
                >

                  <CartesianGrid strokeDasharray="3 3" />

                  <XAxis dataKey="day" />

                  <YAxis allowDecimals={false} />

                  <Tooltip />

                  <Bar
                    dataKey="count"
                    name="Upcoming Events"
                    fill="#2196f3"
                    radius={[5, 5, 0, 0]}
                    barSize={15}
                    isAnimationActive={true}
                    animationDuration={800}
                  />

                </BarChart>

              </ResponsiveContainer>

            </CardContent>
          </Card>
        </Grid>

      </Grid>
      
    </Box>
  );
}

export default ActiveEvent;
