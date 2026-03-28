package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.RelatedRouteAdapter;
import lk.dilmi.gamanup.adapter.SavedRouteAdapter;
import lk.dilmi.gamanup.adapter.SearchResultAdapter;
import lk.dilmi.gamanup.databinding.FragmentPassengerHomeBinding;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.Trip;

public class PassengerHomeFragment extends Fragment {

    private FragmentPassengerHomeBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentPassengerHomeBinding.inflate(inflater,container,false);
        return binding.getRoot();


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String etFrom = binding.etFrom.getText().toString().trim();
                String etTo = binding.etTo.getText().toString().trim();

                if (etFrom.isEmpty() || etTo.isEmpty()) {
                    Toast.makeText(getContext(), "Please enter both locations", Toast.LENGTH_SHORT).show();
                    return;
                }
                searchBuses(etFrom,etTo);
            }
        });
    }

    private void searchBuses(String from, String to) {
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false);

        binding.searchResult.itemSectionContainer.setLayoutManager(layoutManager);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // 1. Search for TRIPS that match the user input EXACTLY
        db.collection("trips")
                .whereEqualTo("from", from.trim())
                .whereEqualTo("to", to.trim())
                .get()
                .addOnSuccessListener(tripSnapshots -> {
                    if (tripSnapshots.isEmpty()) {
                        new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                                .setTitleText("Oops...")
                                .setContentText("No trips found for this route")
                                .show();
                        return;
                    }

                    List<Trip> tempTripList = new ArrayList<>();
                    List<Task<DocumentSnapshot>> busTasks = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : tripSnapshots) {
                        Trip trip = doc.toObject(Trip.class);
                        trip.setDocumentId(doc.getId()); // Ensure ID is set
                        tempTripList.add(trip);

                        // 2. Prepare a request for the BUS details using busNumber
                        // Note: Assuming busNumber is the Document ID in your 'buses' collection
                        busTasks.add(db.collection("buses").document(trip.getBusNumber()).get());
                    }

                    // 3. Wait for all Bus detail requests to finish
                    Tasks.whenAllSuccess(busTasks).addOnSuccessListener(allBusResults -> {
                        List<BusWithTrips> searchResults = new ArrayList<>();

                        for (int i = 0; i < allBusResults.size(); i++) {
                            DocumentSnapshot busDoc = (DocumentSnapshot) allBusResults.get(i);
                            Trip currentTrip = tempTripList.get(i);

                            if (busDoc.exists()) {
                                Bus bus = busDoc.toObject(Bus.class);
                                // Set the ID manually if needed (bus.setBusNumber(busDoc.getId()))

                                // 4. Combine them into your existing model
                                searchResults.add(new BusWithTrips(bus, currentTrip));
                            }
                        }

                        SearchResultAdapter adapter = new SearchResultAdapter(searchResults,busWithTrips -> {
                            Bundle bundle = new Bundle();
//                            Bus bus = busWithTrips.getBus();
                            bundle.putString("busNumber",busWithTrips.getBus().getBusNumber());
                            Log.d("BUSNO", "searchBuses: "+busWithTrips.getBus().getBusNumber());
                            bundle.putString("tripId",busWithTrips.getTrips().getTripId());
                            Log.d("TRIP", "searchBuses: "+busWithTrips.getTrips().getDocumentId());

                            BusDetailsFragment busDetailsFragment = new BusDetailsFragment();
                            busDetailsFragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.passenger_fragment_container,busDetailsFragment)
                                    .addToBackStack(null)
                                    .commit();
                        });
                        binding.searchResult.itemSectionTitle.setText("Search Results");
                        binding.searchResult.itemSectionContainer.setAdapter(adapter);
                    });
                })
                .addOnFailureListener(e -> Log.e("SEARCH_ERROR", e.getMessage()));
    }




}