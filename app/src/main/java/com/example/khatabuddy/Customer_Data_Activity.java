package com.example.khatabuddy;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.example.demo_company.Customer_Adapter;
import com.example.demo_company.DataHelper;
import com.example.demo_company.PTransactionAdapter;
import com.example.demo_company.PartyModel;
import com.example.demo_company.PartyTransactionModel;
import com.example.demo_company.Party_Transaction_Activity;
import com.example.demo_company.PrefManager;
import com.example.demo_company.R;
import com.example.khatabuddy.Adapters.CustomerAdapter;
import com.example.khatabuddy.Report.PrintReport;
import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Customer_Data_Activity extends AppCompatActivity {

    RecyclerView recyclerView;

    DataHelper dataHelper;

    List<PartyTransactionModel> partyTransactionModels;

    Customer_Adapter customerAdapter;

    Button Cash_In, Cash_Out,pdf;

    ImageView back2, search2;

    RelativeLayout main2;

    PrefManager manager;

    int partyId = 0;
    boolean isSupplier = false;

    TextView You_Got, You_Give, creditAmt, debitAmt, diff_amount, start_date, end_date;

    PrintReport printReport;

    AppCompatSpinner spinner_date_selection;

    String[] date_filters = new String[]{"This Month", "Previous Month", "Last 3 Months", "Last 6 Month", "All", "Custom"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_data);
        initToobar();
        manager = new PrefManager(this);

        partyTransactionModels = new ArrayList<>();
        recyclerView = findViewById(R.id.RecyclerView);
//        Cash_Out = findViewById(R.id.Cash_Out);
//        Cash_In = findViewById(R.id.Cash_In);
        back2 = findViewById(R.id.back2);
        search2 = findViewById(R.id.search2);
        main2 = findViewById(R.id.main2);
        You_Got = findViewById(R.id.You_Got);
        You_Give = findViewById(R.id.You_Give);
        creditAmt = findViewById(R.id.creditAmt);
        debitAmt = findViewById(R.id.debitAmt);
        diff_amount = findViewById(R.id.diff_amount);
        pdf = findViewById(R.id.pdf);
        spinner_date_selection = findViewById(R.id.spinner_date_selection);
        start_date = findViewById(R.id.start_date);
        end_date = findViewById(R.id.end_date);



        dataHelper = new DataHelper(Customer_Data_Activity.this);
        printReport = new PrintReport(Customer_Data_Activity.this,dataHelper);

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

        Intent intent = getIntent();

        isSupplier = intent.getBooleanExtra("isSupplier", false);



        if (isSupplier) {
            Cash_In.setText("Purchase");
            Cash_Out.setText("Payment");
            You_Got.setText("Purchase");
            You_Give.setText("Payment");
        }


        recyclerView.setLayoutManager(new LinearLayoutManager(Customer_Data_Activity.this));
        customerAdapter = new Customer_Adapter(Customer_Data_Activity.this, partyTransactionModels, clickListner);

        recyclerView.setAdapter(customerAdapter);

        back2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
                finish();
            }
        });

        search2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,SearchActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
            }
        });

//        pdf.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                printReport.generateCustomerDataReport(partyTransactionModels);
//            }
//        });

        setCurrentMonth();
    }

    Customer_Adapter.onClickListner clickListner = new Customer_Adapter.onClickListner() {

        @Override
        public void onItemClick(PartyTransactionModel partyTransactionModel, int position, View v) {

            if (v.getId() == R.id.mainLayout) {
                Intent intent = new Intent(Customer_Data_Activity.this, Party_Transaction_Activity.class);
                intent.putExtra("TRANSACTION_ID", partyTransactionModel.getTransaction_Id());
                intent.putExtra("PARTY_NAME", partyTransactionModel.getParty_name());
//                    intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                startActivity(intent);
            } else if (v.getId() == R.id.delete) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Customer_Data_Activity.this);
                builder.setTitle("Delete Party Transaction");
                builder.setMessage("Are you sure you want to delete this party transaction");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String imageName = partyTransactionModel.getBill_Image();
                        dataHelper.deletePartyTransactionDataById(partyTransactionModel.getTransaction_Id());
                        partyTransactionModels.remove(partyTransactionModel);
                        customerAdapter.notifyDataSetChanged();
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
                Intent intent = new Intent(Customer_Data_Activity.this, Party_Transaction_Activity.class);
                intent.putExtra("TRANSACTION_ID", partyTransactionModel.getTransaction_Id());
                intent.putExtra("PARTY_NAME", partyTransactionModel.getParty_name());
//                    intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                startActivity(intent);
            }

        }
    };


    protected void onResume() {
        super.onResume();
//        setData();
//            ReportCustomerCash();
    }


//    private void ReportCustomerCash() {
//        List<Double> cashTotalAmount = dataHelper.ReportCustomerCash(manager.getInt("COMPANY_ID"));
//        if (cashTotalAmount != null && cashTotalAmount.size() == 2) {
//            debitAmt.setText("" + cashTotalAmount.get(1));
//            creditAmt.setText("" + cashTotalAmount.get(0));
//        }
//    }


    private void setData()
    {
        partyTransactionModels.clear();
        partyTransactionModels.addAll(dataHelper.customerTransactionReport(manager.getInt("COMPANY_ID"),
                start_date.getText().toString(), end_date.getText().toString()));
        customerAdapter.notifyDataSetChanged();

        float totalCredit = 0;
        float totalDebit = 0;
        for (PartyTransactionModel p : partyTransactionModels)
        {
//            double diff = p.getAmount() ;
            if (p.getTransaction_Type().equals("Credit"))
            {
                totalCredit += p.getAmount();
            }
            else {
                totalDebit += p.getAmount();
            }
        }

        double diff = totalCredit - totalDebit ;

        if (diff >= 0)
        {
            diff_amount.setText("You will get: " + Tools.formatter.format (diff));
            diff_amount.setTextColor(Color.parseColor("#43A146"));
        }
        else {
            diff_amount.setText("You will give: " + Tools.formatter.format (Math.abs(diff)));
            diff_amount.setTextColor(Color.parseColor("#F44336"));
        }

        creditAmt.setText("" + Tools.formatter.format(totalCredit));
        debitAmt.setText("" + Tools.formatter.format(totalDebit));
    }

    private void initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setElevation(0);
        actionBar.setTitle("Reports");
    }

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
        }
        else if (item.getItemId() == R.id.action_pdf) {
            printReport.generateCustomerDataReport(partyTransactionModels);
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
}






