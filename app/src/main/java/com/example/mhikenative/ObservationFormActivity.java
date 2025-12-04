package com.example.mhikenative;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mhikenative.data.HikeDbHelper;
import com.example.mhikenative.model.Observation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ObservationFormActivity extends AppCompatActivity {

    private EditText edtObsText, edtObsComments;
    private TextView txtObsTime, txtObsError;
    private Button btnObsSave, btnObsDelete, btnObsCancel;

    private HikeDbHelper dbHelper;
    private Observation currentObs;

    private long hikeId;
    private long obsId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_form);

        dbHelper = new HikeDbHelper(this);

        edtObsText = findViewById(R.id.edtObsText);
        edtObsComments = findViewById(R.id.edtObsComments);
        txtObsTime = findViewById(R.id.txtObsTime);
        txtObsError = findViewById(R.id.txtObsError);
        btnObsSave = findViewById(R.id.btnObsSave);
        btnObsDelete = findViewById(R.id.btnObsDelete);
        btnObsCancel = findViewById(R.id.btnObsCancel);

        hikeId = getIntent().getLongExtra(ObservationListActivity.EXTRA_HIKE_ID, 0);
        obsId = getIntent().getLongExtra(ObservationListActivity.EXTRA_OBSERVATION_ID, 0);

        if (obsId == 0) {
            currentObs = new Observation();
            currentObs.setHikeId(hikeId);

            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm",
                    Locale.getDefault()).format(new Date());
            currentObs.setTime(now);

            txtObsTime.setText("Time: " + now);
            btnObsDelete.setVisibility(View.GONE);
        } else {
            // edit
            currentObs = dbHelper.getObservationById(obsId);
            if (currentObs == null) {
                finish();
                return;
            }
            edtObsText.setText(currentObs.getText());
            edtObsComments.setText(currentObs.getComments());
            txtObsTime.setText("Time: " + currentObs.getTime());
        }

        btnObsSave.setOnClickListener(v -> saveObservation());
        btnObsDelete.setOnClickListener(v -> confirmDelete());
        btnObsCancel.setOnClickListener(v -> finish());
    }

    private void saveObservation() {
        txtObsError.setVisibility(View.GONE);
        edtObsText.setError(null);

        String text = edtObsText.getText().toString().trim();
        String comments = edtObsComments.getText().toString().trim();

        if (text.isEmpty()) {
            edtObsText.setError("Required");
            txtObsError.setText("Observation text is required!");
            txtObsError.setVisibility(View.VISIBLE);
            return;
        }

        currentObs.setText(text);
        currentObs.setComments(comments);

        if (currentObs.getId() == 0) {
            long id = dbHelper.insertObservation(currentObs);
            if (id > 0) {
                finish();
            }
        } else {
            dbHelper.updateObservation(currentObs);
            finish();
        }
    }

    private void confirmDelete() {
        if (currentObs == null || currentObs.getId() == 0) {
            finish();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete this observation?")
                .setPositiveButton("Yes", (d, w) -> {
                    dbHelper.deleteObservation(currentObs.getId());
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
