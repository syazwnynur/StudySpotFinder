package com.example.studyspotfinder;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Button btnBackHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        btnBackHome = findViewById(R.id.btnBackHome);
        btnBackHome.setOnClickListener(v -> finish());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            new Handler(Looper.getMainLooper()).postDelayed(
                    () -> mapFragment.getMapAsync(this),
                    300
            );
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Enable zoom controls (+ / -)
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Enable gesture (pinch to zoom)
        mMap.getUiSettings().setZoomGesturesEnabled(true);

        // Default camera – Malaysia
        LatLng malaysia = new LatLng(4.2105, 101.9758);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(malaysia, 6f));

        loadStudySpots();
    }


    // 🔄 AUTO REFRESH BILA BALIK KE MAP
    @Override
    protected void onResume() {
        super.onResume();
        if (mMap != null) {
            loadStudySpots();
        }
    }

    private void loadStudySpots() {

        // 🔥 cache-buster
        String url = "http://10.0.2.2/study_spot/api.php?ts=" + System.currentTimeMillis();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        JSONArray spots = response.getJSONArray("data");

                        mMap.clear();

                        if (spots.length() == 0) {
                            Toast.makeText(this, "No study spot found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

                        for (int i = 0; i < spots.length(); i++) {
                            JSONObject spot = spots.getJSONObject(i);

                            LatLng position = new LatLng(
                                    spot.getDouble("latitude"),
                                    spot.getDouble("longitude")
                            );

                            mMap.addMarker(new MarkerOptions()
                                    .position(position)
                                    .title(spot.getString("spot_name"))
                                    .snippet(
                                            spot.getString("city") + " • " +
                                                    spot.getString("spot_type")
                                    )
                                    .icon(getMarkerIcon(spot.getString("spot_type")))
                            );

                            boundsBuilder.include(position);
                        }

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 120)
                        );

                    } catch (Exception e) {
                        Toast.makeText(this, "Data error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load study spots", Toast.LENGTH_SHORT).show()
        );

        request.setShouldCache(false);
        Volley.newRequestQueue(this).add(request);
    }


    // 🎯 MARKER COLOR BY TYPE
    private BitmapDescriptor getMarkerIcon(String type) {
        switch (type) {
            case "library":
                return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE);
            case "study_cafe":
                return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE);
            case "coworking_space":
                return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET);
            case "campus_area":
                return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN);
            default:
                return BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED);
        }
    }
}
