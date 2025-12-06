package com.marathon.tracker.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.marathon.tracker.R;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.DailyRecord;

public class LogDetailActivity extends AppCompatActivity {

    private String date;
    private TextView tvDist, tvPace, tvHr, tvNotes;
    private ImageView img;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_detail);

        date = getIntent().getStringExtra("date");

        tvDist = findViewById(R.id.tv_detail_dist);
        tvPace = findViewById(R.id.tv_detail_pace);
        tvHr = findViewById(R.id.tv_detail_hr);
        tvNotes = findViewById(R.id.tv_detail_notes);
        img = findViewById(R.id.img_detail_photo);

        findViewById(R.id.btn_edit_log).setOnClickListener(v -> {
            Intent i = new Intent(this, EditLogActivity.class);
            i.putExtra("date", date);
            startActivity(i);
            // DO NOT finish() here. We want to come back here after editing.
        });

        findViewById(R.id.btn_delete_log).setOnClickListener(v -> {
            DailyRecord r = AppDatabase.getDatabase(this).appDao().getRecordSync(date);
            if (r != null) {
                r.hasLog = false; // Soft delete log part
                AppDatabase.getDatabase(this).appDao().insertRecord(r);
            }
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        DailyRecord r = AppDatabase.getDatabase(this).appDao().getRecordSync(date);

        if (r == null || !r.hasLog) {
            // If log was deleted or doesn't exist, close page
            finish();
            return;
        }

        tvDist.setText(r.logDistance + " km");
        tvPace.setText(r.logPace);
        tvHr.setText(r.logHeartRate + " bpm");
        tvNotes.setText(r.logNotes);

        if (r.logImageUri != null && !r.logImageUri.isEmpty()) {
            try {
                // 【关键修复】尝试加载图片，如果权限丢失(SecurityException)或图片已删除，捕获异常防止闪退
                img.setImageURI(Uri.parse(r.logImageUri));
            } catch (Exception e) {
                e.printStackTrace();
                // 加载失败时显示一个默认图标或者清空
                img.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            img.setImageDrawable(null); // Clear image if null
        }
    }
}