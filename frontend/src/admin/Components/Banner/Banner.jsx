
// import React, { useEffect, useState } from "react";

// import {
//   Box,
//   Card,
//   CardContent,
//   Typography,
//   Button,
//   TextField,
//   Select,
//   MenuItem,
//   FormControl,
//   Stack,
//   Chip,
//   Table,
//   TableBody,
//   TableCell,
//   TableContainer,
//   TableHead,
//   TableRow,
//   CircularProgress,
// } from "@mui/material";

// import bannersData from "../../Data/bannerData.json";

// import { getBanners } from "../../Api/banner";



// function Banners() {
//   // States
//   const [banners, setBanners] = useState([]);
//   const [loading, setLoading] = useState(false);
//   const [error, setError] = useState("");

//   const [search, setSearch] = useState("");
//   const [status, setStatus] = useState("All statuses");
//   const [channel, setChannel] = useState("All channels");
//   const [placement, setPlacement] = useState("All placements");

//   // GET: Fetch banners
//  useEffect(() => {
//   const fetchBanners = async () => {
//     try {
//       setLoading(true);
//       setError("");

//       const response = await getBanners();
//       const data = response.data;

//       setBanners(
//         Array.isArray(data) ? data : data.banners || []
//       );
//     } catch (error) {
//       setError(error.message);
//     } finally {
//       setLoading(false);
//     }
//   };

//     fetchBanners();
//   }, []);

//   // Search and filters
//   const filteredBanners = banners.filter((item) => {
//     const searchText = search.toLowerCase();

//     const searchMatch =
//       item.name?.toLowerCase().includes(searchText) ||
//       String(item.id ?? "")
//         .toLowerCase()
//         .includes(searchText);

//     const statusMatch =
//       status === "All statuses" ||
//       item.status === status;

//     const channelMatch =
//       channel === "All channels" ||
//       item.channel === channel;

//     const placementMatch =
//       placement === "All placements" ||
//       item.placement === placement;

//     return (
//       searchMatch &&
//       statusMatch &&
//       channelMatch &&
//       placementMatch
//     );
//   });

//   // Dashboard counts
//   const totalBanners = banners.length;

//   const activeBanners = banners.filter(
//     (item) => item.status === "Active"
//   ).length;

//   const scheduledBanners = banners.filter(
//     (item) => item.status === "Scheduled"
//   ).length;

//   const draftExpiredBanners = banners.filter(
//     (item) =>
//       item.status === "Draft" ||
//       item.status === "Expired"
//   ).length;

//   return (
//     <Box sx={{ p: 2, backgroundColor: "#fff" }}>
//       {/* Page Header */}
//       <Stack
//         direction={{ xs: "column", md: "row" }}
//         justifyContent="space-between"
//         alignItems={{ xs: "flex-start", md: "center" }}
//         spacing={2}
//         mb={3}
//       >
//         <Box >
//           <Typography variant="h4" fontWeight="bold">
//             Banners
//           </Typography>

//           {/* <Typography
//             variant="body2"
//             color="text.secondary"
//           >
//             Manage promotional banners and carousel placements
//             across your app and website.
//           </Typography> */}
//         </Box>

//         <Button
//           variant="contained"
//           sx={{
//             backgroundColor: "#075b49",
//             textTransform: "none",
//           }}
//         >
//           + Create banner
//         </Button>
//       </Stack>

//       {/* Dashboard Cards */}
//       <Box
//         sx={{
//           display: "grid",
//           gridTemplateColumns: {
//             xs: "1fr",
//             sm: "repeat(2, 1fr)",
//             lg: "repeat(4, 1fr)",
//             mt:'16px'
//           },
//           gap: 2,
//           mb: 3,
//         }}
//       >
//         {[
//           ["Total banners", totalBanners],
//           ["Active", activeBanners],
//           ["Scheduled", scheduledBanners],
//           ["Drafts & expired", draftExpiredBanners],
//         ].map(([title, count]) => (
//           <Card variant="outlined" key={title}>
//             <CardContent>
//               <Typography
//                 variant="body2"
//                 color="text.secondary"
//               >
//                 {title}
//               </Typography>

//               <Typography variant="h4" fontWeight="bold">
//                 {count}
//               </Typography>
//             </CardContent>
//           </Card>
//         ))}
//       </Box>

//       {/* All Banners */}
//       <Card variant="outlined">
//         <Box sx={{ p: 2 }}>
//           <Typography variant="h6" fontWeight="bold">
//             All banners ({totalBanners})
//           </Typography>

//           {/* Search and Filters */}
//           <Stack
//             direction={{ xs: "column", md: "row" }}
//             spacing={1}
//             mt={2}
//           >
//             <TextField
//               size="small"
//               placeholder="Search by banner name or ID"
//               value={search}
//               onChange={(e) => setSearch(e.target.value)}
//               sx={{ flex: 1 }}
//             />

//             <FormControl size="small" sx={{ minWidth: 140 }}>
//               <Select
//                 value={status}
//                 onChange={(e) => setStatus(e.target.value)}
//               >
//                 <MenuItem value="All statuses">
//                   All statuses
//                 </MenuItem>
//                 <MenuItem value="Active">Active</MenuItem>
//                 <MenuItem value="Scheduled">
//                   Scheduled
//                 </MenuItem>
//                 <MenuItem value="Draft">Draft</MenuItem>
//                 <MenuItem value="Expired">Expired</MenuItem>
//               </Select>
//             </FormControl>

