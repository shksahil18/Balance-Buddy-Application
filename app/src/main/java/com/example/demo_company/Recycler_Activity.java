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
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.RelativeLayout;
//
//import java.io.File;
//import java.util.List;
//
//public class Recycler_Activity extends AppCompatActivity {
//
//
//    RecyclerView recyclerView;
//
//    DataHelper dataHelper;
//
//    List<CompanyModel> companyModels;
//
//    RecyclerAdapter recyclerAdapter;
//
//    Button Add_Company;
//
//    ImageView back,search;
//    RelativeLayout main;
//
//    boolean status = false;
//
//    @SuppressLint({"WrongViewCast", "MissingInflatedId"})
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_recycler);
//
//        recyclerView = findViewById(R.id.RecyclerView);
//        Add_Company = findViewById(R.id.Add_Company);
//        main = findViewById(R.id.main);
//        search = findViewById(R.id.search);
//        back = findViewById(R.id.back);
//
////        Intent intent = getIntent();
////        status = intent.getBooleanExtra("isSupplier", false);
////
////        if (status)
////        {
////            Active.set
////        }
//
//        dataHelper = new DataHelper(Recycler_Activity.this);
//
//        companyModels = dataHelper.viewData();
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(Recycler_Activity.this));
//        recyclerAdapter = new RecyclerAdapter(Recycler_Activity.this,companyModels, clickListner);
//
//        recyclerView.setAdapter(recyclerAdapter);
//
//        Add_Company.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Recycler_Activity.this,Comapny_Form_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
////        main.setOnClickListener(new View.OnClickListener() {
////            public void onClick(View v) {
////                Intent intent = new Intent(Recycler_Activity.this,Comapny_Form_Activity.class);
////                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                startActivity(intent);
////            }
////        });
//
//        search.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Recycler_Activity.this,SearchActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
//        back.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                Intent intent = new Intent(Recycler_Activity.this,MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//    }
//
//    RecyclerAdapter.onClickListner clickListner = new RecyclerAdapter.onClickListner() {
//        @Override
//        public void onItemClick(CompanyModel companyModel, int position, View v) {
//            if (v.getId() == R.id.mainLayout)
//            {
//                Intent intent = new Intent(Recycler_Activity.this,Comapny_Form_Activity.class);
//                intent.putExtra("COMPANY_ID", companyModel.getCompany_Id());
//                startActivity(intent);
//            }
//            else if (v.getId() == R.id.delete)
//            {
//                AlertDialog.Builder builder=new AlertDialog.Builder(Recycler_Activity.this);
//                builder.setTitle("Delete Company");
//                builder.setMessage("Are you sure you want to delete this company?");
//                builder.setPositiveButton("yes", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        String imageName = companyModel.getCompany_img();
//                        dataHelper.deleteCompanyDataByID(companyModel.getCompany_Id());
//                        recyclerAdapter.notifyDataSetChanged();
//                        deleteImage(imageName);
//                    }
//                });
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
//        }
//    };
//
//    private void deleteImage(String imageName)
//    {
//        if (imageName != null) {
//            File cachePath = null;
//            try {
//                cachePath = new File(this.getFilesDir(), "images/" + imageName);
//                if (cachePath.exists()) {
//                    cachePath.delete();
//                }
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//}