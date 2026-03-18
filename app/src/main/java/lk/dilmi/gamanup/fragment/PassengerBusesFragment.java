package lk.dilmi.gamanup.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.List;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.adapter.PassengerBusesAdapter;
import lk.dilmi.gamanup.databinding.FragmentPassengerBusesBinding;
import lk.dilmi.gamanup.model.BusCategory;

public class PassengerBusesFragment extends Fragment {

    private FragmentPassengerBusesBinding binding;
    private PassengerBusesAdapter adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentPassengerBusesBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.passengerCategoryRecyclerView.setLayoutManager(new GridLayoutManager(getContext(),2));

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("buscategories").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        QuerySnapshot result = task.getResult();
                        //List<Category> categories = result.toObjects(Category.class);

                        List<BusCategory> categories = task.getResult().toObjects(BusCategory.class);

                        adapter = new PassengerBusesAdapter(categories,busCategory -> {

                            Bundle bundle = new Bundle();
                            bundle.putString("categoryId", busCategory.getCategoryId());

                            BusListingFragment fragment = new BusListingFragment();
                            fragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.passenger_fragment_container,fragment)
                                    .addToBackStack(null)
                                    .commit();

                        });

                        binding.passengerCategoryRecyclerView.setAdapter(adapter);

                    }
                });

    }
}