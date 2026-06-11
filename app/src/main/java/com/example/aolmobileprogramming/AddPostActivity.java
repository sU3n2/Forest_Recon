package com.example.aolmobileprogramming;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.*;
import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.*;

public class AddPostActivity extends AppCompatActivity {

    private MapView postMapView;
    private MapLibreMap mapLibreMapGlobal;

    private double selectedLat = Double.NaN;
    private double selectedLng = Double.NaN;

    private Marker selectedMarker;

    private ImageView previewImage;

    private Uri selectedImageUri = null;

    private FusedLocationProviderClient fusedLocationClient;

    private static final int PICK_IMAGE = 100;
    private static final int LOCATION_PERMISSION_REQUEST = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);
        setContentView(R.layout.activity_add_post);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        Spinner spinnerTopic = findViewById(R.id.spinnerTopic);

        String[] topics = {
                "Illegal Logging",
                "Wildfire",
                "Wildlife Activity",
                "Forest Patrol",
                "Illegal Hunting",
                "Bandits",
                "Other"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        topics
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerTopic.setAdapter(adapter);
        EditText editDescription = findViewById(R.id.editDescription);

        Button btnPhoto = findViewById(R.id.btnAddPhoto);
        Button btnPublish = findViewById(R.id.btnPublish);
        Button btnUseGPS = findViewById(R.id.btnUseGPS);

        previewImage = findViewById(R.id.previewImage);

        btnPhoto.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(i, PICK_IMAGE);
        });

        // ================= GPS FIX =================
        btnUseGPS.setOnClickListener(v -> {

            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        LOCATION_PERMISSION_REQUEST
                );
                return;
            }

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {

                        if (location == null) {
                            Toast.makeText(this,
                                    "No GPS location",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        selectedLat = location.getLatitude();
                        selectedLng = location.getLongitude();

                        Toast.makeText(this,
                                "GPS Selected",
                                Toast.LENGTH_SHORT).show();

                        if (mapLibreMapGlobal != null) {

                            if (selectedMarker != null) {
                                mapLibreMapGlobal.removeMarker(selectedMarker);
                            }

                            selectedMarker = mapLibreMapGlobal.addMarker(
                                    new MarkerOptions()
                                            .position(new LatLng(selectedLat, selectedLng))
                                            .title("My Location")
                            );

                            mapLibreMapGlobal.animateCamera(
                                    CameraUpdateFactory.newLatLngZoom(
                                            new LatLng(selectedLat, selectedLng),
                                            15
                                    )
                            );
                        }
                    });
        });

        postMapView = findViewById(R.id.postMapView);
        postMapView.onCreate(savedInstanceState);

        postMapView.getMapAsync(mapLibreMap -> {

            mapLibreMapGlobal = mapLibreMap;

            mapLibreMap.setStyle(new Style.Builder().fromUri(
                    "https://demotiles.maplibre.org/style.json"
            ), style -> {

                mapLibreMap.addOnMapClickListener(point -> {

                    selectedLat = point.getLatitude();
                    selectedLng = point.getLongitude();
                    Toast.makeText(this,
                            "Location selected",
                            Toast.LENGTH_SHORT).show();

                    if (selectedMarker != null) {
                        mapLibreMap.removeMarker(selectedMarker);
                    }

                    selectedMarker = mapLibreMap.addMarker(
                            new MarkerOptions()
                                    .position(point)
                                    .title("Selected")
                    );

                    return true;
                });

                mapLibreMap.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                                new CameraPosition.Builder()
                                        .target(new LatLng(0, 0))
                                        .zoom(2)
                                        .build()
                        )
                );
            });
        });

        // ================= PUBLISH =================
        btnPublish.setOnClickListener(v -> {

            String topic = spinnerTopic.getSelectedItem().toString();
            String desc = editDescription.getText().toString().trim();

            if (desc.isEmpty()) {
                Toast.makeText(this,
                        "Description required",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (Double.isNaN(selectedLat) || Double.isNaN(selectedLng)) {
                Toast.makeText(this,
                        "Please select location on map or use GPS",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent result = new Intent();
            result.putExtra("topic", topic);
            result.putExtra("description", desc);
            result.putExtra("lat", selectedLat);
            result.putExtra("lng", selectedLng);
            result.putExtra("imageUri",
                    selectedImageUri != null ? selectedImageUri.toString() : null);

            setResult(RESULT_OK, result);
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            Uri uri = data.getData();

            try {

                getContentResolver().takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

            } catch (Exception ignored) {
            }

            selectedImageUri = uri;

            ImageUtil.load(
                    previewImage,
                    selectedImageUri.toString()
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this,
                    "Permission granted",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onStart() { super.onStart(); postMapView.onStart(); }
    @Override protected void onResume() { super.onResume(); postMapView.onResume(); }
    @Override protected void onPause() { super.onPause(); postMapView.onPause(); }
    @Override protected void onStop() { super.onStop(); postMapView.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); postMapView.onLowMemory(); }
    @Override protected void onDestroy() { super.onDestroy(); postMapView.onDestroy(); }
}