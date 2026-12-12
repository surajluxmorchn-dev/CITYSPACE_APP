package app.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import app.dto.VendorResponse;
import app.entity.AdminVendor;

@Component
public class TotalVendorsMapper {

    public VendorResponse toResponse(AdminVendor vendor) {

        VendorResponse response = new VendorResponse();

        response.setId(vendor.getId());
        response.setVendorCode(vendor.getVendorCode());
        response.setVendorName(vendor.getVendorName());
        response.setContactName(vendor.getContactName());
        response.setEmail(vendor.getEmail());
        response.setPhone(vendor.getPhone());
        response.setCategory(vendor.getCategory());
        response.setCity(vendor.getCity());
        response.setStatus(vendor.getStatus());
        response.setJoiningDate(vendor.getJoiningDate());
        response.setApproved(vendor.getApproved());

        return response;
    }

    public List<VendorResponse> toResponseList(
            List<AdminVendor> vendors) {

        return vendors.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
