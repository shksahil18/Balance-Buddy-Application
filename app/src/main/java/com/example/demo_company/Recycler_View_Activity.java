//package com.example.demo_company;
//
//import androidx.appcompat.app.AlertDialog;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import android.annotation.SuppressLint;
//import android.content.DialogInterface;
//import android.content.Intent;
//import android.os.Bundle;
//import android.text.Editable;
//import android.text.TextWatcher;
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//
//import java.util.List;
//
//public class Recycler_View_Activity extends AppCompatActivity {
//
//    RecyclerView recyclerView;
//
//    DataHelper dataHelper;
//    Button Add_Party;
//
//    List<PartyModel> partyModels;
//
//    RecyclerAdapter2 recyclerAdapter2;
//    EditText searchView;
//    TextView heading;
//
//    ImageView back1;
//
//    RelativeLayout main1;
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_recycler_view);
//
//        recyclerView = findViewById(R.id.RecyclerView);
//        Add_Party = findViewById(R.id.Add_Party);
//        back1 = findViewById(R.id.back1);
//        searchView = findViewById(R.id.searchView);
//        main1 = findViewById(R.id.main1);
//        heading = findViewById(R.id.heading);
//
//        boolean isCustomer = getIntent().getBooleanExtra("isCustomer", false);
//        boolean isSupplier = getIntent().getBooleanExtra("isSupplier", false);
//
//
//        dataHelper = new DataHelper(Recycler_View_Activity.this);
//
//        partyModels = dataHelper.ViewCustomerData();
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(Recycler_View_Activity.this));
//        recyclerAdapter2 = new RecyclerAdapter2(Recycler_View_Activity.this,partyModels, clickListner);
//
//        recyclerView.setAdapter(recyclerAdapter2);
//
//        if (isCustomer && !isSupplier)
//        {
//            Add_Party.setText("Add Customer");
//            heading.setText("Customers");
//        }
//        else {
//            Add_Party.setText("Add Supplier");
//            heading.setText("Suppliers");
//        }
//
//        Add_Party.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Recycler_View_Activity.this,Party_Form_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                intent.putExtra("isCustomer", isCustomer);
//                intent.putExtra("isSupplier",isSupplier);
//                startActivity(intent);
//            }
//        });
//
//        back1.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Recycler_View_Activity.this,MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
//
////        main1.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////
////                Intent intent = new Intent(Recycler_View_Activity.this,Party_Form_Activity.class);
////                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                startActivity(intent);
////            }
////        });
//
//        searchView.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//                Log.d("=======>> ", "==========>>> beforeTextChanged ::: " + s);
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//                Log.d("=======>> ", "==========>>> onTextChanged ::: " + s);
//                if(s.length() > 0)
//                {
//                    getSearchedParty(s.toString());
//                }
//
//
//                else {
//                    partyModels.clear();
//                    partyModels.addAll( dataHelper.ViewCustomerData());
//                    recyclerAdapter2.notifyDataSetChanged();
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                Log.d("=======>> ", "==========>>> afterTextChanged ::: " + s.toString());
//            }
//        });
//    }
//
//    RecyclerAdapter2.onClickListner clickListner = new RecyclerAdapter2.onClickListner() {
//        @Override
//        public void onItemClick(PartyModel partyModel, int position, View v) {
//            if (v.getId() == R.id.mainLayout1)
//            {
//                Intent intent = new Intent(Recycler_View_Activity.this,Party_Form_Activity.class);
//                intent.putExtra("PARTY_ID", partyModel.getParty_Id());
//                startActivity(intent);
//            }
//            else if (v.getId() == R.id.delete1)
//            {
//                AlertDialog.Builder builder = new AlertDialog.Builder(Recycler_View_Activity.this);
//                builder.setTitle("Delete Party");
//                builder.setMessage("Are you sure you want to delete this party ?");
//                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//
//                        dataHelper.deletePartyDataByID(partyModel.getParty_Id());
//                        partyModels.remove(partyModel);
//                        recyclerAdapter2.notifyDataSetChanged();
//                    }
//                });
//
//                builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//
//                    }
//                });
//
//                builder.create();
//                builder.show();
//
//            }
//            else if (v.getId() == R.id.selectParty)
//            {
//                Intent intent = new Intent(Recycler_View_Activity.this,P_Transaction_Recycler_Activity.class);
//                intent.putExtra("PARTY_ID", partyModel.getParty_Id());
//                startActivity(intent);
//            }
//        }
//    };
//
//    private void getSearchedParty(String searchText)
//    {
//        partyModels.clear();
//        partyModels.addAll(dataHelper.getSearchPartyData(searchText));
//        recyclerAdapter2.notifyDataSetChanged();
//    }
//}