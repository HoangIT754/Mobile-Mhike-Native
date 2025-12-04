package com.example.mhikenative;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhikenative.data.HikeDbHelper;
import com.example.mhikenative.model.Observation;
import com.example.mhikenative.ui.ObservationAdapter;

import java.util.ArrayList;
import java.util.List;

public class ObservationListActivity extends AppCompatActivity {

    public static final String EXTRA_HIKE_ID = "extra_hike_id";
    public static final String EXTRA_OBSERVATION_ID = "extra_observation_id";

    private long hikeId;
    private String hikeName;

    private TextView txtHikeTitle;
    private RecyclerView recyclerObs;
    private Button btnAddObs;

    private HikeDbHelper dbHelper;
    private ObservationAdapter adapter;
    private List<Observation> observations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation_list);

        Button btnBackObs = findViewById(R.id.btnBackObs);
        btnBackObs.setOnClickListener(v -> finish());

        txtHikeTitle = findViewById(R.id.txtHikeTitle);
        recyclerObs = findViewById(R.id.recyclerObs);
        btnAddObs = findViewById(R.id.btnAddObs);

        dbHelper = new HikeDbHelper(this);

        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, 0);
        hikeName = getIntent().getStringExtra("extra_hike_name");

        txtHikeTitle.setText("Observations for: " + hikeName);

        adapter = new ObservationAdapter(observations, new ObservationAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Observation obs) {
                Intent intent = new Intent(ObservationListActivity.this, ObservationFormActivity.class);
                intent.putExtra(EXTRA_OBSERVATION_ID, obs.getId());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Observation obs) {
                confirmDelete(obs);
            }
        });

        recyclerObs.setLayoutManager(new LinearLayoutManager(this));
        recyclerObs.setAdapter(adapter);

        btnAddObs.setOnClickListener(v -> {
            Intent intent = new Intent(ObservationListActivity.this, ObservationFormActivity.class);
            intent.putExtra(EXTRA_HIKE_ID, hikeId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservations();
    }

    private void confirmDelete(Observation obs) {
        new AlertDialog.Builder(this)
                .setTitle("Delete observation")
                .setMessage("Delete this observation?")
                .setPositiveButton("Yes", (d, w) -> {
                    dbHelper.deleteObservation(obs.getId());
                    loadObservations();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void loadObservations() {
        List<Observation> list = dbHelper.getObservationsForHike(hikeId);
        adapter.setData(list);
    }
}

