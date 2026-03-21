package lk.dilmi.gamanup.fragment;

import static android.app.Activity.RESULT_OK;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentBusOwnerMyBusesBinding;
import lk.dilmi.gamanup.model.Bus;

public class BusOwnerMyBusesFragment extends Fragment {

    private FragmentBusOwnerMyBusesBinding binding;
    private List<Uri> imageUris = new ArrayList<>();
    private Uri licenseImageUri;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseStorage storage;

    private Uri busImg1, busImg2, busImg3;
    private String selectedCategory;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> pickLicenseImageLauncher;
    private List<String> uploadedBusUrls = new ArrayList<>();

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

        binding.busRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addBus();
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

                        binding.busCategoryDropdown.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                            @Override
                            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                                selectedCategory = parent.getItemAtPosition(position).toString();
                            }
                        });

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

        if (imageUris.size() >= 1) busImg1 = imageUris.get(0);
        if (imageUris.size() >= 2) busImg2 = imageUris.get(1);
        if (imageUris.size() >= 3) busImg3 = imageUris.get(2);

        updateUI();
    }

    private void pickImages(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        pickImageLauncher.launch(Intent.createChooser(intent, "Select 3 Images"));
    }

    private void updateUI() {
        ImageView[] busViews = {binding.imgBus1, binding.imgBus2, binding.imgBus3};

        // ONLY reset and update the 3 bus image views
        for (int i = 0; i < busViews.length; i++) {
            if (i < imageUris.size()) {
                Glide.with(this)
                        .load(imageUris.get(i))
                        .centerCrop()
                        .into(busViews[i]);
            } else {
                // Keep the placeholder if no image is selected for this slot
                busViews[i].setImageResource(R.drawable.photo_icon);
            }
        }
    }

    private void addBus() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        String busName = binding.busName.getText().toString().trim();
        String busNumber = binding.busNumber.getText().toString().trim();
        String totalSeats = binding.numberOfBusSeats.getText().toString().trim();

        String driverName = binding.driverName.getText().toString().trim();
        String driverLicenseNumber = binding.driverLicenseNumber.getText().toString().trim();
        String driverMobile = binding.driverMobile.getText().toString().trim();
        String driverNic = binding.driverNic.getText().toString().trim();

        String conductorName = binding.conductorName.getText().toString().trim();
        String conductorNic = binding.contactNic.getText().toString().trim();
        String conductorMobile = binding.conductorMobile.getText().toString().trim();

        String phonePattern = "^07[0-9]{8}$";

        if (busName.isEmpty()) {
            binding.busName.setError("Bus name required");
            binding.busName.requestFocus();
            return;
        }
        if (busNumber.isEmpty()) {
            binding.busNumber.setError("Bus number required");
            binding.busNumber.requestFocus();
            return;
        }
        if (selectedCategory == null || selectedCategory.isEmpty()) {
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please Select Category")
                    .show();
            return;
        }
        if (totalSeats.isEmpty()) {
            binding.numberOfBusSeats.setError("Total seats required");
            binding.numberOfBusSeats.requestFocus();
            return;
        }
        if (busImg1 == null || busImg2 == null || busImg3 == null) {
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please Select all 3 images")
                    .show();
            return;
        }

        if (driverName.isEmpty()) {
            binding.driverName.setError("Driver name required");
            binding.driverName.requestFocus();
            return;
        }
        if (driverLicenseNumber.isEmpty()) {
            binding.driverLicenseNumber.setError("Driver license required");
            binding.driverLicenseNumber.requestFocus();
            return;
        }
        if(licenseImageUri == null){
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please Select License Image")
                    .show();
            return;
        }
        if (driverMobile.isEmpty()) {
            binding.driverMobile.setError("Driver mobile required");
            binding.driverMobile.requestFocus();
            return;
        }
        if (!driverMobile.matches(phonePattern)) {
            binding.driverMobile.setError("Enter vaild phone number");
            binding.driverMobile.requestFocus();
            return;
        }
        if (driverNic.isEmpty()) {
            binding.driverNic.setError("Driver NIC required");
            binding.driverNic.requestFocus();
            return;
        }

        if (conductorName.isEmpty()) {
            binding.conductorName.setError("Conductor name required");
            binding.conductorName.requestFocus();
            return;
        }
        if (conductorNic.isEmpty()) {
            binding.contactNic.setError("Conductor NCI required");
            binding.contactNic.requestFocus();
            return;
        }
        if (conductorMobile.isEmpty()) {
            binding.conductorMobile.setError("Conductor name required");
            binding.driverMobile.requestFocus();
            return;
        }
        if (!conductorMobile.matches(phonePattern)) {
            binding.conductorMobile.setError("Enter vaild phone number");
            binding.conductorMobile.requestFocus();
            return;
        }

        SweetAlertDialog pDialog = new SweetAlertDialog(getContext(), SweetAlertDialog.PROGRESS_TYPE);
        pDialog.getProgressHelper().setBarColor(Color.parseColor("#A5DC86"));
        pDialog.setTitleText("Uploading Images (1/4)...");
        pDialog.setCancelable(false);
        pDialog.show();

        String busNum = binding.busNumber.getText().toString().trim();
        StorageReference storageRef = FirebaseStorage.getInstance().getReference("buses/" + busNum);
        uploadedBusUrls.clear();

        // Step 1: Bus Image 1
        StorageReference ref1 = storageRef.child("bus_1.jpg");
        ref1.putFile(busImg1).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                ref1.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        uploadedBusUrls.add(uri.toString());
                        uploadSecondImage(storageRef, pDialog);
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                pDialog.dismissWithAnimation();
                Toast.makeText(getContext(), "Failed at Image 1: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadSecondImage(StorageReference storageRef, SweetAlertDialog pDialog) {
        pDialog.setTitleText("Uploading Images (2/4)...");
        StorageReference ref2 = storageRef.child("bus_2.jpg");
        ref2.putFile(busImg2).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                ref2.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        uploadedBusUrls.add(uri.toString());
                        uploadThirdImage(storageRef, pDialog);
                    }
                });
            }
        });
    }

    private void uploadThirdImage(StorageReference storageRef, SweetAlertDialog pDialog) {
        pDialog.setTitleText("Uploading Images (3/4)...");
        StorageReference ref3 = storageRef.child("bus_3.jpg");
        ref3.putFile(busImg3).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                ref3.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        uploadedBusUrls.add(uri.toString());
                        uploadLicenseImage(storageRef, pDialog);
                    }
                });
            }
        });
    }

    private void uploadLicenseImage(StorageReference storageRef, SweetAlertDialog pDialog) {
        pDialog.setTitleText("Uploading Images (4/4)...");
        StorageReference refL = storageRef.child("driver_license.jpg");
        refL.putFile(licenseImageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                refL.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        finalFirestoreSave(uploadedBusUrls, uri.toString(), pDialog);
                    }
                });
            }
        });
    }

    private void finalFirestoreSave(List<String> busUrls, String licenseUrl, SweetAlertDialog pDialog) {
        pDialog.setTitleText("Saving to database...");

        Bus busData = Bus.builder()
                .ownerId(FirebaseAuth.getInstance().getUid())
                .busName(binding.busName.getText().toString())
                .busNumber(binding.busNumber.getText().toString())
                .busCategory(selectedCategory)
                .totalSeats(Integer.parseInt(binding.numberOfBusSeats.getText().toString()))
                .busImageUrls(busUrls) // The List<String>
                .driverName(binding.driverName.getText().toString())
                .driverLicenseNo(binding.driverLicenseNumber.getText().toString())
                .driverLicenseUrl(licenseUrl)
                .driverMobile(binding.driverMobile.getText().toString())
                .driverNic(binding.driverNic.getText().toString())
                .conductorName(binding.conductorName.getText().toString())
                .conductorNic(binding.contactNic.getText().toString())
                .conductorMobile(binding.conductorMobile.getText().toString())
                .status("pending")
                .build();

        FirebaseFirestore.getInstance().collection("buses")
                .document(binding.busNumber.getText().toString()) // Use bus number as Doc ID
                .set(busData)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        pDialog.dismissWithAnimation();
                        clearForm();
                        new SweetAlertDialog(requireContext(), SweetAlertDialog.SUCCESS_TYPE)
                                .setTitleText("Success")
                                .setContentText("Bus Registered Successfully!")
                                .show();
                        // Optional: Clear form here
                    }
                });

    }

    private void clearForm() {
        // 1. Clear all EditTexts
        binding.busName.setText("");
        binding.busNumber.setText("");
        binding.numberOfBusSeats.setText("");
        binding.driverName.setText("");
        binding.driverLicenseNumber.setText("");
        binding.driverMobile.setText("");
        binding.driverNic.setText("");
        binding.conductorName.setText("");
        binding.contactNic.setText("");
        binding.conductorMobile.setText("");

        // 2. Clear the Dropdown
        binding.busCategoryDropdown.setText("", false);
        selectedCategory = null;

        // 3. Reset ImageViews to default icon
        binding.imgBus1.setImageResource(R.drawable.photo_icon);
        binding.imgBus2.setImageResource(R.drawable.photo_icon);
        binding.imgBus3.setImageResource(R.drawable.photo_icon);
        binding.driverLicenseImg.setImageResource(R.drawable.photo_icon);

        // 4. Nullify the Uri variables and List
        busImg1 = null;
        busImg2 = null;
        busImg3 = null;
        licenseImageUri = null;
        imageUris.clear();
        uploadedBusUrls.clear();

        // Optional: Request focus on the first field
        binding.busName.requestFocus();
    }
}