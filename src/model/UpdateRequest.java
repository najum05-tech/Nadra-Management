package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model for citizen update requests.
 */
public class UpdateRequest {
    private String cnic;
    private String citizenName;
    private String requestMessage;
    private String status; // PENDING, APPROVED, REJECTED
    private String requestDate;
    private String requestId;

    public UpdateRequest() {
        this.status = "PENDING";
        this.requestDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public UpdateRequest(String cnic, String citizenName, String requestMessage) {
        this();
        this.cnic = cnic;
        this.citizenName = citizenName;
        this.requestMessage = requestMessage;
        this.requestId = generateRequestId();
    }

    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis();
    }

    // Getters and setters
    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    public String getCitizenName() { return citizenName; }
    public void setCitizenName(String citizenName) { this.citizenName = citizenName; }

    public String getRequestMessage() { return requestMessage; }
    public void setRequestMessage(String requestMessage) { this.requestMessage = requestMessage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
}

