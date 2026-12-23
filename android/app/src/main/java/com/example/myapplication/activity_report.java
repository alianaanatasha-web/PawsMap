package com.example.myapplication;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class activity_report extends AppCompatActivity {

    // API URL - XAMPP server on your laptop
    private static final String API_URL =
            "http://192.168.0.120/PawsMap/api/submit_report.php";

    // Photo Views
    private ImageView imgPhotoPreview;
    private TextView txtPhotoPlaceholder;

    // Photo Launchers
    private ActivityResultLauncher<Void> cameraLauncher;
    private ActivityResultLauncher<String> galleryLauncher;

    // GPS
    private FusedLocationProviderClient fusedLocationClient;
    private TextView txtLatitude;
    private TextView txtLongitude;

    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    private double currentLatitude = 0;
    private double currentLongitude = 0;
    private boolean locationObtained = false;

    // Form Views
    private EditText etUsername;
    private EditText etDescription;
    private RadioGroup rgCategory;
    private Button btnSubmitReport;

    // Background thread for API
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_report);

        // Screen Insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Find Views
        ImageButton btnBackReport =
                findViewById(R.id.btnBackReport);

        LinearLayout btnTakePhoto =
                findViewById(R.id.btnTakePhoto);

        LinearLayout btnSelectPhoto =
                findViewById(R.id.btnSelectPhoto);

        imgPhotoPreview =
                findViewById(R.id.imgPhotoPreview);

        txtPhotoPlaceholder =
                findViewById(R.id.txtPhotoPlaceholder);

        Button btnGetLocation =
                findViewById(R.id.btnGetLocation);

        txtLatitude =
                findViewById(R.id.txtLatitude);

        txtLongitude =
                findViewById(R.id.txtLongitude);

        etUsername =
                findViewById(R.id.etUsername);

        etDescription =
                findViewById(R.id.etDescription);

        rgCategory =
                findViewById(R.id.rgCategory);

        btnSubmitReport =
                findViewById(R.id.btnSubmitReport);

        // Initialize GPS
        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        // Location Permission Launcher
        locationPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestMultiplePermissions(),
                        result -> {

                            boolean fineGranted = Boolean.TRUE.equals(
                                    result.get(
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                            );

                            boolean coarseGranted = Boolean.TRUE.equals(
                                    result.get(
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                            );

                            if (fineGranted || coarseGranted) {
                                getCurrentLocation();
                            } else {
                                Toast.makeText(
                                        this,
                                        "Location permission is required.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );

        // Camera Launcher
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                bitmap -> {
                    if (bitmap != null) {
                        showSelectedPhoto(bitmap);
                    }
                }
        );

        // Gallery Launcher
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        showSelectedPhoto(uri);
                    }
                }
        );

        // Back Button
        btnBackReport.setOnClickListener(v -> finish());

        // Take Photo
        btnTakePhoto.setOnClickListener(v -> {
            cameraLauncher.launch(null);
        });

        // Select Photo
        btnSelectPhoto.setOnClickListener(v -> {
            galleryLauncher.launch("image/*");
        });

        // Get Current Location
        btnGetLocation.setOnClickListener(v -> {
            checkLocationPermission();
        });

        // Display Device Information
        displayDeviceInformation();

        // Submit Report
        btnSubmitReport.setOnClickListener(v -> {
            validateReportForm();
        });
    }

    // Check GPS Permission
    private void checkLocationPermission() {

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            getCurrentLocation();
        } else {
            locationPermissionLauncher.launch(
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            );
        }
    }

    // Get Current GPS Location
    private void getCurrentLocation() {

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            checkLocationPermission();
            return;
        }

        Toast.makeText(
                this,
                "Getting your location...",
                Toast.LENGTH_SHORT
        ).show();

        try {

            CancellationTokenSource cancellationTokenSource =
                    new CancellationTokenSource();

            fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.getToken()
            ).addOnSuccessListener(location -> {

                if (location != null) {

                    currentLatitude = location.getLatitude();
                    currentLongitude = location.getLongitude();

                    locationObtained = true;

                    txtLatitude.setText(
                            "Latitude: " + currentLatitude
                    );

                    txtLongitude.setText(
                            "Longitude: " + currentLongitude
                    );

                    Toast.makeText(
                            this,
                            "Location obtained successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    locationObtained = false;

                    Toast.makeText(
                            this,
                            "Unable to get location. Please enable GPS and try again.",
                            Toast.LENGTH_LONG
                    ).show();
                }

            }).addOnFailureListener(e -> {

                locationObtained = false;

                Toast.makeText(
                        this,
                        "Failed to get location: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();

            });

        } catch (SecurityException e) {

            Toast.makeText(
                    this,
                    "Location permission is required.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Display Device Information
    private void displayDeviceInformation() {

        TextView txtDeviceInfo =
                findViewById(R.id.txtDeviceInfo);

        String deviceBrand = Build.MANUFACTURER;
        String deviceModel = Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;

        String deviceInfo =
                "Brand: " + deviceBrand +
                        "\nModel: " + deviceModel +
                        "\nAndroid Version: " + androidVersion;

        txtDeviceInfo.setText(deviceInfo);
    }

    // Validate Report Form
    private void validateReportForm() {

        String username =
                etUsername.getText().toString().trim();

        String description =
                etDescription.getText().toString().trim();

        int selectedCategory =
                rgCategory.getCheckedRadioButtonId();

        // Check Username
        if (username.isEmpty()) {
            etUsername.setError("Please enter your username");
            etUsername.requestFocus();
            return;
        }

        // Check Category
        if (selectedCategory == -1) {
            Toast.makeText(
                    this,
                    "Please select a report category.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Check Description
        if (description.isEmpty()) {
            etDescription.setError("Please enter a description");
            etDescription.requestFocus();
            return;
        }

        // Check GPS
        if (!locationObtained) {
            Toast.makeText(
                    this,
                    "Please get your current location first.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Get Exact Category Name
        String category;

        if (selectedCategory == R.id.rbNeedsHelp) {
            category = "Needs Help";
        } else if (selectedCategory == R.id.rbFeedingSpot) {
            category = "Feeding Spot";
        } else if (selectedCategory == R.id.rbUpForAdoption) {
            category = "Up for Adoption";
        } else {
            Toast.makeText(
                    this,
                    "Invalid category selected.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Submit to API
        submitReportToAPI(
                username,
                category,
                description,
                currentLatitude,
                currentLongitude
        );
    }

    // Submit Report to PHP API
    private void submitReportToAPI(
            String username,
            String category,
            String description,
            double latitude,
            double longitude
    ) {

        btnSubmitReport.setEnabled(false);
        btnSubmitReport.setText("Submitting...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(API_URL);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/x-www-form-urlencoded; charset=UTF-8"
                );

                // Prepare POST Data
                String postData =
                        "username=" + URLEncoder.encode(
                                username, "UTF-8"
                        ) +
                                "&category=" + URLEncoder.encode(
                                category, "UTF-8"
                        ) +
                                "&description=" + URLEncoder.encode(
                                description, "UTF-8"
                        ) +
                                "&latitude=" + latitude +
                                "&longitude=" + longitude +
                                "&location_name=" + URLEncoder.encode(
                                "", "UTF-8"
                        );

                // Send Data
                try (OutputStream outputStream =
                             connection.getOutputStream()) {

                    outputStream.write(
                            postData.getBytes(StandardCharsets.UTF_8)
                    );

                    outputStream.flush();
                }

                // Read Server Response
                int responseCode = connection.getResponseCode();

                InputStream inputStream;

                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();

                if (inputStream != null) {

                    try (BufferedReader reader =
                                 new BufferedReader(
                                         new InputStreamReader(
                                                 inputStream,
                                                 StandardCharsets.UTF_8
                                         )
                                 )) {

                        String line;

                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                if (response.length() == 0) {
                    throw new Exception(
                            "Empty server response. HTTP " + responseCode
                    );
                }

                JSONObject jsonResponse =
                        new JSONObject(response.toString());

                boolean success =
                        jsonResponse.optBoolean("success", false);

                String message =
                        jsonResponse.optString(
                                "message",
                                "Unknown server response."
                        );

                int reportId =
                        jsonResponse.optInt("report_id", -1);

                runOnUiThread(() -> {

                    btnSubmitReport.setEnabled(true);
                    btnSubmitReport.setText("Submit Report");

                    if (success) {

                        Toast.makeText(
                                this,
                                message + " Report ID: " + reportId,
                                Toast.LENGTH_LONG
                        ).show();

                        // Clear Form After Successful Submission
                        etUsername.setText("");
                        etDescription.setText("");
                        rgCategory.clearCheck();

                        locationObtained = false;
                        currentLatitude = 0;
                        currentLongitude = 0;

                        txtLatitude.setText(
                                "Latitude: Not available"
                        );

                        txtLongitude.setText(
                                "Longitude: Not available"
                        );

                        imgPhotoPreview.setImageDrawable(null);
                        imgPhotoPreview.setVisibility(View.GONE);
                        txtPhotoPlaceholder.setVisibility(View.VISIBLE);

                    } else {

                        Toast.makeText(
                                this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    btnSubmitReport.setEnabled(true);
                    btnSubmitReport.setText("Submit Report");

                    Toast.makeText(
                            this,
                            "Connection failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    // Display Camera Photo
    private void showSelectedPhoto(Bitmap bitmap) {

        imgPhotoPreview.setImageBitmap(bitmap);

        imgPhotoPreview.setVisibility(View.VISIBLE);
        txtPhotoPlaceholder.setVisibility(View.GONE);

        imgPhotoPreview.bringToFront();

        Toast.makeText(
                this,
                "Photo captured successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Display Gallery Photo
    private void showSelectedPhoto(Uri uri) {

        imgPhotoPreview.setImageURI(uri);

        imgPhotoPreview.setVisibility(View.VISIBLE);
        txtPhotoPlaceholder.setVisibility(View.GONE);

        imgPhotoPreview.bringToFront();

        Toast.makeText(
                this,
                "Photo selected successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
