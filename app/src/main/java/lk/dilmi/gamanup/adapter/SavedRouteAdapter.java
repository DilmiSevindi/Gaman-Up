package lk.dilmi.gamanup.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;
import java.util.Locale;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.CartItem;
import lk.dilmi.gamanup.model.Trip;

public class SavedRouteAdapter extends RecyclerView.Adapter<SavedRouteAdapter.ViewHolder>{
    private List<CartItem> cartItems;

    private OnQuantityChangeListener changedListener;
    private OnRemoveListener removeListener;

    public SavedRouteAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    public void setOnQuantityChangeListener(OnQuantityChangeListener listener){
        this.changedListener = listener;
    }

    public void setOnRemoveListener(OnRemoveListener listener){
        this.removeListener =listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.saved_route_item,
                parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("buses")
                .whereEqualTo("busNumber",cartItem.getBusNumber())
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {
                        if(!qds.isEmpty()){

                            int currentPosition = holder.getAbsoluteAdapterPosition();
                            if (currentPosition == RecyclerView.NO_POSITION) {
                                return;
                            }

                            for (QueryDocumentSnapshot document : qds) {
                                Bus bus = document.toObject(Bus.class);
                                Log.d("BUS_DATA", "Found Bus: " + bus.getBusNumber() + " Model: " + bus.getBusName());

                                holder.routeDepartureTime.setText(cartItem.getDepartureTime());
                                holder.routeArrivalTime.setText(cartItem.getArrivalTime());
                                holder.routeFromLocation.setText(cartItem.getFrom());
                                holder.routeToLocation.setText(cartItem.getTo());
                                holder.routeTicketQuantity.setText(String.valueOf(cartItem.getQuantity()));

                                holder.price.setText(String.format(Locale.US,"LKR %,.2f",cartItem.getPricePerSeat()));
                                Log.d("SUCCESS", "PRICE PER SEATS: " + cartItem.getPricePerSeat());

                                Glide.with(holder.itemView.getContext())
                                        .load(cartItem.getBusImageUrl())
                                        .centerCrop()
                                        .into(holder.routeItemImage);

                                holder.routeBtnPlus.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (cartItem.getQuantity() < bus.getTotalSeats()) {
                                            cartItem.setQuantity(cartItem.getQuantity() + 1);
                                            notifyItemChanged(currentPosition);
                                            if (changedListener != null) {
                                                changedListener.onChanged(cartItem);
                                            }
                                        }
                                    }
                                });

                                holder.routeBtnMinus.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (cartItem.getQuantity() > 1) {
                                            cartItem.setQuantity(cartItem.getQuantity() - 1);
                                            notifyItemChanged(currentPosition);
                                            if (changedListener != null) {
                                                changedListener.onChanged(cartItem);
                                            }
                                        }
                                    }
                                });

                                holder.btnRemove.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        int pos = holder.getAbsoluteAdapterPosition();
                                        Log.i("Position", String.valueOf(pos));
                                        if (pos != RecyclerView.NO_POSITION && removeListener != null) {
                                            removeListener.onRemoved(currentPosition);
                                        }
                                    }
                                });

                            }

                        }


                    }
                });


    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView routeItemImage;
        TextView routeDepartureTime;
        TextView routeArrivalTime;
        TextView routeFromLocation;
        TextView routeToLocation;
        TextView routeTicketQuantity;
        TextView price;
        Button routeBtnMinus;
        Button routeBtnPlus;
        ImageView btnRemove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            routeItemImage = itemView.findViewById(R.id.item_cart_image);
            routeDepartureTime = itemView.findViewById(R.id.item_departure_time);
            routeArrivalTime = itemView.findViewById(R.id.item_arrival_time);
            routeFromLocation = itemView.findViewById(R.id.item_from_location);
            routeToLocation = itemView.findViewById(R.id.item_to_location);
            routeTicketQuantity = itemView.findViewById(R.id.item_cart_quantity);
            price = itemView.findViewById(R.id.item_price);

            routeBtnMinus = itemView.findViewById(R.id.item_cart_btn_minus);
            routeBtnPlus = itemView.findViewById(R.id.item_cart_btn_plus);
            btnRemove = itemView.findViewById(R.id.route_delete_btn);

        }
    }

    public interface OnQuantityChangeListener{
        void onChanged(CartItem cartItem);
    }

    public interface OnRemoveListener{
        void onRemoved(int position);
    }
}
