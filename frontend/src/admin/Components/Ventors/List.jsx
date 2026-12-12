
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import Paper from "@mui/material/Paper";
import Box from "@mui/material/Box";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";

import {
  Avatar,
  InputAdornment,
  TablePagination,
  TextField,
} from "@mui/material";

import Card from "@mui/material/Card";
import CardActions from "@mui/material/CardActions";
import CardContent from "@mui/material/CardContent";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";

import MenuItem from "@mui/material/MenuItem";
import FormControl from "@mui/material/FormControl";
import Select from "@mui/material/Select";
import { styled } from "@mui/material/styles";
import Grid from "@mui/material/Grid";
import Chip from "@mui/material/Chip";
import Avathar from "@mui/material/Avatar";
import Stack from "@mui/material/Stack";
import VendorDetails from "./VendorDetails";
import SearchIcon from "@mui/icons-material/Search";

function VendorList() {

  const navigate = useNavigate();

  const [user, setUser] = useState([]);
  const [error, setError] = useState("");

  // search state
  const [search, setSearch] = useState("");

  // status value state
  const [status, setStatus] = useState("All");

  // category state
  const [category, setCategory] = useState("All");

  // city state
  const [city, setCity] = useState("All");

  // table state
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  // Dashboard card click function
  const handleCardClick = (selectedStatus) => {
    setStatus(selectedStatus);
    setPage(0);
  };

  const Item = styled(Paper)(({ theme }) => ({
    backgroundColor: "#fff",
    ...theme.typography.body2,
    padding: theme.spacing(1),
    textAlign: "center",
    color: (theme.vars ?? theme).palette.text.secondary,
    ...theme.applyStyles("dark", {
      backgroundColor: "#1A2027",
    }),
  }));

  const categories = [
    ...new Set(user.map((vendor) => vendor.category).filter(Boolean)),
  ].sort((first, second) => first.localeCompare(second));

  const cities = [
    ...new Set(user.map((vendor) => vendor.city).filter(Boolean)),
  ].sort((first, second) => first.localeCompare(second));

  // Vendor list is populated when connected to backend vendor endpoint
  useEffect(() => {
    setUser([]);
  }, []);

  // Search and filter logic
  const filteredUsers = user.filter((vendor) => {
    const searchTerm = search.trim().toLowerCase();

    const matchesSearch = [
      vendor.name,
      vendor.vendorId,
      vendor.contactPerson,
      vendor.email,
      vendor.phone,
    ].some((value) => value?.toLowerCase().includes(searchTerm));

    // Status filtering
    const matchesStatus =
      status === "All" ||
      vendor.status?.trim().toLowerCase() === status.toLowerCase();

    const matchesCategory =
      category === "All" || vendor.category === category;

    const matchesCity =
      city === "All" || vendor.city === city;

    return matchesSearch && matchesStatus && matchesCategory && matchesCity;
  });

  const visibleUsers = filteredUsers.slice(
    page * rowsPerPage,
    page * rowsPerPage + rowsPerPage,
  );

  // Dashboard counts
  const totalvendors = user.length;

  const Activevendors = user.filter(
    (item) => item.status?.trim().toLowerCase() === "active",
  ).length;

  const pendingApprovals = user.filter(
    (item) => item.status?.trim().toLowerCase() === "pending",
  ).length;

  const blockedvendors = user.filter(
    (item) => item.status?.trim().toLowerCase() === "blocked",
  ).length;

  return (
    <>
      <h1
        style={{
          color: "black",
          fontsize: "28px",
          fontweight: "bold",
          letterSpacing: "1px",
          textShadow: "2px 2px 4px rgba(0, 0, 0, 0.2)",
        }}
      >
        Vendor List
      </h1>

      <Box sx={{ flexGrow: 1 }}>
        <Grid container spacing={2}>

          {/* Total Vendors Card */}
          <Grid size={3}>
            <Card
              onClick={() => handleCardClick("All")}
              sx={{
                minWidth: 275,
                backgroundColor: "#e6e3e3",
                cursor: "pointer",
                outline: status === "All" ? "2px solid blue" : "none",
                "&:hover": {
                  boxShadow: 4,
                },
              }}
            >
              <CardContent>
                <Typography
                  gutterBottom
                  sx={{ color: "text.secondary", fontSize: 14 }}
                >
                  <h1>{totalvendors} Total Vendors</h1>
                </Typography>

                <Typography sx={{ color: "text.secondary", mb: 1.5 }}>
                  Across all Categories
                </Typography>

                <Typography variant="body2"></Typography>
              </CardContent>
            </Card>
          </Grid>

          {/* Active Vendors Card */}
          <Grid size={3}>
            <Card
              onClick={() => handleCardClick("Active")}
              sx={{
                minWidth: 275,
                backgroundColor: "#e6e3e3",
                cursor: "pointer",
                outline: status === "Active" ? "2px solid green" : "none",
                "&:hover": {
                  boxShadow: 4,
                },
              }}
            >
              <CardContent>
                <Typography
                  gutterBottom
                  sx={{ color: "text.secondary", fontSize: 14 }}
                >
                  <h1>{Activevendors} Active Vendors</h1>
                </Typography>

                <Typography sx={{ color: "text.secondary", mb: 1.5 }}>
                  Accepting Bookings
                </Typography>

                <Typography variant="body2"></Typography>
              </CardContent>
            </Card>
          </Grid>

          {/* Pending Approvals Card */}
          <Grid size={3}>
            <Card
              onClick={() => handleCardClick("Pending")}
              sx={{
                minWidth: 275,
                backgroundColor: "#e6e3e3",
                cursor: "pointer",
                outline: status === "Pending" ? "2px solid orange" : "none",
                "&:hover": {
                  boxShadow: 4,
                },
              }}
            >
              <CardContent>
                <Typography
                  gutterBottom
                  sx={{ color: "text.secondary", fontSize: 14 }}
                >
                  <h1>{pendingApprovals} Pending Approvals</h1>
                </Typography>

                <Typography sx={{ color: "text.secondary", mb: 1.5 }}>
                  Awaiting Review
                </Typography>

                <Typography variant="body2"></Typography>
              </CardContent>
            </Card>
          </Grid>

          {/* Blocked Vendors Card */}
          <Grid size={3}>
            <Card
              onClick={() => handleCardClick("Blocked")}
              sx={{
                minWidth: 275,
                backgroundColor: "#e6e3e3",
                cursor: "pointer",
                borderColor: "black",
                borderWidth: "2px",
                outline: status === "Blocked" ? "2px solid red" : "none",
                "&:hover": {
                  boxShadow: 4,
                },
              }}
            >
              <CardContent>
                <Typography
                  gutterBottom
                  sx={{ color: "text.secondary", fontSize: 14 }}
                >
                  <h1>{blockedvendors} Blocked Vendors</h1>
                </Typography>

                <Typography sx={{ color: "text.secondary", mb: 1.5 }}>
                  Restricted Access
                </Typography>

                <Typography variant="body2"></Typography>
              </CardContent>
            </Card>
          </Grid>

        </Grid>
      </Box>

      {/* Search and Filters */}
      <Box
        sx={{
          display: "flex",
          flexWrap: "wrap",
          alignItems: "center",
          gap: 1,
          p: 1.5,
          mb: 1,
          border: "1px solid",
          borderColor: "divider",
          borderRadius: 1,
          backgroundColor: "background.paper",
        }}
      >
        <TextField
          size="small"
          placeholder="Search by name, ID"
          value={search}
          sx={{ flex: "1 1 280px" }}
          onChange={(event) => {
            setSearch(event.target.value);
            setPage(0);
          }}
        />

        <FormControl size="small" sx={{ flex: "0 1 140px", minWidth: 120 }}>
          <Select
            id="status-filter"
            name="status"
            value={status}
            displayEmpty
            inputProps={{ "aria-label": "Filter by status" }}
            onChange={(event) => {
              setStatus(event.target.value);
              setPage(0);
            }}
          >
            <MenuItem value="All">All status</MenuItem>
            <MenuItem value="Active">Active</MenuItem>
            <MenuItem value="Pending">Pending</MenuItem>
            <MenuItem value="Blocked">Blocked</MenuItem>
          </Select>
        </FormControl>

        <FormControl size="small" sx={{ flex: "0 1 150px", minWidth: 130 }}>
          <Select
            id="category-filter"
            name="category"
            value={category}
            displayEmpty
            inputProps={{ "aria-label": "Filter by category" }}
            onChange={(event) => {
              setCategory(event.target.value);
              setPage(0);
            }}
          >
            <MenuItem value="All">All categories</MenuItem>

            {categories.map((vendorCategory) => (
              <MenuItem key={vendorCategory} value={vendorCategory}>
                {vendorCategory}
              </MenuItem>
            ))}
          </Select>
        </FormControl>

        <FormControl size="small" sx={{ flex: "0 1 130px", minWidth: 120 }}>
          <Select
            id="city-filter"
            name="city"
            value={city}
            displayEmpty
            inputProps={{ "aria-label": "Filter by city" }}
            onChange={(event) => {
              setCity(event.target.value);
              setPage(0);
            }}
          >
            <MenuItem value="All">All cities</MenuItem>

            {cities.map((vendorCity) => (
              <MenuItem key={vendorCity} value={vendorCity}>
                {vendorCity}
              </MenuItem>
            ))}
          </Select>
        </FormControl>
      </Box>

      {/* Vendor Table */}

       <Card
             
              sx={{
                minWidth: 275,
                backgroundColor:'lightgreen'
              }}
            >
              <CardContent>

                <TableContainer component={Paper}>
        <Table sx={{ minWidth: 650 }} aria-label="simple table">

          <TableHead>
            <TableRow>
              <TableCell align="center">VendorAccount</TableCell>
              <TableCell align="center">ContactDetails</TableCell>
              <TableCell align="center">Category</TableCell>
              <TableCell align="center">City</TableCell>
              <TableCell align="center">Status</TableCell>
              <TableCell align="center">Joining Date</TableCell>
              <TableCell align="center">Actions</TableCell>
            </TableRow>
          </TableHead>

          <TableBody>
            {visibleUsers.map((row) => (
              <TableRow
                key={row.vendorId}
                sx={{
                  "&:last-child td, &:last-child th": { border: 0 },
                  cursor: "pointer",
                }}
                onClick={() => {
                  navigate("/admin/vendor-details", {
                    state: { vendor: row },
                  });
                }}
              >

                {/* Vendor Account */}
                <TableCell>
                  <Stack direction="row" spacing={2} alignItems="center">
                    <Avatar
                      variant="rounded"
                      sx={{
                        width: 32,
                        height: 32,
                        color: "black",
                      }}
                    >
                      {row.name
                        ?.trim()
                        .split(/\s+/)
                        .map((word) => word[0])
                        .join("")
                        .slice(0, 2)}
                    </Avatar>

                    <Box>
                      <Typography>{row.name}</Typography>
                      <Typography>{row.vendorId}</Typography>
                    </Box>
                  </Stack>
                </TableCell>

                <TableCell align="center">
                  {row.contactPerson}
                </TableCell>

                <TableCell align="center">
                  {row.category}
                </TableCell>

                <TableCell align="center">
                  {row.city}
                </TableCell>

                {/* Vendor Status */}
                <TableCell align="center">
                  <Chip
                    label={row.status}
                    size="small"
                    sx={{
                      backgroundColor:
                        row.status === "Active"
                          ? "green"
                          : row.status === "Pending"
                            ? "orange"
                            : row.status === "Blocked"
                              ? "red"
                              : "gray",
                      color: "white",
                    }}
                  />
                </TableCell>

                <TableCell align="center">
                  {row.joinedDate}
                </TableCell>

                <TableCell align="center">
                  {row.initials}
                </TableCell>

              </TableRow>
            ))}
          </TableBody>

        </Table>

        {error && <p role="alert">{error}</p>}
      </TableContainer>

      {/* Pagination */}
      <TablePagination
        rowsPerPageOptions={[10, 20, 50]}
        component="div"
        count={filteredUsers.length}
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

export default VendorList;
