package lk.dilmi.gamanup.fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentCheckoutBinding;
import lk.dilmi.gamanup.listener.FireStoreCallback;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.CartItem;
import lk.dilmi.gamanup.model.Order;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;


public class CheckoutFragment extends Fragment {

    private FragmentCheckoutBinding binding;

    private FirebaseFirestore db;

    private FirebaseAuth firebaseAuth;

    private double total;

    private boolean paymentActive;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCheckoutBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        double shippingCost = 10;

        getCartItems(cartItems -> {
            ArrayList<String> busNumbers = new ArrayList<>();
            cartItems.forEach(cartItem -> {
                busNumbers.add(cartItem.getBusNumber());
            });

            getBusByNumder(busNumbers,data -> {
                double subTotal = 0;

                for(CartItem cartItem : cartItems){
                    Bus bus = data.get(cartItem.getBusNumber());
                    if(bus !=null){
                        subTotal += cartItem.getPricePerSeat() * cartItem.getQuantity();

                    }
                }

                total = subTotal+shippingCost;

                binding.checkoutSubtotal.setText(String.format(Locale.US,"LKR %,.2f",subTotal));
                binding.checkoutShipping.setText(String.format(Locale.US,"LKR %,.2f",shippingCost));
                binding.checkoutTotal.setText(String.format(Locale.US,"LKR %,.2f",total));

                paymentActive = true;

            });

        });

        String uid = firebaseAuth.getCurrentUser().getUid();
        binding.checkoutBtnProceed.setOnClickListener(new View.OnClickListener() {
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

    private void getCartItems(FireStoreCallback<List<CartItem>> callback){

        String uid = firebaseAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).collection("cart")
                .get().addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<CartItem>cartItems = qds.toObjects(CartItem.class);
                        callback.onCallback(cartItems);
                    }
                });

    }

    private void getBusByNumder(List<String>busNumbers, FireStoreCallback<Map<String, Bus>> callback){

        Map<String,Bus>buses = new HashMap<>();

        if (busNumbers == null || busNumbers.isEmpty()){
            callback.onCallback(buses);
            return;

        }

        db.collection("buses")
                .whereIn("busNumber", busNumbers)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {

                        qds.getDocuments().forEach(ds -> {
                            Bus bus = ds.toObject(Bus.class);
                            if (bus != null) {
                                buses.put(bus.getBusNumber(),bus);
                            }
                        });

                        callback.onCallback(buses);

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

    private void saveOrder(StatusResponse statusResponse){
        getCartItems(cartItems -> {

            String uid = firebaseAuth.getCurrentUser().getUid();

            Order order = new Order();
            order.setOrderId(String.valueOf(System.currentTimeMillis()));
            order.setUserId(uid);
            order.setTotalAmount(total);
            order.setStatus("PAID");
            order.setOrderDate(Timestamp.now().toDate().getTime());

            String firstName = binding.firstName.getText().toString();
            String lastName = binding.lastName.getText().toString();
            String email = binding.email.getText().toString();
            String mobile = binding.mobile.getText().toString();
            String departureLocation = binding.city.getText().toString();

            Order.Details details = Order.Details.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(email)
                    .contact(mobile)
                    .depatureLocation(departureLocation)
                    .build();

            order.setDetails(details);


            ArrayList<String> busNumbers = new ArrayList<>();
            cartItems.forEach(cartItem -> {
                busNumbers.add(cartItem.getBusNumber());
            });

            List<Order.OrderItem> orderItems = new ArrayList<>();

            getBusByNumder(busNumbers, data -> {

                for(CartItem cartItem : cartItems){
                   Bus bus = data.get(cartItem.getBusNumber());

                    if(bus !=null){

                        List <Order.OrderItem> attributes = new ArrayList<>();

                        Order.OrderItem orderItem = Order.OrderItem.builder()
                                .busNumber(cartItem.getBusNumber())
                                .departureTime(cartItem.getDepartureTime())
                                .ArrivalTime(cartItem.getArrivalTime())
                                .to(cartItem.getTo())
                                .From(cartItem.getFrom())
                                .unitPrice(0)
                                .quantity(cartItem.getQuantity()).build();

                        orderItems.add(orderItem);

                        //Add orderitem to order object
                        order.setOrderItems(orderItems);

                        db.collection("orders").document().set(order).addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(getContext(), "Order Saved!", Toast.LENGTH_SHORT).show();
                            }
                        });

                        db.collection("users").document(uid).collection("cart")
                                .get()
                                .addOnSuccessListener(qds -> {
                                    qds.getDocuments().forEach(ds -> {
                                        ds.getReference().delete();
                                    });
                                });

                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.passenger_fragment_container, new PassengerHomeFragment())
                                .commit();
                    }

                }
            });



        });
    }
}