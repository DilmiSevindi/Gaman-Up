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
public class Order {
    private String orderId;
    private String userId;
    private double totalAmount;
    private String status;
    private long orderDate;
    private List<OrderItem> orderItems;
    private Details details;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderItem {
        private String busNumber;
        private double unitPrice;
        private int quantity;
        private String departureTime;
        private String ArrivalTime;
        private String From;
        private String to;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Details{
        private String firstName;
        private String lastName;
        private String email;
        private String contact;
        private String depatureLocation;

    }

}
