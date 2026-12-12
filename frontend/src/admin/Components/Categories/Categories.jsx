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
//   Table,
//   TableBody,
//   TableCell,
//   TableContainer,
//   TableHead,
//   TableRow,
//   Checkbox,
//   Chip,
//   Stack,
//   TablePagination,
//   CircularProgress,
// } from "@mui/material";

// // import {GetallCategoriesApi} from "../../Api/categories";

// import { GetAllCategoriesApi } from "../../Api/categories"

// function Categories() {
//   // States
//   const [categories, setCategories] = useState([]);
//   const [loading, setLoading] = useState(false);
//   const [error, setError] = useState("");

//   const [search, setSearch] = useState("");
//   const [status, setStatus] = useState("All statuses");
//   const [level, setLevel] = useState("All levels");
//   const [module, setModule] = useState("Any module usage");
//   const [tab, setTab] = useState("All modules");

//   const [page, setPage] = useState(0);
//   const [rowsPerPage, setRowsPerPage] = useState(8);

//   const [expanded, setExpanded] = useState([]);
//   const [selectedCategories, setSelectedCategories] = useState([]);

//   // Load the sample categories into component state.
//   useEffect(() => {
//     const fetchCategories = async () => {
//         try {
//             setLoading(true);
//             setError("");

//             const response = await GetAllCategoriesApi();

//             console.log("Categories API Response:", response.data);

//             if (Array.isArray(response.data)) {
//                 setCategories(response.data);
//             } else {
//                 setCategories([]);
//                 setError("API response is not a category array");
//             }

//         } catch (error) {
//             console.error("Error fetching categories:", error);

//             if (error.code === "ERR_NETWORK") {
//                 setError("Backend is not running on port 8080");
//             } else {
//                 setError(
//                     error.response?.data?.message ||
//                     "Failed to fetch categories"
//                 );
//             }

//         } finally {
//             setLoading(false);
//         }
//     };

//     fetchCategories();
// }, []);

//   // Search and filter
//   const filteredCategories = categories.filter((item) => {
//     const text = search.toLowerCase();

//     const matchesSearch =
//       (item.name || "").toLowerCase().includes(text) ||
//       String(item.id || "").toLowerCase().includes(text) ||
//       (item.slug || "").toLowerCase().includes(text);

//     const matchesStatus =
//       status === "All statuses" || item.status === status;

//     const matchesLevel =
//       level === "All levels" || String(item.level) === level;

//     const matchesModule =
//       module === "Any module usage" ||
//       (item.modules || []).includes(module);

//     const matchesTab =
//       tab === "All modules" ||
//       (item.modules || []).includes(tab);

//     return (
//       matchesSearch &&
//       matchesStatus &&
//       matchesLevel &&
//       matchesModule &&
//       matchesTab
//     );
//   });

//   // Show parent categories and expanded child categories
//   const categoriesToShow = filteredCategories.filter((item) => {
//     return !item.parentId || expanded.includes(item.parentId);
//   });

//   // Pagination
//   const startIndex = page * rowsPerPage;

//   const visibleCategories = categoriesToShow.slice(
//     startIndex,
//     startIndex + rowsPerPage
//   );

//   // Summary card counts
//   const totalCategories = categories.length;

//   const activeCategories = categories.filter(
//     (item) => item.status === "Active"
//   ).length;

//   const inactiveCategories = categories.filter(
//     (item) => item.status === "Inactive"
//   ).length;

//   const sharedCategories = categories.filter(
//     (item) => (item.modules || []).length >= 2
//   ).length;

//   // Change filter and reset page
//   const changeFilter = (setter, value) => {
//     setter(value);
//     setPage(0);
//   };

//   // Expand or collapse category
//   const handleExpand = (id) => {
//     setExpanded((prev) =>
//       prev.includes(id)
//         ? prev.filter((item) => item !== id)
//         : [...prev, id]
//     );
//   };

//   // Select or unselect one category
//   const handleSelectCategory = (id) => {
//     setSelectedCategories((prev) =>
//       prev.includes(id)
//         ? prev.filter((item) => item !== id)
//         : [...prev, id]
//     );
//   };

//   // Select all visible categories
//   const handleSelectAll = (event) => {
//     const visibleIds = visibleCategories.map((item) => item.id);

