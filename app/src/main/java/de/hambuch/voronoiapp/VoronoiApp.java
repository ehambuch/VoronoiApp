package de.hambuch.voronoiapp;

import static android.os.StrictMode.VmPolicy;
import static android.os.StrictMode.setVmPolicy;

import android.app.Application;
import android.os.Build;

import androidx.annotation.Nullable;

import com.google.android.material.color.DynamicColors;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VoronoiApp extends Application {
    public static final String APPNAME = "VoronoiApp";

    private final ExecutorService executorService = Executors.newFixedThreadPool(1);

    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this); // Material 3 Design

        // check for Android 15+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setVmPolicy(new VmPolicy.Builder()
                    .detectUnsafeIntentLaunch()
                    .build()
            );
        }
    }

    protected void executeBackground(@Nullable Runnable runnable) {
        if(runnable != null)
            executorService.execute(runnable);
    }
}
