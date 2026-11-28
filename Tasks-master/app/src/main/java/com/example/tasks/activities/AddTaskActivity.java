package com.example.tasks.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.example.tasks.R;
import com.example.tasks.utils.TaskDatabase;

/** Formulaire d'ajout avec validation de saisie. */
public class AddTaskActivity extends AppCompatActivity {
    private EditText taskNameEt;
    private TaskDatabase database;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_add_task);
        database = new TaskDatabase(this);
        taskNameEt = findViewById(R.id.addNewTaskEditText);
        ((ImageView)findViewById(R.id.backBn_addTask)).setOnClickListener(v -> finish());
        findViewById(R.id.doneBn_addTask).setOnClickListener(v -> saveTask());
    }
    private void saveTask() {
        String task = taskNameEt.getText().toString().trim();
        if (task.isEmpty()) { taskNameEt.setError("Veuillez saisir une tâche"); taskNameEt.requestFocus(); return; }
        long result = database.addTask(task);
        if (result == -1) { Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_LONG).show(); return; }
        sendBroadcast(new Intent(MainActivity.ACTION_TASK_CHANGED)); // BroadcastReceiver
        Toast.makeText(this, "Tâche ajoutée", Toast.LENGTH_SHORT).show(); finish();
    }
}
