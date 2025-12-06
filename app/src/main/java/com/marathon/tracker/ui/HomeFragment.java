package com.marathon.tracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.marathon.tracker.R;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.util.AppUtils;
import com.marathon.tracker.viewmodel.MainViewModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private MainViewModel viewModel;
    private PlanAdapter adapter;
    private TextView tvGreeting;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        tvGreeting = view.findViewById(R.id.tv_greeting);
        RecyclerView rv = view.findViewById(R.id.rv_weekly_plan);
        Button btnCreatePlan = view.findViewById(R.id.btn_create_plan);
        Button btnCreateLog = view.findViewById(R.id.btn_create_today_log);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PlanAdapter(getContext());
        rv.setAdapter(adapter);

        // 观察用户信息
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            String name = (user != null && user.name != null) ? user.name : getString(R.string.guest);
            tvGreeting.setText(String.format(getString(R.string.hello_user), name));
        });

        // 获取本周日期范围（周一到周日）
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        String start = formatDate(cal);
        cal.add(Calendar.DAY_OF_YEAR, 6);
        String end = formatDate(cal);

        // 观察本周计划
        viewModel.getRecordsBetween(start, end).observe(getViewLifecycleOwner(), records -> {
            adapter.setRecords(records, start); // start date needed to calculate empty days
        });

        // 跳转
        btnCreatePlan.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditPlanActivity.class);
            intent.putExtra("start_date", start);
            startActivity(intent);
        });

        btnCreateLog.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditLogActivity.class);
            intent.putExtra("date", AppUtils.getTodayDate());
            startActivity(intent);
        });

        return view;
    }

    private String formatDate(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }
}