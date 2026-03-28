package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.UUID;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentBusOwnerTripScheduleBinding;
import lk.dilmi.gamanup.model.Trip;


public class BusOwnerTripScheduleFragment extends Fragment {

    private FragmentBusOwnerTripScheduleBinding binding;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore db;
    private int departureMinute, arrivalMinute;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBusOwnerTripScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tripDeparture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showMaterialTimePicker(true);
            }
        });

        binding.tripArrival.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showMaterialTimePicker(false);
            }
        });

        binding.tripSaveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveTrip();
            }
        });
    }

    private void saveTrip() {
        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        String busNumber = binding.tripBusNumber.getText().toString().trim();
        String busFrom = binding.tripFrom.getText().toString().trim();
        String busTo = binding.tripTo.getText().toString().trim();
        String busDepartureTime = binding.tripDeparture.getText().toString().trim();
        String busArrivalTime = binding.tripArrival.getText().toString().trim();
        String busTicketPrice = binding.tripPrice.getText().toString().trim();

        String randomId = UUID.randomUUID().toString();

        if(busNumber.isEmpty()){
            binding.tripBusNumber.setError("Bus number is required");
            binding.tripBusNumber.requestFocus();
            return;
        }

        db.collection("buses")
                .whereEqualTo("busNumber", busNumber)
                .whereEqualTo("ownerId", currentUser.getUid()) // Security: check if it belongs to THEM
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // SUCCESS: The bus exists and belongs to the owner
                        binding.tripBusNumber.setError(null);

                    } else {
                        // FAILURE: Bus not found or belongs to someone else
                        new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Oops...")
                                .setContentText("Invalid bus number please check it again")
                                .show();
                        return;
                    }

                });

        if(busFrom.isEmpty()){
            binding.tripFrom.setError("Location from is required");
            binding.tripFrom.requestFocus();
            return;
        }

        if(busTo.isEmpty()){
            binding.tripTo.setError("Destination is required");
            binding.tripTo.requestFocus();
            return;
        }

        if(busDepartureTime.isEmpty()){
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please Select Departure Time")
                    .show();
            return;
        }

        if(busArrivalTime.isEmpty()){
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please Select Arrival Time")
                    .show();
            return;
        }

        if(busTicketPrice.isEmpty()){
            binding.tripPrice.setError("Trip price is required");
            binding.tripPrice.requestFocus();
            return;
        }

        Trip newTrip = new Trip();
        newTrip.setTripId(randomId);
        newTrip.setBusNumber(busNumber);
        newTrip.setBusOwnerId(currentUser.getUid());
        newTrip.setFrom(busFrom);
        newTrip.setTo(busTo);
        newTrip.setDepartureTime(busDepartureTime);
        newTrip.setDepartureMinutes(departureMinute);
        newTrip.setArrivalTime(busArrivalTime);
        newTrip.setArrivalMinutes(arrivalMinute);
        newTrip.setPrice(Double.parseDouble(busTicketPrice));
        newTrip.setStatus("active");

       db.collection("trips")
                .add(newTrip)
                .addOnSuccessListener(documentReference -> {
                    new SweetAlertDialog(requireContext())
                            .setTitleText("Success")
                            .setContentText("Trip Added Successfully.")
                            .show();
                    clear();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showMaterialTimePicker(boolean isDeparture) {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(12)
                .setMinute(0)
                .setTitleText("Select " + (isDeparture ? "Departure" : "Arrival") + " Time")
                .build();

        picker.show(getParentFragmentManager(), "TIME_PICKER");

        picker.addOnPositiveButtonClickListener(v -> {
            int hour = picker.getHour();
            int minute = picker.getMinute();

            // Convert to 12h format string
            String period = (hour >= 12) ? "PM" : "AM";
            int hourIn12 = (hour > 12) ? hour - 12 : (hour == 0 ? 12 : hour);
            String formattedTime = String.format("%02d:%02d %s", hourIn12, minute, period);

            // Calculate minutes since midnight
            int totalMinutes = (hour * 60) + minute;

            if (isDeparture) {
                binding.tripDeparture.setText(formattedTime);
                departureMinute = totalMinutes;
            } else {
                binding.tripArrival.setText(formattedTime);
                arrivalMinute = totalMinutes;
            }
        });
    }

    private void clear(){
        binding.tripBusNumber.setText("");
        binding.tripFrom.setText("");
        binding.tripTo.setText("");
        binding.tripDeparture.setText("");
        binding.tripArrival.setText("");
        binding.tripPrice.setText("");

    }
}