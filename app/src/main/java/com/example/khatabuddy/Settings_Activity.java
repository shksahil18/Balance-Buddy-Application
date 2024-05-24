package com.example.khatabuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.example.demo_company.DataHelper;
import com.example.demo_company.R;

public class Settings_Activity extends AppCompatActivity {


    Switch autoBackUp;

    ImageView minus,plus,auto_minus, auto_plus;
    RelativeLayout auto_backup_setting;

    TextView backup_reminder_days,days, auto_backup_day;
    DataHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        initToobar();

        database = new DataHelper(this);
        autoBackUp = findViewById(R.id.autoBackUp);
        minus = findViewById(R.id.minus);
        plus = findViewById(R.id.plus);
        backup_reminder_days = findViewById(R.id.backup_reminder_days);
        days = findViewById(R.id.days);
        auto_backup_setting = findViewById(R.id.auto_backup_setting);
        auto_minus = findViewById(R.id.auto_minus);
        auto_plus = findViewById(R.id.auto_plus);
        auto_backup_day = findViewById(R.id.auto_backup_day);

        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(backup_reminder_days.getText().toString().trim());
                if (day > 1)
                {
                    backup_reminder_days.setText("" + (day-1));
                    database.setSetting("MANUAL_BACKUP_DAYS", "" + (day -1));
                }
                else {
                    backup_reminder_days.setText("" + 7);
                    database.setSetting("MANUAL_BACKUP_DAYS", "7");
                }

            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(backup_reminder_days.getText().toString().trim());
                if(day>=7) {
                    backup_reminder_days.setText("" +1);
                    database.setSetting("MANUAL_BACKUP_DAYS", "1");
                }
                else {
                    backup_reminder_days.setText("" + (day + 1));
                    database.setSetting("MANUAL_BACKUP_DAYS", "" + (day + 1));
                }
            }
        });

        auto_minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(auto_backup_day.getText().toString().trim());
                if (day > 1)
                {
                    auto_backup_day.setText("" + (day-1));
                    database.setSetting("AUTO_BACKUP_DAYS", "" + (day -1));
                }
                else {
                    auto_backup_day.setText("" + 7);
                    database.setSetting("AUTO_BACKUP_DAYS", "7");
                }

            }
        });


        auto_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int day = Integer.parseInt(auto_backup_day.getText().toString().trim());
                if(day>=7) {
                    auto_backup_day.setText("" +1);
                    database.setSetting("AUTO_BACKUP_DAYS", "1");
                }
                else {
                    auto_backup_day.setText("" + (day + 1));
                    database.setSetting("AUTO_BACKUP_DAYS", "" + (day + 1));
                }
            }
        });


        autoBackUp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked)
                {
                    auto_backup_setting.setVisibility(View.VISIBLE);
                    database.setSetting("ENABLE_AUTO_BACKUP", "true");
                }
                else {
                    auto_backup_setting.setVisibility(View.GONE);
                    database.setSetting("ENABLE_AUTO_BACKUP", "false");
                }
            }
        });

        String auto_backup = database.getSetting("ENABLE_AUTO_BACKUP");
        if (auto_backup != null && !auto_backup.isEmpty())
        {
            if (auto_backup.equals("true"))
            {
                autoBackUp.setChecked(true);
            }
            else {
                autoBackUp.setChecked(false);
            }
        }

        String manual_backup_days = database.getSetting("MANUAL_BACKUP_DAYS");
        if (manual_backup_days != null && !manual_backup_days.isEmpty())
        {
            backup_reminder_days.setText(manual_backup_days);
        }

        String auto_days = database.getSetting("AUTO_BACKUP_DAYS");
        if (auto_days != null && !auto_days.isEmpty())
        {
            auto_backup_day.setText(auto_days);
        }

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