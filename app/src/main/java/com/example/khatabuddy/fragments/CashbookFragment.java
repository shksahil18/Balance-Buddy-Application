package com.example.khatabuddy.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.demo_company.CashbookModel;
import com.example.demo_company.Cashbook_Activity;
import com.example.demo_company.DataHelper;
import com.example.demo_company.PartyModel;
import com.example.demo_company.Party_Form_Activity;
import com.example.demo_company.PrefManager;
import com.example.demo_company.R;
import com.example.khatabuddy.Adapters.CashbookAdapter;
import com.example.khatabuddy.Adapters.CustomerAdapter;
import com.example.khatabuddy.Cashbook_Data_Activity;
import com.example.khatabuddy.DashboardActivity;
import com.example.khatabuddy.Report.PrintReport;
import com.example.khatabuddy.Supplier_Data_Activity;
import com.example.khatabuddy.Util.Tools;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CashbookFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CashbookFragment extends Fragment {

    RecyclerView cashbookRecyclerView;
    DataHelper database;
    CashbookAdapter cashbookAdapter;

    List<CashbookModel> cashbookModels;
    ImageView pdf;

    ExtendedFloatingActionButton addCashbook;
    SwipeRefreshLayout swiperefresh;

    Button Cash_In,Cash_Out;

    TextView CashOTAmount,CashITAmount,cashInAmount,cashOutAmount, reportText;

    PrefManager manager;

    PrintReport printReport;


    Double CashInTotal,CashOutTotal;
    private DashboardActivity.FragmentRefreshListener fragmentRefreshListener;


    public CashbookFragment() {

//        this.database = database;

    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        this.database = new DataHelper(getContext());
        ViewGroup view = (ViewGroup) inflater.inflate(R.layout.fragment_cashbook, container, false);
        cashbookModels = new ArrayList<>();
        cashbookRecyclerView = view.findViewById(R.id.cashbook_recyclerView);
//        addCashbook = view.findViewById(R.id.addCashbook);
        swiperefresh = view.findViewById(R.id.swiperefresh);
        Cash_In = view.findViewById(R.id.Cash_In);
        Cash_Out = view.findViewById(R.id.Cash_Out);
        CashOTAmount = view.findViewById(R.id.CashOTAmount);
        CashITAmount = view.findViewById(R.id.CashITAmount);

        cashInAmount = view.findViewById(R.id.cashInAmount);
        cashOutAmount = view.findViewById(R.id.cashOutAmount);
        pdf = view.findViewById(R.id.pdf);
        reportText = view.findViewById(R.id.reportText);


        this.manager = new PrefManager(getContext());
        printReport = new PrintReport(getContext(), this.database);

        swiperefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                cashbookModels.clear();
                cashbookModels.addAll(database.viewCashbookData());
                cashbookAdapter.notifyDataSetChanged();
                swiperefresh.setRefreshing(false);
            }
        });

        reportText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Cashbook_Data_Activity.class);
//                intent.putExtra("PARTY_ID", partyModel.getParty_Id());
                getContext().startActivity(intent);
            }
        });


        cashbookModels = database.viewCashbookData();

        cashbookRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        cashbookAdapter = new CashbookAdapter(getContext(), cashbookModels, clicklistner);

        cashbookRecyclerView.setAdapter(cashbookAdapter);

//        addCashbook.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(getContext(), Cashbook_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });

        pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printReport.generateCashbookReport(cashbookModels);
            }
        });

        Cash_In.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Cashbook_Activity.class);
                intent.putExtra("isCashIn", true);
                startActivity(intent);
            }
        });

        Cash_Out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Cashbook_Activity.class);
                intent.putExtra("isCashIn", false);
                startActivity(intent);
            }
        });
        return view;
    }

    CashbookAdapter.onClicklistner clicklistner = new CashbookAdapter.onClicklistner() {

        @Override
        public void onItemClick(CashbookModel cashbookModel, int position, View v) {

            if (v.getId() == R.id.cashbooklayout) {
                Intent intent = new Intent(getContext(), Cashbook_Activity.class);
                intent.putExtra("CASHBOOK_ID", cashbookModel.getCashbook_Id());
                getContext().startActivity(intent);
            }

        }
    };

    @Override
    public void onResume() {
        super.onResume();
        Log.d("======>>", "=================>> ON RESUME OF CASHBOOK ::: " );
        cashbookModels.clear();
        cashbookModels.addAll(database.viewCashbookData());
        cashbookAdapter.notifyDataSetChanged();
        updateCashTotal();
    }

    private void updateCashTotal()
    {
        List<Double> cashTotalAmount = database.getCashTotalAmount(manager.getInt("COMPANY_ID"));
        if (cashTotalAmount != null && cashTotalAmount.size() == 2)
        {
            cashOutAmount.setText("" + Tools.formatter.format(cashTotalAmount.get(1)));
            cashInAmount.setText("" + Tools.formatter.format(cashTotalAmount.get(0)));
        }
//        for (CashbookModel model : cashbookModels ){
//            if (model.getTransaction_Type().equals("Cash Out Amount"))
//            {
//                CashOTAmount += model.getAmount();
//            }
//        }

//        double cashTotalAmount = 0;
//    for(int i=0; i<cashbookModels.size(); i++) {
//        if (cashbookModels.get(0))
//            {
//                CashOTAmount.equals("Cash Out Amount");
//                CashOTAmount.setTextColor(Color.parseColor("#43A146"));
//            }
//
//    }


    }
}