//             <FormControl size="small" sx={{ minWidth: 140 }}>
//               <Select
//                 value={channel}
//                 onChange={(e) => setChannel(e.target.value)}
//               >
//                 <MenuItem value="All channels">
//                   All channels
//                 </MenuItem>
//                 <MenuItem value="App">App</MenuItem>
//                 <MenuItem value="Web">Web</MenuItem>
//                 <MenuItem value="App & Web">
//                   App & Web
//                 </MenuItem>
//               </Select>
//             </FormControl>

//             <FormControl size="small" sx={{ minWidth: 150 }}>
//               <Select
//                 value={placement}
//                 onChange={(e) => setPlacement(e.target.value)}
//               >
//                 <MenuItem value="All placements">
//                   All placements
//                 </MenuItem>
//                 <MenuItem value="Home hero">
//                   Home hero
//                 </MenuItem>
//                 <MenuItem value="Dining category">
//                   Dining category
//                 </MenuItem>
//                 <MenuItem value="Events spotlight">
//                   Events spotlight
//                 </MenuItem>
//               </Select>
//             </FormControl>

//             <Button
//               variant="outlined"
//               sx={{ textTransform: "none" }}
//             >
//               Export
//             </Button>
//           </Stack>
//         </Box>

//         {/* Loading */}
//         {loading && (
//           <Box
//             sx={{
//               display: "flex",
//               justifyContent: "center",
//               p: 4,
//             }}
//           >
//             <CircularProgress />
//           </Box>
//         )}

//         {/* Error */}
//         {error && (
//           <Typography color="error" sx={{ p: 2 }}>
//             {error}
//           </Typography>
//         )}

//         {/* Banner Table */}
//         {!loading && !error && (
//           <TableContainer>
//             <Table>
//               <TableHead>
//                 <TableRow sx={{ backgroundColor: "#f5f7f6" }}>
//                   <TableCell>Order</TableCell>
//                   <TableCell>Banner</TableCell>
//                   <TableCell>Placement / Channel</TableCell>
//                   <TableCell>Schedule</TableCell>
//                   <TableCell>Status</TableCell>
//                   <TableCell>Actions</TableCell>
//                 </TableRow>
//               </TableHead>

//               <TableBody>
//                 {filteredBanners.map((item, index) => (
//                   <TableRow key={item.id} hover>
//                     <TableCell>
//                       {item.order ?? index + 1}
//                     </TableCell>

//                     <TableCell>
//                       <Stack
//                         direction="row"
//                         spacing={1}
//                         alignItems="center"
//                       >
//                         {item.image && (
//                           <Box
//                             component="img"
//                             src={item.image}
//                             alt={item.name}
//                             sx={{
//                               width: 70,
//                               height: 40,
//                               objectFit: "cover",
//                               borderRadius: 1,
//                             }}
//                           />
//                         )}

//                         <Box>
//                           <Typography
//                             variant="body2"
//                             fontWeight="medium"
//                           >
//                             {item.name}
//                           </Typography>

//                           <Typography
//                             variant="caption"
//                             color="text.secondary"
//                           >
//                             {item.id}
//                           </Typography>
//                         </Box>
//                       </Stack>
//                     </TableCell>

//                     <TableCell>
//                       <Typography variant="body2">
//                         {item.placement || "-"}
//                       </Typography>

//                       <Typography
//                         variant="caption"
//                         color="text.secondary"
//                       >
//                         {item.channel || "-"}
//                       </Typography>
//                     </TableCell>

//                     <TableCell>
//                       <Typography variant="body2">
//                         {item.startDate || "Not scheduled"}
//                       </Typography>

//                       <Typography
//                         variant="caption"
//                         color="text.secondary"
//                       >
//                         {item.endDate || "-"}
//                       </Typography>
//                     </TableCell>

//                     <TableCell>
//                       <Chip
//                         label={item.status}
//                         size="small"
//                         sx={{
//                           backgroundColor:
//                             item.status === "Active"
//                               ? "#e0f2e9"
//                               : item.status === "Scheduled"
//                               ? "#e3f2fd"
//                               : item.status === "Draft"
//                               ? "#fff3e0"
//                               : "#eeeeee",
//                         }}
//                       />
//                     </TableCell>

//                     <TableCell>
//                       <Stack direction="row" spacing={1}>
//                         <Button size="small">
//                           View
//                         </Button>

//                         <Button size="small">
//                           Edit
//                         </Button>
//                       </Stack>
//                     </TableCell>
//                   </TableRow>
//                 ))}

//                 {filteredBanners.length === 0 && (
//                   <TableRow>
//                     <TableCell colSpan={6} align="center">
//                       No banners found
//                     </TableCell>
//                   </TableRow>
//                 )}
//               </TableBody>
//             </Table>
//           </TableContainer>
//         )}
//       </Card>

//       {/* Carousel Placements */}
//       <Box mt={3}>
//         <Typography variant="h6" fontWeight="bold">
//           Carousels & placements
//         </Typography>

//         {/* <Typography
//           variant="body2"
//           color="text.secondary"
//           mb={2}
//         >
//           Review slide order and control where your banners appear.
//         </Typography> */}

//         <Card variant="outlined">
//           <CardContent>
//             <Typography fontWeight="medium">
//               Home hero
//             </Typography>

//             <Typography
//               variant="body2"
//               color="text.secondary"
//             >
//               App & Web · 3 slides
//             </Typography>

