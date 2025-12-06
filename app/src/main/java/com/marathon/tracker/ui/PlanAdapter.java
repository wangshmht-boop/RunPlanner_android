package com.marathon.tracker.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.marathon.tracker.R;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.util.AppUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlanAdapter extends RecyclerView.Adapter<PlanAdapter.ViewHolder> {
    private Context context;
    private List<DailyRecord> records = new ArrayList<>();
    private String weekStartDate;

    public PlanAdapter(Context context) {
        this.context = context;
    }

    public void setRecords(List<DailyRecord> records, String weekStartDate) {
        // Need to ensure we have 7 items for the week even if DB returns fewer
        this.weekStartDate = weekStartDate;
        this.records = fillWeek(records, weekStartDate);
        notifyDataSetChanged();
    }

    private List<DailyRecord> fillWeek(List<DailyRecord> dbRecords, String start) {
        List<DailyRecord> fullWeek = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        try {
            cal.setTime(sdf.parse(start));
            for (int i = 0; i < 7; i++) {
                String dateStr = sdf.format(cal.getTime());
                DailyRecord match = null;
                for (DailyRecord r : dbRecords) {
                    if (r.date.equals(dateStr)) {
                        match = r;
                        break;
                    }
                }
                if (match == null) match = new DailyRecord(dateStr);
                fullWeek.add(match);
                cal.add(Calendar.DAY_OF_YEAR, 1);
            }
        } catch (ParseException e) { e.printStackTrace(); }
        return fullWeek;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_plan_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DailyRecord record = records.get(position);

        // Date formatting
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(record.date);
            String dayStr = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(d);
            holder.tvDate.setText(dayStr);
        } catch (ParseException e) {}

        String type = record.planType != null ? record.planType : "Rest";
        holder.tvType.setText(type);

        // 设置背景颜色并保持圆角形状
        // 关键修改：不要使用 setBackgroundColor，而是获取 Drawable 并修改颜色
        if (holder.tvType.getBackground() instanceof GradientDrawable) {
            GradientDrawable drawable = (GradientDrawable) holder.tvType.getBackground();
            drawable.mutate(); // 确保不影响其他复用的 View
            drawable.setColor(AppUtils.getTypeColor(context, type));
        } else {
            // Fallback if background is not set in XML correctly
            holder.tvType.setBackgroundColor(AppUtils.getTypeColor(context, type));
        }

        StringBuilder detail = new StringBuilder();
        if (AppUtils.TYPE_INTERVAL.equals(type)) {
            detail.append(record.intervalSets).append(" x ")
                    .append(record.intervalDistance).append("m @ ")
                    .append(record.intervalPace);
        } else if (AppUtils.TYPE_REST.equals(type)) {
            detail.append("Recovery");
        } else {
            detail.append(record.planDistance).append("km @ ").append(record.planPace);
        }
        holder.tvDetail.setText(detail.toString());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditPlanActivity.class);
            intent.putExtra("start_date", weekStartDate); // Edit whole week
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return records.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvType, tvDetail;
        CardView card;
        ViewHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tv_date_day);
            tvType = v.findViewById(R.id.tv_type_badge);
            tvDetail = v.findViewById(R.id.tv_plan_detail);
            card = v.findViewById(R.id.card_plan);
        }
    }
}