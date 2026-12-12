import React, { useEffect, useState } from "react";
import Grid from "@mui/material/Grid";
import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Typography from "@mui/material/Typography";
import Button from "@mui/material/Button";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";
import Paper from "@mui/material/Paper";
import TablePagination from "@mui/material/TablePagination";

import { ReportAnalysis } from "../../Api/Report";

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

function Report() {
  const [data, setData] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  const getReport = async () => {
    try {
      const report = await ReportAnalysis(
        "2026-11-01",
        "2026-11-26"
      );

      console.log(report.data);

      setData(
        Array.isArray(report.data)
          ? report.data
          : report.data.data
      );
    } catch (err) {
      console.log(err);
    }
  };

  // Fetch report data
  useEffect(() => {
    getReport();
  }, []);

  // Pagination
  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  return (
    <>
      {/* Heading */}
      <Box sx={{ width: "100%" }}>
        <Grid container spacing={2} alignItems="center">
          <Grid size={6}>
            <h1 style={{ backgroundColor: "lightgreen", width: "30%" }}>
              Reports & Analytics
            </h1>

            {/* <h3>Visual charts and downloadable reports on platform metrics</h3> */}
          </Grid>
        </Grid>
      </Box>

      {/* Bar Chart */}
      <Card sx={{ minWidth: 275, mt: 2, mb: 3, backgroundColor: "lightgreen" }}>
        <CardContent>
          <Typography variant="h6" sx={{ mb: 2 }}>
            Booking Analytics
          </Typography>

          <Box sx={{ width: "100%", height: 350 }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data}>
                <CartesianGrid strokeDasharray="3 3" />

                <XAxis dataKey="date" />

                <YAxis />

                <Tooltip />

                <Legend />

                <Bar
                  barSize={50}
                  dataKey="confirmed"
                  name="Confirmed"
                  stackId="a"
                  fill="#2ab321"
                  isAnimationActive={true}
                  animationBegin={0}
                  animationDuration={800}
                  animationEasing="ease-out"
                />

                <Bar
                  dataKey="pending"
                  name="Pending"
                  stackId="a"
                  fill="#e3da61"
                  isAnimationActive={true}
                  animationBegin={800}
                  animationDuration={800}
                  animationEasing="ease-out"
                />

                <Bar
                  dataKey="cancelled"
                  name="Cancelled"
                  stackId="a"
                  fill="#c52929"
                  isAnimationActive={true}
                  animationBegin={1600}
                  animationDuration={800}
                  animationEasing="ease-out"
                />
              </BarChart>
            </ResponsiveContainer>
          </Box>
        </CardContent>
      </Card>

      {/* Daily Data Heading */}
      <Box
        sx={{
          mb: 2,
          display: "flex",
          alignItems: "center",
          justifyContent: "center",
        }}
      >
        <Typography variant="h5" fontWeight="bold" sx={{ padding: "5" }}>
          Daily data
        </Typography>

        {/* <Typography variant="body2">
          Last 30 days. Booking statistics are displayed below.
        </Typography> */}
      </Box>

      {/* Table */}
      <Card sx={{ minWidth: 275, backgroundColor: "lightgreen" }}>
        <CardContent>
          <TableContainer component={Paper}>
            <Table sx={{ minWidth: 650 }}>
              <TableHead>
                <TableRow>
                  <TableCell align="center">Date</TableCell>

                  <TableCell align="center">Confirmed</TableCell>

                  <TableCell align="center">Pending</TableCell>

                  <TableCell align="center">Cancelled</TableCell>

                  <TableCell align="center">Total Booking</TableCell>
                </TableRow>
              </TableHead>

              <TableBody>
                {data
                  .slice(page * rowsPerPage, page * rowsPerPage + rowsPerPage)
                  .map((row) => (
                    <TableRow
                      key={row._id}
                      sx={{
                        "&:last-child td, &:last-child th": {
                          border: 0,
                        },
                      }}
                    >
                      <TableCell align="center">{row.date}</TableCell>

                      <TableCell align="center">{row.confirmed}</TableCell>

                      <TableCell align="center">{row.pending}</TableCell>

                      <TableCell align="center">{row.cancelled}</TableCell>

                      <TableCell align="center">{row.totalBooking}</TableCell>
                    </TableRow>
                  ))}
              </TableBody>
            </Table>
          </TableContainer>

          {/* Pagination */}
          <TablePagination
            rowsPerPageOptions={[10, 20, 50]}
            component="div"
            count={data.length}
            page={page}
            onPageChange={handleChangePage}
            rowsPerPage={rowsPerPage}
            onRowsPerPageChange={handleChangeRowsPerPage}
          />
        </CardContent>
      </Card>
    </>
  );
}

export default Report;

//need to implement home

