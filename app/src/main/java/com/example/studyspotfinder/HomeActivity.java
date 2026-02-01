package com.example.studyspotfinder;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    TextView txtName, txtEmail, txtLocation;
    Button btnAddSpot, btnFindSpot, btnLogout, btnAbout;

    FusedLocationProviderClient locationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtLocation = findViewById(R.id.txtLocation);

        btnAddSpot = findViewById(R.id.btnAddSpot);
        btnFindSpot = findViewById(R.id.btnFindSpot);
        btnLogout   = findViewById(R.id.btnLogout);
        btnAbout    = findViewById(R.id.btnAbout);

        // 🔐 Firebase user
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            txtName.setText("Hi, " + user.getDisplayName() + " 👋");
            txtEmail.setText(user.getEmail());
        }

        // 📍 LOCATION CLIENT
        locationClient = LocationServices.getFusedLocationProviderClient(this);
        detectCurrentLocation(); // 🔥 INI YANG SIR TENGOK

        btnAddSpot.setOnClickListener(v ->
                startActivity(new Intent(this, AddSpotActivity.class)));

        btnFindSpot.setOnClickListener(v ->
                startActivity(new Intent(this, MapActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    // ===============================
    // 📍 DETECT CURRENT LOCATION
    // ===============================
    private void detectCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    1001
            );
            return;
        }

        locationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lng = location.getLongitude();

                        txtLocation.setText(
                                "Current Location: " + lat + ", " + lng
                        );
                    } else {
                        txtLocation.setText("Unable to detect location");
                    }
                });
    }

    // ===============================
    // 🔐 PERMISSION RESULT
    // ===============================
    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1001
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            detectCurrentLocation();
        }
    }
}
