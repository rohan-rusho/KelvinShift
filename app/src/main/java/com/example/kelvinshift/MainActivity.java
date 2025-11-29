package com.example.kelvinshift;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextKelvin;
    private SeekBar seekBarKelvin;
    private TextView textKelvinValue, textKelvinResult;
    private View viewColorPreview;
    private AppCompatButton btnConvert, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private String resultText = "";
    private int kelvin = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextKelvin = findViewById(R.id.editTextKelvin);
        seekBarKelvin = findViewById(R.id.seekBarKelvin);
        textKelvinValue = findViewById(R.id.textKelvinValue);
        textKelvinResult = findViewById(R.id.textKelvinResult);
        viewColorPreview = findViewById(R.id.viewColorPreview);
        btnConvert = findViewById(R.id.btnConvert);
        btnCopy = findViewById(R.id.btnCopyColor);
        btnShare = findViewById(R.id.btnShareColor);
        btnReset = findViewById(R.id.btnResetColor);
        resultCard = findViewById(R.id.resultCardKelvin);

        resultCard.setVisibility(View.VISIBLE);
        textKelvinResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        seekBarKelvin.setProgress(kelvin);
        textKelvinValue.setText("Selected: " + kelvin + "K");

        seekBarKelvin.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                kelvin = Math.max(1000, progress);
                textKelvinValue.setText("Selected: " + kelvin + "K");
                if(fromUser) editTextKelvin.setText("");
                updateColorPreview(kelvin);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        editTextKelvin.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String input = editTextKelvin.getText().toString().trim();
                if (!input.isEmpty()) {
                    try {
                        int entered = Integer.parseInt(input);
                        if (entered < 1000) entered = 1000;
                        if (entered > 10000) entered = 10000;
                        kelvin = entered;
                        seekBarKelvin.setProgress(kelvin);
                        textKelvinValue.setText("Selected: " + kelvin + "K");
                        updateColorPreview(kelvin);
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, "Enter a valid number (1000–10000)", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertKelvin();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });

        updateColorPreview(kelvin);
    }

    private void convertKelvin() {
        // Use kelvin variable
        resultText = kelvin + "K\n" +
                kelvinNameDescription(kelvin) +
                "\n#" + String.format("%06X", (0xFFFFFF & kelvinToColor(kelvin)));
        textKelvinResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
        updateColorPreview(kelvin);
    }

    private void updateColorPreview(int kelvin) {
        int color = kelvinToColor(kelvin);
        viewColorPreview.setBackgroundColor(color);
    }

    // Simple, approximate calculation for color temperature to RGB
    private int kelvinToColor(int kelvin) {
        double tmpKelvin = kelvin / 100.0;
        double red, green, blue;

        // Calculate Red
        if (tmpKelvin <= 66) {
            red = 255;
        } else {
            red = tmpKelvin - 60;
            red = 329.698727446 * Math.pow(red, -0.1332047592);
            red = Math.max(0, Math.min(255, red));
        }
        // Calculate Green
        if (tmpKelvin <= 66) {
            green = tmpKelvin;
            green = 99.4708025861 * Math.log(green) - 161.1195681661;
            green = Math.max(0, Math.min(255, green));
        } else {
            green = tmpKelvin - 60;
            green = 288.1221695283 * Math.pow(green, -0.0755148492);
            green = Math.max(0, Math.min(255, green));
        }
        // Calculate Blue
        if (tmpKelvin >= 66) {
            blue = 255;
        } else if (tmpKelvin <= 19) {
            blue = 0;
        } else {
            blue = tmpKelvin - 10;
            blue = 138.5177312231 * Math.log(blue) - 305.0447927307;
            blue = Math.max(0, Math.min(255, blue));
        }
        return 0xFF << 24 | ((int)red << 16) | ((int)green << 8) | (int)blue;
    }

    private String kelvinNameDescription(int k) {
        if (k < 3000)
            return "Warm (Candlelight)";
        else if (k < 4000)
            return "Warm White";
        else if (k < 5000)
            return "Neutral White";
        else if (k < 6000)
            return "Cool White";
        else if (k < 7000)
            return "Daylight";
        else
            return "Cold (Blue Sky)";
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("KelvinShift Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        kelvin = 3000;
        seekBarKelvin.setProgress(kelvin);
        editTextKelvin.setText("");
        textKelvinValue.setText("Selected: " + kelvin + "K");
        resultText = "";
        textKelvinResult.setText("Result will appear here.");
        updateColorPreview(kelvin);
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}