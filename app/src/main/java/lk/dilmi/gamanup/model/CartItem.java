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
public class CartItem {
    @DocumentId
    private String documentId;
    private String busNumber;
    private String busName;
    private String busImageUrl;
    private String from;
    private String to;
    private String departureTime;
    private String arrivalTime;
    private double pricePerSeat;
    private int quantity;
    private int maxAvailableSeats;
}
