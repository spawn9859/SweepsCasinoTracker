package com.casinotracker.native_app.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.app.AlertDialog;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.casinotracker.native_app.R;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.util.TimerUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for displaying casino cards.
 */
public class CasinoAdapter extends RecyclerView.Adapter<CasinoAdapter.CasinoViewHolder> {

    public interface OnCasinoActionListener {
        void onCollect(String casinoId, String timerId, Long customTimestamp);

        void onReset(String casinoId, String timerId);

        void onEdit(Casino casino);

        void onDelete(String casinoId);
    }

    private final Context context;
    private final List<Casino> casinos;
    private final OnCasinoActionListener listener;
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private Runnable refreshRunnable;

    public CasinoAdapter(Context context, OnCasinoActionListener listener) {
        this.context = context;
        this.casinos = new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Casino> newCasinos) {
        casinos.clear();
        casinos.addAll(newCasinos);
        notifyDataSetChanged();
    }

    public void startAutoRefresh() {
        stopAutoRefresh();
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                notifyDataSetChanged();
                refreshHandler.postDelayed(this, 60000); // Refresh every minute
            }
        };
        refreshHandler.postDelayed(refreshRunnable, 60000);
    }

    public void stopAutoRefresh() {
        if (refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    @NonNull
    @Override
    public CasinoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_casino_card, parent, false);
        return new CasinoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CasinoViewHolder holder, int position) {
        Casino casino = casinos.get(position);
        holder.bind(casino);
    }

    @Override
    public int getItemCount() {
        return casinos.size();
    }

    class CasinoViewHolder extends RecyclerView.ViewHolder {
        private final TextView casinoName;
        private final TextView tierBadge;
        private final TextView bonusText;
        private final TextView collectionPath;
        private final ImageButton btnVisit;
        private final LinearLayout timersContainer;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        CasinoViewHolder(@NonNull View itemView) {
            super(itemView);
            casinoName = itemView.findViewById(R.id.casino_name);
            tierBadge = itemView.findViewById(R.id.tier_badge);
            bonusText = itemView.findViewById(R.id.bonus_text);
            collectionPath = itemView.findViewById(R.id.collection_path);
            btnVisit = itemView.findViewById(R.id.btn_visit);
            timersContainer = itemView.findViewById(R.id.timers_container);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }

        void bind(Casino casino) {
            // Check if any timer is ready and apply glow effect
            boolean anyReady = false;
            for (Timer timer : casino.getTimers()) {
                if (TimerUtils.isReady(timer.getLastCollected(), timer.getFrequency())) {
                    anyReady = true;
                    break;
                }
            }

            // Apply background based on ready state
            if (anyReady) {
                itemView.setBackgroundResource(R.drawable.card_ready_glow);
            } else {
                itemView.setBackgroundResource(R.drawable.glass_card_background);
            }

            // Name
            casinoName.setText(casino.getName());

            // Tier badge
            String tier = casino.getTier();
            tierBadge.setText(tier != null ? tier : "-");
            setTierBadgeStyle(tier);

            // Bonus
            String bonus = casino.getBonus();
            if (bonus != null && !bonus.isEmpty()) {
                bonusText.setVisibility(View.VISIBLE);
                bonusText.setText(bonus);
            } else {
                bonusText.setVisibility(View.GONE);
            }

            // Collection path
            String path = casino.getCollectionPath();
            if (path != null && !path.isEmpty()) {
                collectionPath.setVisibility(View.VISIBLE);
                collectionPath.setText("PATH: " + path);
            } else {
                collectionPath.setVisibility(View.GONE);
            }

            // Visit button
            btnVisit.setOnClickListener(v -> {
                String url = casino.getUrl();
                if (url != null && !url.isEmpty()) {
                    if (!url.startsWith("http")) {
                        url = "https://" + url;
                    }
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    context.startActivity(intent);
                }
            });

            // Edit button
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEdit(casino);
                }
            });

            // Delete button
            btnDelete.setOnClickListener(v -> {
                showDeleteConfirmation(casino);
            });

            // Build timers
            buildTimers(casino);
        }

        private void setTierBadgeStyle(String tier) {
            int bgRes;
            int textColor;

            if ("A".equals(tier)) {
                bgRes = R.drawable.tier_badge_gold;
                textColor = ContextCompat.getColor(context, R.color.tier_gold_dark);
            } else if ("B".equals(tier)) {
                bgRes = R.drawable.tier_badge_silver;
                textColor = ContextCompat.getColor(context, R.color.text_primary);
            } else if ("New".equals(tier)) {
                bgRes = R.drawable.tier_badge_new;
                textColor = ContextCompat.getColor(context, R.color.text_primary);
            } else {
                bgRes = R.drawable.tier_badge_standard;
                textColor = ContextCompat.getColor(context, R.color.text_primary);
            }

            tierBadge.setBackgroundResource(bgRes);
            tierBadge.setTextColor(textColor);
        }

        private void buildTimers(Casino casino) {
            timersContainer.removeAllViews();

            List<Timer> timers = casino.getTimers();
            if (timers == null || timers.isEmpty()) {
                // Fallback: create a default timer view
                Timer defaultTimer = new Timer("default", "Daily Bonus",
                        casino.getFrequency() != null ? casino.getFrequency() : "24hr");
                defaultTimer.setLastCollected(casino.getLastCollected());
                addTimerView(casino, defaultTimer);
            } else {
                for (Timer timer : timers) {
                    addTimerView(casino, timer);
                }
            }
        }

        private void addTimerView(Casino casino, Timer timer) {
            View timerView = LayoutInflater.from(context).inflate(R.layout.item_timer, timersContainer, false);

            TextView timerName = timerView.findViewById(R.id.timer_name);
            TextView timerFrequency = timerView.findViewById(R.id.timer_frequency);
            ImageButton btnCustomTime = timerView.findViewById(R.id.btn_custom_time);
            Button btnAction = timerView.findViewById(R.id.btn_action);

            timerName.setText(timer.getName());
            timerFrequency.setText("(" + timer.getFrequency() + ")");

            boolean isReady = TimerUtils.isReady(timer.getLastCollected(), timer.getFrequency());

            if (isReady) {
                // Show Collect button
                btnAction.setText("✓ Collect");
                btnAction.setBackgroundResource(R.drawable.button_ready);
                btnCustomTime.setVisibility(View.VISIBLE);

                btnAction.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onCollect(casino.getId(), timer.getId(), null);
                    }
                });

                btnCustomTime.setOnClickListener(v -> {
                    showCustomTimeDialog(casino, timer);
                });
            } else {
                // Show countdown and Reset option
                long remaining = TimerUtils.getTimeRemaining(timer.getLastCollected(), timer.getFrequency());
                String timeText = TimerUtils.formatTimeRemaining(remaining);
                btnAction.setText("↺ " + timeText);
                btnAction.setBackgroundResource(R.drawable.button_reset);
                btnCustomTime.setVisibility(View.GONE);

                btnAction.setOnClickListener(v -> {
                    showResetConfirmation(casino, timer);
                });
            }

            timersContainer.addView(timerView);
        }

        private void showCustomTimeDialog(Casino casino, Timer timer) {
            EditText input = new EditText(context);
            input.setHint("Hours ago (0 for now)");
            input.setInputType(
                    android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            input.setTextColor(ContextCompat.getColor(context, R.color.text_primary));

            new AlertDialog.Builder(context)
                    .setTitle(R.string.dialog_custom_time_title)
                    .setMessage(R.string.dialog_custom_time_message)
                    .setView(input)
                    .setPositiveButton(R.string.action_collect, (dialog, which) -> {
                        String hoursStr = input.getText().toString();
                        try {
                            double hours = hoursStr.isEmpty() ? 0 : Double.parseDouble(hoursStr);
                            long timestamp = System.currentTimeMillis() - (long) (hours * 60 * 60 * 1000);
                            if (listener != null) {
                                listener.onCollect(casino.getId(), timer.getId(), timestamp);
                            }
                        } catch (NumberFormatException e) {
                            // Invalid input, ignore
                        }
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }

        private void showResetConfirmation(Casino casino, Timer timer) {
            new AlertDialog.Builder(context)
                    .setTitle(R.string.dialog_reset_title)
                    .setMessage(R.string.dialog_reset_message)
                    .setPositiveButton(R.string.action_reset, (dialog, which) -> {
                        if (listener != null) {
                            listener.onReset(casino.getId(), timer.getId());
                        }
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }

        private void showDeleteConfirmation(Casino casino) {
            new AlertDialog.Builder(context)
                    .setTitle(R.string.dialog_delete_title)
                    .setMessage(R.string.dialog_delete_message)
                    .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                        if (listener != null) {
                            listener.onDelete(casino.getId());
                        }
                    })
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        }
    }
}
