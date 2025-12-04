package com.example.mhikenative;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mhikenative.data.HikeDbHelper;
import com.example.mhikenative.model.Hike;

import java.util.Calendar;
import java.util.List;

public class HikeFormActivity extends AppCompatActivity {

    private EditText edtName, edtLocation, edtLength, edtDescription, edtWeather, edtMaxGroup;
    private TextView txtDate;
    private Switch switchParking;
    private Spinner spinnerDifficulty;
    private Button btnSave, btnDelete, btnCancel;

    private HikeDbHelper dbHelper;
    private Hike currentHike;
    private long hikeId = 0;

    private TextView txtError;

    private Button btnObservations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_form);

        dbHelper = new HikeDbHelper(this);

        edtName = findViewById(R.id.edtName);
        edtLocation = findViewById(R.id.edtLocation);
        edtLength = findViewById(R.id.edtLength);
        edtDescription = findViewById(R.id.edtDescription);
        edtWeather = findViewById(R.id.edtWeather);
        edtMaxGroup = findViewById(R.id.edtMaxGroup);
        txtDate = findViewById(R.id.txtDate);
        switchParking = findViewById(R.id.switchParking);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnCancel = findViewById(R.id.btnCancel);
        txtError = findViewById(R.id.txtError);
        btnObservations = findViewById(R.id.btnObservations);

        ArrayAdapter<CharSequence> adapterDifficulty = ArrayAdapter.createFromResource(
                this,
                R.array.difficulty_array,
                android.R.layout.simple_spinner_item);
        adapterDifficulty.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapterDifficulty);

        txtDate.setOnClickListener(v -> pickDate());

        hikeId = getIntent().getLongExtra(MainActivity.EXTRA_HIKE_ID, 0);
        if (hikeId == 0) {
            currentHike = new Hike();
            btnDelete.setVisibility(View.GONE);
            btnObservations.setVisibility(View.GONE);
        } else {
            loadHike();
            btnObservations.setVisibility(View.VISIBLE);
        }

        btnSave.setOnClickListener(v -> saveHike());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnCancel.setOnClickListener(v -> finish());
        btnObservations.setOnClickListener(v -> openObservations());
    }

    private void pickDate() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    String formatted = String.format("%04d-%02d-%02d", y, m + 1, d);
                    txtDate.setText(formatted);
                }, year, month, day);
        dialog.show();
    }

    private void loadHike() {
        List<Hike> list = dbHelper.getAllHikes();
        for (Hike h : list) {
            if (h.getId() == hikeId) {
                currentHike = h;
                break;
            }
        }
        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtName.setText(currentHike.getName());
        edtLocation.setText(currentHike.getLocation());
        txtDate.setText(currentHike.getDate());
        switchParking.setChecked(currentHike.isParking());
        edtLength.setText(String.valueOf(currentHike.getLengthKm()));
        edtDescription.setText(currentHike.getDescription());
        edtWeather.setText(currentHike.getWeather());
        edtMaxGroup.setText(String.valueOf(currentHike.getMaxGroupSize()));

        String diff = currentHike.getDifficulty();
        ArrayAdapter adapter = (ArrayAdapter) spinnerDifficulty.getAdapter();
        int position = adapter.getPosition(diff);
        if (position >= 0) spinnerDifficulty.setSelection(position);
    }

    private void saveHike() {
        txtError.setVisibility(View.GONE);
        txtError.setText("");

        edtName.setError(null);
        edtLocation.setError(null);
        edtLength.setError(null);

        String name = edtName.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();
        String date = txtDate.getText().toString().trim();
        boolean parking = switchParking.isChecked();
        String lengthStr = edtLength.getText().toString().trim();
        String difficulty = spinnerDifficulty.getSelectedItem() != null
                ? spinnerDifficulty.getSelectedItem().toString()
                : "";
        String description = edtDescription.getText().toString().trim();
        String weather = edtWeather.getText().toString().trim();
        String maxGroupStr = edtMaxGroup.getText().toString().trim();

        StringBuilder errorMsg = new StringBuilder();

        if (name.isEmpty()) {
            edtName.setError("Required");
            errorMsg.append("• Name is required!\n");
        }
        if (location.isEmpty()) {
            edtLocation.setError("Required");
            errorMsg.append("• Location is required!\n");
        }
        if (date.isEmpty()) {
            errorMsg.append("• Date is required!\n");
        }
        if (lengthStr.isEmpty()) {
            edtLength.setError("Required");
            errorMsg.append("• Length is required!\n");
        }
        if (difficulty.isEmpty()) {
            errorMsg.append("• Difficulty is required!\n");
        }

        double length = 0;
        if (!lengthStr.isEmpty()) {
            try {
                length = Double.parseDouble(lengthStr);
                if (length <= 0) {
                    edtLength.setError("Must be > 0");
                    errorMsg.append("• Length must be a positive number and geater than 0\n");
                }
            } catch (NumberFormatException e) {
                edtLength.setError("Invalid number");
                errorMsg.append("• Length must be a number\n");
            }
        }

        int maxGroup = 0;
        if (!maxGroupStr.isEmpty()) {
            try {
                maxGroup = Integer.parseInt(maxGroupStr);
            } catch (NumberFormatException e) {
                edtMaxGroup.setError("Invalid number");
                errorMsg.append("• Max group size must be an integer\n");
            }
        }

        if (errorMsg.length() > 0) {
            txtError.setText(errorMsg.toString().trim());
            txtError.setVisibility(View.VISIBLE);
            return;
        }

        if (currentHike == null) currentHike = new Hike();

        currentHike.setName(name);
        currentHike.setLocation(location);
        currentHike.setDate(date);
        currentHike.setParking(parking);
        currentHike.setLengthKm(length);
        currentHike.setDifficulty(difficulty);
        currentHike.setDescription(description);
        currentHike.setWeather(weather);
        currentHike.setMaxGroupSize(maxGroup);

        if (currentHike.getId() == 0) {
            long newId = dbHelper.insertHike(currentHike);
            if (newId > 0) {
                finish();
            }
        } else {
            dbHelper.updateHike(currentHike);
            finish();
        }
    }


    private void confirmDelete() {
        if (currentHike == null || currentHike.getId() == 0) {
            finish();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete '" + edtName.getText().toString().trim() + "' hike?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteHike(currentHike.getId());
                    Toast.makeText(this, "'"+edtName.getText().toString().trim() + "' hike deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void openObservations() {
        if (currentHike == null || currentHike.getId() == 0) return;

        Intent intent = new Intent(this, ObservationListActivity.class);
        intent.putExtra(ObservationListActivity.EXTRA_HIKE_ID, currentHike.getId());
        intent.putExtra("extra_hike_name", currentHike.getName());
        startActivity(intent);
    }
}
