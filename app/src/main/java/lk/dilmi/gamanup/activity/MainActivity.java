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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityMainBinding;
import lk.dilmi.gamanup.model.User;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private FirebaseAuth firebaseAuth;

    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_waterfall);

        binding.main.setLayoutAnimation(controller);

        binding.main.scheduleLayoutAnimation();

        //go to main registration screen
        binding.redirectBtn.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, MainRegister.class);
            startActivity(intent);

            // Apply transition: (enterAnimation, exitAnimation)
            overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );

            finish();
        });

        //User login ( Both passenger and bus owner)
        binding.signInBtn.setOnClickListener(view -> userSignIn());

        //forget password option
        binding.forgetPasswordTxt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                forgetPassword();
            }
        });

    }

    private void forgetPassword() {
        // Ensure firebaseAuth is initialized
        firebaseAuth = FirebaseAuth.getInstance();

        String email = binding.signInEmail.getText().toString().trim();

        if (email.isEmpty()) {
            binding.signInEmail.setError("Email is required");
            binding.signInEmail.requestFocus();
            return;
        }

        // Add this to ensure the email is valid before hitting Firebase
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.signInEmail.setError("Enter a valid email");
            return;
        }

        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity.this, "Reset link sent!", Toast.LENGTH_SHORT).show();
                        // Don't finish() here if the user hasn't successfully reset their password yet
                    } else {
                        // This will tell you exactly why it's failing (e.g., internet, invalid user)
                        Toast.makeText(MainActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }


    private void userSignIn() {

        firebaseAuth = FirebaseAuth.getInstance();

        firebaseFirestore = FirebaseFirestore.getInstance();

        String email = binding.signInEmail.getText().toString().trim();
        String password = binding.signInPassword.getText().toString().trim();

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";


        if(email.isEmpty()){
            binding.signInEmail.setError("Email is required");
            binding.signInEmail.requestFocus();
            return;
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            binding.signInEmail.setError("Please enter valid email");
            binding.signInEmail.requestFocus();
            return;
        }

        if(password.isEmpty()){
            binding.signInPassword.setError("Password required");
            binding.signInPassword.requestFocus();
            return;
        }

        if(!password.matches(passwordPattern)){
            binding.signInPassword.setError("Password must contain uppercase, lowercase, number and special character");
            binding.signInPassword.requestFocus();
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    Toast.makeText(MainActivity.this, "Logged in", Toast.LENGTH_SHORT).show();
                    FirebaseUser user = firebaseAuth.getCurrentUser();
                    checkUserRole(user.getUid());
                }
            }
        });

    }

    private void checkUserRole(String uid) {
        firebaseFirestore.collection("users").document(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot ds) {
                        if(ds.exists()){
                            String role = ds.getString("role");

                            if(role.equals("passenger")){
                                Intent intent = new Intent(MainActivity.this, HumanVerificationActivity.class);
                                startActivity(intent);
                            } else if (role.equals("bus_owner")) {
                                Intent intent = new Intent(MainActivity.this, BusOwnerActivity.class);
                                startActivity(intent);
                            }

                            finish();
                        }
                    }
                });
    }




}