//             <Box
//               sx={{
//                 display: "grid",
//                 gridTemplateColumns: {
//                   xs: "1fr",
//                   sm: "repeat(3, 1fr)",
//                 },
//                 gap: 2,
//                 mt: 2,
//               }}
//             >
//               {filteredBanners
//                 .filter((item) => item.placement === "Home hero")
//                 .slice(0, 3)
//                 .map((item) => (
//                   <Box key={item.id}>
//                     {item.image && (
//                       <Box
//                         component="img"
//                         src={item.image}
//                         alt={item.name}
//                         sx={{
//                           width: "100%",
//                           height: 120,
//                           objectFit: "cover",
//                           borderRadius: 1,
//                         }}
//                       />
//                     )}

//                     <Typography
//                       variant="body2"
//                       fontWeight="medium"
//                       mt={1}
//                     >
//                       {item.name}
//                     </Typography>

//                     <Chip
//                       label={item.status}
//                       size="small"
//                     />
//                   </Box>
//                 ))}
//             </Box>
//           </CardContent>
//         </Card>
//       </Box>
//     </Box>
//   );
// }

// export default Banners;


import React, { useEffect, useState } from "react";
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  TextField,
  Select,
  MenuItem,
  FormControl,
  Stack,
  Chip,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Alert,
  Snackbar,
  Divider,
} from "@mui/material";

import {
  getBanners,
  getBannerById,
  createBanner,
  updateBanner,
  exportBannerCSV,
} from "../../Api/banner";

// ================= INITIAL FORM =================

const initialForm = {
  name: "",
  image: "",
  channel: "App",
  placement: "Home hero",
  startDate: "",
  endDate: "",
  order: 1,
  status: "Draft",
};

const statusOptions = [
  "Active",
  "Scheduled",
  "Draft",
  "Expired",
];

const channelOptions = [
  "App",
  "Web",
  "App & Web",
];

const placementOptions = [
  "Home hero",
  "Dining category",
  "Events spotlight",
];

// ================= HELPER FUNCTIONS =================

const normalize = (value) =>
  String(value ?? "").trim().toLowerCase();

const getErrorMessage = (error) =>
  error.response?.data?.message ||
  (error.code === "ERR_NETWORK"
    ? "Cannot connect to backend server."
    : error.message) ||
  "Something went wrong.";

const getStatusColor = (status) => {
  switch (normalize(status)) {
    case "active":
      return "#e0f2e9";

    case "scheduled":
      return "#e3f2fd";

    case "draft":
      return "#fff3e0";

    case "expired":
      return "#eeeeee";

    default:
      return "#eeeeee";
  }
};

const matchOption = (value, options, fallback) =>
  options.find(
    (option) => normalize(option) === normalize(value)
  ) || value || fallback;

// ================= MAIN COMPONENT =================

