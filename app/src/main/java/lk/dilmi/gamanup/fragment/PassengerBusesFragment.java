package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentPassengerBusesBinding;

public class PassengerBusesFragment extends Fragment {

    private FragmentPassengerBusesBinding binding;


    public PassengerBusesFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_passenger_buses, container, false);
    }
}