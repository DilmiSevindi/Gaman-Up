package lk.dilmi.gamanup.fragment;

import static android.app.Activity.RESULT_OK;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.dilmi.gamanup.databinding.FragmentBusOwnerMyBusesBinding;

public class BusOwnerMyBusesFragment extends Fragment {

    private FragmentBusOwnerMyBusesBinding binding;
    private List<Uri> imageUris = new ArrayList<>();
    private Uri licenseImageUri;
    private FirebaseFirestore db;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> pickLicenseImageLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        handleSelection(result.getData());
                    }
                }
        );

        pickLicenseImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        handleLicenseSelection(result.getData());
                    }
                }
        );
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBusOwnerMyBusesBinding.inflate(inflater,container, false);
        return binding.getRoot();



    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fetchBusCategories();

        binding.btnSelectImages.setOnClickListener(v -> {
            pickImages();
        });

        binding.driverLicenseImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickLicenseImage();
            }
        });



    }

    private void fetchBusCategories() {
        db = FirebaseFirestore.getInstance();
        List<String> categories = new ArrayList<>();

        db.collection("buscategories")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        categories.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Assuming your field in Firestore is named "name"
                            String categoryName = document.getString("name");
                            if (categoryName != null) {
                                categories.add(categoryName);
                            }
                        }

                        // Setup the adapter with a standard Material layout
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                requireContext(),
                                android.R.layout.simple_dropdown_item_1line,
                                categories
                        );

                        // Bind the adapter to your AutoCompleteTextView
                        binding.busCategoryDropdown.setAdapter(adapter);
                    } else {
                        Toast.makeText(getContext(), "Failed to load categories", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void pickLicenseImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        // No "EXTRA_ALLOW_MULTIPLE" here because we only want one
        pickLicenseImageLauncher.launch(Intent.createChooser(intent, "Select License Image"));
    }

    private void handleLicenseSelection(Intent data) {
        if (data.getData() != null) {
            licenseImageUri = data.getData();
            // Show in the License ImageView immediately
            Glide.with(this)
                    .load(licenseImageUri)
                    .centerCrop()
                    .into(binding.driverLicenseImg);
        }
    }

    private void handleSelection(Intent data) {
        imageUris.clear();
        if (data.getClipData() != null) {
            int count = data.getClipData().getItemCount();
            for (int i = 0; i < Math.min(count, 3); i++) {
                imageUris.add(data.getClipData().getItemAt(i).getUri());
            }
        } else if (data.getData() != null) {
            imageUris.add(data.getData());
        }
        updateUI();
    }

    private void pickImages(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        pickImageLauncher.launch(Intent.createChooser(intent, "Select 3 Images"));
    }

    private void updateUI() {
        ImageView[] views = {binding.imgBus1, binding.imgBus2, binding.imgBus3};

        // Reset images
        for (ImageView v : views) v.setImageDrawable(null);

        // Use Glide to load selected URIs into ImageViews
        for (int i = 0; i < imageUris.size(); i++) {
            Glide.with(this)
                    .load(imageUris.get(i))
                    .centerCrop()
                    .into(views[i]);
        }

        if (imageUris.size() < 3) {
            Toast.makeText(getContext(), "Please select exactly 3 images.", Toast.LENGTH_SHORT).show();
        }
    }
}