//     if (event.target.checked) {
//       setSelectedCategories((prev) => [
//         ...new Set([...prev, ...visibleIds]),
//       ]);
//     } else {
//       setSelectedCategories((prev) =>
//         prev.filter((id) => !visibleIds.includes(id))
//       );
//     }
//   };

//   // Create category using React state
//   const handleCreateCategory = () => {
//     const newCategory = {
//       id: `CAT-${String(categories.length + 1).padStart(3, "0")}`,
//       name: "New category",
//       slug: "/new-category",
//       modules: ["Dining"],
//       status: "Active",
//       level: 1,
//       children: 0,
//       items: 0,
//       icon: "default",
//       date: "03 Dec 2026",
//       parentId: null,
//     };

//     setCategories((prev) => [...prev, newCategory]);
//   };

//   // Change category status using React state
//   const handleStatusChange = (id) => {
//     setCategories((prev) =>
//       prev.map((item) =>
//         item.id === id
//           ? {
//               ...item,
//               status:
//                 item.status === "Active" ? "Inactive" : "Active",
//             }
//           : item
//       )
//     );
//   };

//   // Export categories to CSV
//   const handleExport = () => {
//     const rows = [
//       ["ID", "Name", "Slug", "Status", "Modules"],
//       ...filteredCategories.map((item) => [
//         item.id,
//         item.name,
//         item.slug,
//         item.status,
//         (item.modules || []).join(", "),
//       ]),
//     ];

//     const csv = rows
//       .map((row) =>
//         row
//           .map(
//             (value) =>
//               `"${String(value ?? "").replace(/"/g, '""')}"`
//           )
//           .join(",")
//       )
//       .join("\n");

//     const file = new Blob([csv], {
//       type: "text/csv;charset=utf-8;",
//     });

//     const fileUrl = URL.createObjectURL(file);

//     const link = document.createElement("a");
//     link.href = fileUrl;
//     link.download = "categories.csv";
//     link.click();

//     URL.revokeObjectURL(fileUrl);
//   };

//   return (
//     <Box
//       sx={{
//         p: 2,
//         backgroundColor: "#f8faf9",
//         minHeight: "100vh",
//       }}
//     >
//       {/* Page Header */}
//       <Stack
//         direction={{ xs: "column", md: "row" }}
//         justifyContent="space-between"
//         alignItems={{ xs: "flex-start", md: "center" }}
//         spacing={2}
//         mb={2}
//       >
//         <Box>
//           <Typography variant="h5" fontWeight="bold">
//             Categories
//           </Typography>

//           <Typography variant="body2" color="text.secondary">
//             Organize and manage shared categories.
//           </Typography>
//         </Box>

//         <Button
//           variant="contained"
//           onClick={handleCreateCategory}
//           sx={{
//             backgroundColor: "#075b49",
//             textTransform: "none",
//           }}
//         >
//           Create category
//         </Button>
//       </Stack>

//       {/* Summary Cards */}
//       <Box
//         sx={{
//           display: "grid",
//           gridTemplateColumns: {
//             xs: "1fr",
//             sm: "repeat(2, 1fr)",
//             lg: "repeat(4, 1fr)",
//           },
//           gap: 1.5,
//           mb: 2,
//         }}
//       >
//         {[
//           ["Total categories", totalCategories],
//           ["Active", activeCategories],
//           ["Shared categories", sharedCategories],
//           ["Inactive", inactiveCategories],
//         ].map(([title, count]) => (
//           <Card variant="outlined" key={title}>
//             <CardContent>
//               <Typography variant="body2" color="text.secondary">
//                 {title}
//               </Typography>

//               <Typography variant="h5" fontWeight="bold">
//                 {count}
//               </Typography>
//             </CardContent>
//           </Card>
//         ))}
//       </Box>

//       {/* Main Categories Table */}
//       <Card variant="outlined">
//         <Box sx={{ p: 1.5 }}>
//           <Typography fontWeight="bold">
//             All categories ({totalCategories})
//           </Typography>

//           {/* Module Tabs */}
//           <Stack
//             direction="row"
//             spacing={1}
//             mt={1.5}
//             sx={{ overflowX: "auto" }}
//           >
//             {[
//               "All modules",
//               "Dining",
//               "Events",
//               "Activities",
//               "Sports",
//             ].map((item) => (
//               <Button
//                 key={item}
//                 size="small"
//                 onClick={() => changeFilter(setTab, item)}
//                 sx={{
//                   textTransform: "none",
//                   color: tab === item ? "#075b49" : "text.secondary",
//                   backgroundColor:
//                     tab === item ? "#e0f2e9" : "transparent",
//                 }}
//               >
//                 {item}
//               </Button>
//             ))}
//           </Stack>
//         </Box>

