package com.example.demo_company;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.khatabuddy.Util.Tools;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class P_Transaction_Recycler_Activity extends AppCompatActivity {

    RecyclerView recyclerView;

    DataHelper dataHelper;

    List<PartyTransactionModel> partyTransactionModels;

    PTransactionAdapter pTransactionAdapter;

    Button Cash_In,Cash_Out;


    RelativeLayout main2;
    PrefManager  manager;

    int partyId = 0;
    String partyName = null;
    boolean isSupplier = false;

    TextView You_Got,You_Give,tamount;

    double creditAmout, debitAmount;

    MaterialButton send_reminder, send_sms;
    double totalAmount;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ptransaction_recycler);
        manager = new PrefManager(this);
        Intent intent = getIntent();
        if (intent.hasExtra("PARTY_ID") && intent.getIntExtra("PARTY_ID", 0) > 0 &&
            intent.hasExtra("PARTY_NAME") && intent.getStringExtra("PARTY_NAME") != null)
        {
            partyId = intent.getIntExtra("PARTY_ID", 0);
            partyName = intent.getStringExtra("PARTY_NAME");
        }
        else {
            finish();
        }

        initToobar();
        partyTransactionModels = new ArrayList<>();
        recyclerView = findViewById(R.id.RecyclerView);
        Cash_Out = findViewById(R.id.Cash_Out);
        Cash_In = findViewById(R.id.Cash_In);
        main2 = findViewById(R.id.main2);
        You_Got = findViewById(R.id.You_Got);
        You_Give = findViewById(R.id.You_Give);
        tamount = findViewById(R.id.tamount);
        send_reminder = findViewById(R.id.send_reminder);
        send_sms = findViewById(R.id.send_sms);


        isSupplier = intent.getBooleanExtra("isSupplier", false);

        dataHelper = new DataHelper(P_Transaction_Recycler_Activity.this);

        if (isSupplier)
        {
            Cash_In.setText("₹  Purchase");
            Cash_Out.setText("₹  Payment");
            You_Got.setText("₹  Purchase");
            You_Give.setText("₹  Payment");
            send_reminder.setText("WhatsApp");
            send_sms.setText("Call");
            send_reminder.setIcon(getDrawable(R.drawable.whatsapp));
            send_sms.setIcon(getDrawable(R.drawable.ic_baseline_call_24));
        }
        else {
            send_reminder.setText("Reminder");
            send_sms.setText("Message");
            send_reminder.setIcon(getDrawable(R.drawable.ic_reminder));
            send_sms.setIcon(getDrawable(R.drawable.ic_reminder));
        }


        recyclerView.setLayoutManager(new LinearLayoutManager(P_Transaction_Recycler_Activity.this));
        pTransactionAdapter = new PTransactionAdapter(P_Transaction_Recycler_Activity.this,partyTransactionModels,listner);

        recyclerView.setAdapter(pTransactionAdapter);

        send_reminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View item) {
                if (isSupplier)
                {
                    //supplier code
                    String number = dataHelper.getPartyNumber(partyId);
                    if (number != null && !number.trim().isEmpty())
                    {
                        String url = "https://api.whatsapp.com/send?phone=" + "91"+number;
                        try {
                            PackageManager pm = getPackageManager();
                            pm.getPackageInfo("com.whatsapp", PackageManager.GET_ACTIVITIES);
                            Intent i = new Intent(Intent.ACTION_VIEW);
                            i.setData(Uri.parse(url));
                            startActivity(i);
                        } catch (PackageManager.NameNotFoundException e) {
                            Toast.makeText(P_Transaction_Recycler_Activity.this, "Whatsapp app not installed in your phone", Toast.LENGTH_SHORT).show();
                            e.printStackTrace();
                        }
                    }
                }
                else {
                    //customer code
                    if (totalAmount > 0)
                    {
                        String msg = "Your payment amount " + Tools.formatter.format(totalAmount) + "is Due. " +
                                "Please complete your payment as soon as possible.\n\n" +
                                "Regards,\n" +
                                manager.getString("COMPANY_NAME", "");
                        String number = dataHelper.getPartyNumber(partyId);
                        if (number != null && !number.trim().isEmpty())
                        {
                            Intent sendIntent = new Intent("android.intent.action.MAIN");
                            sendIntent.putExtra("jid","91" + number.trim() + "@s.whatsapp.net");
                            sendIntent.putExtra(Intent.EXTRA_TEXT, msg);
                            sendIntent.setAction(Intent.ACTION_SEND);
                            sendIntent.setPackage("com.whatsapp");
                            sendIntent.setType("text/plain");
                            startActivity(sendIntent);
                        }
                    }

                }
            }
        });

        send_sms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View item) {
                if (isSupplier)
                {
                    //supplier code
                    String number = dataHelper.getPartyNumber(partyId);
                    if (number != null && !number.trim().isEmpty())
                    {
                        Intent callIntent = new Intent(Intent.ACTION_DIAL);
                        callIntent.setData(Uri.parse("tel:" + number));
                        startActivity(callIntent);
                    }

                }
                else {
                    //customer code
                    if (totalAmount > 0)
                    {
                        String msg = "Your payment amount " + Tools.formatter.format(totalAmount) + "is Due. " +
                                "Please complete your payment as soon as possible.\n\n" +
                                "Regards,\n" +
                                manager.getString("COMPANY_NAME", "");
                        String number = dataHelper.getPartyNumber(partyId);
                        if (number != null && !number.trim().isEmpty())
                        {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + number));
                            intent.putExtra("sms_body", msg);
                            startActivity(intent);
                        }
                    }


                }
            }
        });


