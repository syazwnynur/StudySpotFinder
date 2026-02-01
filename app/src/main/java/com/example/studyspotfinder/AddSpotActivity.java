package com.example.studyspotfinder;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.HashMap;
import java.util.Map;

public class AddSpotActivity extends AppCompatActivity {

    private EditText etName, etCity, etState, etLat, etLng, etReporter;
    private Spinner spinnerType;
    private TextView tvDate;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_spot);

        // ===== Toolbar Back =====
        MaterialToolbar toolbar = findViewById(R.id.addSpotToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // ===== Init Views =====
        etName     = findViewById(R.id.et_place_name);
        etCity     = findViewById(R.id.et_city);
        etState    = findViewById(R.id.et_state);
        etLat      = findViewById(R.id.et_latitude);
        etLng      = findViewById(R.id.et_longitude);
        etReporter = findViewById(R.id.et_reporter);
        spinnerType = findViewById(R.id.spinner_type);
        tvDate     = findViewById(R.id.tv_date);
        btnSubmit  = findViewById(R.id.btn_submit);

        // ===== Spinner (WAJIB ADA) =====
        String[] types = {"library", "study_cafe", "coworking_space", "campus_area"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        // ===== Reporter from Google Login =====
        String reporterName = getIntent().getStringExtra("REPORTER_NAME");
        etReporter.setText(reporterName != null ? reporterName : "Student");

        // ===== Submit =====
        btnSubmit.setOnClickListener(v -> submitSpot());
    }

    // ===== Submit to MySQL API =====
    private void submitSpot() {

        if (etName.getText().toString().trim().isEmpty()
                || etLat.getText().toString().trim().isEmpty()
                || etLng.getText().toString().trim().isEmpty()) {

            Toast.makeText(this, "Please fill in required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2/study_spot/add-spot.php"; // emulator

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Study spot added successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK); // refresh map
                    finish();
                },
                error -> Toast.makeText(this, error.toString(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                // SAFE spinner value
                String type = spinnerType.getSelectedItem() != null
                        ? spinnerType.getSelectedItem().toString()
                        : "library";

                params.put("spot_name", etName.getText().toString().trim());
                params.put("spot_type", type);
                params.put("city", etCity.getText().toString().trim());
                params.put("state", etState.getText().toString().trim());
                params.put("latitude", etLat.getText().toString().trim());
                params.put("longitude", etLng.getText().toString().trim());
                params.put("reported_by", etReporter.getText().toString());
                params.put("api", "1"); // tell PHP this is API

                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
