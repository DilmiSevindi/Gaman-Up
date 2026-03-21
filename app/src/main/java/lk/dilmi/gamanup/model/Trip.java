package lk.dilmi.gamanup.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Trip {
    private String tripId;
    private String busNumber;
    private String busOwnerId;

    private String from;
    private String to;

    private String departureTime;
    private int departureMinutes;

    private String arrivalTime;
    private int arrivalMinutes;

    private double price;
    private String status;
}
