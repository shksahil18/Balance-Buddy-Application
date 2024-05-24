package com.example.khatabuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import com.example.demo_company.CashbookModel;
import com.example.demo_company.Cashbook_Activity;
import com.example.demo_company.DataHelper;
import com.example.demo_company.PrefManager;
import com.example.demo_company.R;
import com.example.demo_company.Supplier_Adapter;
import com.example.khatabuddy.Adapters.CashbookAdapter;
import com.example.khatabuddy.Report.PrintReport;
import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Cashbook_Data_Activity extends AppCompatActivity {

    RecyclerView cashbookRecyclerView;

    DataHelper dataHelper;

    List<CashbookModel> cashbookModels;

    CashbookAdapter cashbookAdapter;
    Button pdf;
    TextView You_Got, You_Give, debitAmt, creditAmt, diff_amount, start_date, end_date;

    PrintReport printReport;
    PrefManager manager;

    AppCompatSpinner spinner_date_selection;
    String[] date_filters = new String[]{"This Month", "Previous Month", "Last 3 Months", "Last 6 Month", "All", "Custom"};


    Supplier_Adapter supplierAdapter;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cashbook_data);
        initToobar();
        manager = new PrefManager(this);

        cashbookModels = new ArrayList<>();
        cashbookRecyclerView = findViewById(R.id.cashbookRecyclerView);
        You_Give = findViewById(R.id.You_Give);
        You_Got = findViewById(R.id.You_Got);
        creditAmt = findViewById(R.id.creditAmt);
        debitAmt = findViewById(R.id.debitAmt);
        diff_amount = findViewById(R.id.diff_amount);
        start_date = findViewById(R.id.start_date);
        end_date = findViewById(R.id.end_date);
        pdf = findViewById(R.id.pdf);
        spinner_date_selection = findViewById(R.id.spinner_date_selection);

        dataHelper = new DataHelper(Cashbook_Data_Activity.this);
        printReport = new PrintReport(Cashbook_Data_Activity.this,dataHelper);

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>
                (this, R.layout.custom_spinner_item,
                        date_filters); //selected item will look like a spinner set from XML
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout
                .simple_spinner_dropdown_item);
        spinner_date_selection.setAdapter(spinnerArrayAdapter);

        spinner_date_selection.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                // your code here
                Log.d("========>>> ", "===================>>>onItemSelected :::  " + date_filters[position]);

                if(position == 0)
                {
                    setCurrentMonth();
                }
                else if(position == 1)
                {
                    setLastMonth();
                }
                else if(position == 2)
                {
                    setLastThreeMonth();
                }
                else if(position == 3)
                {
                    setLastSixMonth();
                }
                else if(position == 4)
                {
//                    setAll();
                }
                else if(position == 5)
                {
//                    setCustom();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
                // your code here
            }

        });

        cashbookRecyclerView.setLayoutManager(new LinearLayoutManager(Cashbook_Data_Activity.this));
        cashbookAdapter = new CashbookAdapter(Cashbook_Data_Activity.this, cashbookModels, clickListner);

        cashbookRecyclerView.setAdapter(cashbookAdapter);

