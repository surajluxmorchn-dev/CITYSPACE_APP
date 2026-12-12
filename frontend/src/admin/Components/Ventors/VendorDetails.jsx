
import React, { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import Box from "@mui/material/Box";
import Card from "@mui/material/Card";
import CardContent from "@mui/material/CardContent";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import Button from "@mui/material/Button";

function VendorDetails() {

  const location = useLocation();
  const navigate = useNavigate();

  const [vendor, setVendor] = useState(location.state?.vendor || {});

  return (
    <>
      <Box sx={{ p: 3 }}>

       

        <h1>Vendor Details</h1>

        <Card sx={{ minWidth: 200,
           height:450,
          backgroundColor:'beige' }}>
          <CardContent>

            <Typography variant="h5" sx={{ mb: 3, fontWeight: "bold" }}>
              {vendor.name}
            </Typography>

            <Grid container spacing={3}>

              <Grid size={5}>
                <Typography color="text.secondary"
                sx={{fontWeight:'bold'}}>Vendor ID:</Typography>
                <Typography>{vendor.vendorId}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary" sx={{fontWeight:'bold'}}>Vendor Name:</Typography>
                <Typography>{vendor.name}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary"sx={{fontWeight:'bold'}}>Contact Person:</Typography>
                <Typography>{vendor.contactPerson}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary"sx={{fontWeight:'bold'}}>Email:</Typography>
                <Typography>{vendor.email}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary"sx={{fontWeight:'bold'}}>Phone:
                  
                </Typography>
                <Typography>{vendor.phone}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary"sx={{fontWeight:'bold'}}>Category:</Typography>
                <Typography>{vendor.category}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary" sx={{fontWeight:'bold'}}>
                  City:
                  </Typography>
                <Typography>{vendor.city}</Typography>
              </Grid>

              <Grid size={5}>
                <Typography color="text.secondary" sx={{fontWeight:'bold'}}>Status:</Typography>
                <Typography>{vendor.status}</Typography>
              </Grid>

              <Grid size={4}>
                <Typography color="text.secondary" sx={{fontWeight:'bold'}}>Joining Date:</Typography>
                <Typography>{vendor.joinedDate}</Typography>
              </Grid>

            </Grid>

          </CardContent>
        </Card>

        <Box sx={{mt:2}}>
         <Button
          variant="filled"
          onClick={() => navigate(-1)}
          sx={{ mb: 3 ,backgroundColor:'lightblue',
            fontWeight:'bold'
          
          }}
        >
          Back to Vendor List
        </Button>
      </Box>

      </Box>

      

      
    </>
  );
}

export default VendorDetails;
