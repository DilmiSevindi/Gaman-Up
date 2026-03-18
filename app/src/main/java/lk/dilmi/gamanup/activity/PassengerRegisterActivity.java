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
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import cn.pedant.SweetAlert.SweetAlertDialog;
import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityPassengerRegisterBinding;
import lk.dilmi.gamanup.model.User;

public class PassengerRegisterActivity extends AppCompatActivity {

    private ActivityPassengerRegisterBinding binding;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPassengerRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //animation part
        LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(this, R.anim.layout_waterfall);
        binding.main.setLayoutAnimation(controller);
        binding.main.scheduleLayoutAnimation();

        //Passenger Registration Process
        binding.passengerRegisterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                registerNewPassenger();
            }
        });

        binding.passengerBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(PassengerRegisterActivity.this,MainActivity.class);
                startActivity(intent);

                //screen transition animation
                overridePendingTransition(R.anim.animationnewscreen,R.anim.animeoldscreen );

                finish();

            }
        });

    }

    private void registerNewPassenger() {

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();

        String name = binding.passengerName.getText().toString().trim();
        String email = binding.passengerEmail.getText().toString().trim();
        String password = binding.passengerPassword.getText().toString().trim();
        String confirmPassword = binding.passengerConfirmPassword.getText().toString().trim();

        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";

        if(name.isEmpty()){
            binding.passengerName.setError("Your name is required");
            binding.passengerName.requestFocus();
            return;
        }

        if(email.isEmpty()){
            binding.passengerEmail.setError("Your email is required");
            binding.passengerEmail.requestFocus();
            return;
        }

        if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            binding.passengerEmail.setError("Please enter valid email");
            binding.passengerEmail.requestFocus();
            return;
        }

        if(password.isEmpty()){
            binding.passengerPassword.setError("Password required");
            binding.passengerPassword.requestFocus();
            return;
        }

        if(!password.matches(passwordPattern)){
            binding.passengerPassword.setError("Password must contain uppercase, lowercase, number and special character");
            binding.passengerPassword.requestFocus();
            return;
        }

        if(confirmPassword.isEmpty()){
            binding.passengerConfirmPassword.setError("Confirm password is required");
            binding.passengerConfirmPassword.requestFocus();
            return;
        }

        if(!confirmPassword.equals(password)){
            binding.passengerConfirmPassword.setError("Password and confirm password must be the same");
            binding.passengerConfirmPassword.requestFocus();
            return;
        }

        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(task -> {
            if(task.isSuccessful()){

                String uid = task.getResult().getUser().getUid();

                String role = "passenger";

                User user = User.builder()
                        .uid(uid)
                        .name(name)
                        .email(email)
                        .role(role).build();

                firebaseFirestore.collection("users").document(uid).set(user)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
//                                Toast.makeText(getApplicationContext(), "Passenger Saved", Toast.LENGTH_SHORT).show();
                                new SweetAlertDialog(PassengerRegisterActivity.this, SweetAlertDialog.SUCCESS_TYPE)
                                        .setTitleText("Successfully Registered as a Passenger")
                                        .setContentText("Now you can log in as passenger")
                                        .setConfirmText("OK")
                                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismissWithAnimation();

                                                // Move to your next screen here
                                                Intent intent = new Intent(PassengerRegisterActivity.this, HumanVerificationActivity.class);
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