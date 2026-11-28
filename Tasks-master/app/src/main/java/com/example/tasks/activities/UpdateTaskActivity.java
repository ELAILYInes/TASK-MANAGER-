package com.example.tasks.activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import com.example.tasks.R;
import com.example.tasks.utils.TaskDatabase;

/** Modification, suppression avec confirmation et partage par Intent implicite. */
public class UpdateTaskActivity extends AppCompatActivity {
    private EditText taskNameEt;
    private String id, taskName;
    private TaskDatabase database;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_update_task);
        database = new TaskDatabase(this); taskNameEt = findViewById(R.id.updateTaskEditText);
        ((ImageView)findViewById(R.id.backButton_update)).setOnClickListener(v -> finish());
        id = getIntent().getStringExtra("id"); taskName = getIntent().getStringExtra("taskName");
        if (id == null || taskName == null) { Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show(); finish(); return; }
        taskNameEt.setText(taskName);
        findViewById(R.id.updateButton).setOnClickListener(v -> updateTask());
        findViewById(R.id.deleteButton).setOnClickListener(v -> confirmDelete());
        findViewById(R.id.shareButton).setOnClickListener(v -> shareTask());
    }
    private void updateTask() {
        String newName = taskNameEt.getText().toString().trim();
        if (newName.isEmpty()) { taskNameEt.setError("Le nom ne peut pas être vide"); return; }
        if (database.updateData(id, newName) > 0) {
            sendBroadcast(new Intent(MainActivity.ACTION_TASK_CHANGED));
            Toast.makeText(this, "Tâche modifiée", Toast.LENGTH_SHORT).show(); finish();
        } else Toast.makeText(this, "Aucune modification effectuée", Toast.LENGTH_SHORT).show();
    }
    private void confirmDelete() {
        new AlertDialog.Builder(this).setTitle("Supprimer la tâche")
            .setMessage("Voulez-vous vraiment supprimer cette tâche ?")
            .setPositiveButton("Oui", (dialog, which) -> {
                database.deleteOneRow(id); sendBroadcast(new Intent(MainActivity.ACTION_TASK_CHANGED)); finish();
            }).setNegativeButton("Non", (dialog, which) -> dialog.dismiss()).show();
    }
    private void shareTask() {
        String text = "Ma tâche : " + taskNameEt.getText().toString().trim();
        Intent intent = new Intent(Intent.ACTION_SEND); intent.setType("text/plain"); intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "Partager la tâche"));
    }
}
