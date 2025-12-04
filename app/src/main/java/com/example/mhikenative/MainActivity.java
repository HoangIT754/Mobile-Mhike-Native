package com.example.mhikenative;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhikenative.data.HikeDbHelper;
import com.example.mhikenative.model.Hike;
import com.example.mhikenative.ui.HikeAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerHikes;
    private Button btnAdd, btnReset;

    private HikeDbHelper dbHelper;
    private HikeAdapter adapter;
    private List<Hike> hikes = new ArrayList<>();

    public static final String EXTRA_HIKE_ID = "extra_hike_id";

    private EditText edtSearch;
    private Button btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerHikes = findViewById(R.id.recyclerHikes);
        btnAdd = findViewById(R.id.btnAdd);
        btnReset = findViewById(R.id.btnReset);
        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);

        btnSearch.setOnClickListener(v -> performSearch());


        dbHelper = new HikeDbHelper(this);

        adapter = new HikeAdapter(hikes, new HikeAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Hike hike) {
                // mở form edit
                Intent intent = new Intent(MainActivity.this, HikeFormActivity.class);
                intent.putExtra(EXTRA_HIKE_ID, hike.getId());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Hike hike) {
                confirmDeleteHike(hike);
            }
        });

        recyclerHikes.setLayoutManager(new LinearLayoutManager(this));
        recyclerHikes.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HikeFormActivity.class);
            startActivity(intent);
        });

        btnReset.setOnClickListener(v -> confirmReset());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        List<Hike> list = dbHelper.getAllHikes();
        adapter.setData(list);
    }

    private void confirmDeleteHike(Hike hike) {
        new AlertDialog.Builder(this)
                .setTitle("Delete hike")
                .setMessage("Do you want delete hike \"" + hike.getName() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteHike(hike.getId());
                    loadHikes();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Delete all hikes")
                .setMessage("Do you want to delete all hikes?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    dbHelper.deleteAllHikes();
                    loadHikes();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void performSearch() {
        String keyword = edtSearch.getText().toString().trim();
        if (keyword.isEmpty()) {
            loadHikes();
            return;
        }

        List<Hike> result = dbHelper.searchHikesByName(keyword);
        adapter.setData(result);
    }

}