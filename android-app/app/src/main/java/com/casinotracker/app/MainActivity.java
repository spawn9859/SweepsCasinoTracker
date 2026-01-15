package com.casinotracker.app;

import com.getcapacitor.BridgeActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.app.AlertDialog;

public class MainActivity extends BridgeActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflate and add the overlay layer
        View overlay = getLayoutInflater().inflate(R.layout.info_overlay, null);
        addContentView(overlay, new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT));

        // Setup the info button
        ImageButton infoBtn = overlay.findViewById(R.id.btn_info);
        infoBtn.setOnClickListener(v -> showInfoDialog());

        // Setup the reset button
        ImageButton resetBtn = overlay.findViewById(R.id.btn_reset);
        resetBtn.setOnClickListener(v -> {
            getBridge().getWebView().evaluateJavascript(
                    "window.dispatchEvent(new Event('native-reset-click'));",
                    null);
            android.widget.Toast.makeText(this, "Reset Signal Sent", android.widget.Toast.LENGTH_SHORT).show();
        });
    }

    private void showInfoDialog() {
        new AlertDialog.Builder(this)
                .setTitle("App Features")
                .setMessage("• Turbo Loop: Fast daily collection routine.\n\n" +
                        "• Daily Earnings: Track collected vs available bonuses.\n\n" +
                        "• Efficiency Alerts: Visual cues for overdue collections.\n\n" +
                        "• Native Mode: Smoother performance and animations.")
                .setPositiveButton("Close", null)
                .show();
    }
}
