package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.SavedRouteAdapter;
import lk.dilmi.gamanup.databinding.FragmentPassengerSavedRouteBinding;
import lk.dilmi.gamanup.model.Bus;
import lk.dilmi.gamanup.model.CartItem;


public class PassengerSavedRouteFragment extends Fragment {

    private FragmentPassengerSavedRouteBinding binding;
    private List<CartItem> cartItems;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentPassengerSavedRouteBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (firebaseAuth.getCurrentUser() != null) {
            String uid = firebaseAuth.getCurrentUser().getUid();

            db.collection("users").document(uid).collection("cart")
                    .get()
                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot qds) {
                            if(!qds.isEmpty()){
                                cartItems = new ArrayList<>();

                                for(DocumentSnapshot ds : qds.getDocuments()){
                                    CartItem cartItem = ds.toObject(CartItem.class);
                                    if(cartItem != null){
                                        cartItems.add(cartItem);
                                    }
                                }

                                LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
                                binding.savedRouteItem.setLayoutManager(layoutManager);

                                SavedRouteAdapter adapter = new SavedRouteAdapter(cartItems);

                                adapter.setOnQuantityChangeListener(cartItem -> {
                                    String documentId = cartItem.getDocumentId();
                                    db.collection("users").document(uid)
                                            .collection("cart").document(documentId)
                                            .update("quantity",cartItem.getQuantity())
                                            .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                @Override
                                                public void onSuccess(Void unused) {
                                                    new SweetAlertDialog(requireContext())
                                                            .setTitleText("Success")
                                                            .setContentText("Your Quantity is Updated.")
                                                            .show();
                                                }
                                            });
                                    updateTotal();
                                });

                                adapter.setOnRemoveListener(position -> {
                                    String documentId = cartItems.get(position).getDocumentId();
                                    db.collection("users").document(uid)
                                            .collection("cart").document(documentId).delete().addOnSuccessListener(unused -> {
                                                cartItems.remove(position);
                                                adapter.notifyItemRemoved(position);
                                                adapter.notifyItemRangeChanged(position,cartItems.size());
                                                updateTotal();
                                                new SweetAlertDialog(requireContext())
                                                        .setTitleText("Success")
                                                        .setContentText("Route has been deleted")
                                                        .show();
                                            });
                                });

                                binding.savedRouteItem.setAdapter(adapter);
                                updateTotal();
                            }
                        }
                    });
        }

        binding.routeBookingBtnProceed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CheckoutFragment checkoutFragment = new CheckoutFragment();
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.passenger_fragment_container,checkoutFragment)
                        .addToBackStack(null)
                        .commit();
            }
        });

    }

    private void updateTotal(){
        if(cartItems == null || cartItems.isEmpty()){
            binding.routeTextTotal.setText(String.format(Locale.US, "LKR %,.2f",0.00));
            return;
        }

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        List<String> busNumber = new ArrayList<>();


        cartItems.forEach(cartItem -> {
            busNumber.add(cartItem.getBusNumber());
        });

        db.collection("buses")
                .whereIn("busNumber", busNumber)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {

                        Map<String, Bus> bustMap = new HashMap<>();

                        qds.getDocuments().forEach(ds -> {
                            Bus bus = ds.toObject(Bus.class);
                            if(bus !=null){
                                bustMap.put(bus.getBusNumber(),bus);
                            }
                        });


                        double total = 0;

                        for(CartItem cartItem : cartItems ){
                            Bus bus = bustMap.get(cartItem.getBusNumber());

                            if(bus != null){
                                total += cartItem.getPricePerSeat()* cartItem.getQuantity();
                            }
                        }

                        binding.routeTextTotal.setText(String.format(Locale.US, "LKR %,.2f", total));

                    }
                });

    }
}