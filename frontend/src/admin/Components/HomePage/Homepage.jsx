// import React, { useEffect, useState } from "react";
// import {
//   Box,
//   Paper,
//   Card,
//   Typography,
//   Button,
//   Switch,
//   Chip,
//   Stack,
//   IconButton,
//   TextField,
//   Dialog,
//   DialogTitle,
//   DialogContent,
//   DialogActions,
// } from "@mui/material";

// import SearchIcon from "@mui/icons-material/Search";
// import ImageIcon from "@mui/icons-material/Image";
// import CategoryIcon from "@mui/icons-material/Category";
// import SportsBasketballIcon from "@mui/icons-material/SportsBasketball";
// import LocalOfferIcon from "@mui/icons-material/LocalOffer";
// import EventIcon from "@mui/icons-material/Event";
// import RestaurantIcon from "@mui/icons-material/Restaurant";
// import DirectionsRunIcon from "@mui/icons-material/DirectionsRun";
// import DragIndicatorIcon from "@mui/icons-material/DragIndicator";
// import KeyboardArrowUpIcon from "@mui/icons-material/KeyboardArrowUp";
// import KeyboardArrowDownIcon from "@mui/icons-material/KeyboardArrowDown";
// import EditIcon from "@mui/icons-material/Edit";

// import {getHomepageSections} from "../../Api/Homepage"



// function HomepageSection() {
//   const [sections, setSections] = useState([]);
//   const [selectedSection, setSelectedSection] = useState(null);

//   // Load JSON Data
//   useEffect(() => {
//   const fetchData = async () => {
//     try {
//       const response = await getHomepageSections();
//       setSections(response.data);
//     } catch (error) {
//       console.error("Error fetching homepage sections:", error);
//     }
//   };

//   fetchData();
// }, []);

//   // Visible Sections Count
//   const visibleCount = sections.filter(
//     (item) => item.enabled
//   ).length;

//   // Enable and Disable Section
//   const handleToggle = (id) => {
//     setSections((prev) =>
//       prev.map((item) =>
//         item.id === id
//           ? { ...item, enabled: !item.enabled }
//           : item
//       )
//     );
//   };

//   // Move Section Up or Down
//   const handleMove = (index, direction) => {
//     const newSections = [...sections];
//     const newIndex = index + direction;

//     if (newIndex < 0 || newIndex >= newSections.length) {
//       return;
//     }

//     const temp = newSections[index];

//     newSections[index] = newSections[newIndex];
//     newSections[newIndex] = temp;

//     setSections(newSections);
//   };

//   // Edit Section
//   const handleSave = () => {
//     if (!selectedSection) return;

//     setSections((prev) =>
//       prev.map((item) =>
//         item.id === selectedSection.id
//           ? selectedSection
//           : item
//       )
//     );

//     setSelectedSection(null);
//   };

//   // Section Icons
//   const getIcon = (icon) => {
//     const icons = {
//       search: <SearchIcon />,
//       banner: <ImageIcon />,
//       category: <CategoryIcon />,
//       turf: <SportsBasketballIcon />,
//       offer: <LocalOfferIcon />,
//       event: <EventIcon />,
//       restaurant: <RestaurantIcon />,
//       activity: <DirectionsRunIcon />,
//     };

//     return icons[icon] || <CategoryIcon />;
//   };

//   // Live Preview
//   const renderPreview = (item) => {
//     if (!item.enabled) return null;

//     // Search Bar
//     if (item.icon === "search") {
//       return (
//         <Paper
//           key={item.id}
//           variant="outlined"
//           sx={{
//             mt: 2,
//             p: 1,
//             display: "flex",
//             alignItems: "center",
//             gap: 1,
//             borderRadius: 2,
//           }}
//         >
//           <SearchIcon fontSize="small" />

//           <Typography variant="caption" color="gray">
//             Search experiences
//           </Typography>
//         </Paper>
//       );
//     }

//     // Hero Banner
//     if (item.icon === "banner") {
//       return (
//         <Box
//           key={item.id}
//           sx={{
//             mt: 2,
//             p: 2,
//             backgroundColor: "#ff7025",
//             color: "white",
//             borderRadius: 3,
//           }}
//         >
//           <Typography variant="caption">
//             Featured
//           </Typography>

