package com.marathon.tracker.util;

import android.content.Context;
import androidx.core.content.ContextCompat;
import com.marathon.tracker.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppUtils {

    public static final String TYPE_JOGGING = "Jogging";
    public static final String TYPE_TEMPO = "Tempo";
    public static final String TYPE_INTERVAL = "Interval";
    public static final String TYPE_REST = "Rest";

    // 获取训练类型对应的颜色
    public static int getTypeColor(Context context, String type) {
        if (type == null) return ContextCompat.getColor(context, R.color.type_rest);
        switch (type) {
            case TYPE_JOGGING: return ContextCompat.getColor(context, R.color.type_jogging);
            case TYPE_TEMPO: return ContextCompat.getColor(context, R.color.type_tempo);
            case TYPE_INTERVAL: return ContextCompat.getColor(context, R.color.type_interval);
            default: return ContextCompat.getColor(context, R.color.type_rest);
        }
    }

    public static String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}