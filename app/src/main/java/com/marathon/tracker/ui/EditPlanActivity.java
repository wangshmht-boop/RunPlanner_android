package com.marathon.tracker.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.marathon.tracker.R;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.util.AppUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// 为了简化，未使用 ViewModel，直接在这里处理简单的逻辑
public class EditPlanActivity extends AppCompatActivity {

    private List<DailyRecord> weekRecords = new ArrayList<>();
    private int currentDayIndex = 0; // 0=Mon, 6=Sun

    private Spinner spinnerType;
    private EditText etDist, etPace, etSets, etRest;
    private TextView tvDate;
    private LinearLayout daysContainer;

    private String[] types = {AppUtils.TYPE_JOGGING, AppUtils.TYPE_TEMPO, AppUtils.TYPE_INTERVAL, AppUtils.TYPE_REST};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_plan);

        String startDate = getIntent().getStringExtra("start_date");
        initData(startDate);

        spinnerType = findViewById(R.id.spinner_type);
        etDist = findViewById(R.id.et_distance);
        etPace = findViewById(R.id.et_pace);
        etSets = findViewById(R.id.et_sets);
        etRest = findViewById(R.id.et_rest_time);
        tvDate = findViewById(R.id.tv_current_editing_date);
        daysContainer = findViewById(R.id.ll_days_container);
        Button btnSave = findViewById(R.id.btn_save_plan);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        initDayButtons();
        loadUIForDay(0);

        spinnerType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateVisibility(types[position]);
                // Temporary save to list
                saveCurrentToMemory();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSave.setOnClickListener(v -> {
            saveCurrentToMemory(); // Save last edit
            AppDatabase db = AppDatabase.getDatabase(this);
            for (DailyRecord r : weekRecords) {
                // Must fetch existing to preserve Logs if any, merge logic simplified here
                DailyRecord existing = db.appDao().getRecordSync(r.date);
                if (existing != null) {
                    r.hasLog = existing.hasLog;
                    r.logType = existing.logType;
                    // ... copy other log fields ...
                }
                db.appDao().insertRecord(r);
            }
            finish();
        });
    }

    private void initData(String start) {
        AppDatabase db = AppDatabase.getDatabase(this);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(sdf.parse(start));
            for(int i=0; i<7; i++) {
                String d = sdf.format(cal.getTime());
                DailyRecord r = db.appDao().getRecordSync(d);
                if (r == null) r = new DailyRecord(d);
                weekRecords.add(r);
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
        } catch (Exception e) {}
    }

    private void initDayButtons() {
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for(int i=0; i<7; i++) {
            Button b = new Button(this);
            b.setText(days[i]);
            int finalI = i;
            b.setOnClickListener(v -> {
                saveCurrentToMemory();
                currentDayIndex = finalI;
                loadUIForDay(finalI);
            });
            daysContainer.addView(b);
        }
    }

    private void updateVisibility(String type) {
        if (type.equals(AppUtils.TYPE_REST)) {
            etDist.setVisibility(View.GONE);
            etPace.setVisibility(View.GONE);
            etSets.setVisibility(View.GONE);
            etRest.setVisibility(View.GONE);
        } else if (type.equals(AppUtils.TYPE_INTERVAL)) {
            etDist.setVisibility(View.VISIBLE); // Dist per set
            etPace.setVisibility(View.VISIBLE);
            etSets.setVisibility(View.VISIBLE);
            etRest.setVisibility(View.VISIBLE);
        } else {
            etDist.setVisibility(View.VISIBLE);
            etPace.setVisibility(View.VISIBLE);
            etSets.setVisibility(View.GONE);
            etRest.setVisibility(View.GONE);
        }
    }

    private void loadUIForDay(int index) {
        DailyRecord r = weekRecords.get(index);
        tvDate.setText("Editing: " + r.date);

        // Set Spinner
        if (r.planType != null) {
            for(int i=0; i<types.length; i++) {
                if(types[i].equals(r.planType)) spinnerType.setSelection(i);
            }
        } else {
            spinnerType.setSelection(3); // Rest
        }

        etDist.setText(r.planType != null && r.planType.equals(AppUtils.TYPE_INTERVAL) ?
                String.valueOf(r.intervalDistance) : String.valueOf(r.planDistance));
        etPace.setText(r.planType != null && r.planType.equals(AppUtils.TYPE_INTERVAL) ?
                r.intervalPace : r.planPace);
        etSets.setText(String.valueOf(r.intervalSets));
        etRest.setText(String.valueOf(r.intervalRestSeconds));

        updateVisibility(spinnerType.getSelectedItem().toString());
    }

    private void saveCurrentToMemory() {
        DailyRecord r = weekRecords.get(currentDayIndex);
        String type = spinnerType.getSelectedItem().toString();
        r.planType = type;

        try {
            if (type.equals(AppUtils.TYPE_INTERVAL)) {
                r.intervalDistance = Double.parseDouble(etDist.getText().toString());
                r.intervalPace = etPace.getText().toString();
                r.intervalSets = Integer.parseInt(etSets.getText().toString());
                r.intervalRestSeconds = Integer.parseInt(etRest.getText().toString());
            } else if (!type.equals(AppUtils.TYPE_REST)) {
                r.planDistance = Double.parseDouble(etDist.getText().toString());
                r.planPace = etPace.getText().toString();
            }
        } catch (NumberFormatException e) {
            // Ignore parse errors for brevity
        }
    }
}