//         {/* Search and Filters */}
//         <Box
//           sx={{
//             display: "flex",
//             flexWrap: "wrap",
//             gap: 1,
//             p: 1.5,
//           }}
//         >
//           <TextField
//             size="small"
//             placeholder="Search category"
//             value={search}
//             onChange={(event) =>
//               changeFilter(setSearch, event.target.value)
//             }
//             sx={{ flex: "1 1 220px" }}
//           />

//           <FormControl size="small" sx={{ minWidth: 130 }}>
//             <Select
//               value={status}
//               onChange={(event) =>
//                 changeFilter(setStatus, event.target.value)
//               }
//             >
//               <MenuItem value="All statuses">All statuses</MenuItem>
//               <MenuItem value="Active">Active</MenuItem>
//               <MenuItem value="Inactive">Inactive</MenuItem>
//             </Select>
//           </FormControl>

//           <FormControl size="small" sx={{ minWidth: 120 }}>
//             <Select
//               value={level}
//               onChange={(event) =>
//                 changeFilter(setLevel, event.target.value)
//               }
//             >
//               <MenuItem value="All levels">All levels</MenuItem>
//               <MenuItem value="1">Level 1</MenuItem>
//               <MenuItem value="2">Level 2</MenuItem>
//             </Select>
//           </FormControl>

//           <FormControl size="small" sx={{ minWidth: 150 }}>
//             <Select
//               value={module}
//               onChange={(event) =>
//                 changeFilter(setModule, event.target.value)
//               }
//             >
//               <MenuItem value="Any module usage">
//                 Any module usage
//               </MenuItem>
//               <MenuItem value="Dining">Dining</MenuItem>
//               <MenuItem value="Events">Events</MenuItem>
//               <MenuItem value="Activities">Activities</MenuItem>
//               <MenuItem value="Sports">Sports</MenuItem>
//             </Select>
//           </FormControl>

//           <Button
//             variant="outlined"
//             onClick={handleExport}
//             sx={{ textTransform: "none" }}
//           >
//             Export
//           </Button>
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
//             <CircularProgress size={28} />
//           </Box>
//         )}

//         {/* Error */}
//         {error && (
//           <Typography color="error" sx={{ p: 2 }}>
//             {error}
//           </Typography>
//         )}

//         {/* Categories Table */}
//         {!loading && !error && (
//           <TableContainer>
//             <Table size="small" sx={{ minWidth: 800 }}>
//               <TableHead>
//                 <TableRow sx={{ backgroundColor: "#f5f7f6" }}>
//                   <TableCell padding="checkbox">
//                     <Checkbox
//                       checked={
//                         visibleCategories.length > 0 &&
//                         visibleCategories.every((item) =>
//                           selectedCategories.includes(item.id)
//                         )
//                       }
//                       onChange={handleSelectAll}
//                     />
//                   </TableCell>

//                   <TableCell>Category</TableCell>
//                   <TableCell>Modules</TableCell>
//                   <TableCell>Linked items</TableCell>
//                   <TableCell>Status</TableCell>
//                   <TableCell>Last updated</TableCell>
//                 </TableRow>
//               </TableHead>

//               <TableBody>
//                 {visibleCategories.map((item) => (
//                   <TableRow key={item.id} hover>
//                     {/* Select Category */}
//                     <TableCell padding="checkbox">
//                       <Checkbox
//                         checked={selectedCategories.includes(item.id)}
//                         onChange={() =>
//                           handleSelectCategory(item.id)
//                         }
//                       />
//                     </TableCell>

//                     {/* Category Name */}
//                     <TableCell>
//                       <Stack
//                         direction="row"
//                         alignItems="center"
//                         spacing={1}
//                       >
//                         {item.children > 0 && (
//                           <Button
//                             size="small"
//                             onClick={() => handleExpand(item.id)}
//                             sx={{ minWidth: 25 }}
//                           >
//                             {expanded.includes(item.id) ? "−" : "+"}
//                           </Button>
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
//                             {item.id} · {item.slug}
//                           </Typography>
//                         </Box>
//                       </Stack>
//                     </TableCell>

