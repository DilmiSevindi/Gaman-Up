package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentBusOwnerBookingBinding;
import lk.dilmi.gamanup.databinding.FragmentPassengerBookingBinding;


public class BusOwnerBookingFragment extends Fragment {
    private FragmentBusOwnerBookingBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBusOwnerBookingBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false);

        binding.busOwnerMyBusesSection.recyclerPassengers.setLayoutManager(layoutManager);
    }
}