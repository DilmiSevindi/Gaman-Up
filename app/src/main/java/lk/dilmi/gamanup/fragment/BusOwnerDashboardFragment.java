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
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.RelatedRouteAdapter;
import lk.dilmi.gamanup.databinding.FragmentBusOwnerDashboardBinding;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.Order;
import lk.dilmi.gamanup.model.Trip;


public class BusOwnerDashboardFragment extends Fragment {
    private FragmentBusOwnerDashboardBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth firebaseAuth;
    private String uid;
    private String busNumber;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentBusOwnerDashboardBinding.inflate(inflater,container,false);
        return binding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        uid = firebaseAuth.getCurrentUser().getUid();

        loadBusCount();
        loadTotalIncome();
        loadMyBuses();
        
    }

    private void loadMyBuses() {
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false);

        binding.busOwnerMyBusesSection.itemSectionContainer.setLayoutManager(layoutManager);

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = firebaseAuth.getCurrentUser().getUid();


        db.collection("buses")
                .whereEqualTo("status", "active")
                .whereEqualTo("ownerId",uid)
                .get()
                .addOnSuccessListener(busSnapshots -> {
                    List<Task<QuerySnapshot>> tripTasks = new ArrayList<>();
                    List<Bus> busList = new ArrayList<>();

                    for (QueryDocumentSnapshot doc : busSnapshots) {
                        Bus bus = doc.toObject(Bus.class);
                        busNumber = doc.getId();
                        Log.d("MY DEBUG", "BusId: "+busNumber);
                        busList.add(bus);

                        // Prepare a request for trips belonging to THIS bus ID
                        tripTasks.add(db.collection("trips")
                                .whereEqualTo("busNumber", busNumber)
                                .get());
                    }

                    // Wait for all trip queries to finish
                    Tasks.whenAllSuccess(tripTasks).addOnSuccessListener(allTripResults -> {
                        List<BusWithTrips> combinedList = new ArrayList<>();

                        for (int i = 0; i < allTripResults.size(); i++) {
                            QuerySnapshot tripSnap = (QuerySnapshot) allTripResults.get(i);
                            Bus currentBus = busList.get(i);

                            for (QueryDocumentSnapshot doc : tripSnap) {
                                Trip singleTrip = doc.toObject(Trip.class);
                                singleTrip.setDocumentId(doc.getId());

                                // Adds every trip to the list without checking for a count limit
                                combinedList.add(new BusWithTrips(currentBus, singleTrip));
                            }
                        }

                        // 3. Update UI
                        RelatedRouteAdapter adapter = new RelatedRouteAdapter(combinedList, busWithTrips1 -> {
                            Bundle bundle = new Bundle();
//                            Bus bus = busWithTrips.getBus();
                            bundle.putString("busNumber",busWithTrips1.getBus().getBusNumber());
                            bundle.putString("tripId",busWithTrips1.getTrips().getDocumentId());
                            BusDetailsFragment busDetailsFragment = new BusDetailsFragment();
                            busDetailsFragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.passenger_fragment_container,busDetailsFragment)
                                    .addToBackStack(null)
                                    .commit();

                        });
                        binding.busOwnerMyBusesSection.itemSectionTitle.setText("My Buses");
                        binding.busOwnerMyBusesSection.itemSectionContainer.setAdapter(adapter);

                    });
                });
    }

    private void loadTotalIncome() {
        db.collection("buses").whereEqualTo("ownerId", uid).get()
                .addOnSuccessListener(busSnapshots -> {
                    List<String> ownerBusNumbers = new ArrayList<>();
                    for (DocumentSnapshot doc : busSnapshots) {
                        ownerBusNumbers.add(doc.getString("busNumber"));
                    }

                    if (ownerBusNumbers.isEmpty()) {
                        binding.tvTotalRevenue.setText("LKR 0.00");
                        return;
                    }

                    calculateIncomeFromOrders(ownerBusNumbers);
                });
    }

    private void calculateIncomeFromOrders(List<String> busNumbers) {
        db.collection("orders").get().addOnSuccessListener(orderSnapshots -> {
            double total = 0;
            for (DocumentSnapshot doc : orderSnapshots) {
                Order order = doc.toObject(Order.class);
                if (order != null && order.getOrderItems() != null) {
                    for (Order.OrderItem item : order.getOrderItems()) {
                        if (busNumbers.contains(item.getBusNumber())) {
                            total += order.getTotalAmount();
                            break;
                        }
                    }
                }
            }
            binding.tvTotalRevenue.setText(String.format("LKR %.2f", total));
        });
    }

    private void loadBusCount() {
        db.collection("buses").whereEqualTo("ownerId", uid)
                .count().get(AggregateSource.SERVER)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        binding.tvTotalBuses.setText(String.valueOf(task.getResult().getCount()));
                    }
                });
    }



}