//                     {/* Modules */}
//                     <TableCell>
//                       <Stack
//                         direction="row"
//                         spacing={0.5}
//                         flexWrap="wrap"
//                       >
//                         {(item.modules || []).map((value) => (
//                           <Chip
//                             key={value}
//                             label={value}
//                             size="small"
//                             variant="outlined"
//                           />
//                         ))}
//                       </Stack>

//                       {item.children > 0 && (
//                         <Typography
//                           variant="caption"
//                           color="text.secondary"
//                         >
//                           {item.children} subcategories
//                         </Typography>
//                       )}
//                     </TableCell>

//                     {/* Linked Items */}
//                     <TableCell>{item.items ?? 0}</TableCell>

//                     {/* Status */}
//                     <TableCell>
//                       <Chip
//                         label={item.status}
//                         size="small"
//                         onClick={() => handleStatusChange(item.id)}
//                         sx={{
//                           cursor: "pointer",
//                           backgroundColor:
//                             item.status === "Active"
//                               ? "#e0f2e9"
//                               : "#eeeeee",
//                           color:
//                             item.status === "Active"
//                               ? "#075b49"
//                               : "#666666",
//                         }}
//                       />
//                     </TableCell>

//                     {/* Last Updated */}
//                     <TableCell>{item.date || "-"}</TableCell>
//                   </TableRow>
//                 ))}

//                 {categoriesToShow.length === 0 && (
//                   <TableRow>
//                     <TableCell colSpan={6} align="center">
//                       No categories found
//                     </TableCell>
//                   </TableRow>
//                 )}
//               </TableBody>
//             </Table>
//           </TableContainer>
//         )}

//         {/* Pagination */}
//         {!loading && !error && (
//           <TablePagination
//             component="div"
//             count={categoriesToShow.length}
//             page={page}
//             rowsPerPage={rowsPerPage}
//             rowsPerPageOptions={[8, 10, 20]}
//             onPageChange={(event, newPage) => setPage(newPage)}
//             onRowsPerPageChange={(event) => {
//               setRowsPerPage(Number(event.target.value));
//               setPage(0);
//             }}
//           />
//         )}
//       </Card>
//     </Box>
//   );
// }

// export default Categories;


