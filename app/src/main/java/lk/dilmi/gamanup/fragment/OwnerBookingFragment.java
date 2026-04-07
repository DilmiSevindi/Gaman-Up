package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.BookingAdapter;
import lk.dilmi.gamanup.databinding.FragmentOwnerBookingBinding;
import lk.dilmi.gamanup.model.Order;
import lk.dilmi.gamanup.model.Trip;


public class OwnerBookingFragment extends Fragment {

    private FragmentOwnerBookingBinding binding;
    private BookingAdapter adapter;

    // Data Storage
    private List<Order> allOrders = new ArrayList<>();
    private List<Trip> ownerTrips = new ArrayList<>();
    private String currentOwnerId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentOwnerBookingBinding.inflate(inflater, container, false);

        // 1. Get Logged in Owner ID
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentOwnerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        setupRecyclerView();
        loadOwnerTrips(); // Step 1: Load Trips to create Tabs
        loadAllOrders();  // Step 2: Load Orders to fill the list

        return binding.getRoot();
    }



    private void setupRecyclerView() {
        adapter = new BookingAdapter();
        binding.rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvBookings.setAdapter(adapter);
    }
    private void loadOwnerTrips() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Query trips where the busOwnerId matches the logged-in user
        db.collection("trips")
                .whereEqualTo("busOwnerId", currentOwnerId)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    ownerTrips.clear();
                    binding.tabLayoutSlots.removeAllTabs();

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        Trip trip = doc.toObject(Trip.class);
                        if (trip != null) {
                            ownerTrips.add(trip);

                            // Create a Tab for each Trip (Showing Bus No + Time)
                            String tabLabel = trip.getBusNumber() + " (" + trip.getDepartureTime() + ")";
                            TabLayout.Tab tab = binding.tabLayoutSlots.newTab().setText(tabLabel);

                            // Attach the trip object to the tab so we can filter easily later
                            tab.setTag(trip);
                            binding.tabLayoutSlots.addTab(tab);
                        }
                    }

                    setupTabListener();
                });
    }

    private void setupTabListener() {
        binding.tabLayoutSlots.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Trip selectedTrip = (Trip) tab.getTag();
                if (selectedTrip != null) {
                    filterOrders(selectedTrip.getBusNumber(), selectedTrip.getDepartureTime());
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadAllOrders() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // We listen to ALL paid orders
        db.collection("orders")
                .whereEqualTo("status", "PAID")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        allOrders.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            allOrders.add(doc.toObject(Order.class));
                        }

                        // Trigger initial filter for the first tab if it exists
                        if (binding.tabLayoutSlots.getTabCount() > 0) {
                            TabLayout.Tab firstTab = binding.tabLayoutSlots.getTabAt(0);
                            if (firstTab != null && firstTab.getTag() != null) {
                                Trip t = (Trip) firstTab.getTag();
                                filterOrders(t.getBusNumber(), t.getDepartureTime());
                            }
                        }
                    }
                });
    }

    private void filterOrders(String busNo, String depTime) {
        List<Order> filteredList = new ArrayList<>();
        double totalRevenue = 0;

        for (Order order : allOrders) {
            if (order.getOrderItems() != null) {
                for (Order.OrderItem item : order.getOrderItems()) {
                    // Check if this specific order item belongs to this bus AND this time slot
                    if (item.getBusNumber().equals(busNo) &&
                            item.getDepartureTime().equals(depTime)) {

                        filteredList.add(order);
                        totalRevenue += order.getTotalAmount();
                        break;
                    }
                }
            }
        }
        adapter.setList(filteredList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}