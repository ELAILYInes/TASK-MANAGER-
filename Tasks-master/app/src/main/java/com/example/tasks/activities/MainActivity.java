package com.example.tasks.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.example.tasks.R;
import com.example.tasks.adapter.TaskAdapter;
import com.example.tasks.utils.TaskDatabase;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

/** Écran principal : liste locale, menu, notification et accès à l'API REST. */
public class MainActivity extends AppCompatActivity {
    public static final String ACTION_TASK_CHANGED = "com.example.tasks.ACTION_TASK_CHANGED";
    private static final String CHANNEL_ID = "tasks_channel";
    private ListView taskListView;
    private TextView noData;
    private FloatingActionButton addButton;
    private TaskDatabase database;
    private final ArrayList<String> taskIds = new ArrayList<>();
    private final ArrayList<String> taskNames = new ArrayList<>();
    private final ArrayList<Boolean> taskDone = new ArrayList<>();
    private TaskAdapter adapter;
    private boolean receiverRegistered = false;

    private final BroadcastReceiver taskChangedReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { loadTasks(); }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        taskListView = findViewById(R.id.taskListView);
        noData = findViewById(R.id.noDataTv);
        addButton = findViewById(R.id.homeFabButton);
        database = new TaskDatabase(this);
        adapter = new TaskAdapter(this, taskNames, taskDone, (position, checked) -> {
            database.setDone(taskIds.get(position), checked); // mise à jour dans SQLite
            loadTasks();
        });
        taskListView.setAdapter(adapter);
        addButton.setOnClickListener(v -> startActivity(new Intent(this, AddTaskActivity.class)));
        taskListView.setOnItemClickListener((parent, view, position, id) -> {
            Intent edit = new Intent(this, UpdateTaskActivity.class);
            edit.putExtra("id", taskIds.get(position));
            edit.putExtra("taskName", taskNames.get(position));
            startActivity(edit); // Intent explicite + transmission de données
        });
        registerReceiver(taskChangedReceiver, new IntentFilter(ACTION_TASK_CHANGED));
        receiverRegistered = true;
        createNotificationChannel();
        loadTasks();
    }

    @Override protected void onDestroy() {
        if (receiverRegistered) { unregisterReceiver(taskChangedReceiver); receiverRegistered = false; }
        super.onDestroy();
    }

    @Override protected void onResume() { super.onResume(); loadTasks(); }

    private void loadTasks() {
        taskIds.clear(); taskNames.clear(); taskDone.clear();
        try (Cursor cursor = database.readAllTask()) {
            while (cursor.moveToNext()) {
                taskIds.add(cursor.getString(cursor.getColumnIndexOrThrow(TaskDatabase.COLUMN_ID)));
                taskNames.add(cursor.getString(cursor.getColumnIndexOrThrow(TaskDatabase.COLUMN_TASK)));
                taskDone.add(cursor.getInt(cursor.getColumnIndexOrThrow(TaskDatabase.COLUMN_DONE)) == 1);
            }
        }
        adapter.notifyDataSetChanged();
        noData.setVisibility(taskNames.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu); return true;
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_api) { startActivity(new Intent(this, ApiTasksActivity.class)); return true; }
        if (id == R.id.menu_notification) { showTaskNotification(); return true; }
        if (id == R.id.menu_share) {
            Intent share = new Intent(Intent.ACTION_SEND); // Intent implicite
            share.setType("text/plain"); share.putExtra(Intent.EXTRA_TEXT, "J'organise mes tâches avec Task Manager !");
            startActivity(Intent.createChooser(share, "Partager avec")); return true;
        }
        if (id == R.id.menu_about) {
            new AlertDialog.Builder(this).setTitle("À propos")
                .setMessage("Task Manager\nApplication Android Java/XML avec SQLite, ListView, Intents, BroadcastReceiver et API REST.")
                .setPositiveButton("OK", null).show(); return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Rappels des tâches", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Notifications de démonstration pour l'application Task Manager");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private void showTaskNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher).setContentTitle("Task Manager")
            .setContentText("N'oubliez pas de consulter vos tâches !")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true).setContentIntent(pendingIntent);
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(1001, notification.build());
        Toast.makeText(this, "Notification envoyée", Toast.LENGTH_SHORT).show();
    }
}
