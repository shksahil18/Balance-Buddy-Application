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
//public class Cashbook_Recycler_Activity extends AppCompatActivity {
//
//    RecyclerView recyclerView;
//
//    DataHelper dataHelper;
//
//    List<CashbookModel> cashbookModels;
//
//    CashbookAdapter cashbookAdapter;
//
//    Button Add_Cashbook;
//
//    ImageView back3,search3;
//
//    RelativeLayout main3;
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_cashbook_recycler);
//
//        recyclerView = findViewById(R.id.RecyclerView);
//        Add_Cashbook = findViewById(R.id.Add_Cashbook);
//        back3 = findViewById(R.id.back3);
//        search3 = findViewById(R.id.search3);
//        main3 = findViewById(R.id.main3);
//
//        dataHelper = new DataHelper(Cashbook_Recycler_Activity.this);
//
//        cashbookModels = dataHelper.viewCashbookData();
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(Cashbook_Recycler_Activity.this));
//        cashbookAdapter = new CashbookAdapter(Cashbook_Recycler_Activity.this,cashbookModels,clickListner);
//
//        recyclerView.setAdapter(cashbookAdapter);
//
//        Add_Cashbook.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Cashbook_Recycler_Activity.this, Cashbook_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
//        back3.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Cashbook_Recycler_Activity.this, MainActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
//        search3.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Cashbook_Recycler_Activity.this, SearchActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
//
////        main3.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////
////                Intent intent = new Intent(Cashbook_Recycler_Activity.this, Cashbook_Activity.class);
////                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////                startActivity(intent);
////            }
////        });
//    }
//
//    CashbookAdapter.onClickListner clickListner = new CashbookAdapter.onClickListner() {
//        @Override
//        public void onItemClick(CashbookModel cashbookModel, int position, View v) {
//            Log.w("my","company:-"+cashbookModel.getCashbook_Id());
//            if (v.getId() == R.id.mainLayout)
//            {
//                Intent intent = new Intent(Cashbook_Recycler_Activity.this,Cashbook_Activity.class);
//                intent.putExtra("COMPANY_ID", cashbookModel.getCompany_Id());
//                intent.putExtra("CASHBOOK_ID", cashbookModel.getCashbook_Id());
//                startActivity(intent);
//            }
//            else if (v.getId() == R.id.delete)
//            {
//                AlertDialog.Builder builder = new AlertDialog.Builder(Cashbook_Recycler_Activity.this);
//                builder.setTitle("Delete Party Transaction");
//                builder.setMessage("Are you sure you want to delete this party transaction?");
//                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        String imageName = cashbookModel.getBill_Img();
//                        dataHelper.deleteCashbookDataById(cashbookModel.getCashbook_Id());
//                        cashbookModels.remove(cashbookModel);
//                        cashbookAdapter.notifyDataSetChanged();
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
//
//                builder.create();
//                builder.show();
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
//
//}