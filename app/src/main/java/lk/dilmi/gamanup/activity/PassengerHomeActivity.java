package lk.dilmi.gamanup.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityPassengerHomeBinding;
import lk.dilmi.gamanup.databinding.SideNavHeaderBinding;
import lk.dilmi.gamanup.fragment.PassengerBookingFragment;
import lk.dilmi.gamanup.fragment.PassengerBusesFragment;
import lk.dilmi.gamanup.fragment.PassengerHomeFragment;
import lk.dilmi.gamanup.fragment.PassengerProfileFragment;
import lk.dilmi.gamanup.fragment.PassengerSavedRouteFragment;
import lk.dilmi.gamanup.model.User;

public class PassengerHomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{

    private ActivityPassengerHomeBinding binding;
    private SideNavHeaderBinding sideNavHeaderBinding;
    private DrawerLayout passengerDrawerLayout;
    private MaterialToolbar passengerToolBar;
    private NavigationView navigationView;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseStorage storage;
    private com.google.firebase.firestore.ListenerRegistration navHeaderListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityPassengerHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View headerView = binding.passengerSideNavView.getHeaderView(0);
        sideNavHeaderBinding = SideNavHeaderBinding.bind(headerView);

        passengerDrawerLayout = binding.passengerDrawerLayout;
        passengerToolBar = binding.passengerToolbar;
        navigationView = binding.passengerSideNavView;

        setSupportActionBar(passengerToolBar);


        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this,
                passengerDrawerLayout,
                passengerToolBar,
                R.string.drawer_open, R.string.drawer_close);

        passengerDrawerLayout.addDrawerListener(toggle);

        toggle.syncState();

        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.ic_launcher_background)
        );

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (passengerDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                    passengerDrawerLayout.closeDrawer(GravityCompat.START);
                }else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    finish();
                }
            }
        });

        navigationView.setNavigationItemSelectedListener(this);

        if (savedInstanceState == null) {
            loadFragment(new PassengerHomeFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_home).setChecked(true);
        }

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();


        //check and load user details
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("all");
            com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic("passengers");
            navHeaderListener = firebaseFirestore.collection("users").document(currentUser.getUid())
                    .addSnapshotListener((ds, e) ->{
                        if (e != null) {
                            Log.e("Firestore", "Listen failed.", e);
                            return;
                        }

                        if (ds!= null && ds.exists()) {
                            User user = ds.toObject(User.class);
                            sideNavHeaderBinding.headerUserName.setText(user.getName());
                            sideNavHeaderBinding.headerUserEmail.setText(user.getEmail());

                            // Update Profile Picture
                            if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                                storage.getReference("/" + user.getProfileImage())
                                        .getDownloadUrl().addOnSuccessListener(uri -> {
                                            // Use Glide to refresh the image instantly
                                            Glide.with(PassengerHomeActivity.this)
                                                    .load(uri)
                                                    .circleCrop()
                                                    .into(sideNavHeaderBinding.headerProfilePic);
                                        }).addOnFailureListener(err -> {
                                            Log.e("Storage", "Image load failed: " + err.getMessage());
                                        });
                            }
                        }else {
                            Log.e("Firestore", "Document does not exist");
                        }

                    });

            //Hide side nav login menu item
            navigationView.getMenu().findItem(R.id.passenger_side_nav_login).setVisible(false);

            //Show side nav menu items
            navigationView.getMenu().findItem(R.id.passenger_side_nav_home).setVisible(true);
            navigationView.getMenu().findItem(R.id.passenger_side_nav_buses).setVisible(true);
            navigationView.getMenu().findItem(R.id.passenger_side_nav_booking).setVisible(true);
            navigationView.getMenu().findItem(R.id.passenger_side_nav_route).setVisible(true);
            navigationView.getMenu().findItem(R.id.passenger_side_nav_profile).setVisible(true);
            navigationView.getMenu().findItem(R.id.passenger_side_nav_logout).setVisible(true);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int itemId = item.getItemId();
        Menu navMenu = navigationView.getMenu();

        for (int i = 0; i < navMenu.size(); i++) {
            navMenu.getItem(i).setChecked(false);
        }

        if (itemId == R.id.passenger_side_nav_home){
            loadFragment(new PassengerHomeFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_home).setChecked(true);
        } else if (itemId == R.id.passenger_side_nav_profile) {
            loadFragment(new PassengerProfileFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_profile).setChecked(true);
        } else if (itemId == R.id.passenger_side_nav_buses) {
            loadFragment(new PassengerBusesFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_buses).setChecked(true);
        }else if (itemId == R.id.passenger_side_nav_booking) {
            loadFragment(new PassengerBookingFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_booking).setChecked(true);
        }else if (itemId == R.id.passenger_side_nav_route) {
            loadFragment(new PassengerSavedRouteFragment());
            navigationView.getMenu().findItem(R.id.passenger_side_nav_route).setChecked(true);
        }else if(itemId == R.id.passenger_side_nav_login){
            Intent intent = new Intent(PassengerHomeActivity.this,MainActivity.class);
            startActivity(intent);
        }else if (itemId == R.id.passenger_side_nav_logout) {
            firebaseAuth.signOut();
            loadFragment(new PassengerHomeFragment());
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.passenger_side_nav_menu);

            navigationView.removeHeaderView(sideNavHeaderBinding.getRoot());
            navigationView.inflateHeaderView(R.layout.side_nav_header);
        }

        if (passengerDrawerLayout.isDrawerOpen(GravityCompat.START)) {
            passengerDrawerLayout.closeDrawer(GravityCompat.START);
        }

        return true;
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.passenger_fragment_container, fragment);
        transaction.commit();
    }
}