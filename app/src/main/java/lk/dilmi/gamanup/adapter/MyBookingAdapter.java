package lk.dilmi.gamanup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.Order;

public class MyBookingAdapter extends RecyclerView.Adapter<MyBookingAdapter.ViewHolder>{

    private List<Order> orderListList;

    public MyBookingAdapter(List<Order> orderListList) {
        this.orderListList = orderListList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.e_ticket,
                parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderListList.get(position);

        holder.orderId.setText(order.getOrderId());

        long date = order.getOrderDate();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        String setDate = sdf.format(new Date(date));

        holder.bookingDate.setText(setDate);
        holder.status.setText(order.getStatus());

        Order.Details details = order.getDetails();
        if (details != null) {
            holder.name.setText(details.getFirstName() + " " + details.getLastName());
            holder.mobile.setText(details.getContact());
        }


            Order.OrderItem item = order.getOrderItems().get(0); // Getting the first item

            holder.busNumber.setText(item.getBusNumber());
            holder.from.setText(item.getFrom());
            holder.to.setText(item.getTo());
            holder.departureTime.setText(item.getDepartureTime());
            holder.arrivalTime.setText(item.getArrivalTime());
            holder.seatsCount.setText(String.valueOf(item.getQuantity()));


    }

    @Override
    public int getItemCount() {
        return orderListList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        TextView busNumber;
        TextView bookingDate;
        TextView orderId;
        TextView name;
        TextView mobile;
        TextView from;
        TextView to;
        TextView departureTime;
        TextView arrivalTime;
        TextView seatsCount;
        TextView status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            busNumber = itemView.findViewById(R.id.bus_number);
            bookingDate = itemView.findViewById(R.id.ticket_date);
            orderId = itemView.findViewById(R.id.ticket_booking_id);
            name = itemView.findViewById(R.id.ticket_name);
            mobile = itemView.findViewById(R.id.ticket_mobile);
            from = itemView.findViewById(R.id.ticket_from);
            to = itemView.findViewById(R.id.ticket_to);
            departureTime = itemView.findViewById(R.id.ticket_departure_time);
            arrivalTime= itemView.findViewById(R.id.ticket_arrival_time);
            seatsCount= itemView.findViewById(R.id.seats_count);
            status = itemView.findViewById(R.id.status);
        }
    }
}
