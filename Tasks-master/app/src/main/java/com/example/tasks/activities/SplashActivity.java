package com.example.tasks.activities;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.example.tasks.R;

/** Écran de démarrage ; Handler exécute la navigation après un court délai. */
public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openHome = () -> { startActivity(new Intent(SplashActivity.this, MainActivity.class)); finish(); };
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_splash); handler.postDelayed(openHome, 1000);
    }
    @Override protected void onDestroy() { handler.removeCallbacks(openHome); super.onDestroy(); }
}
