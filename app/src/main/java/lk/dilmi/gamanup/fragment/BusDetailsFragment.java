package lk.dilmi.gamanup.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.activity.MainActivity;
import lk.dilmi.gamanup.adapter.BusDetailsAdapter;
import lk.dilmi.gamanup.adapter.BusListingAdapter;
import lk.dilmi.gamanup.adapter.RelatedRouteAdapter;
import lk.dilmi.gamanup.databinding.FragmentBusDetailsBinding;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.BusWithTrips;
import lk.dilmi.gamanup.model.CartItem;
import lk.dilmi.gamanup.model.Order;
import lk.dilmi.gamanup.model.Trip;
import lk.dilmi.gamanup.model.User;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class BusDetailsFragment extends Fragment {

    private FragmentBusDetailsBinding binding;
    private String busNumber;
    private String tripId;
    private BusWithTrips busWithTrips;
    private int quantity = 1;
    private int avbQuantity;
    private int newAvailableQty;
    private boolean paymentActive;
    private double price;

    private double total;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            busNumber = getArguments().getString("busNumber");
            Log.d("My_DEBUG", "Bus Numer: " + busNumber);
            tripId = getArguments().getString("tripId");
            Log.d("My_DEBUG", "Trip Id: " + tripId);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentBusDetailsBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("buses")
                .whereEqualTo("busNumber",busNumber)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {
                        if(!qds.isEmpty()){
                            Bus bus = qds.getDocuments().get(0).toObject(Bus.class);
                            busWithTrips = BusWithTrips.builder()
                                    .bus(bus)
                                    .build();

                            db.collection("trips")
                                    .whereEqualTo("tripId",tripId)
                                    .get()
                                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                        @Override
                                        public void onSuccess(QuerySnapshot qds) {
                                            if(!qds.isEmpty()){

                                                Trip trip = qds.getDocuments().get(0).toObject(Trip.class);
                                                busWithTrips.setTrips(trip);

                                                Log.d("TRIP FOUND", "onSuccess: "+busWithTrips.getTrips().getBusNumber());

                                                BusDetailsAdapter adapter = new BusDetailsAdapter(busWithTrips.getBus().getBusImageUrls());
                                                binding.busImageSlider.setAdapter(adapter);

                                                String departureTime = busWithTrips.getTrips().getDepartureTime();
                                                String arrivalTime = busWithTrips.getTrips().getArrivalTime();

                                                String travelTime =  calculateDuration(departureTime, arrivalTime);

                                                binding.txtFrom.setText(busWithTrips.getTrips().getFrom());
                                                binding.txtTo.setText(busWithTrips.getTrips().getTo());
                                                binding.txtDepartureTime.setText(departureTime);
                                                binding.txtArrivalTime.setText(arrivalTime);
                                                binding.hours.setText(travelTime);
                                                binding.busName.setText(busWithTrips.getBus().getBusName());
                                                binding.busNumber.setText(busWithTrips.getBus().getBusNumber());

                                                avbQuantity = busWithTrips.getBus().getTotalSeats();
                                                binding.availableSeats.setText(String.valueOf(avbQuantity));

                                                price = busWithTrips.getTrips().getPrice();
                                                binding.price.setText(String.format("LKR %.2f", price));

                                                total = (quantity * price);


                                            }

                                        }
                                    });
                        }
                    }
                });

                binding.btnMinus.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (quantity > 1){
                            quantity--;
                            binding.seats.setText(String.valueOf(quantity));
                            total = (quantity*price);
//                            binding.price.setText(String.format("LKR %.2f", total));
                        }
                    }
                });

                binding.btnPlus.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (quantity < avbQuantity ){
                            quantity++;
                            binding.seats.setText(String.valueOf(quantity));
                            total = (quantity*price);
//                            binding.price.setText(String.format("LKR %.2f", total));
                        }
                    }
                });
                
                relatedRoutes();


                binding.btnSave.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();

                        if(firebaseAuth.getCurrentUser() == null){
                            Intent intent = new Intent(getActivity(), MainActivity.class);
                            startActivity(intent);
                        }else{
                            String uid = firebaseAuth.getCurrentUser().getUid();

                            CartItem cartItem = CartItem.builder()
                                    .busNumber(busWithTrips.getBus().getBusNumber())
                                    .busName(busWithTrips.getBus().getBusName())
                                    .busImageUrl(busWithTrips.getBus().getBusImageUrls().get(0))
                                    .from(busWithTrips.getTrips().getFrom())
                                    .to(busWithTrips.getTrips().getTo())
                                    .departureTime(busWithTrips.getTrips().getDepartureTime())
                                    .arrivalTime(busWithTrips.getTrips().getArrivalTime())
                                    .pricePerSeat(busWithTrips.getTrips().getPrice())
                                    .quantity(quantity)
                                    .maxAvailableSeats(avbQuantity)
                                    .build();

                            FirebaseFirestore db = FirebaseFirestore.getInstance();
                            db.collection("users").document(uid)
                                    .collection("cart")
                                    .document(tripId) // Prevents duplicates for the same route
                                    .set(cartItem)
                                    .addOnSuccessListener(unused -> {
                                        new SweetAlertDialog(requireContext())
                                                .setTitleText("Success")
                                                .setContentText("Route Saved Successfully.")
                                                .show();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("CART_ERROR", "Failed to add to cart", e);
                                    });


                        }
                    }
                });

                paymentActive = true;
                binding.btnBook.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(paymentActive){
                            InitRequest req = new InitRequest();
                            req.setSandBox(true);

                            req.setMerchantId("1222350");
                            req.setMerchantSecret("MzI1MjcxOTM0MTE5MzY2NDQyMTExMTU4NjM5ODIxMTE1NTY0ODE4NQ==");
                            req.setCurrency("LKR");
                            req.setAmount(total);
                            req.setOrderId("ESOID-001");

                            req.getCustomer().setFirstName("Nimsara");
                            req.getCustomer().setLastName("Gimhan");
                            req.getCustomer().setEmail("nima@gmail.com");
                            req.getCustomer().setPhone("+94771234567");
                            req.getCustomer().getAddress().setAddress("No.1, Galle Road");
                            req.getCustomer().getAddress().setCity("Colombo");
                            req.getCustomer().getAddress().setCountry("Sri Lanka");

                            req.setNotifyUrl("https://gamanup.requestcatcher.com");
                            req.setItemsDescription("good quality item");

                            Intent intent = new Intent(getActivity(), PHMainActivity.class);
                            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

                            payhereLauncher.launch(intent);
                        }
                    }
                });


    }

    private final ActivityResultLauncher<Intent> payhereLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if(result.getResultCode() == Activity.RESULT_OK && result.getData() != null){
                    Intent data  = result.getData();
                    if(data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)){
                        PHResponse<StatusResponse> response = (PHResponse<StatusResponse>)data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

                        if(response != null && response.isSuccess()){
                            StatusResponse statusResponse = response.getData();
                            //Save order to firestore
                            saveOrder(statusResponse);

                            Log.i("PAYHERE","Payment Success!");
                        }else{
                            Log.e("PAYHERE",response.getData().getMessage() );
                        }
                    }
                }else if (result.getResultCode() == Activity.RESULT_CANCELED){
                    Log.e("PAYHERE","Payment Cancelled!");
                }
            });

    private void saveOrder(StatusResponse statusResponse) {
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if(firebaseAuth.getCurrentUser()!=null){
            String uid = firebaseAuth.getCurrentUser().getUid();

            db.collection("trips")
                    .whereEqualTo("tripId",tripId)
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot qds) {
                            if(!qds.isEmpty()){
                                Trip trip = qds.getDocuments().get(0).toObject(Trip.class);

                                Order order = new Order();
                                order.setOrderId(String.valueOf(System.currentTimeMillis()));
                                order.setUserId(uid);
                                order.setTotalAmount(trip.getPrice());
                                order.setStatus("PAID");
                                order.setOrderDate(Timestamp.now().toDate().getTime());

                                db.collection("users")
                                        .whereEqualTo("uid",uid)
                                        .get()
                                        .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                            @Override
                                            public void onSuccess(QuerySnapshot qs) {
                                                User user = qs.getDocuments().get(0).toObject(User.class);
                                                Order.Details details = Order.Details.builder()
                                                        .firstName(user.getName())
                                                        .email(user.getEmail())
                                                        .contact(user.getEmail())
                                                        .depatureLocation(trip.getFrom())
                                                        .build();

                                                order.setDetails(details);

                                                List<Order.OrderItem> orderItems = new ArrayList<>();


                                                Order.OrderItem orderItem = Order.OrderItem.builder()
                                                        .busNumber(trip.getBusNumber())
                                                        .departureTime(trip.getDepartureTime())
                                                        .ArrivalTime(trip.getArrivalTime())
                                                        .to(trip.getTo())
                                                        .From(trip.getFrom())
                                                        .unitPrice(total)
                                                        .quantity(quantity).build();

                                                orderItems.add(orderItem);

                                                //Add orderitem to order object
                                                order.setOrderItems(orderItems);

                                                db.collection("orders").document().set(order).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                    @Override
                                                    public void onSuccess(Void unused) {
                                                        new SweetAlertDialog(requireContext())
                                                                .setTitleText("Success")
                                                                .setContentText("Booking Successfull")
                                                                .show();
//                                                        Toast.makeText(getContext(), "Order Saved!", Toast.LENGTH_SHORT).show();
                                                    }
                                                });

                                                getParentFragmentManager().beginTransaction()
                                                        .replace(R.id.passenger_fragment_container, new PassengerBookingFragment())
                                                        .commit();
                                            }
                                        });

                            }
                        }
                    });

        }
    }


    private void relatedRoutes() {
        LinearLayoutManager layoutManager =
                new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL, false);

        binding.busDetailsTopSellSection.itemSectionContainer.setLayoutManager(layoutManager);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("buses")
                .whereEqualTo("status", "active")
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
                                if (combinedList.size() >= 3) break;

                                Trip singleTrip = doc.toObject(Trip.class);
                                // MANUALLY SET THE ID HERE
                                singleTrip.setDocumentId(doc.getId());

                                combinedList.add(new BusWithTrips(currentBus, singleTrip));
                            }
                        }

                        // 3. Update UI
                        RelatedRouteAdapter adapter = new RelatedRouteAdapter(combinedList,busWithTrips1 -> {
                            Bundle bundle = new Bundle();
//                            Bus bus = busWithTrips.getBus();
                            bundle.putString("busNumber",busWithTrips1.getBus().getBusNumber());
                            bundle.putString("tripId",busWithTrips1.getTrips().getTripId());

                            BusDetailsFragment busDetailsFragment = new BusDetailsFragment();
                            busDetailsFragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.passenger_fragment_container,busDetailsFragment)
                                    .addToBackStack(null)
                                    .commit();

                        });
                        binding.busDetailsTopSellSection.itemSectionTitle.setText("My Buses");
                        binding.busDetailsTopSellSection.itemSectionContainer.setAdapter(adapter);

                    });
                });
    }

    public String calculateDuration(String departure, String arrival) {
        // This matches formats like "08:30 AM"
        SimpleDateFormat format = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        try {
            Date date1 = format.parse(departure);
            Date date2 = format.parse(arrival);

            if (date1 == null || date2 == null) return "0h 0m";

            long difference = date2.getTime() - date1.getTime();

            // If arrival is the next day (e.g., depart 11 PM, arrive 2 AM)
            if (difference < 0) {
                difference += 24 * 60 * 60 * 1000;
            }

            long hours = difference / (1000 * 60 * 60);
            long minutes = (difference / (1000 * 60)) % 60;

            return hours + "h " + minutes + "m";
        } catch (Exception e) {
            e.printStackTrace();
            return "0h 0m";
        }
    }
}