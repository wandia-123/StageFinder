package com.example.stagefinder;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.Button;

import androidx.annotation.NonNull;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.graphics.Color;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import com.google.android.gms.maps.model.CircleOptions;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.PolylineOptions;

import android.location.Address;
import android.location.Geocoder;
import android.os.Build;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.Locale;
import java.util.concurrent.ExecutorService;

import android.location.Location;
import android.os.Looper;

import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedClient;

    // DEKUT coordinates
    private static final LatLng CAMPUS =
            new LatLng(-0.398046999311487, 36.96116784184336);

    private static final LatLng GATE =
            new LatLng(CAMPUS.latitude - 0.0010,
                    CAMPUS.longitude - 0.0010);
    private static final LatLng LIBRARY =
            new LatLng(CAMPUS.latitude + 0.0008,
                                CAMPUS.longitude + 0.0006);
    private static final LatLng CAFETERIA =
            new LatLng(CAMPUS.latitude + 0.0002,
                                CAMPUS.longitude + 0.014);

    private TextView infoText;
    private TextView distanceText;

    private final LocationCallback locationCallback =
            new LocationCallback() {

                @Override
                public void onLocationResult(@NonNull LocationResult result) {

                    Location location = result.getLastLocation();

                    if (location == null || stages.isEmpty()) return;

                    LatLng studentLocation = new LatLng(
                            location.getLatitude(),
                            location.getLongitude()
                    );

                    Stage nearestStage = null;
                    float shortestDistance = Float.MAX_VALUE;
                    int nearestIndex = -1;

                    // Find the closest stage
                    for (int i = 0; i < stages.size(); i++) {

                        Stage stage = stages.get(i);

                        float[] distance = new float[1];

                        Location.distanceBetween(
                                location.getLatitude(),
                                location.getLongitude(),
                                stage.getLocation().latitude,
                                stage.getLocation().longitude,
                                distance
                        );

                        if (distance[0] < shortestDistance) {
                            shortestDistance = distance[0];
                            nearestStage = stage;
                            nearestIndex = i;
                        }
                    }

                    if (nearestStage == null) return;

                    // Reset all stage markers to their normal red colour
                    for (Marker marker : stageMarkers) {
                        marker.setIcon(BitmapDescriptorFactory.defaultMarker(
                                BitmapDescriptorFactory.HUE_RED));
                    }

                    // Colour the nearest stage marker green
                    if (nearestIndex < stageMarkers.size()) {
                        stageMarkers.get(nearestIndex).setIcon(
                                BitmapDescriptorFactory.defaultMarker(
                                        BitmapDescriptorFactory.HUE_GREEN));
                    }

                    // Remove the previous line before drawing a new one
                    if (nearestStageLine != null) {
                        nearestStageLine.remove();
                    }

                    // Draw a line from the student to the nearest stage
                    nearestStageLine = mMap.addPolyline(new PolylineOptions()
                            .add(studentLocation, nearestStage.getLocation())
                            .width(8f)
                            .color(Color.GREEN));

                    //calculate distance to the library
                    float[] libraryDistance = new float[1];

                    Location.distanceBetween(
                            location.getLatitude(),
                            location.getLongitude(),
                            LIBRARY.latitude,
                            LIBRARY.longitude,
                    libraryDistance

                    );
                    //Display both distances
                    distanceText.setText(
                            "Distance to Library:"
                            + Math.round(libraryDistance[0]) + " m"
                            + "\nNearest stage: " + nearestStage.getName()
                            + ", " + Math.round(shortestDistance) + " m"
                    );
                }
            };
    // Shows the system permission dialog and receives the user's answer
    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        if (Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_FINE_LOCATION))) {
                            startLocation(true); //precise location granted
                        } else if (Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                            startLocation(false); //Approximate location only
                        } else {
                            //stop location updates if permission is denied
                            fusedClient.removeLocationUpdates(locationCallback);

                            infoText.setText(
                                    "Location permission denied."
                                            + "Showing stages only; nearest-stage feature is off."
                            );
                            distanceText.setText(
                                    "Location unavailable"
                            );
                        }
                    });


    private List<Stage> stages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        infoText = findViewById(R.id.infoText);
        distanceText = findViewById(R.id.distanceText);
        searchEditText = findViewById(R.id.searchEditText);
        searchButton = findViewById(R.id.searchButton);
        mapTypeButton = findViewById(R.id.mapTypeButton);

        mapTypeButton.setOnClickListener(v -> changeMapType());

        searchButton.setOnClickListener(v -> searchPlace());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);
        //combines GPS, WI-FI and mobile network data
        fusedClient = LocationServices.getFusedLocationProviderClient(this);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        //Enable oom controls
        mMap.getUiSettings().setZoomControlsEnabled(true);

        //leave space for the information panel at the bottom
        mMap.setPadding(0, 0, 0, 220);

        // Add campus marker
        mMap.addMarker(
                new MarkerOptions()
                        .position(CAMPUS)
                        .title("Campus centre")

        );
        // Move camera to DeKUT
        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(CAMPUS, 16f)
        );

        infoText.setText("Matatu Stage Finder - DeKUT");
        distanceText.setText("Waiting for location...");

        addCampusPlaces();
        //load and display matatu stages
        loadStages();
        showStagesOnMap();

        setUpListeners();

        //Request location permission when the map is ready
        locationPermission.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        });
    }
    @Override
    protected void onResume(){
        super.onResume();
        startUpdates();

    }
    @Override
    protected void onPause(){
        super.onPause();
        fusedClient.removeLocationUpdates(locationCallback);
    }

    // check whether the user has granted location permission
    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                ||
                ContextCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void startLocation(boolean precise) {
        mMap.setMyLocationEnabled(true);

        int priority = precise
                ? Priority.PRIORITY_HIGH_ACCURACY
                : Priority.PRIORITY_BALANCED_POWER_ACCURACY;

        fusedClient.getCurrentLocation(
                priority,
                new CancellationTokenSource().getToken()
        ).addOnSuccessListener(location -> {

            if (location == null) {
                infoText.setText(
                        "Location not available: is location turned on?");
                return;
            }

            LatLng here = new LatLng(
                    location.getLatitude(),
                    location.getLongitude()
            );

            mMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(here, 17f));
            mMap.addCircle(new CircleOptions()
                    .center(here)
                    .radius(location.getAccuracy())
                    .strokeColor(Color.BLUE)
                    .strokeWidth(2f)
                    .fillColor(0x220000FF));

            infoText.setText(String.format(
                    "You are here (accurate to about "
                            + Math.round(location.getAccuracy())
                            + "m)"
            ));
        });
        startUpdates();
    }

    @SuppressLint("MissingPermission")
    private void startUpdates(){
        if (!hasLocationPermission()) return;

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        10_000
                )
                        .setMinUpdateIntervalMillis(5_000)
                        .build();

        fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
        );
    }
    private void addCampusPlaces(){
        // Main Gate marker
        mMap.addMarker(new MarkerOptions()
                .position(GATE)
                .title("Main Gate"));
        // Library marker
        mMap.addMarker(new MarkerOptions()
                .position(LIBRARY)
                .title("Library")
                .snippet("Books, Wi-Fi and study rooms")
                .icon(BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_AZURE)));
        //Cafeteria marker
        mMap.addMarker(new MarkerOptions()
                .position(CAFETERIA)
                .title("Cafeteria")
                .icon(BitmapDescriptorFactory.defaultMarker(
                        BitmapDescriptorFactory.HUE_ORANGE)));
        //Walking route from the gate to the library
        mMap.addPolyline(new PolylineOptions()
                .add(GATE, CAMPUS, LIBRARY)
                .width(10f)
                .color(Color.BLUE));
        //100 metre zone around library
        mMap.addCircle(new CircleOptions()
                .center(LIBRARY)
                .radius(100)
                .strokeColor(Color.RED)
                .strokeWidth(3f)
                .fillColor(0x22FF0000));
    }
    private void setUpListeners(){

        // Handle taps on campus markers
        mMap.setOnMarkerClickListener(marker -> {
            Toast.makeText(
                    this,
                    "You chose " + marker.getTitle(),
                    Toast.LENGTH_SHORT
            ).show();
            return false;
        });

        //Long-press anywhere on the map to rop a pin
        mMap.setOnMapLongClickListener(point ->
                mMap.addMarker(new MarkerOptions()
                        .position(point)
                        .title("Dropped pin")));

        //Tap anywhere: show that point's address
        mMap.setOnMapClickListener(this::showAddress);
    }
    private void showAddress(LatLng point){
        infoText.setText("Looking up address...");

        Geocoder geocoder =
                new Geocoder(this, Locale.getDefault());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){

            //Android 13 and later
            geocoder.getFromLocation(
                    point.latitude,
                    point.longitude,
                    1,
                    addresses -> runOnUiThread(
                            () -> showResult(point, addresses))
            );
        }else{

            //Older android versions
            Executors.newSingleThreadExecutor().execute(() -> {
                List<Address> addresses =
                        lookUpOld(geocoder, point);

                runOnUiThread(
                        () -> showResult(point, addresses));
            });
            }
        }
    @SuppressWarnings("deprecation")
    private List<Address> lookUpOld(
            Geocoder geocoder, LatLng point){

        try{
            return geocoder.getFromLocation(
                    point.latitude,
                    point.longitude,
                    1
            );
        }catch (IOException e){
            return null;
        }

        }
        private void showResult(
                LatLng point, List<Address> addresses){
        String text = (addresses == null || addresses.isEmpty())
                ? "No address found"
                : addresses.get(0).getAddressLine(0);
        mMap.addMarker(new MarkerOptions()
                .position(point)
                .title("Tapped point")
                .snippet(text));

        infoText.setText(text);
        }

        private void loadStages(){
        stages.clear();

        stages.add(new Stage(
                "King'ong'o Main Stage",
                Arrays.asList("Kiganjo, Chaka"),
                new LatLng(-0.41450803145762033, 36.95103820240559)
        ));

        stages.add(new Stage(
                "Kimathi Universty Bus Stop",
                Arrays.asList("DeKUT"),
                new LatLng(-0.4209551559506715, 36.95107257532279)
        ));

        stages.add(new Stage(
                "Nyeri-Nairobi Bus Stage",
                Arrays.asList("Nairobi"),
                new LatLng(-0.42031378903445094, 36.954948755462645)
        ));

        stages.add(new Stage(
                "Stage ya Juu",
                Arrays.asList("Nakuru"),
                new LatLng(-0.4194823355168018, 36.952173610691595)
        ));

        stages.add(new Stage(
                "Stage ya Katikati",
                Arrays.asList("DeKUT, King'ong'o, Mweiga"),
                new LatLng(-0.4207382536000939, 36.95185439293058)
        ));
        }

        private void showStagesOnMap(){
             stageMarkers.clear();

             for (Stage stage : stages){
                 Marker marker = mMap.addMarker(new MarkerOptions()
                         .position(stage.getLocation())
                         .title(stage.getName())
                         .snippet("Routes: " + stage.getRoutes()));
                 if (marker != null){
                     stageMarkers.add(marker);
                 }

        }
        }
    private List<Marker> stageMarkers = new ArrayList<>();
    private Polyline nearestStageLine;

    private EditText searchEditText;
    private Button searchButton;
    private final ExecutorService geocodingExecutor =
            Executors.newSingleThreadExecutor();

    private final ExecutorService geocoderExecutor =
            Executors.newSingleThreadExecutor();

    private void searchPlace() {

        String placeName = searchEditText.getText().toString().trim();

        if (placeName.isEmpty()) {
            searchEditText.setError("Enter a place name");
            return;
        }

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());

        geocodingExecutor.execute(() -> {

            try {

                List<Address> addresses =
                        geocoder.getFromLocationName(placeName, 1);

                runOnUiThread(() -> {

                    if (addresses == null || addresses.isEmpty()) {

                        infoText.setText("Place not found");

                    } else {

                        Address address = addresses.get(0);

                        LatLng searchedLocation = new LatLng(
                                address.getLatitude(),
                                address.getLongitude()
                        );

                        mMap.addMarker(new MarkerOptions()
                                .position(searchedLocation)
                                .title(placeName));

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        searchedLocation, 16f));

                        infoText.setText(
                                address.getAddressLine(0) != null
                                        ? address.getAddressLine(0)
                                        : placeName
                        );
                    }
                });

            } catch (IOException e) {

                runOnUiThread(() ->
                        infoText.setText("Place not found"));
            }
        });
    }
    private Button mapTypeButton;

    private int currentMapType = 0;

    private void changeMapType() {

        currentMapType++;

        if (currentMapType > 3) {
            currentMapType = 0;
        }

        switch (currentMapType) {

            case 0:
                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                mapTypeButton.setText("Normal");
                break;

            case 1:
                mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                mapTypeButton.setText("Satellite");
                break;

            case 2:
                mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                mapTypeButton.setText("Hybrid");
                break;

            case 3:
                mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
                mapTypeButton.setText("Terrain");
                break;
        }
    }

    }


