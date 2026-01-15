package com.casinotracker.native_app;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.repository.CasinoRepository;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Activity for adding or editing a casino.
 */
public class CasinoFormActivity extends AppCompatActivity {

    private CasinoRepository repository;
    private Casino editingCasino;
    private boolean isEditMode = false;

    private TextInputEditText inputName;
    private TextInputEditText inputUrl;
    private Spinner spinnerTier;
    private TextInputEditText inputBonus;
    private TextInputEditText inputFrequency;
    private TextInputEditText inputCollectionPath;
    private TextInputEditText inputRecommendedGame;
    private TextInputEditText inputMinRedemption;
    private SwitchMaterial switchNotify;

    private final String[] TIERS = { "A", "B", "C", "D", "F", "New" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_casino_form);

        repository = new CasinoRepository(this);
        repository.loadCasinos();

        initializeViews();
        checkEditMode();
    }

    private void initializeViews() {
        inputName = findViewById(R.id.input_name);
        inputUrl = findViewById(R.id.input_url);
        spinnerTier = findViewById(R.id.spinner_tier);
        inputBonus = findViewById(R.id.input_bonus);
        inputFrequency = findViewById(R.id.input_frequency);
        inputCollectionPath = findViewById(R.id.input_collection_path);
        inputRecommendedGame = findViewById(R.id.input_recommended_game);
        inputMinRedemption = findViewById(R.id.input_min_redemption);
        switchNotify = findViewById(R.id.switch_notify);

        // Setup tier spinner
        ArrayAdapter<String> tierAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                TIERS);
        tierAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTier.setAdapter(tierAdapter);

        // Back button
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // Save button
        Button btnSave = findViewById(R.id.btn_save);
        btnSave.setOnClickListener(v -> saveCasino());

        // Form title
        TextView formTitle = findViewById(R.id.form_title);
        formTitle.setText(isEditMode ? "Edit Casino" : "Add Casino");
    }

    private void checkEditMode() {
        String casinoId = getIntent().getStringExtra(MainActivity.EXTRA_CASINO_ID);

        if (casinoId != null && !casinoId.isEmpty()) {
            editingCasino = repository.findCasino(casinoId);
            if (editingCasino != null) {
                isEditMode = true;
                populateForm(editingCasino);

                TextView formTitle = findViewById(R.id.form_title);
                formTitle.setText("Edit Casino");
            }
        }
    }

    private void populateForm(Casino casino) {
        inputName.setText(casino.getName());
        inputUrl.setText(casino.getUrl());
        inputBonus.setText(casino.getBonus());
        inputFrequency.setText(casino.getFrequency());
        inputCollectionPath.setText(casino.getCollectionPath());
        inputRecommendedGame.setText(casino.getRecommendedGame());
        inputMinRedemption.setText(casino.getMinRedemption());
        switchNotify.setChecked(casino.isNotifyOnReady());

        // Set tier spinner selection
        String tier = casino.getTier();
        if (tier != null) {
            for (int i = 0; i < TIERS.length; i++) {
                if (TIERS[i].equals(tier)) {
                    spinnerTier.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveCasino() {
        String name = getText(inputName);
        String url = getText(inputUrl);

        // Validate required fields
        if (name.isEmpty()) {
            inputName.setError("Name is required");
            inputName.requestFocus();
            return;
        }

        Casino casino;
        if (isEditMode && editingCasino != null) {
            casino = editingCasino;
        } else {
            casino = new Casino();
            casino.setId(UUID.randomUUID().toString());
            // Initialize default timer for new casino
            casino.setTimers(new ArrayList<>());
        }

        casino.setName(name);
        casino.setUrl(url);
        casino.setTier(TIERS[spinnerTier.getSelectedItemPosition()]);
        casino.setBonus(getText(inputBonus));
        casino.setFrequency(getText(inputFrequency));
        casino.setCollectionPath(getText(inputCollectionPath));
        casino.setRecommendedGame(getText(inputRecommendedGame));
        casino.setMinRedemption(getText(inputMinRedemption));
        casino.setNotifyOnReady(switchNotify.isChecked());

        // Ensure timers are initialized
        casino.initializeTimers();

        // Update the default timer's frequency if changed
        if (!casino.getTimers().isEmpty()) {
            Timer defaultTimer = casino.getTimers().get(0);
            String freq = casino.getFrequency();
            if (freq != null && !freq.isEmpty()) {
                defaultTimer.setFrequency(freq);
            }
        }

        repository.saveCasino(casino);

        Toast.makeText(this, isEditMode ? "Casino updated" : "Casino added", Toast.LENGTH_SHORT).show();

        setResult(RESULT_OK);
        finish();
    }

    private String getText(TextInputEditText input) {
        if (input.getText() == null)
            return "";
        return input.getText().toString().trim();
    }
}
