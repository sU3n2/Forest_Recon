package com.example.aolmobileprogramming;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.graphics.PointF;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.maplibre.android.MapLibre;
import org.maplibre.android.annotations.Marker;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    private MapView mapView;
    private MapLibreMap mapLibreMapGlobal;

    // ================= DATA =================
    private static ArrayList<Post> postList = new ArrayList<>();
    private ArrayList<Marker> markerList = new ArrayList<>();
    private Map<Marker, Post> markerPostMap = new HashMap<>();

    private PopupWindow currentPopup = null;

    public static ArrayList<Post> getPostList() {
        return postList;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MapLibre.getInstance(this);
        setContentView(R.layout.activity_main);

        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);

        mapView.getMapAsync(mapLibreMap -> {

            mapLibreMapGlobal = mapLibreMap;

            // ✅ FIXED: correct setStyle usage with explicit style URI
            mapLibreMap.setStyle(
                    "https://demotiles.maplibre.org/style.json",
                    style -> {

                        mapLibreMapGlobal = mapLibreMap;

                        refreshMarkers();

                        mapLibreMap.setOnMarkerClickListener(marker -> {

                            Post post = markerPostMap.get(marker);

                            if (post == null) {
                                Toast.makeText(this, "Post not found", Toast.LENGTH_SHORT).show();
                                return true;
                            }

                            showPopup(post);
                            return true;
                        });

                        FloatingActionButton btnAdd = findViewById(R.id.btnAddPost);

                        btnAdd.setOnClickListener(v ->
                                startActivityForResult(
                                        new Intent(this, AddPostActivity.class),
                                        1
                                )
                        );
                    }

            );
        });
    }

    // ================= IMAGE LOADER =================
    /*private void loadImage(ImageView imageView, String uriString) {
        try {
            if (uriString == null || uriString.isEmpty()) return;

            Uri uri = Uri.parse(uriString);

            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.post(() -> {
                try {
                    imageView.setImageURI(uri);
                } catch (Exception e) {
                    e.printStackTrace();
                    imageView.setImageResource(android.R.drawable.ic_menu_report_image);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    // ================= MARKERS =================
    private void refreshMarkers() {

        if (mapLibreMapGlobal == null) return;

        for (Marker m : markerList) {
            mapLibreMapGlobal.removeMarker(m);
        }

        markerList.clear();
        markerPostMap.clear();

        for (Post p : postList) {
            addMarker(p);
        }
    }

    private void addMarker(Post post) {

        if (mapLibreMapGlobal == null) return;

        Marker marker = mapLibreMapGlobal.addMarker(
                new MarkerOptions()
                        .position(new LatLng(post.lat, post.lng))
                        .title(post.topic)
                        .snippet(post.description)
        );

        markerList.add(marker);
        markerPostMap.put(marker, post);
    }

    // ================= POPUP =================
    private void showPopup(Post post) {

        if (currentPopup != null) {
            currentPopup.dismiss();
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 20);

        TextView title = new TextView(this);
        title.setText(post.topic != null ? post.topic : "No Title");

        TextView desc = new TextView(this);
        desc.setText(post.description != null ? post.description : "No Description");

        layout.addView(title);
        layout.addView(desc);

        if (post.imageUri != null && !post.imageUri.isEmpty()) {

            ImageView img = new ImageView(this);
            img.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    500
            ));

            ImageUtil.load(
                    img,
                    post.imageUri
            );
            layout.addView(img);
        }

        Button btn = new Button(this);
        btn.setText("Look Thread");

        btn.setOnClickListener(v -> {

            Intent intent = new Intent(this, LookThreadActivity.class);

            // ✅ FIX: use ID instead of index
            intent.putExtra("postId", post.id);

            startActivity(intent);
        });

        layout.addView(btn);

        currentPopup = new PopupWindow(
                layout,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                true
        );

        currentPopup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE));
        currentPopup.setElevation(10f);
        currentPopup.setOutsideTouchable(true);
        PointF point = mapLibreMapGlobal.getProjection()
                .toScreenLocation(new LatLng(post.lat, post.lng));

        currentPopup.setBackgroundDrawable(
                new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE)
        );

        currentPopup.showAtLocation(
                mapView,
                Gravity.NO_GRAVITY,
                (int) point.x,
                (int) point.y
        );

    }

    // ================= RESULT FROM ADD POST =================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {

            Post post = new Post(
                    data.getStringExtra("topic"),
                    data.getStringExtra("description"),
                    data.getDoubleExtra("lat", 0),
                    data.getDoubleExtra("lng", 0),
                    data.getStringExtra("imageUri")
            );

            postList.add(post);

            if (mapLibreMapGlobal != null) {
                addMarker(post);
            }
        }
    }

    // ================= LIFECYCLE =================
    @Override protected void onStart() { super.onStart(); mapView.onStart(); }
    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onPause() { super.onPause(); mapView.onPause(); }
    @Override protected void onStop() { super.onStop(); mapView.onStop(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
}