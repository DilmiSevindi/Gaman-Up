package lk.dilmi.gamanup.activity;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.dilmi.gamanup.R;

public class SplashScreenActivity extends AppCompatActivity {

    private FirebaseFirestore firebaseFirestore;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);

            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
            }

        } else {
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }

        setContentView(R.layout.activity_splashscreen);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            ProgressBar progressBar = findViewById(R.id.splashProgressBar);
            progressBar.setVisibility(View.VISIBLE);

            ObjectAnimator animation = ObjectAnimator.ofInt(progressBar, "progress", 0, 100);
            animation.setDuration(4000);
            animation.setInterpolator(new LinearInterpolator());
            animation.start();

        }, 1000);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
//            Intent intent = new Intent(SplashScreenActivity.this, PassengerHomeActivity.class);
//            startActivity(intent);
//            finish();
            checkUserRole();
        }, 5000);


    }

    private void checkUserRole() {
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        if(currentUser != null){
            firebaseFirestore.collection("users").document(currentUser.getUid()).get()
                    .addOnSuccessListener(ds -> {

                        if (ds.exists()) {
                            String role = ds.getString("role");

                            if(role.equals("passenger")){
                                Intent intent = new Intent(SplashScreenActivity.this, PassengerHomeActivity.class);
                                startActivity(intent);
                                finish();
                            } else if (role.equals("bus_owner")) {
                                Intent intent = new Intent(SplashScreenActivity.this, BusOwnerDashboardActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        } else {
                            Log.e("Firestore", "Document does not exist");
                        }

                    }).addOnFailureListener(e -> {
                        Log.e("Firestore", "Error: " + e.getMessage());
                    });
        }else {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }
}