package lk.dilmi.gamanup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.dilmi.gamanup.R;

public class BusDetailsAdapter extends RecyclerView.Adapter<BusDetailsAdapter.BusImageSliderViewHolder>{

    private List<String>images;

    public BusDetailsAdapter(List<String> images) {
        this.images = images;
    }

    @NonNull
    @Override
    public BusImageSliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.bus_image_slider_item,parent,false);
        return new BusImageSliderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BusImageSliderViewHolder holder, int position) {
        Glide.with(holder.itemView.getContext())
                .load(images.get(position))
                .centerCrop()
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    public static class BusImageSliderViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;
        public BusImageSliderViewHolder(@NonNull View itemView) {
            super(itemView);
            this.imageView = itemView.findViewById(R.id.bus_item_slider_image);
        }
    }
}