//           <Typography variant="body2" sx={{ mt: 1 }}>
//             Diwali Turf Bonanza - Flat 25% off
//           </Typography>
//         </Box>
//       );
//     }

//     // Browse Categories
//     if (item.icon === "category") {
//       return (
//         <Box key={item.id} sx={{ mt: 2 }}>
//           <Typography
//             variant="subtitle2"
//             sx={{ fontWeight: "bold" }}
//           >
//             Browse by category
//           </Typography>

//           <Box
//             sx={{
//               display: "grid",
//               gridTemplateColumns: "repeat(2, 1fr)",
//               gap: 1,
//               mt: 1,
//             }}
//           >
//             {["Turfs", "Dining", "Events", "Activities"].map(
//               (name, index) => (
//                 <Paper
//                   key={name}
//                   variant="outlined"
//                   sx={{
//                     p: 1.5,
//                     textAlign: "center",
//                     borderRadius: 2,
//                   }}
//                 >
//                   {getIcon(
//                     ["turf", "restaurant", "event", "activity"][index]
//                   )}

//                   <Typography
//                     variant="caption"
//                     display="block"
//                     sx={{ fontWeight: "bold" }}
//                   >
//                     {name}
//                   </Typography>
//                 </Paper>
//               )
//             )}
//           </Box>
//         </Box>
//       );
//     }

//     // Other Sections
//     return (
//       <Box
//         key={item.id}
//         sx={{
//           mt: 2,
//           p: 1.5,
//           backgroundColor:
//             item.icon === "offer" ? "#ff7025" : "#e9f5e5",
//           color:
//             item.icon === "offer" ? "white" : "#24572c",
//           borderRadius: 2,
//         }}
//       >
//         <Typography variant="body2" fontWeight="bold">
//           {item.title}
//         </Typography>
//       </Box>
//     );
//   };

//   return (
//     <Box sx={{ p: 2, backgroundColor: "#f8faf8" }}>

//       {/* Page Heading */}
//       <Box sx={{ mb: 2 }}>
//         <Typography variant="body2" color="text.secondary">
//           Content Management / Homepage Sections
//         </Typography>

//         <Typography
//           variant="h5"
//           sx={{ fontWeight: "bold", color: "#24572c" }}
//         >
//           Homepage Sections
//         </Typography>

//         <Typography variant="body2">
//           Choose which sections appear on the home screen and in what order.
//         </Typography>
//       </Box>

//       {/* Main Content */}
//       <Box
//         sx={{
//           display: "grid",
//           gridTemplateColumns: {
//             xs: "1fr",
//             md: "2fr 1fr",
//           },
//           gap: 2,
//           alignItems: "start",
//         }}
//       >

//         {/* Left Section List */}
//         <Paper sx={{ p: 2, borderRadius: 3 }}>

//           <Typography
//             variant="h6"
//             sx={{ fontWeight: "bold", color: "#24572c" }}
//           >
//             Sections
//           </Typography>

//           <Typography variant="caption" color="text.secondary">
//             {visibleCount} of {sections.length} sections visible.
//             Drag the handle or use arrows to reorder.
//           </Typography>

//           {/* Section Cards */}
//           <Stack spacing={1.5} sx={{ mt: 2 }}>

//             {sections.map((item, index) => (
//               <Card
//                 key={item.id}
//                 variant="outlined"
//                 sx={{
//                   p: 1.5,
//                   borderRadius: 2,
//                   backgroundColor:
//                     item.enabled ? "#f1faed" : "#ffffff",
//                 }}
//               >
//                 <Stack
//                   direction="row"
//                   spacing={1}
//                   alignItems="center"
//                 >

//                   {/* Reorder Buttons */}
//                   <Box>
//                     <DragIndicatorIcon sx={{ color: "gray" }} />

//                     <Stack>
//                       <IconButton
//                         size="small"
//                         onClick={() => handleMove(index, -1)}
//                         disabled={index === 0}
//                       >
//                         <KeyboardArrowUpIcon fontSize="small" />
//                       </IconButton>

