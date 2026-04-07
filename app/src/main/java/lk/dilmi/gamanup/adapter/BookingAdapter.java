package lk.dilmi.gamanup.adapter;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import lk.dilmi.gamanup.databinding.ItemBookingBinding;
import lk.dilmi.gamanup.model.Order;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder>{

    private List<Order> orderList = new ArrayList<>();

    public void setList(List<Order> newList) {
        if (newList == null) return;
        this.orderList = newList;
        // CRITICAL: This tells the UI to refresh itself with the new data!
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingBinding binding = ItemBookingBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BookingViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookingBinding binding;

        public BookingViewHolder(ItemBookingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Order order) {
            // Set Passenger Name from Details
            if (order.getDetails() != null) {
                binding.tvPassengerName.setText(order.getDetails().getFirstName() + " " + order.getDetails().getLastName());

                // Set Call Action
                binding.btnCall.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + order.getDetails().getContact()));
                    v.getContext().startActivity(intent);
                });
            }

            // Set Route & Seat Info from the first OrderItem
            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                Order.OrderItem item = order.getOrderItems().get(0);

                binding.tvRouteInfo.setText(item.getFrom() + " → " + item.getTo());

                int qty = item.getQuantity();
                binding.tvSeatCount.setText(qty + (qty > 1 ? " Seats" : " Seat"));
            }
        }
    }
}