import React, { useEffect, useState } from "react";
import {
  Box,
  Grid,
  Card,
  CardContent,
  Typography,
  Button,
  TextField,
  Select,
  MenuItem,
  FormControl,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Chip,
  Stack,
  TablePagination,
  CircularProgress,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from "@mui/material";

import { GetAllCategoriesApi } from "../../Api/categories";

function Categories() {
  // States
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("All statuses");
  const [level, setLevel] = useState("All levels");
  const [module, setModule] = useState("Any module usage");
  const [tab, setTab] = useState("All modules");

  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(8);

  const [expanded, setExpanded] = useState([]);

  // Create Category Form States
  const [openCreate, setOpenCreate] = useState(false);
  const [newCategoryName, setNewCategoryName] = useState("");
  const [newCategorySlug, setNewCategorySlug] = useState("");
  const [newCategoryModule, setNewCategoryModule] = useState("Dining");
  const [newCategoryStatus, setNewCategoryStatus] = useState("Active");

  // Load categories from API
  useEffect(() => {
    const fetchCategories = async () => {
      try {
        setLoading(true);
        setError("");

        const response = await GetAllCategoriesApi();

        console.log("Categories API Response:", response.data);

        const data = Array.isArray(response.data)
          ? response.data
          : response.data?.content ||
            response.data?.categories ||
            [];

        const formattedCategories = data.map((item) => ({
          ...item,
          parentId: item.parent_id ?? item.parentId ?? null,
          status:
            item.status?.toUpperCase() === "ACTIVE"
              ? "Active"
              : "Inactive",
          level: item.parent_id || item.parentId ? 2 : 1,
          children: data.filter(
            (child) =>
              (child.parent_id ?? child.parentId) === item.id
          ).length,
          modules: [],
          items: 0,
          date: item.updated_at
            ? new Date(item.updated_at).toLocaleDateString()
            : "-",
        }));

        setCategories(formattedCategories);
      } catch (error) {
        console.error("Error fetching categories:", error);

        if (error.code === "ERR_NETWORK") {
          setError("Backend is not running on port 8080");
        } else {
          setError(
            error.response?.data?.message ||
              "Failed to fetch categories"
          );
        }
      } finally {
        setLoading(false);
      }
    };

    fetchCategories();
  }, []);

  // Search and filter
  const filteredCategories = categories.filter((item) => {
    const text = search.toLowerCase();

    const matchesSearch =
      (item.name || "").toLowerCase().includes(text) ||
      String(item.id || "").toLowerCase().includes(text) ||
      (item.slug || "").toLowerCase().includes(text);

    const matchesStatus =
      status === "All statuses" || item.status === status;

    const matchesLevel =
      level === "All levels" || String(item.level) === level;

    const matchesModule =
      module === "Any module usage" ||
      (item.modules || []).includes(module);

    const matchesTab =
      tab === "All modules" ||
      (item.modules || []).includes(tab);

    return (
      matchesSearch &&
      matchesStatus &&
      matchesLevel &&
      matchesModule &&
      matchesTab
    );
  });

  // Show parent categories and expanded child categories
  const categoriesToShow = filteredCategories.filter((item) => {
    return !item.parentId || expanded.includes(item.parentId);
  });

  // Pagination
  const startIndex = page * rowsPerPage;

  const visibleCategories = categoriesToShow.slice(
    startIndex,
    startIndex + rowsPerPage
  );

  // Summary card counts
  const totalCategories = categories.length;

  const activeCategories = categories.filter(
    (item) => item.status === "Active"
  ).length;

  const inactiveCategories = categories.filter(
    (item) => item.status === "Inactive"
  ).length;

  const sharedCategories = categories.filter(
    (item) => (item.modules || []).length >= 2
  ).length;

  // Change filter and reset page
  const changeFilter = (setter, value) => {
    setter(value);
    setPage(0);
  };

  // Expand or collapse category
  const handleExpand = (id) => {
    setExpanded((prev) =>
      prev.includes(id)
        ? prev.filter((item) => item !== id)
        : [...prev, id]
    );
  };

  // Open Create Category Form
  const handleCreateCategory = () => {
    setNewCategoryName("");
    setNewCategorySlug("");
    setNewCategoryModule("Dining");
    setNewCategoryStatus("Active");

    setOpenCreate(true);
  };

  // Save category using React state
  const handleSaveCategory = () => {
    if (!newCategoryName.trim() || !newCategorySlug.trim()) {
      alert("Please enter category name and slug");
      return;
    }

    const newCategory = {
      id: `CAT-${String(categories.length + 1).padStart(3, "0")}`,
      name: newCategoryName,
      slug: newCategorySlug,
      modules: [newCategoryModule],
      status: newCategoryStatus,
      level: 1,
      children: 0,
      items: 0,
      icon: "default",
      date: new Date().toLocaleDateString(),
      parentId: null,
    };

    setCategories((prev) => [...prev, newCategory]);

    // Reset filters to show the new category
    setSearch("");
    setStatus("All statuses");
    setLevel("All levels");
    setModule("Any module usage");
    setTab("All modules");

    // Move to the page containing the new category
    setPage(Math.floor(categories.length / rowsPerPage));

    // Close dialog
    setOpenCreate(false);
  };

  // Change category status using React state
  const handleStatusChange = (id) => {
    setCategories((prev) =>
      prev.map((item) =>
        item.id === id
          ? {
              ...item,
              status:
                item.status === "Active" ? "Inactive" : "Active",
            }
          : item
      )
    );
  };

  return (
    <Box
      sx={{
        p: 4,
        backgroundColor: "#f8faf9",
        minHeight: "120vh",
      }}
    >
      {/* Page Header */}
      <Grid
        container
        spacing={3}
        alignItems="center"
        justifyContent="space-between"
        sx={{ mb: 4 }}
      >
        <Grid item xs={12} md={8}>
          <Box>
            <Typography variant="h5" fontWeight="bold">
              Categories
            </Typography>

            <Typography variant="body2" color="text.secondary">
              Organize and manage shared categories.
            </Typography>
          </Box>
        </Grid>

        <Grid
          item
          xs={12}
          md={4}
          sx={{
            display: "flex",
            justifyContent: {
              xs: "flex-start",
              md: "flex-end",
            },
          }}
        >
          <Button
            variant="contained"
            onClick={handleCreateCategory}
            sx={{
              backgroundColor: "#075b49",
              textTransform: "none",
              px: 4,
              py: 1.2,
            }}
          >
            Create category
          </Button>
        </Grid>
      </Grid>

      {/* Summary Cards */}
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
          ["Total categories", totalCategories],
          ["Active", activeCategories],
          ["Shared categories", sharedCategories],
          ["Inactive", inactiveCategories],
        ].map(([title, count]) => (
          <Card variant="outlined" key={title}>
            <CardContent sx={{ p: 2.5 }}>
              <Typography variant="body2" color="text.secondary">
                {title}
              </Typography>

              <Typography variant="h5" fontWeight="bold">
                {count}
              </Typography>
            </CardContent>
          </Card>
        ))}
      </Box>

      {/* Main Categories Table */}
      <Card variant="outlined">
        <Box sx={{ p: 2 }}>
          <Typography fontWeight="bold">
            All categories ({totalCategories})
          </Typography>

          {/* Module Tabs */}
          <Stack
            direction="row"
            spacing={1}
            mt={2}
            sx={{ overflowX: "auto" }}
          >
            {[
              "All modules",
              "Dining",
              "Events",
              "Activities",
              "Sports",
            ].map((item) => (
              <Button
                key={item}
                size="small"
                onClick={() => changeFilter(setTab, item)}
                sx={{
                  textTransform: "none",
                  color: tab === item ? "#075b49" : "text.secondary",
                  backgroundColor:
                    tab === item ? "#e0f2e9" : "transparent",
                }}
              >
                {item}
              </Button>
            ))}
          </Stack>
        </Box>

        {/* Search and Filters */}
        <Box
          sx={{
            display: "flex",
            flexWrap: "wrap",
            gap: 1.5,
            p: 2,
          }}
        >
          <TextField
            size="small"
            placeholder="Search category"
            value={search}
            onChange={(event) =>
              changeFilter(setSearch, event.target.value)
            }
            sx={{ flex: "1 1 220px" }}
          />

          <FormControl size="small" sx={{ minWidth: 130 }}>
            <Select
              value={status}
              onChange={(event) =>
                changeFilter(setStatus, event.target.value)
              }
            >
              <MenuItem value="All statuses">All statuses</MenuItem>
              <MenuItem value="Active">Active</MenuItem>
              <MenuItem value="Inactive">Inactive</MenuItem>
            </Select>
          </FormControl>

          <FormControl size="small" sx={{ minWidth: 120 }}>
            <Select
              value={level}
              onChange={(event) =>
                changeFilter(setLevel, event.target.value)
              }
            >
              <MenuItem value="All levels">All levels</MenuItem>
              <MenuItem value="1">Level 1</MenuItem>
              <MenuItem value="2">Level 2</MenuItem>
            </Select>
          </FormControl>

          <FormControl size="small" sx={{ minWidth: 150 }}>
            <Select
              value={module}
              onChange={(event) =>
                changeFilter(setModule, event.target.value)
              }
            >
              <MenuItem value="Any module usage">
                Any module usage
              </MenuItem>
              <MenuItem value="Dining">Dining</MenuItem>
              <MenuItem value="Events">Events</MenuItem>
              <MenuItem value="Activities">Activities</MenuItem>
              <MenuItem value="Sports">Sports</MenuItem>
            </Select>
          </FormControl>
        </Box>

        {/* Loading */}
        {loading && (
          <Box
            sx={{
              display: "flex",
              justifyContent: "center",
              p: 4,
            }}
          >
            <CircularProgress size={28} />
          </Box>
        )}

        {/* Error */}
        {error && (
          <Typography color="error" sx={{ p: 2 }}>
            {error}
          </Typography>
        )}

        {/* Categories Table */}
        {!loading && !error && (
          <TableContainer>
            <Table size="medium" sx={{ minWidth: 800 }}>
              <TableHead>
                <TableRow sx={{ backgroundColor: "#f5f7f6" }}>
                  <TableCell>Category</TableCell>
                  <TableCell>Modules</TableCell>
                  <TableCell>Linked items</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Last updated</TableCell>
                </TableRow>
              </TableHead>

              <TableBody>
                {visibleCategories.map((item) => (
                  <TableRow key={item.id} hover>
                    {/* Category Name */}
                    <TableCell>
                      <Stack
                        direction="row"
                        alignItems="center"
                        spacing={1}
                      >
                        {item.children > 0 && (
                          <Button
                            size="small"
                            onClick={() => handleExpand(item.id)}
                            sx={{ minWidth: 25 }}
                          >
                            {expanded.includes(item.id) ? "−" : "+"}
                          </Button>
                        )}

                        <Box>
                          <Typography
                            variant="body2"
                            fontWeight="medium"
                          >
                            {item.name}
                          </Typography>

                          <Typography
                            variant="caption"
                            color="text.secondary"
                          >
                            {item.id} · {item.slug}
                          </Typography>
                        </Box>
                      </Stack>
                    </TableCell>

                    {/* Modules */}
                    <TableCell>
                      <Stack
                        direction="row"
                        spacing={0.5}
                        flexWrap="wrap"
                      >
                        {(item.modules || []).map((value) => (
                          <Chip
                            key={value}
                            label={value}
                            size="small"
                            variant="outlined"
                          />
                        ))}
                      </Stack>

                      {item.children > 0 && (
                        <Typography
                          variant="caption"
                          color="text.secondary"
                        >
                          {item.children} subcategories
                        </Typography>
                      )}
                    </TableCell>

                    {/* Linked Items */}
                    <TableCell>{item.items ?? 0}</TableCell>

                    {/* Status */}
                    <TableCell>
                      <Chip
                        label={item.status}
                        size="small"
                        onClick={() => handleStatusChange(item.id)}
                        sx={{
                          cursor: "pointer",
                          backgroundColor:
                            item.status === "Active"
                              ? "#e0f2e9"
                              : "#eeeeee",
                          color:
                            item.status === "Active"
                              ? "#075b49"
                              : "#666666",
                        }}
                      />
                    </TableCell>

                    {/* Last Updated */}
                    <TableCell>{item.date || "-"}</TableCell>
                  </TableRow>
                ))}

                {categoriesToShow.length === 0 && (
                  <TableRow>
                    <TableCell colSpan={5} align="center">
                      No categories found
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        )}

        {/* Pagination */}
        {!loading && !error && (
          <TablePagination
            component="div"
            count={categoriesToShow.length}
            page={page}
            rowsPerPage={rowsPerPage}
            rowsPerPageOptions={[8, 10, 20]}
            onPageChange={(event, newPage) => setPage(newPage)}
            onRowsPerPageChange={(event) => {
              setRowsPerPage(Number(event.target.value));
              setPage(0);
            }}
          />
        )}
      </Card>

      {/* Create Category Dialog */}
      <Dialog
        open={openCreate}
        onClose={() => setOpenCreate(false)}
        fullWidth
        maxWidth="sm"
      >
        <DialogTitle>Create Category</DialogTitle>

        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <TextField
              label="Category Name"
              fullWidth
              value={newCategoryName}
              onChange={(event) =>
                setNewCategoryName(event.target.value)
              }
            />

            <TextField
              label="Category Slug"
              fullWidth
              value={newCategorySlug}
              onChange={(event) =>
                setNewCategorySlug(event.target.value)
              }
            />

            <FormControl fullWidth>
              <Select
                value={newCategoryModule}
                onChange={(event) =>
                  setNewCategoryModule(event.target.value)
                }
              >
                <MenuItem value="Dining">Dining</MenuItem>
                <MenuItem value="Events">Events</MenuItem>
                <MenuItem value="Activities">Activities</MenuItem>
                <MenuItem value="Sports">Sports</MenuItem>
              </Select>
            </FormControl>

            <FormControl fullWidth>
              <Select
                value={newCategoryStatus}
                onChange={(event) =>
                  setNewCategoryStatus(event.target.value)
                }
              >
                <MenuItem value="Active">Active</MenuItem>
                <MenuItem value="Inactive">Inactive</MenuItem>
              </Select>
            </FormControl>
          </Stack>
        </DialogContent>

        <DialogActions sx={{ p: 2 }}>
          <Button
            onClick={() => setOpenCreate(false)}
            color="inherit"
          >
            Cancel
          </Button>

          <Button
            variant="contained"
            onClick={handleSaveCategory}
            sx={{
              backgroundColor: "#075b49",
              textTransform: "none",
            }}
          >
            Save Category
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}

export default Categories;