//                       <IconButton
//                         size="small"
//                         onClick={() => handleMove(index, 1)}
//                         disabled={index === sections.length - 1}
//                       >
//                         <KeyboardArrowDownIcon fontSize="small" />
//                       </IconButton>
//                     </Stack>
//                   </Box>

//                   {/* Section Icon */}
//                   <Box
//                     sx={{
//                       color: "#246b30",
//                       display: "flex",
//                       alignItems: "center",
//                       justifyContent: "center",
//                       minWidth: 40,
//                     }}
//                   >
//                     {getIcon(item.icon)}
//                   </Box>

//                   {/* Section Details */}
//                   <Box sx={{ flexGrow: 1, minWidth: 0 }}>

//                     <Typography
//                       variant="subtitle2"
//                       sx={{ fontWeight: "bold" }}
//                     >
//                       {item.title}
//                     </Typography>

//                     <Typography
//                       variant="caption"
//                       display="block"
//                       color="text.secondary"
//                     >
//                       {item.description}
//                     </Typography>

//                     <Stack
//                       direction="row"
//                       spacing={0.5}
//                       flexWrap="wrap"
//                       useFlexGap
//                       sx={{ mt: 0.5 }}
//                     >
//                       <Chip
//                         label={item.layout}
//                         size="small"
//                         sx={{
//                           backgroundColor: "#d8efd2",
//                           fontSize: 10,
//                         }}
//                       />

//                       <Chip
//                         label={item.platform}
//                         size="small"
//                         variant="outlined"
//                         sx={{ fontSize: 10 }}
//                       />

//                       <Chip
//                         label={item.count}
//                         size="small"
//                         variant="outlined"
//                         sx={{ fontSize: 10 }}
//                       />
//                     </Stack>

//                   </Box>

//                   {/* Edit Button */}
//                   <Button
//                     size="small"
//                     variant="outlined"
//                     startIcon={<EditIcon />}
//                     onClick={() => setSelectedSection({ ...item })}
//                   >
//                     Edit
//                   </Button>

//                   {/* Enable Switch */}
//                   <Switch
//                     size="small"
//                     checked={Boolean(item.enabled)}
//                     onChange={() => handleToggle(item.id)}
//                   />

//                 </Stack>
//               </Card>
//             ))}

//           </Stack>
//         </Paper>

//         {/* Right Live Preview */}
//         <Paper
//           sx={{
//             p: 2,
//             borderRadius: 3,
//             position: "sticky",
//             top: 20,
//           }}
//         >

//           <Typography
//             variant="h6"
//             sx={{ fontWeight: "bold", color: "#24572c" }}
//           >
//             Live Preview
//           </Typography>

//           <Box
//             sx={{
//               mt: 2,
//               p: 1.5,
//               border: "3px solid #222",
//               borderRadius: 4,
//               backgroundColor: "white",
//               maxWidth: 300,
//               mx: "auto",
//             }}
//           >
//             {sections.map((item) => renderPreview(item))}
//           </Box>

//         </Paper>

//       </Box>

//       {/* Edit Dialog */}
//       <Dialog
//         open={Boolean(selectedSection)}
//         onClose={() => setSelectedSection(null)}
//         fullWidth
//         maxWidth="sm"
//       >
//         <DialogTitle>Edit Homepage Section</DialogTitle>

//         {selectedSection && (
//           <DialogContent>
//             <TextField
//               fullWidth
//               label="Section Name"
//               margin="normal"
//               value={selectedSection.title || ""}
//               onChange={(e) =>
//                 setSelectedSection({
//                   ...selectedSection,
//                   title: e.target.value,
//                 })
//               }
//             />

//             <TextField
//               fullWidth
//               label="Description"
//               margin="normal"
//               value={selectedSection.description || ""}
//               onChange={(e) =>
//                 setSelectedSection({
//                   ...selectedSection,
//                   description: e.target.value,
//                 })
//               }
//             />
//           </DialogContent>
//         )}

//         <DialogActions>
//           <Button onClick={() => setSelectedSection(null)}>
//             Cancel
//           </Button>

