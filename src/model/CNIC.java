package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class CNIC {
    private String cnicNumber;
    private String issueDate;
    private String expiryDate;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public CNIC() {}

    public CNIC(String cnicNumber, String issueDate, String expiryDate) {
        this.cnicNumber = cnicNumber;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
    }

    public String getCnicNumber() {
        return cnicNumber;
    }

    public void setCnicNumber(String cnicNumber) {
        this.cnicNumber = cnicNumber;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    // Generates a random 13-digit CNIC number
    public void generateCNIC() {
        Random rand = new Random();
        long num = (long)(rand.nextDouble() * 1_000_000_000_0000L);
        this.cnicNumber = String.format("%013d", num);
        // default issue/expiry as timestamps
        LocalDateTime now = LocalDateTime.now();
        this.issueDate = now.format(TS);
        this.expiryDate = now.plusYears(10).format(TS);
    }
}
