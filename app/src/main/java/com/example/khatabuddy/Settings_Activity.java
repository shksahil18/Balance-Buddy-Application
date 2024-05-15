package com.example.khatabuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import com.example.demo_company.R;

public class Settings_Activity extends AppCompatActivity {


    Switch autoBackUp;

    ImageView minus,plus;

    TextView backup_reminder_days,days;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        initToobar();
        autoBackUp = findViewById(R.id.autoBackUp);
        minus = findViewById(R.id.minus);
        plus = findViewById(R.id.plus);
        backup_reminder_days = findViewById(R.id.backup_reminder_days);
        days = findViewById(R.id.days);

        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(backup_reminder_days.getText().toString().trim());
                if (day > 1)
                {
                    backup_reminder_days.setText("" + (day-1));
                }

            }
        });


        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(backup_reminder_days.getText().toString().trim());

                backup_reminder_days.setText("" + (day+1));

            }
        });



    }

    private void initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setTitle("Settings");
    }

    @Override
    public boolean onOptionsItemSelected( @NonNull MenuItem item ) {

        if (item.getItemId() == android.R.id.home)
        {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}