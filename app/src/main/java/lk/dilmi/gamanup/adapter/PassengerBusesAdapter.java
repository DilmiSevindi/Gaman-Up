package lk.dilmi.gamanup.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;

import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.model.BusCategory;

public class PassengerBusesAdapter extends RecyclerView.Adapter<PassengerBusesAdapter.ViewHolder> {
    private List<BusCategory> busCategoryList;

    private OnBusCategoryClickListener listener;

    private FirebaseStorage storage;


    public PassengerBusesAdapter(List<BusCategory> busCategoryList, OnBusCategoryClickListener listener) {
        this.busCategoryList = busCategoryList;
        this.listener = listener;
        storage = FirebaseStorage.getInstance();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.passenger_item_category_bus, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BusCategory busCategory = busCategoryList.get(position);
        holder.busCategoryName.setText(busCategory.getName());
        Log.d("IMAGE_URL", busCategory.getCategoryImage());

        storage.getReference("/"+busCategory.getCategoryImage())
                .getDownloadUrl().addOnSuccessListener(uri -> {
                    Glide.with(holder.itemView.getContext())
                            .load(uri)
                            .centerCrop()
                            .into(holder.busCategoryImage);
                });

        holder.itemView.setOnClickListener(v -> {

            Animation animation = AnimationUtils.loadAnimation(v.getContext(), R.anim.click_animation);
            v.startAnimation(animation);

            if(listener !=null){
                listener.onBusCategoryClick(busCategory);
            }
        });

    }

    @Override
    public int getItemCount() {
        return busCategoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        ImageView busCategoryImage;
        TextView busCategoryName;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            busCategoryImage = itemView.findViewById(R.id.passenger_category_image);
            busCategoryName = itemView.findViewById(R.id.passenger_category_name);
        }
    }

    public interface OnBusCategoryClickListener{
        void onBusCategoryClick(BusCategory busCategory);
    }
}