function Banners() {
  // ================= BANNER STATES =================

  const [banners, setBanners] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [refreshKey, setRefreshKey] = useState(0);

  // ================= FILTER STATES =================

  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("All statuses");
  const [channel, setChannel] = useState("All channels");
  const [placement, setPlacement] = useState("All placements");

  // ================= FORM STATES =================

  const [formOpen, setFormOpen] = useState(false);
  const [mode, setMode] = useState("create");

  const [id, setId] = useState(null);

  const [form, setForm] = useState({
    ...initialForm,
  });

  const [formLoading, setFormLoading] = useState(false);
  const [formReady, setFormReady] = useState(false);
  const [formError, setFormError] = useState("");
  const [validationErrors, setValidationErrors] = useState({});

  const [saving, setSaving] = useState(false);

  // ================= NOTIFICATION STATES =================

  const [successMessage, setSuccessMessage] = useState("");
  const [snackbarOpen, setSnackbarOpen] = useState(false);

  const [exporting, setExporting] = useState(false);

  // ================= GET ALL BANNERS API =================

  useEffect(() => {
    let cancelled = false;

    const fetchBanners = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await getBanners();

        const data = response.data;

        const result =
          data?.banners ??
          data?.data ??
          data?.content ??
          data;

        const bannerList =
          result?.content ??
          result?.banners ??
          result;

        if (!Array.isArray(bannerList)) {
          throw new Error("Invalid banner list response.");
        }

        if (!cancelled) {
          setBanners(bannerList);
        }

        console.log("All banners:", bannerList);

      } catch (error) {
        if (!cancelled) {
          setError(getErrorMessage(error));
        }

      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    fetchBanners();

    return () => {
      cancelled = true;
    };

  }, [refreshKey]);

  // ================= GET BANNER BY ID API =================

  useEffect(() => {
    if (!formOpen || id == null || mode === "create") {
      return;
    }

    let cancelled = false;

    const fetchBannerById = async () => {
      try {
        setFormLoading(true);
        setFormReady(false);
        setFormError("");

        const response = await getBannerById(id);

        const data =
          response.data?.banner ??
          response.data?.data ??
          response.data;

        if (!data || Array.isArray(data) || data.id == null) {
          throw new Error("Banner details not found.");
        }

        if (!cancelled) {
          setForm({
            name: data.name ?? "",
            image: data.image ?? "",

            channel: matchOption(
              data.channel,
              channelOptions,
              "App"
            ),

            placement: matchOption(
              data.placement,
              placementOptions,
              "Home hero"
            ),

            startDate: String(
              data.startDate ?? ""
            ).slice(0, 10),

            endDate: String(
              data.endDate ?? ""
            ).slice(0, 10),

            order: data.order ?? 1,

            status: matchOption(
              data.status,
              statusOptions,
              "Draft"
            ),
          });

          setFormReady(true);
        }

        console.log("Selected Banner ID:", id);
        console.log("Banner details:", data);

      } catch (error) {
        if (!cancelled) {
          setFormError(getErrorMessage(error));
          setFormReady(false);
        }

      } finally {
        if (!cancelled) {
          setFormLoading(false);
        }
      }
    };

    fetchBannerById();

    return () => {
      cancelled = true;
    };

  }, [id, mode, formOpen]);

  // ================= RESET FILTERS =================

  const handleResetFilters = () => {
    setSearch("");
    setStatus("All statuses");
    setChannel("All channels");
    setPlacement("All placements");
  };

  // ================= CREATE BANNER =================

  const handleCreate = () => {
    setId(null);
    setMode("create");

    setForm({
      ...initialForm,
    });

    setFormError("");
    setValidationErrors({});
    setFormLoading(false);
    setFormReady(true);

    setFormOpen(true);
  };

  // ================= EDIT BANNER =================

  const handleEdit = (bannerId) => {
    if (bannerId == null) return;

    setId(bannerId);
    setMode("edit");

    setForm({
      ...initialForm,
    });

    setFormError("");
    setValidationErrors({});
    setFormLoading(true);
    setFormReady(false);

    setFormOpen(true);
  };

  // ================= VIEW BANNER =================

  const handleView = (bannerId) => {
    if (bannerId == null) return;

    setId(bannerId);
    setMode("view");

    setForm({
      ...initialForm,
    });

    setFormError("");
    setValidationErrors({});
    setFormLoading(true);
    setFormReady(false);

    setFormOpen(true);
  };

  // ================= CLOSE FORM =================

  const handleClose = () => {
    if (saving) return;

    setFormOpen(false);
    setId(null);
    setMode("create");

    setForm({
      ...initialForm,
    });

    setFormError("");
    setValidationErrors({});
    setFormLoading(false);
    setFormReady(false);
  };

  // ================= INPUT CHANGE =================

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));

    setValidationErrors((previous) => ({
      ...previous,
      [name]: "",
    }));

    setFormError("");
  };

  // ================= FORM VALIDATION =================

  const validateForm = () => {
    const errors = {};

    // Banner Name Validation

    if (!form.name.trim()) {
      errors.name = "Banner name is required.";
    } else if (form.name.trim().length < 3) {
      errors.name =
        "Banner name must contain at least 3 characters.";
    } else if (form.name.trim().length > 255) {
      errors.name =
        "Banner name cannot exceed 255 characters.";
    }

    // Image Validation

    if (!form.image.trim()) {
      errors.image = "Banner image URL or path is required.";
    }

    // Channel Validation

    if (!form.channel) {
      errors.channel = "Please select a channel.";
    }

    // Placement Validation

    if (!form.placement) {
      errors.placement = "Please select a placement.";
    }

    // Status Validation

    if (!form.status) {
      errors.status = "Please select a status.";
    }

    // Display Order Validation

    if (
      form.order === "" ||
      !Number.isInteger(Number(form.order)) ||
      Number(form.order) < 1
    ) {
      errors.order =
        "Display order must be a positive integer.";
    }

    // Scheduled Banner Validation

    if (normalize(form.status) === "scheduled") {
      if (!form.startDate) {
        errors.startDate = "Start date is required.";
      }

      if (!form.endDate) {
        errors.endDate = "End date is required.";
      }
    }

    // Date Pair Validation

    if (form.startDate && !form.endDate) {
      errors.endDate = "Please select an end date.";
    }

    if (form.endDate && !form.startDate) {
      errors.startDate = "Please select a start date.";
    }

    // Date Range Validation

    if (
      form.startDate &&
      form.endDate &&
      form.endDate < form.startDate
    ) {
      errors.endDate =
        "End date cannot be before the start date.";
    }

    // Current Date Validation

    const now = new Date();

    const today =
      `${now.getFullYear()}-` +
      `${String(now.getMonth() + 1).padStart(2, "0")}-` +
      `${String(now.getDate()).padStart(2, "0")}`;

    if (
      mode === "create" &&
      form.startDate &&
      form.startDate < today
    ) {
      errors.startDate =
        "Start date cannot be in the past.";
    }

    // Active and Scheduled Status Validation

    if (
      form.endDate &&
      form.endDate < today &&
      ["active", "scheduled"].includes(
        normalize(form.status)
      )
    ) {
      errors.endDate =
        "An expired banner cannot be Active or Scheduled.";
    }

    if (
      normalize(form.status) === "active" &&
      form.startDate &&
      form.startDate > today
    ) {
      errors.status =
        "A future banner must not be marked Active.";
    }

    if (
      normalize(form.status) === "scheduled" &&
      form.startDate &&
      form.startDate <= today
    ) {
      errors.startDate =
        "A scheduled banner must have a future start date.";
    }

    setValidationErrors(errors);

    return Object.keys(errors).length === 0;
  };

  // ================= CREATE AND UPDATE API =================

  const handleSave = async (event) => {
    event.preventDefault();

    if (
      saving ||
      formLoading ||
      !formReady ||
      mode === "view"
    ) {
      return;
    }

    if (!validateForm()) {
      return;
    }

    if (mode === "edit" && id == null) {
      setFormError("Invalid banner ID.");
      return;
    }

    try {
      setSaving(true);
      setFormError("");

      // Request Body

      const payload = {
        name: form.name.trim(),
        image: form.image.trim(),
        channel: form.channel,
        placement: form.placement,
        startDate: form.startDate || null,
        endDate: form.endDate || null,
        order: Number(form.order),
        status: form.status,
      };

      // CREATE BANNER

      if (mode === "create") {
        const response = await createBanner(payload);

        console.log("Created Banner:", response.data);

        setSuccessMessage(
          "Banner created successfully."
        );

      // UPDATE BANNER

      } else if (mode === "edit") {
        const response = await updateBanner(
          id,
          payload
        );

        console.log("Updated Banner:", response.data);

        setSuccessMessage(
          "Banner updated successfully."
        );
      }

      // Close the dialog

      setFormOpen(false);
      setId(null);

      setForm({
        ...initialForm,
      });

      setFormReady(false);
      setValidationErrors({});

      // Reset filters so the saved banner is visible

      handleResetFilters();

      // Show success notification

      setSnackbarOpen(true);

      // Refresh the current page data

      setRefreshKey((previous) => previous + 1);

    } catch (error) {
      setFormError(getErrorMessage(error));

    } finally {
      setSaving(false);
    }
  };

  // ================= EXPORT CSV =================

  const handleExport = async () => {
    try {
      setExporting(true);
      setError("");

      const response = await exportBannerCSV();

      const blob = new Blob(
        [response.data],
        { type: "text/csv;charset=utf-8;" }
      );

      const url = window.URL.createObjectURL(blob);

      const link = document.createElement("a");

      link.href = url;
      link.download = "banners.csv";

      document.body.appendChild(link);

      link.click();
      link.remove();

      setTimeout(() => {
        window.URL.revokeObjectURL(url);
      }, 1000);

    } catch (error) {
      setError(getErrorMessage(error));

    } finally {
      setExporting(false);
    }
  };

  // ================= SEARCH AND FILTER =================

  const filteredBanners = banners.filter((item) => {
    const searchText = normalize(search);

    const searchMatch =
      normalize(item.name).includes(searchText) ||
      normalize(item.id).includes(searchText);

    const statusMatch =
      status === "All statuses" ||
      normalize(item.status) === normalize(status);

    const channelMatch =
      channel === "All channels" ||
      normalize(item.channel) === normalize(channel);

    const placementMatch =
      placement === "All placements" ||
      normalize(item.placement) === normalize(placement);

    return (
      searchMatch &&
      statusMatch &&
      channelMatch &&
      placementMatch
    );
  });

  // ================= DASHBOARD COUNTS =================

  const totalBanners = banners.length;

  const activeBanners = banners.filter(
    (item) => normalize(item.status) === "active"
  ).length;

  const scheduledBanners = banners.filter(
    (item) => normalize(item.status) === "scheduled"
  ).length;

  const draftExpiredBanners = banners.filter(
    (item) =>
      normalize(item.status) === "draft" ||
      normalize(item.status) === "expired"
  ).length;

  // ================= CAROUSEL BANNERS =================

  const carouselBanners = banners
    .filter(
      (item) =>
        normalize(item.placement) === "home hero"
    )
    .sort(
      (a, b) =>
        Number(a.order ?? 0) -
        Number(b.order ?? 0)
    )
    .slice(0, 3);

  const isReadOnly = mode === "view";

  const fieldsDisabled =
    isReadOnly ||
    saving ||
    formLoading ||
    !formReady;

  // ================= USER INTERFACE =================

  return (
    <Box
      sx={{
        p: 2,
        backgroundColor: "#fff",
      }}
    >

      {/* ================= PAGE HEADER ================= */}

      <Stack
        direction={{ xs: "column", md: "row" }}
        spacing={2}
        mb={3}
        sx={{
          justifyContent: "space-between",
          alignItems: {
            xs: "flex-start",
            md: "center",
          },
        }}
      >
        <Typography
          variant="h4"
          fontWeight="bold"
        >
          Banners
        </Typography>

        <Button
          variant="contained"
          onClick={handleCreate}
          sx={{
            backgroundColor: "#075b49",
            textTransform: "none",
            "&:hover": {
              backgroundColor: "#064b3d",
            },
          }}
        >
          + Create banner
        </Button>
      </Stack>

      {/* ================= DASHBOARD CARDS ================= */}

      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: {
            xs: "1fr",
            sm: "repeat(2, 1fr)",
            lg: "repeat(4, 1fr)",
          },
          gap: 2,
          mb: 3,
        }}
      >
        {[
          ["Total banners", totalBanners],
          ["Active", activeBanners],
          ["Scheduled", scheduledBanners],
          ["Drafts & expired", draftExpiredBanners],
        ].map(([title, count]) => (

          <Card
            variant="outlined"
            key={title}
          >
            <CardContent>

              <Typography
                variant="body2"
                color="text.secondary"
              >
                {title}
              </Typography>

              <Typography
                variant="h4"
                fontWeight="bold"
              >
                {count}
              </Typography>

            </CardContent>
          </Card>
        ))}
      </Box>

      {/* ================= ALL BANNERS ================= */}

      <Card variant="outlined">

        <Box sx={{ p: 2 }}>

          <Typography
            variant="h6"
            fontWeight="bold"
          >
            All banners ({totalBanners})
          </Typography>

          {/* ================= SEARCH FILTER ================= */}

          <Stack
            direction={{ xs: "column", md: "row" }}
            spacing={1}
            mt={2}
          >

            <TextField
              size="small"
              placeholder="Search by banner name or ID"
              value={search}
              onChange={(event) =>
                setSearch(event.target.value)
              }
              sx={{ flex: 1 }}
            />

            {/* Status Filter */}

            <FormControl
              size="small"
              sx={{ minWidth: 140 }}
            >
              <Select
                value={status}
                onChange={(event) =>
                  setStatus(event.target.value)
                }
              >
                <MenuItem value="All statuses">
                  All statuses
                </MenuItem>

                {statusOptions.map((item) => (
                  <MenuItem
                    key={item}
                    value={item}
                  >
                    {item}
                  </MenuItem>
                ))}

              </Select>
            </FormControl>

            {/* Channel Filter */}

            <FormControl
              size="small"
              sx={{ minWidth: 140 }}
            >
              <Select
                value={channel}
                onChange={(event) =>
                  setChannel(event.target.value)
                }
              >
                <MenuItem value="All channels">
                  All channels
                </MenuItem>

                {channelOptions.map((item) => (
                  <MenuItem
                    key={item}
                    value={item}
                  >
                    {item}
                  </MenuItem>
                ))}

              </Select>
            </FormControl>

            {/* Placement Filter */}

            <FormControl
              size="small"
              sx={{ minWidth: 150 }}
            >
              <Select
                value={placement}
                onChange={(event) =>
                  setPlacement(event.target.value)
                }
              >
                <MenuItem value="All placements">
                  All placements
                </MenuItem>

                {placementOptions.map((item) => (
                  <MenuItem
                    key={item}
                    value={item}
                  >
                    {item}
                  </MenuItem>
                ))}

              </Select>
            </FormControl>

            {/* Reset Filter */}

            <Button
              variant="outlined"
              onClick={handleResetFilters}
              sx={{
                textTransform: "none",
              }}
            >
              Reset
            </Button>

            {/* Export Button */}

            <Button
              variant="outlined"
              onClick={handleExport}
              disabled={exporting}
              sx={{
                textTransform: "none",
                color: "#075b49",
                borderColor: "#075b49",
              }}
            >
              {exporting ? "Exporting..." : "Export"}
            </Button>

          </Stack>
        </Box>

        {/* ================= LOADING ================= */}

        {loading && (
          <Box
            sx={{
              display: "flex",
              justifyContent: "center",
              alignItems: "center",
              p: 4,
            }}
          >
            <CircularProgress
              sx={{ color: "#075b49" }}
            />
          </Box>
        )}

        {/* ================= ERROR MESSAGE ================= */}

        {error && (
          <Alert
            severity="error"
            sx={{ m: 2 }}
            action={
              <Button
                color="inherit"
                size="small"
                onClick={() =>
                  setRefreshKey(
                    (previous) => previous + 1
                  )
                }
              >
                Retry
              </Button>
            }
          >
            {error}
          </Alert>
        )}

        {/* ================= BANNER TABLE ================= */}

        {!loading && (
          <TableContainer>

            <Table sx={{ minWidth: 800 }}>

              <TableHead>

                <TableRow
                  sx={{
                    backgroundColor: "#f5f7f6",
                  }}
                >
                  <TableCell>Order</TableCell>

                  <TableCell>Banner</TableCell>

                  <TableCell>
                    Placement / Channel
                  </TableCell>

                  <TableCell>Schedule</TableCell>

                  <TableCell>Status</TableCell>

                  <TableCell>Actions</TableCell>

                </TableRow>

              </TableHead>

              <TableBody>

                {filteredBanners.map((item, index) => (

                  <TableRow
                    key={item.id ?? index}
                    hover
                  >

                    {/* Order */}

                    <TableCell>
                      {item.order ?? index + 1}
                    </TableCell>

                    {/* Banner */}

                    <TableCell>

                      <Stack
                        direction="row"
                        spacing={1}
                        sx={{
                          alignItems: "center",
                        }}
                      >

                        {item.image && (
                          <Box
                            component="img"
                            src={item.image}
                            alt={item.name || "Banner"}
                            sx={{
                              width: 70,
                              height: 40,
                              objectFit: "cover",
                              borderRadius: 1,
                            }}
                          />
                        )}

                        <Box>

                          <Typography
                            variant="body2"
                            fontWeight="medium"
                          >
                            {item.name || "-"}
                          </Typography>

                          <Typography
                            variant="caption"
                            color="text.secondary"
                          >
                            {item.id ?? "-"}
                          </Typography>

                        </Box>

                      </Stack>
                    </TableCell>

                    {/* Placement / Channel */}

                    <TableCell>

                      <Typography variant="body2">
                        {item.placement || "-"}
                      </Typography>

                      <Typography
                        variant="caption"
                        color="text.secondary"
                      >
                        {item.channel || "-"}
                      </Typography>

                    </TableCell>

                    {/* Schedule */}

                    <TableCell>

                      <Typography variant="body2">
                        {item.startDate || "Not scheduled"}
                      </Typography>

                      <Typography
                        variant="caption"
                        color="text.secondary"
                      >
                        {item.endDate || "-"}
                      </Typography>

                    </TableCell>

                    {/* Status */}

                    <TableCell>

                      <Chip
                        label={item.status || "Unknown"}
                        size="small"
                        sx={{
                          backgroundColor:
                            getStatusColor(item.status),
                        }}
                      />

                    </TableCell>

                    {/* ================= ACTION BUTTONS ================= */}

                    <TableCell>

                      <Stack
                        direction="row"
                        spacing={1}
                      >

                        {/* View Button */}

                        <Button
                          size="small"
                          disabled={item.id == null}
                          onClick={() =>
                            handleView(item.id)
                          }
                          sx={{
                            textTransform: "none",
                            color: "#075b49",
                          }}
                        >
                          View
                        </Button>

                        {/* Edit Button */}

                        <Button
                          size="small"
                          disabled={item.id == null}
                          onClick={() =>
                            handleEdit(item.id)
                          }
                          sx={{
                            textTransform: "none",
                            color: "#075b49",
                          }}
                        >
                          Edit
                        </Button>

                      </Stack>

                    </TableCell>

                  </TableRow>

                ))}

                {/* No Records */}

                {filteredBanners.length === 0 && (

                  <TableRow>

                    <TableCell
                      colSpan={6}
                      align="center"
                      sx={{ py: 4 }}
                    >
                      {error
                        ? "Unable to load banner records."
                        : "No banners found"}
                    </TableCell>

                  </TableRow>

                )}

              </TableBody>

            </Table>

          </TableContainer>
        )}

      </Card>

      {/* ================= CAROUSEL PLACEMENTS ================= */}

      <Box mt={3}>

        <Typography
          variant="h6"
          fontWeight="bold"
          mb={2}
        >
          Carousels & placements
        </Typography>

        <Card variant="outlined">

          <CardContent>

            <Typography fontWeight="medium">
              Home hero
            </Typography>

            <Typography
              variant="body2"
              color="text.secondary"
            >
              App & Web · {carouselBanners.length} slides
            </Typography>

            <Box
              sx={{
                display: "grid",
                gridTemplateColumns: {
                  xs: "1fr",
                  sm: "repeat(3, 1fr)",
                },
                gap: 2,
                mt: 2,
              }}
            >

              {carouselBanners.map((item, index) => (

                <Box key={item.id ?? index}>

                  {item.image && (
                    <Box
                      component="img"
                      src={item.image}
                      alt={item.name || "Banner"}
                      sx={{
                        width: "100%",
                        height: 120,
                        objectFit: "cover",
                        borderRadius: 1,
                      }}
                    />
                  )}

                  <Typography
                    variant="body2"
                    fontWeight="medium"
                    mt={1}
                  >
                    {item.name || "-"}
                  </Typography>

                  <Chip
                    label={item.status || "Unknown"}
                    size="small"
                    sx={{
                      backgroundColor:
                        getStatusColor(item.status),
                    }}
                  />

                </Box>

              ))}

              {carouselBanners.length === 0 && (

                <Typography
                  variant="body2"
                  color="text.secondary"
                >
                  No carousel banners available
                </Typography>

              )}

            </Box>

          </CardContent>

        </Card>

      </Box>

      {/* ================================================== */}
      {/* CREATE / EDIT / VIEW BANNER SCREEN                  */}
      {/* ================================================== */}

      <Dialog
        open={formOpen}
        onClose={handleClose}
        fullWidth
        maxWidth="md"
        disableEscapeKeyDown={saving}
        PaperProps={{
          sx: {
            borderRadius: 2,
          },
        }}
      >

        <Box
          component="form"
          onSubmit={handleSave}
          noValidate
        >

          {/* ================= DIALOG HEADER ================= */}

          <DialogTitle>

            <Typography
              component="span"
              variant="h6"
              fontWeight="bold"
            >
              {mode === "create"
                ? "Create Banner"
                : mode === "edit"
                ? "Edit Banner"
                : "View Banner"}
            </Typography>

            <Typography
              variant="body2"
              color="text.secondary"
              mt={0.5}
            >
              {mode === "create"
                ? "Create a new promotional banner."
                : mode === "edit"
                ? `Update banner details — ID: ${id}`
                : `Banner details — ID: ${id}`}
            </Typography>

          </DialogTitle>

          <Divider />

          {/* ================= FORM CONTENT ================= */}

          <DialogContent sx={{ p: 3 }}>

            {/* Error Message */}

            {formError && (

              <Alert
                severity="error"
                sx={{ mb: 2 }}
              >
                {formError}
              </Alert>

            )}

            {/* Form Loading */}

            {formLoading ? (

              <Box
                sx={{
                  display: "flex",
                  justifyContent: "center",
                  alignItems: "center",
                  py: 5,
                }}
              >
                <CircularProgress
                  sx={{ color: "#075b49" }}
                />
              </Box>

            ) : formReady ? (

              <Stack spacing={2.5}>

                {/* Banner Name */}

                <Box>

                  <Typography
                    variant="body2"
                    fontWeight={500}
                    mb={1}
                  >
                    Banner name *
                  </Typography>

                  <TextField
                    fullWidth
                    size="small"
                    name="name"
                    placeholder="Enter banner name"
                    value={form.name}
                    onChange={handleChange}
                    disabled={fieldsDisabled}
                    error={Boolean(validationErrors.name)}
                    helperText={validationErrors.name}
                  />

                </Box>

                {/* Banner Image */}

                <Box>

                  <Typography
                    variant="body2"
                    fontWeight={500}
                    mb={1}
                  >
                    Banner image URL / path *
                  </Typography>

                  <TextField
                    fullWidth
                    size="small"
                    name="image"
                    placeholder="Enter banner image URL"
                    value={form.image}
                    onChange={handleChange}
                    disabled={fieldsDisabled}
                    error={Boolean(validationErrors.image)}
                    helperText={validationErrors.image}
                    type="file"
                  />

                </Box>

                {/* Image Preview */}

                {form.image && (

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Image preview
                    </Typography>

                    <Box
                      component="img"
                      src={form.image}
                      alt="Banner preview"
                      sx={{
                        width: "100%",
                        maxHeight: 220,
                        objectFit: "contain",
                        borderRadius: 2,
                        backgroundColor: "#f5f7f6",
                        border: "1px solid #e0e0e0",
                      }}
                    />

                  </Box>

                )}

                {/* ================= TWO COLUMN FORM ================= */}

                <Box
                  sx={{
                    display: "grid",
                    gridTemplateColumns: {
                      xs: "1fr",
                      sm: "repeat(2, 1fr)",
                    },
                    gap: 2,
                  }}
                >

                  {/* Channel */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Channel *
                    </Typography>

                    <TextField
                      select
                      fullWidth
                      size="small"
                      name="channel"
                      value={form.channel}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      error={Boolean(
                        validationErrors.channel
                      )}
                      helperText={
                        validationErrors.channel
                      }
                    >
                      {!channelOptions.includes(
                        form.channel
                      ) && form.channel && (
                        <MenuItem value={form.channel}>
                          {form.channel}
                        </MenuItem>
                      )}

                      {channelOptions.map((item) => (

                        <MenuItem
                          key={item}
                          value={item}
                        >
                          {item}
                        </MenuItem>

                      ))}

                    </TextField>

                  </Box>

                  {/* Placement */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Placement *
                    </Typography>

                    <TextField
                      select
                      fullWidth
                      size="small"
                      name="placement"
                      value={form.placement}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      error={Boolean(
                        validationErrors.placement
                      )}
                      helperText={
                        validationErrors.placement
                      }
                    >
                      {!placementOptions.includes(
                        form.placement
                      ) && form.placement && (
                        <MenuItem value={form.placement}>
                          {form.placement}
                        </MenuItem>
                      )}

                      {placementOptions.map((item) => (

                        <MenuItem
                          key={item}
                          value={item}
                        >
                          {item}
                        </MenuItem>

                      ))}

                    </TextField>

                  </Box>

                  {/* Start Date */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Start date
                    </Typography>

                    <TextField
                      fullWidth
                      size="small"
                      type="date"
                      name="startDate"
                      value={form.startDate}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      error={Boolean(
                        validationErrors.startDate
                      )}
                      helperText={
                        validationErrors.startDate
                      }
                    />

                  </Box>

                  {/* End Date */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      End date
                    </Typography>

                    <TextField
                      fullWidth
                      size="small"
                      type="date"
                      name="endDate"
                      value={form.endDate}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      inputProps={{
                        min: form.startDate || undefined,
                      }}
                      error={Boolean(
                        validationErrors.endDate
                      )}
                      helperText={
                        validationErrors.endDate
                      }
                    />

                  </Box>

                  {/* Display Order */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Display order *
                    </Typography>

                    <TextField
                      fullWidth
                      size="small"
                      type="number"
                      name="order"
                      value={form.order}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      inputProps={{
                        min: 1,
                        step: 1,
                      }}
                      error={Boolean(
                        validationErrors.order
                      )}
                      helperText={
                        validationErrors.order
                      }
                    />

                  </Box>

                  {/* Status */}

                  <Box>

                    <Typography
                      variant="body2"
                      fontWeight={500}
                      mb={1}
                    >
                      Status *
                    </Typography>

                    <TextField
                      select
                      fullWidth
                      size="small"
                      name="status"
                      value={form.status}
                      onChange={handleChange}
                      disabled={fieldsDisabled}
                      error={Boolean(
                        validationErrors.status
                      )}
                      helperText={
                        validationErrors.status
                      }
                    >
                      {!statusOptions.includes(
                        form.status
                      ) && form.status && (
                        <MenuItem value={form.status}>
                          {form.status}
                        </MenuItem>
                      )}

                      {statusOptions.map((item) => (

                        <MenuItem
                          key={item}
                          value={item}
                        >
                          {item}
                        </MenuItem>

                      ))}

                    </TextField>

                  </Box>

                </Box>

              </Stack>

            ) : null}

          </DialogContent>

          <Divider />

          {/* ================= FORM BUTTONS ================= */}

          <DialogActions sx={{ p: 2.5 }}>

            <Button
              variant="outlined"
              onClick={handleClose}
              disabled={saving}
              sx={{
                textTransform: "none",
                color: "#444",
                borderColor: "#ccc",
              }}
            >
              {mode === "view" ? "Close" : "Cancel"}
            </Button>

            {/* Edit Button From View Screen */}

            {mode === "view" && formReady && (

              <Button
                variant="contained"
                onClick={() => {
                  setValidationErrors({});
                  setFormError("");
                  setFormReady(false);
                  setFormLoading(true);
                  setMode("edit");
                }}
                disabled={formLoading}
                sx={{
                  backgroundColor: "#075b49",
                  textTransform: "none",
                }}
              >
                Edit Banner
              </Button>

            )}

            {/* Create / Update Button */}

            {mode !== "view" && (

              <Button
                type="submit"
                variant="contained"
                disabled={
                  saving ||
                  formLoading ||
                  !formReady
                }
                sx={{
                  backgroundColor: "#075b49",
                  textTransform: "none",
                  minWidth: 140,
                  "&:hover": {
                    backgroundColor: "#064b3d",
                  },
                }}
              >

                {saving ? (

                  <CircularProgress
                    size={22}
                    color="inherit"
                  />

                ) : mode === "create" ? (

                  "Create Banner"

                ) : (

                  "Update Banner"

                )}

              </Button>

            )}

          </DialogActions>

        </Box>

      </Dialog>

      {/* ================= SUCCESS NOTIFICATION ================= */}

      <Snackbar
        open={snackbarOpen}
        autoHideDuration={4000}
        onClose={() => setSnackbarOpen(false)}
        anchorOrigin={{
          vertical: "top",
          horizontal: "right",
        }}
      >

        <Alert
          severity="success"
          variant="filled"
          onClose={() => setSnackbarOpen(false)}
          sx={{
            width: "100%",
          }}
        >
          {successMessage}
        </Alert>

      </Snackbar>

    </Box>
  );
}

export default Banners;