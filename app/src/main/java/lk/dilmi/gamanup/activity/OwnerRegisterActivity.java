package lk.dilmi.gamanup.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityOwnerRegisterBinding;
import lk.dilmi.gamanup.model.User;

public class OwnerRegisterActivity extends AppCompatActivity {

    private ActivityOwnerRegisterBinding binding;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityOwnerRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //animation part
        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_waterfall);
        binding.main.setLayoutAnimation(controller);
        binding.main.scheduleLayoutAnimation();

        binding.ownerBackToLogging.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(OwnerRegisterActivity.this,MainActivity.class);
                startActivity(intent);

                //screen transition animation
                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );

                finish();
            }
        });

        //bus owner registration process
        binding.ownerRegisterBtn.setOnClickListener(view -> busOwnerRegistration());


    }

    private void busOwnerRegistration() {

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();

        String name = binding.ownerName.getText().toString().trim();
        String email = binding.ownerEmail.getText().toString().trim();
        String password = binding.ownerPassword.getText().toString().trim();
        String mobile = binding.ownerMobile.getText().toString().trim();

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

        String phonePattern = "^07[0-9]{8}$";

        if(name.isEmpty()){
            binding.ownerName.setError("Your name is required");
            binding.ownerName.requestFocus();
            return;
        }

        if(email.isEmpty()){
            binding.ownerEmail.setError("Your email is required");
            binding.ownerEmail.requestFocus();
            return;
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            binding.ownerEmail.setError("Please enter valid email");
            binding.ownerEmail.requestFocus();
            return;
        }

        if(password.isEmpty()){
            binding.ownerPassword.setError("Password required");
            binding.ownerPassword.requestFocus();
            return;
        }

        if(!password.matches(passwordPattern)){
            binding.ownerPassword.setError("Password must contain uppercase, lowercase, number and special character");
            binding.ownerPassword.requestFocus();
            return;
        }

        if(mobile.isEmpty()){
            binding.ownerMobile.setError("Mobile number is required");
            binding.ownerMobile.requestFocus();
            return;
        }

        if (!mobile.matches(phonePattern)) {
            binding.ownerMobile.setError("Enter vaild phone number");
            binding.ownerMobile.requestFocus();
            return;
        }

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(task -> {
            if(task.isSuccessful()){

                String uid = task.getResult().getUser().getUid();

                String role = "bus_owner";

                User user = User.builder()
                        .uid(uid)
                        .name(name)
                        .email(email)
                        .mobile(mobile)
                        .role(role).build();

                firebaseFirestore.collection("users").document(uid).set(user)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                new SweetAlertDialog(OwnerRegisterActivity.this, SweetAlertDialog.SUCCESS_TYPE)
                                        .setTitleText("Successfully Registered as a Bus Owner")
                                        .setContentText("Now you can log in as Owner")
                                        .setConfirmText("OK")
                                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismissWithAnimation();

                                                Intent intent = new Intent(OwnerRegisterActivity.this, MainActivity.class);
                                                startActivity(intent);

                                                //screen transition animation
                                                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );

                                                finish();
                                            }
                                        })
                                        .show();



                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {

                            }
                        });

            }
        });

    }
}