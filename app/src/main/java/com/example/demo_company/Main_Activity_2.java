//package com.example.demo_company;
//
//import androidx.appcompat.app.AppCompatActivity;
//
//import android.annotation.SuppressLint;
//import android.content.Intent;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.Button;
//import android.widget.ImageView;
//
//public class Main_Activity_2 extends AppCompatActivity {
//
//    Button COMPANY,PARTY,TRANSACTION,CASHBOOK;
//    ImageView searchview;
//    PrefManager manager;
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main2);
//
//        manager = new PrefManager(Main_Activity_2.this);
//        COMPANY = findViewById(R.id.COMPANY);
//        searchview = findViewById(R.id.searchview);
//        PARTY = findViewById(R.id.PARTY);
//        TRANSACTION = findViewById(R.id.TRANSACTION);
//        CASHBOOK = findViewById(R.id.CASHBOOK);
//
//        COMPANY.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                Intent intent = new Intent(Main_Activity_2.this,Recycler_Activity.class);
//                startActivity(intent);
//
//            }
//        });
//
//        PARTY.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Main_Activity_2.this,Recycler_View_Activity.class);
//                startActivity(intent);
//            }
//        });
//
//        TRANSACTION.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Main_Activity_2.this,P_Transaction_Recycler_Activity.class);
//                startActivity(intent);
//            }
//        });
//
//        CASHBOOK.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Main_Activity_2.this,Cashbook_Recycler_Activity.class);
//                startActivity(intent);
//            }
//        });
//        manager.setString("DEMO", "HELLLO");
//        manager.setString("testing", "world");
//        manager.setBoolean("FLAG", true);
//
//        searchview.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                Intent intent=new Intent(Main_Activity_2.this,SearchActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
//    }
//}