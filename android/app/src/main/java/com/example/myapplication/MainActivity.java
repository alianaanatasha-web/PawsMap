package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Update API_URL based on your testing environment:
    // - Android Emulator (XAMPP on your own PC): http://10.0.2.2/PawsMap/api/get_reports.php
    // - Physical phone / another PC (same Wi-Fi): http://<SERVER-PC-IP>/PawsMap/api/get_reports.php
    // - Online hosting: https://<your-domain>/PawsMap/api/get_reports.php
    private static final String API_URL = "http://10.0.2.2/PawsMap/api/get_reports.php";
    private static final String REQUEST_TAG = "GET_REPORTS";

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private RequestQueue requestQueue;
    private Button btnRefresh;
    private final LatLng defaultLocation = new LatLng(6.44, 100.27); // Arau (fallback)

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean fineGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                boolean coarseGranted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                if (fineGranted || coarseGranted) {
                    if (mMap != null) {
                        enableMyLocation();
                    }
                } else {
                    Toast.makeText(this, "Location permission denied. Showing default location.", Toast.LENGTH_SHORT).show();
                    if (mMap != null) {
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 14f));
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestQueue = Volley.newRequestQueue(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnRefresh = findViewById(R.id.btnRefresh);
        btnRefresh.setOnClickListener(v -> fetchReports());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        setupInfoWindowAdapter();
        enableMyLocation();
        fetchReports();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Auto-refresh when returning from the report submission screen
        if (mMap != null) {
            fetchReports();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(REQUEST_TAG);
        }
    }

    private void enableMyLocation() {
        boolean hasFine = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean hasCoarse = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (hasFine || hasCoarse) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f));
                } else {
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 14f));
                }
            });
        } else {
            locationPermissionRequest.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void setupInfoWindowAdapter() {
        mMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Nullable
            @Override
            public View getInfoWindow(@NonNull Marker marker) {
                return null; // Use default white Google Maps info window frame
            }

            @Nullable
            @Override
            public View getInfoContents(@NonNull Marker marker) {
                Object tag = marker.getTag();
                if (!(tag instanceof ReportItem)) {
                    return null;
                }

                ReportItem report = (ReportItem) tag;
                View view = getLayoutInflater().inflate(R.layout.info_window_report, null);

                TextView tvCategory = view.findViewById(R.id.tvCategory);
                TextView tvDescription = view.findViewById(R.id.tvDescription);
                TextView tvReporter = view.findViewById(R.id.tvReporter);
                TextView tvDate = view.findViewById(R.id.tvDate);

                tvCategory.setText(report.category);
                tvCategory.setTextColor(getCategoryColor(report.category));
                tvDescription.setText(report.description.isEmpty() ? "-" : report.description);
                tvReporter.setText("Reporter: " + (report.username.isEmpty() ? "Anonymous" : report.username));
                tvDate.setText("Date: " + (report.createdAt.isEmpty() ? "-" : report.createdAt));

                return view;
            }
        });
    }

    private void fetchReports() {
        if (mMap == null) {
            return;
        }

        btnRefresh.setEnabled(false);
        btnRefresh.setText("Loading...");

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                API_URL,
                null,
                response -> {
                    btnRefresh.setEnabled(true);
                    btnRefresh.setText("Refresh");

                    if (!response.optBoolean("success", false)) {
                        String message = response.optString("message", "Failed to load reports from server.");
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                        return;
                    }

                    JSONArray reports = response.optJSONArray("reports");
                    if (reports == null) {
                        Toast.makeText(this, "Invalid data format received from server.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Clear old markers only after valid data is received
                    mMap.clear();
                    int addedCount = 0;

                    for (int i = 0; i < reports.length(); i++) {
                        JSONObject obj = reports.optJSONObject(i);
                        if (obj == null) {
                            continue;
                        }

                        try {
                            String latStr = obj.optString("latitude", "").trim();
                            String lngStr = obj.optString("longitude", "").trim();
                            double lat = Double.parseDouble(latStr);
                            double lng = Double.parseDouble(lngStr);

                            if (Double.isNaN(lat) || Double.isInfinite(lat)
                                    || Double.isNaN(lng) || Double.isInfinite(lng)) {
                                continue;
                            }

                            String id = obj.optString("id", "");
                            String username = obj.optString("username", "Anonymous").trim();
                            String createdAt = obj.optString("created_at", "").trim();
                            String locationName = obj.optString("location_name", "").trim();
                            String category = obj.optString("category", "").trim();
                            String description = obj.optString("description", "").trim();

                            ReportItem item = new ReportItem(
                                    id, username, createdAt, locationName, lat, lng, category, description
                            );

                            Marker marker = mMap.addMarker(new MarkerOptions()
                                    .position(new LatLng(lat, lng))
                                    .title(category)
                                    .icon(BitmapDescriptorFactory.defaultMarker(getMarkerHue(category))));

                            if (marker != null) {
                                marker.setTag(item);
                                addedCount++;
                            }
                        } catch (NumberFormatException ignored) {
                            // Skip invalid coordinates so the app does not crash
                        }
                    }

                    if (addedCount == 0) {
                        Toast.makeText(this, "No reports found yet.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    btnRefresh.setEnabled(true);
                    btnRefresh.setText("Refresh");
                    handleVolleyError(error);
                }
        );

        request.setTag(REQUEST_TAG);
        request.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                1,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));
        requestQueue.add(request);
    }

    private float getMarkerHue(String category) {
        switch (category) {
            case "Needs Help":
                return BitmapDescriptorFactory.HUE_RED;
            case "Feeding Spot":
                return BitmapDescriptorFactory.HUE_GREEN;
            case "Up for Adoption":
                return BitmapDescriptorFactory.HUE_AZURE;
            default:
                return BitmapDescriptorFactory.HUE_ORANGE;
        }
    }

    private int getCategoryColor(String category) {
        switch (category) {
            case "Needs Help":
                return Color.parseColor("#D32F2F");
            case "Feeding Spot":
                return Color.parseColor("#2E7D32");
            case "Up for Adoption":
                return Color.parseColor("#1565C0");
            default:
                return Color.parseColor("#EF6C00");
        }
    }

    private void handleVolleyError(VolleyError error) {
        String msg;
        if (error instanceof NoConnectionError) {
            msg = "Unable to connect to the server. Please check your internet connection or ensure the PHP server is running.";
        } else if (error instanceof TimeoutError) {
            msg = "Connection timed out. Please tap Refresh to try again.";
        } else if (error.networkResponse != null) {
            msg = "Server error (HTTP " + error.networkResponse.statusCode + ").";
        } else {
            msg = "Failed to load reports. Please try again.";
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}