//        Add_Transaction.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });

        Cash_In.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("IS_CASHIN", true);
                intent.putExtra("PARTY_ID", partyId);
                intent.putExtra("PARTY_NAME", partyName);
                startActivity(intent);
            }
        });

        Cash_Out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("IS_CASHIN", false);
                intent.putExtra("PARTY_ID", partyId);
                intent.putExtra("PARTY_NAME", partyName);
                startActivity(intent);
            }
        });



//        main2.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
    }

    private void initToobar()
    {
        ActionBar actionBar = getSupportActionBar();
//        actionBar.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.primary)));
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setElevation(0);
        actionBar.setTitle(partyName);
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

    PTransactionAdapter.onClickListner listner = new PTransactionAdapter.onClickListner() {

        public void onItemClick(PartyTransactionModel  partyTransactionModel, int position, View v) {

            Log.w("my","party:-"+partyTransactionModel.getParty_Id());
            if (v.getId() == R.id.mainLayout)
            {
                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
                intent.putExtra("TRANSACTION_ID", partyTransactionModel.getTransaction_Id());
                intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                intent.putExtra("PARTY_NAME", partyTransactionModel.getParty_name());
                startActivity(intent);
            }
            else if (v.getId() == R.id.delete)
            {
                AlertDialog.Builder builder = new AlertDialog.Builder(P_Transaction_Recycler_Activity.this);
                builder.setTitle("Delete Party Transaction");
                builder.setMessage("Are you sure you want to delete this party transaction");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String imageName = partyTransactionModel.getBill_Image();
                        dataHelper.deletePartyTransactionDataById(partyTransactionModel.getTransaction_Id());
                        partyTransactionModels.remove(partyTransactionModel);
                        pTransactionAdapter.notifyDataSetChanged();
                        deleteImage(imageName);

                    }
                });
                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }

                });

                builder.create();
                builder.show();
            } else if (v.getId() == R.id.transactionlayout)
            {
                Intent intent = new Intent(P_Transaction_Recycler_Activity.this,Party_Transaction_Activity.class);
                intent.putExtra("TRANSACTION_ID", partyTransactionModel.getTransaction_Id());
                intent.putExtra("PARTY_ID", partyTransactionModel.getParty_Id());
                intent.putExtra("PARTY_NAME", partyTransactionModel.getParty_name());
                startActivity(intent);
            }
        }
    };

    private void deleteImage(String imageName)
    {
        if (imageName != null) {
            File cachePath = null;
            try {
                cachePath = new File(this.getFilesDir(), "images/" + imageName);
                if (cachePath.exists()) {
                    cachePath.delete();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        partyTransactionModels.clear();
        partyTransactionModels.addAll(dataHelper.viewPartyTransactionData(partyId,manager.getInt("COMPANY_ID")));
        pTransactionAdapter.notifyDataSetChanged();
        updateTotal();

//        for (PartyTransactionModel model :  partyTransactionModels)
//        {
//            if (model.getTransaction_Type().equals("Credit"))
//            {
//                creditAmout += model.getAmount();

//            }
//            else if (model.getTransaction_Type().equals("Debit"))
//            {
//                debitAmount += model.getAmount();
//            }
//        }
//        double diff = creditAmout - debitAmount;
//        if (diff > 0)
//        {
//            tamount.setText("You will get: "+ diff);
//            tamount.setTextColor(Color.parseColor("#43A146"));
//        }
//        else {
//            tamount.setText("You will give: "+ Math.abs(diff));
//            tamount.setTextColor(Color.parseColor("#F44336"));
//        }
        //NOT REQUIRED WE WILL ONLY USE FOR EACH LOOP
//        for (int i=0; i<partyTransactionModels.size(); i++)
//        {
//            if (partyTransactionModels.get(i).getTransaction_Type().equals("Credit"))
//            {
//                creditAmout += partyTransactionModels.get(i).getAmount();
//            }
//            else if (partyTransactionModels.get(i).getTransaction_Type().equals("Debit"))
//            {
//                debitAmount += partyTransactionModels.get(i).getAmount();
//            }
//        }
    }

    private void updateTotal()
    {
        totalAmount = dataHelper.getTotalAmount(partyId, manager.getInt("COMPANY_ID"));
//        double diff = creditAmout - debitAmount;
        if (totalAmount > 0)
        {
            tamount.setText((isSupplier ? "Purchase : ₹  " : "You will get :  ₹" ) + totalAmount);
            tamount.setTextColor(Color.parseColor("#43A146"));
        }
        else {
            tamount.setText((isSupplier ? "Advance : ₹  " : "You will give :  ₹")+ Math.abs(totalAmount));
            tamount.setTextColor(Color.parseColor("#F44336"));


            if (!isSupplier)
            {
                send_reminder.setEnabled(false);
                send_sms.setEnabled(false);
            }
            else {
                send_reminder.setEnabled(true);
                send_sms.setEnabled(true);
            }
        }

    }
}