package app.dto;

public class GenerateReportRequest extends ReportFilter  {
    private String format;

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }
}