package com.drzeeshan.tasbeehapp2026;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;

import org.jspecify.annotations.NonNull;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;


public class MainActivity extends AppCompatActivity {

    // --- Logic Variables ---
    int count = 0;
    int limit = 33;
    boolean isMuted = false;

    // Modes
    final int MODE_RESTART = 1;
    final int MODE_STOP = 2;
    final int MODE_CONTINUE = 3;
    int currentMode = MODE_STOP;

    // --- UI & Media ---
    private MediaPlayer clickPlayer, errorPlayer;
    private Vibrator vibrator;
    private TextView txtCount;
    private androidx.constraintlayout.widget.Group buttonContainer;
    private ConstraintLayout mainLayout;
    private Button btnCount, btnL33, btnL100, btnL0, btnReset;

    AdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Fix Window Insets for Edge-to-Edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Objects
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        mainLayout = findViewById(R.id.main);
        buttonContainer = findViewById(R.id.buttonContainer); // Ensure this ID exists in XML
        txtCount = findViewById(R.id.txtCount);
        btnCount = findViewById(R.id.btnCount);
        btnL33 = findViewById(R.id.btnLimit33);
        btnL100 = findViewById(R.id.btnLimit100);
        btnL0 = findViewById(R.id.btnLimitNo);
        btnReset = findViewById(R.id.btnReset);

        clickPlayer = MediaPlayer.create(this, R.raw.click);
        errorPlayer = MediaPlayer.create(this, R.raw.error_sound);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // --- Click Listeners ---

        btnCount.setOnClickListener(v -> {
            if (limit == 0 || count < limit) {
                performIncrement();
            } else {
                handleLimitReached();
            }
        });

        // Using the synchronized updateLimit method for all buttons
        btnL33.setOnClickListener(v -> updateLimit(33));
        btnL100.setOnClickListener(v -> updateLimit(100));
        btnL0.setOnClickListener(v -> updateLimit(0));


        btnReset.setOnClickListener(v -> resetCounter());

        /*
        ADDs
         */

        //Google ADD MOB Code
        // Initialize the Google Mobile Ads SDK on a background thread.
        MobileAds.initialize(this, initializationStatus -> {});

        // Request an anchored adaptive banner with a width of 360.
        //adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, 360));

        //Link add view container
        FrameLayout adContainerView = findViewById(R.id.ad_view_container);

        // Create a new ad view.
        adView = new AdView(this);
        adView.setAdUnitId("ca-app-pub-2702570171882895/6907212368");
        // Request an anchored adaptive banner with a width of 360.
        adView.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, 360));

        // Replace ad container with new ad view.
        adContainerView.removeAllViews();
        adContainerView.addView(adView);

        //start loading AD in the background
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
            }
        });

    }

    private void performIncrement() {
        count++;
        txtCount.setText(String.valueOf(count));
        if (!isMuted && clickPlayer != null) clickPlayer.start();
    }

    private void handleLimitReached() {
        if (!isMuted && errorPlayer != null) errorPlayer.start();
        triggerErrorVibration();

        if (currentMode == MODE_RESTART) {
            count = 0;
            performIncrement();
        } else if (currentMode == MODE_CONTINUE) {
            performIncrement();
        } else {
            Toast.makeText(this, "Limit Reached!", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateLimit(int newLimit) {
        this.limit = newLimit;
        String msg = (limit == 0) ? "No Limit Set" : "Limit set to " + limit;
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private void triggerErrorVibration() {
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(500);
            }
        }
    }

    // --- Menu Handling ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // 1. Background Image Picker
        if (id == R.id.menu_bg_color) {
            showImageBackgroundPicker();
            return true;
        }

        // 2. Limits & Checkmarks
        if (id == R.id.limit_33) { updateLimit(33); item.setChecked(true); return true; }
        if (id == R.id.limit_100) { updateLimit(100); item.setChecked(true); return true; }
        if (id == R.id.limit_300) { updateLimit(300); item.setChecked(true); return true; }
        if (id == R.id.limit_500) { updateLimit(500); item.setChecked(true); return true; }
        if (id == R.id.limit_1000) { updateLimit(1000); item.setChecked(true); return true; }

        // 3. Behavior Modes & Checkmarks
        if (id == R.id.behavior_restart) { currentMode = MODE_RESTART; item.setChecked(true); return true; }
        if (id == R.id.behavior_stop) { currentMode = MODE_STOP; item.setChecked(true); return true; }
        if (id == R.id.behavior_continue) { currentMode = MODE_CONTINUE; item.setChecked(true); return true; }

        // 4. Toggles
        if (id == R.id.menu_mute) {
            isMuted = !item.isChecked();
            item.setChecked(isMuted);
            return true;
        }
        if (id == R.id.menu_hide_buttons) {
            boolean shouldHide = !item.isChecked();
            item.setChecked(shouldHide);
            buttonContainer.setVisibility(shouldHide ? View.GONE : View.VISIBLE);
            return true;
        }

        // New Reset Option
        if (id == R.id.menu_reset) {
            resetCounter();
            return true;
        }

        // New About SU Window
        if (id == R.id.menu_about) {
            Intent intAbout = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intAbout);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showImageBackgroundPicker() {
        String[] options = {"Default (White)", "Islamic Light", "Digital Dark", "Digital Blue", "Digital Green", "Digital Yellow", "Soft Blue", "Soft Green", "Soft Brown"};
        // Ensure these images exist in res/drawable
        // access color through java code  = android.R.color.white
        int[] drawables = {R.drawable.bg_gradient_white, R.drawable.back1, R.drawable.card_background, R.drawable.btn_gradient_primary, R.drawable.bg_gradient_green, R.drawable.bk_gradient_yellow, R.drawable.bg_gradient_softblue, R.drawable.bg_gradient_softgreen, R.drawable.bg_gradient_softbrown};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Background");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                mainLayout.setBackgroundResource(0); // Clear image
                //mainLayout.setBackgroundColor(Color.WHITE);
                mainLayout.setBackgroundResource(R.drawable.bg_gradient_white);

                txtCount.setTextColor(Color.BLACK);
            } else {
                mainLayout.setBackgroundResource(drawables[which]);
                txtCount.setTextColor(Color.WHITE); // Better visibility on images
            }
        });
        builder.show();
    }

    private void resetCounter() {
        count = 0;
        txtCount.setText(String.valueOf(count));

        // Provide feedback to the user
        Toast.makeText(this, "Counter Reset to 0", Toast.LENGTH_SHORT).show();

        // Optional: Play a tiny sound or vibrate slightly to confirm reset
        if (!isMuted && clickPlayer != null) {
            clickPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (clickPlayer != null) clickPlayer.release();
        if (errorPlayer != null) errorPlayer.release();
    }
}