//           <Button
//             variant="contained"
//             onClick={handleSave}
//             disabled={!selectedSection}
//           >
//             Save
//           </Button>
//         </DialogActions>
//       </Dialog>

//     </Box>
//   );
// }

// export default HomepageSection;




import React, { useEffect, useState } from "react";
import {
  Box,
  Paper,
  Card,
  Typography,
  Button,
  Switch,
  Chip,
  Stack,
  IconButton,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
} from "@mui/material";

import SearchIcon from "@mui/icons-material/Search";
import ImageIcon from "@mui/icons-material/Image";
import CategoryIcon from "@mui/icons-material/Category";
import SportsBasketballIcon from "@mui/icons-material/SportsBasketball";
import LocalOfferIcon from "@mui/icons-material/LocalOffer";
import EventIcon from "@mui/icons-material/Event";
import RestaurantIcon from "@mui/icons-material/Restaurant";
import DirectionsRunIcon from "@mui/icons-material/DirectionsRun";
import DragIndicatorIcon from "@mui/icons-material/DragIndicator";
import KeyboardArrowUpIcon from "@mui/icons-material/KeyboardArrowUp";
import KeyboardArrowDownIcon from "@mui/icons-material/KeyboardArrowDown";
import EditIcon from "@mui/icons-material/Edit";

import {
  getHomepageSections,
  updateHomepageSectionStatus,
  reorderHomepageSections,
  updateHomepageSection,
} from "../../Api/Homepage";

