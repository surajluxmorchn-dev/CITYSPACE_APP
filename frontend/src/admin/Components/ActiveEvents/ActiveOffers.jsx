import React, { useEffect, useState } from "react";
import Box from "@mui/material/Box";
import Paper from "@mui/material/Paper";
import Grid from "@mui/material/Grid";
import Card from "@mui/material/Card";
import CardActions from "@mui/material/CardActions";
import CardContent from "@mui/material/CardContent";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";
import { Margin } from "@mui/icons-material";
import { Avatar, Chip, Stack } from "@mui/material";
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  CartesianGrid,
} from "recharts";

function ActiveOffers() {
  const [range, setrange] = useState("30");
  const [offer, setoffer] = useState([]);
  const [summarydata, setSummarydata] = useState([]);
  const [offertype, setoffertype] = useState([]);
  const [discount, setdiscount] = useState([]);
  const [event, setevent] = useState([]);

  // Active Offer Count
  const activeOfferCount = offer.filter(
    (item) => item.status === "Active",
  ).length;

  // Expiring Offer Count
  const expiringOfferCount = offer.filter(
    (item) => item.status === "Expiring soon",
  ).length;

  // Total Redemptions
  const totalRedemptions = offer.reduce(
    (total, item) => total + item.redeemed,
    0,
  );

  // Filter Offers
  const filterOffer = offer.filter((offers) => {
    return offers.expiryDays <= Number(range);
  });

  // Active Offers Chart Data
  const activeChartData = [
    {
      name: "Active",
      count: offer.filter((item) => item.status === "Active").length,
    },
    {
      name: "Expiring Soon",
      count: offer.filter((item) => item.status === "Expiring soon").length,
    },
    {
      name: "Expired",
      count: offer.filter((item) => item.status === "Expired").length,
    },
  ];

  // Discount Level Chart Data
  const discountCounts = offer.reduce((acc, item) => {
    const level = item.discount;

    acc[level] = (acc[level] || 0) + 1;

    return acc;
  }, {});

  const discountChartData = Object.entries(discountCounts).map(
    ([level, count]) => ({
      name: level,
      count: count,
    }),
  );

  // Offers state initializes empty until connected to backend offers endpoint
  useEffect(() => {
    setoffer([]);
  }, []);

  return (
    <>
      <Box>
        <h1>Active Offers</h1>
      </Box>

      <Box sx={{ flexGrow: 1 }}>
        {/* External Grid */}
        <Grid container spacing={2}>
          {/* Left Side */}
          <Grid size={8}>
            <Box sx={{ width: "100%" }}>
              {/* Internal Grid */}
              <Grid
                container
                rowSpacing={1}
                columnSpacing={{ xs: 1, sm: 2, md: 3 }}
              >
                {/* Total Offers */}
                <Grid size={3}>
                  <Card
                    sx={{
                      minWidth: 275,
                      backgroundColor: "beige",
                    }}
                  >
                    <CardContent>
                      <h1>{offer.length}</h1>
                      <p>Total offers</p>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Total Redemptions */}
                <Grid size={3}>
                  <Card
                    sx={{
                      minWidth: 275,
                      backgroundColor: "beige",
                    }}
                  >
                    <CardContent>
                      <h1>{totalRedemptions.toLocaleString("en-IN")}</h1>
                      <p>Total redemptions</p>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Active Offers */}
                <Grid size={3}>
                  <Card
                    sx={{
                      minWidth: 275,
                      backgroundColor: "beige",
                    }}
                  >
                    <CardContent>
                      <h1>{activeOfferCount}</h1>
                      <p>Active offers</p>
                    </CardContent>
                  </Card>
                </Grid>

                {/* Expiring Offers */}
                <Grid size={3}>
                  <Card
                    sx={{
                      minWidth: 275,
                      backgroundColor: "beige",
                    }}
                  >
                    <CardContent>
                      <h1>{expiringOfferCount}</h1>
                      <p>Expiring soon</p>
                    </CardContent>
                  </Card>
                </Grid>

              
                  <h1 style={{ marginTop: "50px" }}>live Offers</h1>
                

                {/* Offers Table */}
                <TableContainer component={Paper}>
                  <Table
                    sx={{ minWidth: 650, mt: 5 }}
                    aria-label="simple table"
                  >
                    {/* Static Table Head */}
                    <TableHead>
                      <TableRow>
                        <TableCell align="left">Offer</TableCell>

                        <TableCell align="center">Type</TableCell>

                        <TableCell align="center">Discount</TableCell>

                        <TableCell align="center">Valid until</TableCell>

                        <TableCell align="center">Status</TableCell>

                        <TableCell align="center">Redeemed</TableCell>
                      </TableRow>
                    </TableHead>

                    {/* Dynamic Table Body */}
                    <TableBody>
                      {offer.map((row) => (
                        <TableRow
                          key={row.id}
                          sx={{
                            "&:last-child td, &:last-child th": {
                              border: 0,
                            },
                            cursor: "pointer",
                          }}
                        >
                          {/* Offer Name and Code */}
                          <TableCell align="center">
                            <Stack
                              direction="row"
                              spacing={2}
                              alignItems="center"
                            >
                              <Box>
                                <Typography>{row.name}</Typography>

                                <Typography
                                  sx={{
                                    border: "dashed",
                                    justifyContent: "center",
                                    alignItems: "center",
                                    width: "100px",
                                    backgroundColor: "lightgreen",
                                  }}
                                >
                                  {row.code}
                                </Typography>
                              </Box>
                            </Stack>
                          </TableCell>

                          {/* Offer Type */}
                          <TableCell align="center">{row.type}</TableCell>

                          {/* Discount */}
                          <TableCell align="center">{row.discount}</TableCell>

                          {/* Valid Until */}
                          <TableCell align="center">{row.validUntil}</TableCell>

                          {/* Offer Status */}
                          <TableCell align="center">
                            <Chip
                              label={row.status}
                              size="small"
                              sx={{
                                backgroundColor:
                                  row.status === "Active"
                                    ? "green"
                                    : row.status === "Expiring soon"
                                      ? "red"
                                      : "gray",
                                color: "white",
                              }}
                            />
                          </TableCell>

                          {/* Redeemed */}
                          <TableCell align="center">{row.redeemed}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              </Grid>
            </Box>
          </Grid>

          {/* Right Side Charts */}
          <Grid size={4}>
            {/* Active Offers Chart */}

            <Card
              sx={{
                minWidth: 275,
                mb: 2,
                backgroundColor: "lightgray",
              }}
            >
              <CardContent>
                <Typography variant="h6">Active offers</Typography>

                <ResponsiveContainer width="100%" height={250}>
                  <BarChart data={activeChartData}>
                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis dataKey="name" />

                    <YAxis allowDecimals={false} />

                    <Tooltip />

                    <Legend />

                    <Bar
                      dataKey="count"
                      name="Offers"
                      fill="#4caf50"
                      barSize={25}
                      isAnimationActive={true}
                      animationBegin={0}
                      animationDuration={800}
                      animationEasing="ease-out"
                    />
                  </BarChart>
                </ResponsiveContainer>
              </CardContent>
            </Card>

            {/* Offers by Discount Level Chart */}
            <Card
              sx={{
                minWidth: 275,
                backgroundColor: "lightgreen",
              }}
            >
              <CardContent>
                <Typography variant="h6">Offers by discount level</Typography>

                <ResponsiveContainer width="100%" height={250}>
                  <BarChart data={discountChartData}>
                    <CartesianGrid strokeDasharray="3 3" />

                    <XAxis dataKey="name" />

                    <YAxis allowDecimals={false} />

                    <Tooltip />

                    <Legend />

                    <Bar
                      dataKey="count"
                      name="Offers"
                      fill="#2196f3"
                      barSize={25}
                      isAnimationActive={true}
                      animationBegin={800}
                      animationDuration={800}
                      animationEasing="ease-out"
                    />
                  </BarChart>
                </ResponsiveContainer>
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      </Box>
    </>
  );
}

export default ActiveOffers;
