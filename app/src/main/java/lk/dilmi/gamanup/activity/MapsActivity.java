package lk.dilmi.gamanup.activity;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.DirectionsApi;
import com.google.maps.GeoApiContext;
import com.google.maps.android.PolyUtil;
import com.google.maps.errors.ApiException;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.TravelMode;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lk.dilmi.gamanup.R;
import lk.dilmi.gamanup.databinding.ActivityMapsBinding;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private LocationCallback locationCallback;

    private LatLng currentLocation;

    private FusedLocationProviderClient fusedLocationClient;

    private LocationRequest locationRequest;

    private final LatLng GAMANUP_LOCATION = new LatLng(6.0539307, 80.211478);

    private boolean routeDrawn = false;

    private final ExecutorService service = Executors.newSingleThreadExecutor();

    private Marker markerPin;

    private Polyline polyline;// Added to keep track of user position

    private ActivityMapsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 3000)
                .setMinUpdateIntervalMillis(2000)
                .build();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);

        enableMyLocation();
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {

            mMap.setMyLocationEnabled(true);
            startLocationUpdate();

        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        }
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void startLocationUpdate() {

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {

                for (Location location : locationResult.getLocations()) {

                    currentLocation = new LatLng(location.getLatitude(), location.getLongitude());

                    // Move camera to user location
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));

                    // ✅ Add destination marker once
                    mMap.addMarker(new MarkerOptions()
                            .position(GAMANUP_LOCATION)
                            .title("GamanUp"));

                    // ✅ Draw route only once
                    if (!routeDrawn) {
                        routeDrawn = true;
                        getDirectionWithApi(currentLocation, GAMANUP_LOCATION);
                    }
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
    }

    private void getDirectionWithApi(LatLng start, LatLng end) {

        service.execute(() -> {

            String key = "AIzaSyA3yHG_OkwnXi2-eQwrufoJiNkFlB1pSRA"; // ⚠️ replace with your key

            String origin = start.latitude + "," + start.longitude;
            String destination = end.latitude + "," + end.longitude;

            try (GeoApiContext context = new GeoApiContext.Builder().apiKey(key).build()) {

                DirectionsResult result = DirectionsApi.newRequest(context)
                        .mode(TravelMode.DRIVING)
                        .origin(origin)
                        .destination(destination)
                        .await();

                if (result.routes.length > 0) {

                    String encodedPath = result.routes[0].overviewPolyline.getEncodedPath();
                    List<LatLng> points = PolyUtil.decode(encodedPath);

                    runOnUiThread(() -> {

                        // Remove previous polyline if exists
                        if (polyline != null) {
                            polyline.remove();
                        }

                        PolylineOptions polylineOptions = new PolylineOptions()
                                .addAll(points)
                                .width(20)
                                .color(ContextCompat.getColor(this, R.color.md_theme_primary));

                        polyline = mMap.addPolyline(polylineOptions);
                    });
                }

            } catch (ApiException | InterruptedException | IOException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (mMap != null &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {

            startLocationUpdate();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            }
        }
    }
}