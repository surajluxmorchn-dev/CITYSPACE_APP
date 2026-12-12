
package app.dto;

public class PutRequestResponseDto {

    private String message;
    private String requestId;
    private String status;

    public PutRequestResponseDto(
            String message,
            String requestId,
            String status) {
        this.message = message;
        this.requestId = requestId;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
