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

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.BusListingAdapter;
import lk.dilmi.gamanup.databinding.FragmentBusListingBinding;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.Trip;


public class BusListingFragment extends Fragment {

    private FragmentBusListingBinding binding;
    private BusListingAdapter adapter;
    private String id;
    private String busCategoryId;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            busCategoryId = getArguments().getString("categoryName");
            Log.d("My_DEBUG", "Category searched: " + busCategoryId);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBusListingBinding.inflate(inflater,container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.listingRecycler.setLayoutManager(new LinearLayoutManager(getContext()));

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("buses")
                .whereEqualTo("busCategory", busCategoryId)
                .whereEqualTo("status", "active")
                .get()
                .addOnSuccessListener(busSnapshots -> {
                    List<Task<QuerySnapshot>> tripTasks = new ArrayList<>();
                    List<Bus> busList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : busSnapshots) {
                        Bus bus = doc.toObject(Bus.class);
                        id = doc.getId();
                        Log.d("MY DEBUG", "BusId: "+id);
                        busList.add(bus);

                        // Prepare a request for trips belonging to THIS bus ID
                        tripTasks.add(db.collection("trips")
                                .whereEqualTo("busNumber", id)
                                .get());
                    }

                    // Wait for all trip queries to finish
                    Tasks.whenAllSuccess(tripTasks).addOnSuccessListener(allTripResults -> {
                        List<BusWithTrips> combinedList = new ArrayList<>();

                        for (int i = 0; i < allTripResults.size(); i++) {
                            QuerySnapshot tripSnap = (QuerySnapshot) allTripResults.get(i);

                            // 1. Convert the snapshot to a list of Trip objects
                            List<Trip> trips = tripSnap.toObjects(Trip.class);

                            // 2. FILTER: Only add to the list if there is at least one trip
                            if (trips != null && !trips.isEmpty()) {

                                for (Trip singleTrip : trips) {
                                    combinedList.add(new BusWithTrips(busList.get(i), singleTrip));
                                }

                                Log.d("MY DEBUG", "Added Bus: " + busList.get(i).getBusNumber() +
                                        " with " + trips.size() + " routes.");
                            }
                        }

                        // 3. Update UI
                        adapter = new BusListingAdapter(combinedList,busWithTrips -> {
                            Bundle bundle = new Bundle();
                            Bus bus = busWithTrips.getBus();
                            bundle.putString("busNumber",bus.getBusNumber());

                            BusDetailsFragment fragment = new BusDetailsFragment();
                            fragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.passenger_fragment_container,fragment)
                                    .addToBackStack(null)
                                    .commit();
                        });
                        binding.listingRecycler.setAdapter(adapter);
                    });
                });
    }
}