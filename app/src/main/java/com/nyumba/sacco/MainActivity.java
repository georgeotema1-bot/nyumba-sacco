package com.nyumba.sacco;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private String selectedLoanType = null;
    private int months = 1;

    private TextView tvStatus;
    private TextView tvMonths;
    private EditText etAmount;
    private Button btnCalculate;

    private LinearLayout[] loanItems;
    private String[] loanNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // EDGE TO EDGE - must be before super? Actually EdgeToEdge.enable before setContentView
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Make system bars transparent so content draws behind them
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        // Views
        View root = findViewById(R.id.root);
        LinearLayout scrollContent = findViewById(R.id.scroll_content);
        View bottomWave = findViewById(R.id.bottom_wave_container);
        View fab = findViewById(R.id.fab_add);
        TextView tvFooter = findViewById(R.id.tv_footer);

        tvStatus = findViewById(R.id.tv_status);
        tvMonths = findViewById(R.id.tv_months);
        etAmount = findViewById(R.id.et_amount);
        btnCalculate = findViewById(R.id.btn_calculate);

        // EDGE TO EDGE INSETS - this is the key part
        // We keep background edge-to-edge, but push content away from status bar / nav bar
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());

            // 1. Top: content starts BELOW status bar
            int topPadding = systemBars.top + dpToPx(12);
            scrollContent.setPadding(
                    scrollContent.getPaddingLeft(),
                    topPadding,
                    scrollContent.getPaddingRight(),
                    scrollContent.getPaddingBottom()
            );

            // 2. Bottom wave: extend under navigation bar
            // We keep wave height 72dp + nav bar height, and push footer text up
            bottomWave.setPadding(0, 0, 0, systemBars.bottom);
            tvFooter.setPadding(
                    tvFooter.getPaddingLeft(),
                    tvFooter.getPaddingTop(),
                    tvFooter.getPaddingRight(),
                    dpToPx(8) + systemBars.bottom
            );

            // 3. FAB: sit above wave + nav bar
            // FAB is constrained to top of wave, so it already moves. No extra work needed.

            // 4. If keyboard is open, don't let bottom wave overlap input
            if (ime.bottom > 0) {
                bottomWave.setVisibility(View.GONE);
            } else {
                bottomWave.setVisibility(View.VISIBLE);
            }

            return insets;
        });

        // Loan types
        loanNames = new String[]{
                "Development", "Item", "Education", "Wezesha",
                "Refinance", "School fees", "Emergency", "Mavuno"
        };
        loanItems = new LinearLayout[]{
                findViewById(R.id.loan_development),
                findViewById(R.id.loan_item),
                findViewById(R.id.loan_education),
                findViewById(R.id.loan_wezesha),
                findViewById(R.id.loan_refinance),
                findViewById(R.id.loan_schoolfees),
                findViewById(R.id.loan_emergency),
                findViewById(R.id.loan_mavuno)
        };

        for (int i = 0; i < loanItems.length; i++) {
            final int index = i;
            loanItems[i].setOnClickListener(v -> selectLoanType(index));
        }

        // Months stepper
        TextView btnMinus = findViewById(R.id.btn_minus);
        TextView btnPlus = findViewById(R.id.btn_plus);

        btnMinus.setOnClickListener(v -> {
            if (months > 1) {
                months--;
                tvMonths.setText(String.valueOf(months));
                updateCalculateState();
            }
        });
        btnPlus.setOnClickListener(v -> {
            if (months < 60) {
                months++;
                tvMonths.setText(String.valueOf(months));
                updateCalculateState();
            }
        });

        // Amount watcher
        etAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                updateCalculateState();
            }
        });

        // Calculate
        btnCalculate.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            if (selectedLoanType == null) {
                Toast.makeText(this, "Please select loan type", Toast.LENGTH_SHORT).show();
                return;
            }
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    Toast.makeText(this, "Amount must be more than 0", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Placeholder calculation - rates come from Settings screen in Step 2
                // For now: simple monthly = amount / months
                double monthly = amount / months;
                NumberFormat fmt = NumberFormat.getNumberInstance(Locale.US);
                fmt.setMaximumFractionDigits(2);
                String msg = selectedLoanType + " • KSh " + fmt.format(amount)
                        + " / " + months + " months\nEst. Monthly: KSh " + fmt.format(monthly)
                        + " (rates set in Settings)";
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            }
        });

        // Settings
        ImageButton btnSettings = findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Settings - Step 2: Loan rates & limits", Toast.LENGTH_SHORT).show();
        });

        // FAB
        fab.setOnClickListener(v -> {
            Toast.makeText(this, "Add - new calculation / history", Toast.LENGTH_SHORT).show();
        });

        updateCalculateState();
    }

    private void selectLoanType(int index) {
        selectedLoanType = loanNames[index];
        for (int i = 0; i < loanItems.length; i++) {
            if (i == index) {
                loanItems[i].setBackgroundResource(R.drawable.bg_loan_item_selected);
            } else {
                loanItems[i].setBackgroundResource(R.drawable.bg_loan_item);
            }
        }
        tvStatus.setText(selectedLoanType + " selected");
        updateCalculateState();
    }

    private void updateCalculateState() {
        String amountStr = etAmount.getText().toString().trim();
        boolean hasAmount = false;
        if (!amountStr.isEmpty()) {
            try {
                hasAmount = Double.parseDouble(amountStr) > 0;
            } catch (NumberFormatException e) {
                hasAmount = false;
            }
        }
        boolean ready = selectedLoanType != null && hasAmount;
        if (ready) {
            btnCalculate.setBackgroundResource(R.drawable.bg_calculate_enabled);
            btnCalculate.setTextColor(Color.WHITE);
        } else {
            btnCalculate.setBackgroundResource(R.drawable.bg_calculate);
            btnCalculate.setTextColor(getResources().getColor(R.color.calculate_disabled_text));
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
