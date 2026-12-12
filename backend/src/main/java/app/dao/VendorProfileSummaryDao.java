package app.dao;

import java.util.List;
import java.util.Map;

public interface VendorProfileSummaryDao {

    List<Map<String, Object>> getLatestKyc();

    List<Map<String, Object>> getLatestGst();

    List<Map<String, Object>> getLatestBank();
}