package lk.dilmi.gamanup.model;

import com.google.firebase.firestore.DocumentId;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Trip {
    @DocumentId
    private String documentId;

    private String busNumber;
    private String busOwnerId;
    private String tripId;

    private String from;
    private String to;

    private String departureTime;
    private int departureMinutes;

    private String arrivalTime;
    private int arrivalMinutes;

    private double price;
    private String status;

    private String imageStatus;
}