//        pdf.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                printReport.generateCashbookDataReport(cashbookModels);
//            }
//        });

        setCurrentMonth();
    }

     CashbookAdapter.onClicklistner clickListner = new CashbookAdapter.onClicklistner() {
        public void onItemClick(CashbookModel cashbookModel, int position, View v) {

            if (v.getId() == R.id.mainLayout) {
                Intent intent = new Intent(Cashbook_Data_Activity.this, Cashbook_Activity.class);
                intent.putExtra("CASHBOOK_ID", cashbookModel.getCashbook_Id());
//                    intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                startActivity(intent);
            } else if (v.getId() == R.id.delete) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Cashbook_Data_Activity.this);
                builder.setTitle("Delete Party Transaction");
                builder.setMessage("Are you sure you want to delete this party transaction");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String imageName = cashbookModel.getBill_Img();
                        dataHelper.deleteCashbookDataById(cashbookModel.getCashbook_Id());
                        cashbookModels.remove(cashbookModel);
                        cashbookAdapter.notifyDataSetChanged();
//                            deleteImage(imageName);

                    }
                });
                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }

                });

                builder.create();
                builder.show();
            } else if (v.getId() == R.id.transactionlayout) {
                Intent intent = new Intent(Cashbook_Data_Activity.this, Cashbook_Activity.class);
                intent.putExtra("CASHBOOK_ID", cashbookModel.getCashbook_Id());
//                    intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                startActivity(intent);
            }
        }
    };

    protected void onResume() {
        super.onResume();

    }

    private void  initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setElevation(0);
        actionBar.setTitle("Reports");
    }

    @Override
    public boolean onCreateOptionsMenu( Menu menu ) {

        getMenuInflater().inflate(R.menu.menu_icon_pdf, menu);
        return super.onCreateOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected( @NonNull MenuItem item ) {

        if (item.getItemId() == android.R.id.home)
        {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_pdf) {
            printReport.generateCashbookDataReport(cashbookModels);
        }
        return super.onOptionsItemSelected(item);
    }

    private void setCurrentMonth()
    {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH,
                calendar.getActualMinimum(Calendar.DAY_OF_MONTH));
        Date sdate = calendar.getTime();
        start_date.setText(Utils.convertDateToStandardFormat(sdate));

        calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH,
                calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        Date edate = calendar.getTime();
        end_date.setText(Utils.convertDateToStandardFormat(edate));

        setData();

    }
    private void setLastMonth()
    {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -1);
        calendar.set(Calendar.DATE, 1);
        Date sdate = calendar.getTime();
        start_date.setText(Utils.convertDateToStandardFormat(sdate));

        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));
        Date edate = calendar.getTime();
        end_date.setText(Utils.convertDateToStandardFormat(edate));

        setData();
    }
    private void setLastThreeMonth()
    {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -2);
        calendar.set(Calendar.DATE, 1);
        Date sdate = calendar.getTime();
        start_date.setText(Utils.convertDateToStandardFormat(sdate));

        calendar = Calendar.getInstance();
        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));
        Date edate = calendar.getTime();
        end_date.setText(Utils.convertDateToStandardFormat(edate));

        setData();
    }
    private void setLastSixMonth()
    {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -5);
        calendar.set(Calendar.DATE, 1);
        Date sdate = calendar.getTime();
        start_date.setText(Utils.convertDateToStandardFormat(sdate));

        calendar = Calendar.getInstance();
        calendar.set(Calendar.DATE, calendar.getActualMaximum(Calendar.DATE));
        Date edate = calendar.getTime();
        end_date.setText(Utils.convertDateToStandardFormat(edate));

        setData();
    }

    private void setData()
    {
        cashbookModels.clear();
        cashbookModels.addAll(dataHelper.cashbookTransactionReport(manager.getInt("COMPANY_ID"),
                start_date.getText().toString(), end_date.getText().toString()));
        cashbookAdapter.notifyDataSetChanged();
        updateCashTotal();

//        float CashIn = 0;
//        float CashOut = 0;
//
//        double diff = CashIn - CashOut ;
//
//        if (diff >= 0)
//        {
//            diff_amount.setText("Cash In: " + Tools.formatter.format(diff));
//            diff_amount.setTextColor(Color.parseColor("#43A146"));
//        }
//        else {
//            diff_amount.setText("Cash Out: " + Tools.formatter.format(Math.abs(diff)));
//            diff_amount.setTextColor(Color.parseColor("#F44336"));
//        }
//
//        creditAmt.setText("" + CashIn);
//        debitAmt.setText("" + CashOut);

    }

    private void updateCashTotal() {
        List<Double> cashTotalAmount = dataHelper.getCashbookDataAmount(manager.getInt("COMPANY_ID"),
                start_date.getText().toString(), end_date.getText().toString());
        if (cashTotalAmount != null && cashTotalAmount.size() == 2) {
            debitAmt.setText("" + Tools.formatter.format(cashTotalAmount.get(1)));
            creditAmt.setText("" +  Tools.formatter.format (cashTotalAmount.get(0)));
        }
    }
}