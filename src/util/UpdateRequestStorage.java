package util;

import model.UpdateRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple in-memory storage for update requests.
 * In production, this would be stored in a database.
 */
public class UpdateRequestStorage {
    private static final List<UpdateRequest> requests = new ArrayList<>();

    public static void addRequest(UpdateRequest request) {
        requests.add(request);
    }

    public static List<UpdateRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public static List<UpdateRequest> getPendingRequests() {
        return requests.stream()
            .filter(r -> "PENDING".equals(r.getStatus()))
            .collect(Collectors.toList());
    }

    public static UpdateRequest getRequestById(String requestId) {
        return requests.stream()
            .filter(r -> requestId.equals(r.getRequestId()))
            .findFirst()
            .orElse(null);
    }

    public static boolean updateRequestStatus(String requestId, String status) {
        UpdateRequest request = getRequestById(requestId);
        if (request != null) {
            request.setStatus(status);
            return true;
        }
        return false;
    }
}

