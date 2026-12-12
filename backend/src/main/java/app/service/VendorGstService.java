package app.service;

import app.dto.VendorGstRequest;

public interface VendorGstService {

    String submitGst(VendorGstRequest request);
}