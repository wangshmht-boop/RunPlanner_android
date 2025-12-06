package com.marathon.tracker.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.marathon.tracker.data.AppDao;
import com.marathon.tracker.data.AppDatabase;
import com.marathon.tracker.data.DailyRecord;
import com.marathon.tracker.data.User;
import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private AppDao appDao;
    private LiveData<User> user;

    public MainViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getDatabase(application);
        appDao = db.appDao();
        user = appDao.getUser();
    }

    public LiveData<User> getUser() { return user; }

    public void saveUser(User user) {
        appDao.insertUser(user);
    }

    public LiveData<DailyRecord> getRecordLive(String date) {
        return appDao.getRecordLive(date);
    }

    public DailyRecord getRecordSync(String date) {
        return appDao.getRecordSync(date);
    }

    public LiveData<List<DailyRecord>> getRecordsBetween(String start, String end) {
        return appDao.getRecordsBetween(start, end);
    }

    public void saveRecord(DailyRecord record) {
        appDao.insertRecord(record);
    }
}