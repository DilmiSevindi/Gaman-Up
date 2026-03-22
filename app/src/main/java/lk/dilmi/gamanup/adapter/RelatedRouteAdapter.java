package lk.dilmi.gamanup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.Trip;

public class RelatedRouteAdapter extends RecyclerView.Adapter<RelatedRouteAdapter.ViewHolder>{

    private List<BusWithTrips> busWithTripsList;

    private BusListingAdapter.OnBusItemClickListener listener;


    public RelatedRouteAdapter(List<BusWithTrips> busWithTripsList, BusListingAdapter.OnBusItemClickListener listener) {
        this.busWithTripsList = busWithTripsList;
        this.listener =listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listing_item_buses,
                parent,false);

        return new RelatedRouteAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BusWithTrips item = busWithTripsList.get(position);
        Bus bus = item.getBus();
        Trip trip = item.getTrips(); // This is now a single object

        // Bus Info
        holder.busNumber.setText(bus.getBusNumber());

        Glide.with(holder.itemView.getContext())
                .load(bus.getBusImageUrls().get(0))
                .centerCrop()
                .into(holder.busImage);

        // Trip Info (This will be unique for every card)
        holder.busFrom.setText(trip.getFrom());
        holder.busTo.setText(trip.getTo());
        holder.busDeparture.setText(trip.getDepartureTime());
        holder.busArrival.setText(trip.getArrivalTime());

        double price = trip.getPrice();
        holder.busTicketPrice.setText(String.format("Rs. %.2f", price));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listener!=null){
                    listener.onBusItemClick(item);
                }
            }
        });

    }

    @Override
    public int getItemCount() {
        return busWithTripsList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView busImage;
        TextView busNumber;
        TextView busFrom;
        TextView busTo;
        TextView busDeparture;
        TextView busArrival;
        TextView busTicketPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            busImage = itemView.findViewById(R.id.item_cart_image);
            busNumber = itemView.findViewById(R.id.item_bus_number);
            busFrom = itemView.findViewById(R.id.item_from_location);
            busTo = itemView.findViewById(R.id.item_to_location);
            busDeparture = itemView.findViewById(R.id.item_departure_time);
            busArrival = itemView.findViewById(R.id.item_arrival_time);
            busTicketPrice = itemView.findViewById(R.id.item_cart_price);

        }
    }

    public interface OnBusItemClickListener{
        void onBusItemClick(BusWithTrips busWithTrips);
    }
}