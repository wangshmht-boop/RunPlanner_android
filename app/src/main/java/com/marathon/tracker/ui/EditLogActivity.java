package com.marathon.tracker.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.marathon.tracker.R;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.util.AppUtils;

public class EditLogActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private Spinner spinnerType;
    private EditText etDist, etPace, etHr, etNotes;
    private SeekBar seekFatigue;
    private Uri imageUri;
    private String date;

    private final ActivityResultLauncher<Intent> picker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    imageUri = result.getData().getData();

                    // 【关键修复】获取持久化读取权限，防止重启App后图片无法显示
                    try {
                        final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                        getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
                    } catch (SecurityException e) {
                        e.printStackTrace();
                    }

                    imgPreview.setImageURI(imageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_log);

        date = getIntent().getStringExtra("date");

        imgPreview = findViewById(R.id.img_log_upload);
        spinnerType = findViewById(R.id.spinner_log_type);
        etDist = findViewById(R.id.et_log_dist);
        etPace = findViewById(R.id.et_log_pace);
        etHr = findViewById(R.id.et_log_hr);
        etNotes = findViewById(R.id.et_log_notes);
        seekFatigue = findViewById(R.id.seek_fatigue);
        Button btnSave = findViewById(R.id.btn_log_save);

        // Spinner with workout types
        String[] types = {AppUtils.TYPE_JOGGING, AppUtils.TYPE_TEMPO, AppUtils.TYPE_INTERVAL, AppUtils.TYPE_REST};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        loadExistingData();

        imgPreview.setOnClickListener(v -> {
            // 【关键修复】使用 ACTION_OPEN_DOCUMENT 以支持持久化权限
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            picker.launch(i);
        });

        btnSave.setOnClickListener(v -> saveLog());
    }

    private void loadExistingData() {
        DailyRecord r = AppDatabase.getDatabase(this).appDao().getRecordSync(date);
        if (r != null && r.hasLog) {
            for (int i = 0; i < spinnerType.getCount(); i++) {
                if (spinnerType.getItemAtPosition(i).toString().equals(r.logType)) {
                    spinnerType.setSelection(i);
                    break;
                }
            }
            etDist.setText(String.valueOf(r.logDistance));
            etPace.setText(r.logPace);
            etHr.setText(String.valueOf(r.logHeartRate));
            seekFatigue.setProgress(r.logFatigue);
            etNotes.setText(r.logNotes);
            if (r.logImageUri != null) {
                try {
                    imageUri = Uri.parse(r.logImageUri);
                    imgPreview.setImageURI(imageUri);
                } catch (Exception e) {
                    // 图片加载失败，忽略
                    e.printStackTrace();
                }
            }
        }
    }

    private void saveLog() {
        if (etDist.getText().toString().isEmpty() || etPace.getText().toString().isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        AppDatabase db = AppDatabase.getDatabase(this);
        DailyRecord r = db.appDao().getRecordSync(date);
        if (r == null) r = new DailyRecord(date);

        r.hasLog = true;
        // Get selected type from Spinner
        r.logType = spinnerType.getSelectedItem().toString();
        r.logDistance = Double.parseDouble(etDist.getText().toString());
        r.logPace = etPace.getText().toString();
        r.logHeartRate = etHr.getText().toString().isEmpty() ? 0 : Integer.parseInt(etHr.getText().toString());
        r.logFatigue = seekFatigue.getProgress();
        r.logNotes = etNotes.getText().toString();
        if (imageUri != null) r.logImageUri = imageUri.toString();

        db.appDao().insertRecord(r);

        finish();
    }
}