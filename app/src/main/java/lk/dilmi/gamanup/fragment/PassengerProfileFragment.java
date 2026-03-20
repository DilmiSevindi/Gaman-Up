package lk.dilmi.gamanup.fragment;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.MimeTypeMap;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;
import java.util.UUID;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.FragmentPassengerProfileBinding;
import lk.dilmi.gamanup.model.User;


public class PassengerProfileFragment extends Fragment {

    private FragmentPassengerProfileBinding binding;
    private String passengerMobile;
    private Uri profileImageUri;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseStorage storage;
    // 1. Declare the launcher at the top of your class
    private ActivityResultLauncher<Intent> imagePickLauncher;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentPassengerProfileBinding.inflate(inflater,container,false);
        return binding.getRoot();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 2. Initialize the launcher here (NOT in a click listener)
        imagePickLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        profileImageUri = result.getData().getData(); // Save the URI
                        binding.passengerProfile.setImageURI(profileImageUri); // Show preview
                    }
                }
        );
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        //Load Profile Details
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if(currentUser != null){
            firebaseFirestore.collection("users").document(currentUser.getUid()).get()
                    .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                        @Override
                        public void onSuccess(DocumentSnapshot ds) {
                            if(ds.exists()){
                                User user = ds.toObject(User.class);

                                binding.passengerName.setText(user.getName());
                                binding.passengerEmail.setText(user.getEmail());
                                binding.passengerMobile.setText(user.getMobile());

                                storage.getReference("/"+user.getProfileImage())
                                        .getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                            @Override
                                            public void onSuccess(Uri uri) {
                                                Glide.with(PassengerProfileFragment.this)
                                                        .load(uri)
                                                        .circleCrop()
                                                        .into(binding.passengerProfile);
                                            }
                                        });
                            }
                        }
                    });
        }


        binding.passengerEditButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                imagePickLauncher.launch(intent);
            }
        });

        binding.passengerProfileUpdateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updatePassengerProfile();
            }
        });
    }

    private void updatePassengerProfile() {

        passengerMobile = binding.passengerMobile.getText().toString().trim();
        String phonePattern = "^07[0-9]{8}$";

        if (profileImageUri == null) {
            new SweetAlertDialog(requireContext(), SweetAlertDialog.ERROR_TYPE)
                    .setTitleText("Oops...")
                    .setContentText("Please upload a picture!")
                    .show();
            return;
        }else if(passengerMobile.isEmpty()){
            binding.passengerMobile.setError("Your mobile is empty");
            return;
        } else if (!passengerMobile.matches(phonePattern)) {
            binding.passengerMobile.setError("Invalid Mobile number");
            return;
        }else {
            firebaseAuth = FirebaseAuth.getInstance();
            firebaseFirestore = FirebaseFirestore.getInstance();
            storage = FirebaseStorage.getInstance();

            FirebaseUser currentUser = firebaseAuth.getCurrentUser();
            if(currentUser != null){
                // Start Uploading
                String imageId = "profile_images/" + UUID.randomUUID().toString();
                StorageReference reference = storage.getReference().child(imageId);

                reference.putFile(profileImageUri)
                        .addOnSuccessListener(taskSnapshot -> {
                            // Update Firestore with the NEW image path/ID
                            firebaseFirestore.collection("users")
                                    .document(currentUser.getUid())
                                    .update("mobile", passengerMobile, "profileImage", imageId)
                                    .addOnSuccessListener(aVoid -> {
                                        new SweetAlertDialog(requireContext())
                                                .setTitleText("Success")
                                                .setContentText("Your Profile is Updated.")
                                                .show();
                                    });
                        })
                        .addOnFailureListener(e -> {
                            Log.e("UploadError", e.getMessage());
                        });

            }
        }



    }
}