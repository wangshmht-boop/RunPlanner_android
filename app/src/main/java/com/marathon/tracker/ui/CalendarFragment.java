package com.marathon.tracker.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.marathon.tracker.R;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.util.AppUtils;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private RecyclerView rvCalendar;
    private TextView tvMonth, tvDetailDate, tvDetailContent;
    private Button btnAddLog, btnSetRace;
    private View detailCard;

    private Calendar currentCal = Calendar.getInstance();
    private String selectedDate = null;
    private CalendarAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        rvCalendar = view.findViewById(R.id.rv_calendar);
        tvMonth = view.findViewById(R.id.tv_month_title);
        tvDetailDate = view.findViewById(R.id.tv_detail_date);
        tvDetailContent = view.findViewById(R.id.tv_detail_content);
        btnAddLog = view.findViewById(R.id.btn_add_log);
        btnSetRace = view.findViewById(R.id.btn_set_race);
        detailCard = view.findViewById(R.id.card_day_detail);

        rvCalendar.setLayoutManager(new GridLayoutManager(getContext(), 7));
        adapter = new CalendarAdapter();
        rvCalendar.setAdapter(adapter);

        tvMonth.setText(new SimpleDateFormat("MMMM yyyy", Locale.US).format(currentCal.getTime()));

        // 【关键修复】这里使用 observe 来监听 LiveData，而不是直接 getValue()
        // 这样当 EditLogActivity 保存数据返回后，列表也会自动刷新
        observeMonthData();

        btnAddLog.setOnClickListener(v -> {
            if(selectedDate != null) {
                Intent i = new Intent(getActivity(), EditLogActivity.class);
                i.putExtra("date", selectedDate);
                startActivity(i);
            }
        });

        btnSetRace.setOnClickListener(v -> showRaceDialog());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 如果之前选中了日期，返回时刷新下方详情卡片的内容
        if (selectedDate != null) {
            onDateSelected(selectedDate);
        }
    }

    private void observeMonthData() {
        Calendar temp = (Calendar) currentCal.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        String start = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(temp.getTime());
        temp.add(Calendar.MONTH, 1);
        temp.add(Calendar.DAY_OF_YEAR, -1);
        String end = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(temp.getTime());

        // 使用 observe 监听数据变化
        AppDatabase.getDatabase(getContext()).appDao().getRecordsBetween(start, end)
                .observe(getViewLifecycleOwner(), records -> {
                    adapter.setDays(currentCal, records);
                });
    }

    private void onDateSelected(String date) {
        selectedDate = date;
        detailCard.setVisibility(View.VISIBLE);
        tvDetailDate.setText(date);

        // 详情卡片的数据仍使用同步获取，保证即时性
        DailyRecord r = AppDatabase.getDatabase(getContext()).appDao().getRecordSync(date);
        String content = "No log available.";
        boolean hasClickableLog = false;

        if (r != null) {
            StringBuilder sb = new StringBuilder();
            if (r.isRaceDay) {
                sb.append("🏁 RACE DAY: ").append(r.raceName).append("\nGoal: ").append(r.raceGoalTime).append("\n\n");
            }
            if (r.hasLog) {
                sb.append(r.logType).append("\nDistance: ").append(r.logDistance).append("km\nPace: ").append(r.logPace);
                hasClickableLog = true;
            }
            if (sb.length() > 0) content = sb.toString();
        }
        tvDetailContent.setText(content);

        if (hasClickableLog) {
            detailCard.setOnClickListener(v -> {
                Intent i = new Intent(getActivity(), LogDetailActivity.class);
                i.putExtra("date", date);
                startActivity(i);
            });
        } else {
            detailCard.setOnClickListener(null);
        }

        // 只有今天及以前的日期可以添加日志
        if (date.compareTo(AppUtils.getTodayDate()) <= 0) {
            btnAddLog.setVisibility(View.VISIBLE);
            btnSetRace.setVisibility(View.VISIBLE);
        } else {
            btnAddLog.setVisibility(View.GONE);
            btnSetRace.setVisibility(View.VISIBLE);
        }
    }

    private void showRaceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_set_race, null);
        EditText etName = v.findViewById(R.id.et_race_name);
        EditText etDist = v.findViewById(R.id.et_race_dist);
        EditText etGoal = v.findViewById(R.id.et_race_goal);

        builder.setView(v)
                .setTitle("Set Race Day")
                .setPositiveButton("Save", (d, w) -> {
                    DailyRecord r = AppDatabase.getDatabase(getContext()).appDao().getRecordSync(selectedDate);
                    if (r == null) r = new DailyRecord(selectedDate);
                    r.isRaceDay = true;
                    r.raceName = etName.getText().toString();
                    r.raceDistance = Double.parseDouble(etDist.getText().toString());
                    r.raceGoalTime = etGoal.getText().toString();
                    AppDatabase.getDatabase(getContext()).appDao().insertRecord(r);
                    // 数据变化会自动触发 observe 更新 UI，不需要手动 loadMonthData
                    onDateSelected(selectedDate);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.Holder> {
        List<String> days = new ArrayList<>();
        List<DailyRecord> records;

        void setDays(Calendar monthCal, List<DailyRecord> recs) {
            this.records = recs;
            days.clear();
            Calendar c = (Calendar) monthCal.clone();
            c.set(Calendar.DAY_OF_MONTH, 1);
            int startOffset = c.get(Calendar.DAY_OF_WEEK) - 1;
            for(int i=0; i<startOffset-1; i++) days.add("");
            int max = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            for(int i=1; i<=max; i++) days.add(String.valueOf(i));
            notifyDataSetChanged();
        }

        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calendar_day, parent, false);
            return new Holder(v);
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            String day = days.get(position);
            holder.tvNum.setText(day);

            // 重置视图状态
            holder.dot.setVisibility(View.GONE);
            holder.flag.setVisibility(View.GONE);
            holder.tvNum.setBackgroundResource(0);
            holder.itemView.setOnClickListener(null);

            if(day.isEmpty()) {
                return;
            }

            String fullDate = String.format(Locale.US, "%04d-%02d-%02d",
                    currentCal.get(Calendar.YEAR), currentCal.get(Calendar.MONTH)+1, Integer.parseInt(day));

            // 处理选中状态
            if (fullDate.equals(selectedDate)) {
                holder.tvNum.setBackgroundResource(R.drawable.bg_calendar_selection);
            }

            holder.itemView.setOnClickListener(v -> {
                notifyDataSetChanged();
                onDateSelected(fullDate);
            });

            // 处理圆点和旗帜显示
            if(records != null) {
                for (DailyRecord r : records) {
                    if (r.date.equals(fullDate)) {
                        // 1. 显示日志圆点
                        if (r.hasLog) {
                            holder.dot.setVisibility(View.VISIBLE);
                            if (holder.dot.getBackground() instanceof GradientDrawable) {
                                GradientDrawable drawable = (GradientDrawable) holder.dot.getBackground();
                                drawable.mutate();
                                drawable.setColor(AppUtils.getTypeColor(holder.itemView.getContext(), r.logType));
                            }
                        }

                        // 2. 显示比赛旗帜
                        if (r.isRaceDay) {
                            holder.flag.setVisibility(View.VISIBLE);
                        }
                        break;
                    }
                }
            }
        }

        @Override public int getItemCount() { return days.size(); }

        class Holder extends RecyclerView.ViewHolder {
            TextView tvNum;
            View dot;
            ImageView flag;
            Holder(View v) {
                super(v);
                tvNum = v.findViewById(R.id.tv_day_num);
                dot = v.findViewById(R.id.view_dot);
                flag = v.findViewById(R.id.iv_race_flag);
            }
        }
    }
}