function HomepageSection() {
  const [sections, setSections] = useState([]);
  const [selectedSection, setSelectedSection] = useState(null);

  // Load Homepage Sections
  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await getHomepageSections();

        setSections(response.data);
      } catch (error) {
        console.error("Error fetching homepage sections:", error);
      }
    };

    fetchData();
  }, []);

  // Visible Sections Count
  const visibleCount = sections.filter(
    (item) => item.enabled
  ).length;

  // Enable and Disable Section
  const handleToggle = async (id) => {
    const section = sections.find((item) => item.id === id);

    if (!section) return;

    const newStatus = !section.enabled;

    try {
      await updateHomepageSectionStatus(id, newStatus);

      setSections((prev) =>
        prev.map((item) =>
          item.id === id
            ? { ...item, enabled: newStatus }
            : item
        )
      );
    } catch (error) {
      console.error("Error updating homepage section status:", error);
      alert("Failed to update section status.");
    }
  };

  // Move Section Up or Down
  const handleMove = async (index, direction) => {
    const newSections = [...sections];
    const newIndex = index + direction;

    if (newIndex < 0 || newIndex >= newSections.length) {
      return;
    }

    // Swap Sections
    const temp = newSections[index];

    newSections[index] = newSections[newIndex];
    newSections[newIndex] = temp;

    // Get Updated Section IDs
    const sectionIds = newSections.map((item) => item.id);

    try {
      // Save Reorder to Backend
      await reorderHomepageSections(sectionIds);

      // Update UI After Successful API
      setSections(newSections);
    } catch (error) {
      console.error("Error reordering homepage sections:", error);
      alert("Failed to reorder homepage sections.");
    }
  };

  // Edit Section
  const handleSave = async () => {
    if (!selectedSection) return;

    try {
      // Update Section in Backend
      await updateHomepageSection(
        selectedSection.id,
        selectedSection
      );

      // Update Local State
      setSections((prev) =>
        prev.map((item) =>
          item.id === selectedSection.id
            ? selectedSection
            : item
        )
      );

      // Close Dialog
      setSelectedSection(null);
    } catch (error) {
      console.error("Error updating homepage section:", error);
      alert("Failed to save homepage section.");
    }
  };

  // Section Icons
  const getIcon = (icon) => {
    const icons = {
      search: <SearchIcon />,
      banner: <ImageIcon />,
      category: <CategoryIcon />,
      turf: <SportsBasketballIcon />,
      offer: <LocalOfferIcon />,
      event: <EventIcon />,
      restaurant: <RestaurantIcon />,
      activity: <DirectionsRunIcon />,
    };

    return icons[icon] || <CategoryIcon />;
  };

  // Live Preview
  const renderPreview = (item) => {
    if (!item.enabled) return null;

    // Search Bar
    if (item.icon === "search") {
      return (
        <Paper
          key={item.id}
          variant="outlined"
          sx={{
            mt: 2,
            p: 1,
            display: "flex",
            alignItems: "center",
            gap: 1,
            borderRadius: 2,
          }}
        >
          <SearchIcon fontSize="small" />

          <Typography variant="caption" color="gray">
            Search experiences
          </Typography>
        </Paper>
      );
    }

    // Hero Banner
    if (item.icon === "banner") {
      return (
        <Box
          key={item.id}
          sx={{
            mt: 2,
            p: 2,
            backgroundColor: "#ff7025",
            color: "white",
            borderRadius: 3,
          }}
        >
          <Typography variant="caption">
            Featured
          </Typography>

          <Typography variant="body2" sx={{ mt: 1 }}>
            Diwali Turf Bonanza - Flat 25% off
          </Typography>
        </Box>
      );
    }

    // Browse Categories
    if (item.icon === "category") {
      return (
        <Box key={item.id} sx={{ mt: 2 }}>
          <Typography
            variant="subtitle2"
            sx={{ fontWeight: "bold" }}
          >
            Browse by category
          </Typography>

          <Box
            sx={{
              display: "grid",
              gridTemplateColumns: "repeat(2, 1fr)",
              gap: 1,
              mt: 1,
            }}
          >
            {["Turfs", "Dining", "Events", "Activities"].map(
              (name, index) => (
                <Paper
                  key={name}
                  variant="outlined"
                  sx={{
                    p: 1.5,
                    textAlign: "center",
                    borderRadius: 2,
                  }}
                >
                  {getIcon(
                    ["turf", "restaurant", "event", "activity"][index]
                  )}

                  <Typography
                    variant="caption"
                    display="block"
                    sx={{ fontWeight: "bold" }}
                  >
                    {name}
                  </Typography>
                </Paper>
              )
            )}
          </Box>
        </Box>
      );
    }

    // Other Sections
    return (
      <Box
        key={item.id}
        sx={{
          mt: 2,
          p: 1.5,
          backgroundColor:
            item.icon === "offer" ? "#ff7025" : "#e9f5e5",
          color:
            item.icon === "offer" ? "white" : "#24572c",
          borderRadius: 2,
        }}
      >
        <Typography variant="body2" fontWeight="bold">
          {item.title}
        </Typography>
      </Box>
    );
  };

  return (
    <Box sx={{ p: 2, backgroundColor: "#f8faf8" }}>

      {/* Page Heading */}
      <Box sx={{ mb: 2 }}>
        <Typography variant="body2" color="text.secondary">
          Content Management / Homepage Sections
        </Typography>

        <Typography
          variant="h5"
          sx={{ fontWeight: "bold", color: "#24572c" }}
        >
          Homepage Sections
        </Typography>

        <Typography variant="body2">
          Choose which sections appear on the home screen and in what order.
        </Typography>
      </Box>

      {/* Main Content */}
      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: {
            xs: "1fr",
            md: "2fr 1fr",
          },
          gap: 2,
          alignItems: "start",
        }}
      >

        {/* Left Section List */}
        <Paper sx={{ p: 2, borderRadius: 3 }}>

          <Typography
            variant="h6"
            sx={{ fontWeight: "bold", color: "#24572c" }}
          >
            Sections
          </Typography>

          <Typography variant="caption" color="text.secondary">
            {visibleCount} of {sections.length} sections visible.
            Drag the handle or use arrows to reorder.
          </Typography>

          {/* Section Cards */}
          <Stack spacing={1.5} sx={{ mt: 2 }}>

            {sections.map((item, index) => (
              <Card
                key={item.id}
                variant="outlined"
                sx={{
                  p: 1.5,
                  borderRadius: 2,
                  backgroundColor:
                    item.enabled ? "#f1faed" : "#ffffff",
                }}
              >
                <Stack
                  direction="row"
                  spacing={1}
                  alignItems="center"
                >

                  {/* Reorder Buttons */}
                  <Box>
                    <DragIndicatorIcon sx={{ color: "gray" }} />

                    <Stack>
                      <IconButton
                        size="small"
                        onClick={() => handleMove(index, -1)}
                        disabled={index === 0}
                      >
                        <KeyboardArrowUpIcon fontSize="small" />
                      </IconButton>

                      <IconButton
                        size="small"
                        onClick={() => handleMove(index, 1)}
                        disabled={index === sections.length - 1}
                      >
                        <KeyboardArrowDownIcon fontSize="small" />
                      </IconButton>
                    </Stack>
                  </Box>

                  {/* Section Icon */}
                  <Box
                    sx={{
                      color: "#246b30",
                      display: "flex",
                      alignItems: "center",
                      justifyContent: "center",
                      minWidth: 40,
                    }}
                  >
                    {getIcon(item.icon)}
                  </Box>

                  {/* Section Details */}
                  <Box sx={{ flexGrow: 1, minWidth: 0 }}>

                    <Typography
                      variant="subtitle2"
                      sx={{ fontWeight: "bold" }}
                    >
                      {item.title}
                    </Typography>

                    <Typography
                      variant="caption"
                      display="block"
                      color="text.secondary"
                    >
                      {item.description}
                    </Typography>

                    <Stack
                      direction="row"
                      spacing={0.5}
                      flexWrap="wrap"
                      useFlexGap
                      sx={{ mt: 0.5 }}
                    >
                      <Chip
                        label={item.layout}
                        size="small"
                        sx={{
                          backgroundColor: "#d8efd2",
                          fontSize: 10,
                        }}
                      />

                      <Chip
                        label={item.platform}
                        size="small"
                        variant="outlined"
                        sx={{ fontSize: 10 }}
                      />

                      <Chip
                        label={item.count}
                        size="small"
                        variant="outlined"
                        sx={{ fontSize: 10 }}
                      />
                    </Stack>

                  </Box>

                  {/* Edit Button */}
                  <Button
                    size="small"
                    variant="outlined"
                    startIcon={<EditIcon />}
                    onClick={() => setSelectedSection({ ...item })}
                  >
                    Edit
                  </Button>

                  {/* Enable Switch */}
                  <Switch
                    size="small"
                    checked={Boolean(item.enabled)}
                    onChange={() => handleToggle(item.id)}
                  />

                </Stack>
              </Card>
            ))}

          </Stack>
        </Paper>

        {/* Right Live Preview */}
        <Paper
          sx={{
            p: 2,
            borderRadius: 3,
            position: "sticky",
            top: 20,
          }}
        >

          <Typography
            variant="h6"
            sx={{ fontWeight: "bold", color: "#24572c" }}
          >
            Live Preview
          </Typography>

          <Box
            sx={{
              mt: 2,
              p: 1.5,
              border: "3px solid #222",
              borderRadius: 4,
              backgroundColor: "white",
              maxWidth: 300,
              mx: "auto",
            }}
          >
            {sections.map((item) => renderPreview(item))}
          </Box>

        </Paper>

      </Box>

      {/* Edit Dialog */}
      <Dialog
        open={Boolean(selectedSection)}
        onClose={() => setSelectedSection(null)}
        fullWidth
        maxWidth="sm"
      >
        <DialogTitle>Edit Homepage Section</DialogTitle>

        {selectedSection && (
          <DialogContent>
            <TextField
              fullWidth
              label="Section Name"
              margin="normal"
              value={selectedSection.title || ""}
              onChange={(e) =>
                setSelectedSection({
                  ...selectedSection,
                  title: e.target.value,
                })
              }
            />

            <TextField
              fullWidth
              label="Description"
              margin="normal"
              value={selectedSection.description || ""}
              onChange={(e) =>
                setSelectedSection({
                  ...selectedSection,
                  description: e.target.value,
                })
              }
            />
          </DialogContent>
        )}

        <DialogActions>
          <Button onClick={() => setSelectedSection(null)}>
            Cancel
          </Button>

          <Button
            variant="contained"
            onClick={handleSave}
            disabled={!selectedSection}
          >
            Save
          </Button>
        </DialogActions>
      </Dialog>

    </Box>
  );
}

export default HomepageSection;
