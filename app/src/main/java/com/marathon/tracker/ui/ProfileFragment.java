package com.marathon.tracker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.marathon.tracker.R;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.User;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        EditText etName = v.findViewById(R.id.et_profile_name);
        EditText etAge = v.findViewById(R.id.et_profile_age);
        EditText etWeight = v.findViewById(R.id.et_profile_weight);
        Button btnSave = v.findViewById(R.id.btn_save_profile);

        AppDatabase db = AppDatabase.getDatabase(getContext());
        db.appDao().getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                etName.setText(user.name);
                etAge.setText(String.valueOf(user.age));
                etWeight.setText(String.valueOf(user.weight));
            }
        });

        btnSave.setOnClickListener(view -> {
            String name = etName.getText().toString();
            int age = Integer.parseInt(etAge.getText().toString());
            float w = Float.parseFloat(etWeight.getText().toString());
            User u = new User(name, age, w);
            u.id = 1; // Single user simple logic
            db.appDao().insertUser(u);
            Toast.makeText(getContext(), "Saved", Toast.LENGTH_SHORT).show();
        });

        return v;
    }
}