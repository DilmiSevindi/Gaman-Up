package lk.dilmi.gamanup.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Bus {
    private String busId;
    private String ownerId;
    private String busName;
    private String busNumber;
    private String busCategory;
    private int totalSeats;
    private List<String> busImageUrls;

    // Driver Details
    private String driverName;
    private String driverLicenseNo;
    private String driverLicenseUrl;
    private String driverMobile;
    private String driverNic;

    // Conductor Details
    private String conductorName;
    private String conductorNic;
    private String conductorMobile;

    private String status;
}
