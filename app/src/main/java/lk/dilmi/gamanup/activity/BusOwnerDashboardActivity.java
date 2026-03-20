package lk.dilmi.gamanup.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityBusOwnerDashboardBinding;
import lk.dilmi.gamanup.databinding.ActivityPassengerHomeBinding;
import lk.dilmi.gamanup.databinding.SideNavHeaderBinding;
import lk.dilmi.gamanup.fragment.BusOwnerBookingFragment;
import lk.dilmi.gamanup.fragment.BusOwnerDashboardFragment;
import lk.dilmi.gamanup.fragment.BusOwnerMyBusesFragment;
import lk.dilmi.gamanup.fragment.BusOwnerProfileFragment;
import lk.dilmi.gamanup.fragment.BusOwnerTripScheduleFragment;
import lk.dilmi.gamanup.fragment.PassengerBookingFragment;
import lk.dilmi.gamanup.fragment.PassengerBusesFragment;
import lk.dilmi.gamanup.fragment.PassengerHomeFragment;
import lk.dilmi.gamanup.fragment.PassengerProfileFragment;
import lk.dilmi.gamanup.fragment.PassengerSavedRouteFragment;
import lk.dilmi.gamanup.model.User;

public class BusOwnerDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{

    private ActivityBusOwnerDashboardBinding binding;
    private SideNavHeaderBinding sideNavHeaderBinding;
    private DrawerLayout busOwnerDrawerLayout;
    private MaterialToolbar busOwnerToolBar;
    private NavigationView navigationView;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private FirebaseStorage storage;
    private com.google.firebase.firestore.ListenerRegistration navHeaderListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityBusOwnerDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View headerView = binding.busOwnerSideNavView.getHeaderView(0);
        sideNavHeaderBinding = SideNavHeaderBinding.bind(headerView);

        busOwnerDrawerLayout = binding.busOwnerDrawerLayout;
        busOwnerToolBar = binding.busOwnerToolbar;
        navigationView = binding.busOwnerSideNavView;

        setSupportActionBar(busOwnerToolBar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this,
                busOwnerDrawerLayout,
                busOwnerToolBar,
                R.string.drawer_open, R.string.drawer_close);

        busOwnerDrawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        toggle.getDrawerArrowDrawable().setColor(
                ContextCompat.getColor(this, R.color.ic_launcher_background)
        );

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (busOwnerDrawerLayout.isDrawerOpen(GravityCompat.START)) {
                    busOwnerDrawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });

        navigationView.setNavigationItemSelectedListener(this);

        if (savedInstanceState == null) {
            loadFragment(new BusOwnerDashboardFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_dashboard).setChecked(true);
        }

        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        //check and load user details
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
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
                                            Glide.with(BusOwnerDashboardActivity.this)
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
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_login).setVisible(false);

            //Show side nav menu items
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_dashboard).setVisible(true);
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_my_buses).setVisible(true);
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_trip).setVisible(true);
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_booking).setVisible(true);
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_profile).setVisible(true);
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_logout).setVisible(true);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        Menu navMenu = navigationView.getMenu();

        for (int i = 0; i < navMenu.size(); i++) {
            navMenu.getItem(i).setChecked(false);
        }

        if (itemId == R.id.bus_owner_side_nav_dashboard){
            loadFragment(new BusOwnerDashboardFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_dashboard).setChecked(true);

        } else if (itemId == R.id.bus_owner_side_nav_my_buses) {
            loadFragment(new BusOwnerMyBusesFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_my_buses).setChecked(true);

        } else if (itemId == R.id.bus_owner_side_nav_trip) {
            loadFragment(new BusOwnerTripScheduleFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_trip).setChecked(true);

        }else if (itemId == R.id.bus_owner_side_nav_booking) {
            loadFragment(new BusOwnerBookingFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_booking).setChecked(true);

        }else if (itemId == R.id.bus_owner_side_nav_profile) {
            loadFragment(new BusOwnerProfileFragment());
            navigationView.getMenu().findItem(R.id.bus_owner_side_nav_profile).setChecked(true);

        }else if(itemId == R.id.bus_owner_side_nav_login){
            Intent intent = new Intent(BusOwnerDashboardActivity.this,MainActivity.class);
            startActivity(intent);
            finish();

        }else if (itemId == R.id.bus_owner_side_nav_logout) {
            firebaseAuth.signOut();
            loadFragment(new BusOwnerDashboardFragment());
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.bus_owner_side_nav_bar);

            navigationView.removeHeaderView(sideNavHeaderBinding.getRoot());
            navigationView.inflateHeaderView(R.layout.side_nav_header);
        }

        if (busOwnerDrawerLayout.isDrawerOpen(GravityCompat.START)) {
            busOwnerDrawerLayout.closeDrawer(GravityCompat.START);
        }
        return true;
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.bus_owner_fragment_container, fragment);
        transaction.commit();
    }
}