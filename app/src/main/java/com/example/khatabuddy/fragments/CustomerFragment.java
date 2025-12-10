package com.example.khatabuddy.fragments;

import static android.icu.lang.UCharacter.GraphemeClusterBreak.V;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.Image;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.demo_company.DataHelper;
import com.example.demo_company.P_Transaction_Recycler_Activity;
import com.example.demo_company.PartyModel;
import com.example.demo_company.Party_Form_Activity;
import com.example.demo_company.Party_Transaction_Activity;
import com.example.demo_company.R;
import com.example.khatabuddy.Adapters.CustomerAdapter;
import com.example.khatabuddy.Customer_Data_Activity;
import com.example.khatabuddy.DashboardActivity;
import com.example.khatabuddy.Report.PrintReport;
import com.example.khatabuddy.Util.Tools;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CustomerFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CustomerFragment extends Fragment {

    RecyclerView customerRecyclerView;
    DataHelper database;
    CustomerAdapter customerAdapter;

    List<PartyModel> partyModels;

    ExtendedFloatingActionButton addCustomer;
    SwipeRefreshLayout swiperefresh;

    TextView creditAmt, debitAmt,reportText;
    double totalCredit = 0, totalDebit = 0;

    EditText searchItem;

    ImageView filter, pdf;
    String currentFilter = null;
    private DashboardActivity.FragmentRefreshListener fragmentRefreshListener;

    PrintReport printReport;

    NumberFormat nf;


    public CustomerFragment() {
//        this.database = database;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d("=======>>>", "FRAGMENT CALL :: " );
        this.database = new DataHelper(getContext());
        nf = NumberFormat.getInstance(new Locale("en", "IN"));
        nf.setMaximumFractionDigits(2);
        partyModels = new ArrayList<>();
        ViewGroup view = (ViewGroup) inflater.inflate(R.layout.fragment_customer, container, false);
        addCustomer = view.findViewById(R.id.addCustomer);
        customerRecyclerView = view.findViewById(R.id.customer_recyclerview);
        swiperefresh = view.findViewById(R.id.swiperefresh);
        creditAmt = view.findViewById(R.id.creditAmt);
        debitAmt = view.findViewById(R.id.debitAmt);
        searchItem = view.findViewById(R.id.searchItem);
        filter = view.findViewById(R.id.filter);
        reportText = view.findViewById(R.id.reportText);
        pdf = view.findViewById(R.id.pdf);
        printReport = new PrintReport(getContext(), this.database);

        customerRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        customerAdapter = new CustomerAdapter(getContext(),partyModels,clicklistner);

        customerRecyclerView.setAdapter(customerAdapter);

        swiperefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                partyModels.clear();
                partyModels.addAll(database.ViewCustomerData());
                customerAdapter.notifyDataSetChanged();
                swiperefresh.setRefreshing(false);
            }
        });

        reportText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(),Customer_Data_Activity.class);
//                intent.putExtra("PARTY_ID", partyModel.getParty_Id());
                getContext().startActivity(intent);
            }
        });


        filter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showData();
            }
        });



        searchItem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(s.length() > 0)
                {
                    getSearchedParty(s.toString());
                }
                else {
                    partyModels.clear();
                    partyModels.addAll(database.ViewCustomerData());
                    customerAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });


//        customerRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//        customerAdapter = new CustomerAdapter(getContext(),partyModels,clicklistner);

//        customerRecyclerView.setAdapter(customerAdapter);

        addCustomer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), Party_Form_Activity.class);
                intent.putExtra("isCustomer", true);
                intent.putExtra("isSupplier",false);
                startActivity(intent);
            }
        });


        ((DashboardActivity)getActivity()).setFragmentRefreshListener(new DashboardActivity.FragmentRefreshListener() {
            @Override
            public void onRefresh() {
                partyModels.clear();
                partyModels.addAll(database.ViewCustomerData());
                customerAdapter.notifyDataSetChanged();
            }
        });

        pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                printReport.generateCustomerReport(partyModels);
            }
        });
        return view;
    }



    CustomerAdapter.onClicklistner clicklistner = new CustomerAdapter.onClicklistner() {

        @Override
        public void onItemClick(PartyModel partyModel, int position, View v, Context context) {
            if (v.getId() == R.id.customerlayout)
            {
                Intent intent = new Intent(context,P_Transaction_Recycler_Activity.class);
                intent.putExtra("PARTY_ID", partyModel.getParty_Id());
                intent.putExtra("PARTY_NAME", partyModel.getParty_Name());
                startActivity(intent);
            }
            else if (v.getId() == R.id.remind)
            {
                popupmenu(v, position,partyModel, context);
            }
        }
    };


    private void popupmenu(View v, int position,PartyModel partyModel,Context context) {
        PopupMenu popupMenu = new PopupMenu(context, v);
        popupMenu.getMenuInflater().inflate(R.menu.remind_1, popupMenu.getMenu());
        popupMenu.show();
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.edit)
                {
                    Intent intent = new Intent(context, Party_Form_Activity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent.putExtra("PARTY_ID", partyModel.getParty_Id());
                    intent.putExtra("isCustomer",true);
                    context.startActivity(intent);
                }
                if (item.getItemId() == R.id.delete)
                {
                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                    builder.setTitle("Delete Customer");
                    builder.setMessage("Are you sure you want to delete this customer ?");
                    builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                            boolean isDeletePossible = database.isPartyDeletePossible(partyModel.getParty_Id());
                            if (isDeletePossible)
                            {
                                boolean success = database.deletePartyDataByID(partyModel.getParty_Id());
                                if(success)
                                {
                                    refreshData();
                                }
                                else {
                                    Toast.makeText(context, "Unable to delete customer. Please try again.", Toast.LENGTH_SHORT).show();
                                }
                            }
                            else {
                                Toast.makeText(context, "Customer Cannot be Delete Because related transaction already exists.", Toast.LENGTH_LONG).show();
                            }
                        }
                    });

                    builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {

                        }
                    });

                    builder.create();
                    builder.show();

                }
                return true;
            }
        });
    }

    private void refreshData()
    {
        partyModels.clear();
        partyModels.addAll(database.ViewCustomerData());
        customerAdapter.notifyDataSetChanged();
        totalCredit = 0;
        totalDebit = 0;
        for (PartyModel p : partyModels)
        {
            double diff = p.getcAmount() - p.getdAmount();
            Log.d("=========>> DIFF", "==================>> DIFF ::: " + diff);
            if (diff >= 0)
            {
                totalCredit += diff;
            }
            else {
                totalDebit += diff;
            }
        }

//        creditAmt.setText("₹ " + nf.format( totalCredit));
        creditAmt.setText("" + Tools.formatter.format(totalCredit));
        debitAmt.setText("" + Tools.formatter.format(Math.abs(totalDebit)));
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    private void getSearchedParty(String searchText)
    {
        partyModels.clear();
        partyModels.addAll(database.ViewSearchCustomerData(searchText, null));
        customerAdapter.notifyDataSetChanged();
    }

    private void showData()
    {
        final BottomSheetDialog dialog = new BottomSheetDialog(getContext());
        dialog.setContentView(R.layout.customer_data);
        TextView newest = dialog.findViewById(R.id.newest);
        TextView byname_az = dialog.findViewById(R.id.byname_az);
        TextView byname_za = dialog.findViewById(R.id.byname_za);
        TextView oldest = dialog.findViewById(R.id.oldest);
        ImageView newestOkay = dialog.findViewById(R.id.newestOkay);
        ImageView byname_azOkay = dialog.findViewById(R.id.byname_azOkay);
        ImageView byname_zaOkay = dialog.findViewById(R.id.byname_zaOkay);
        ImageView oldestOkay = dialog.findViewById(R.id.oldestOkay);


        if (currentFilter != null)
        {
            if (currentFilter.equals("p.party_id desc"))
            {
                newestOkay.setVisibility(View.VISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);

            }
            else if (currentFilter.equals("p.party_name COLLATE NOCASE ASC"))
            {
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.VISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);

            }
            else if (currentFilter.equals("p.party_name COLLATE NOCASE desc"))
            {
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.VISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);

            }
            else if (currentFilter.equals("p.party_id asc"))
            {
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.VISIBLE);

            }
        }


        newest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentFilter ="p.party_id desc";
                setSort();
                newestOkay.setVisibility(View.VISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);

                dialog.dismiss();
            }
        });

        byname_az.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentFilter ="p.party_name COLLATE NOCASE ASC";
                setSort();
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.VISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);
                dialog.dismiss();
            }
        });

        byname_za.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentFilter ="p.party_name COLLATE NOCASE desc";
                setSort();
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.VISIBLE);
                oldestOkay.setVisibility(View.INVISIBLE);
                dialog.dismiss();
            }
        });

        oldest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentFilter ="p.party_id asc";
                setSort();
                newestOkay.setVisibility(View.INVISIBLE);
                byname_azOkay.setVisibility(View.INVISIBLE);
                byname_zaOkay.setVisibility(View.INVISIBLE);
                oldestOkay.setVisibility(View.VISIBLE);
                dialog.dismiss();
            }
        });

        dialog.setCancelable(true);
        dialog.show();
    }


    private void setSort()
    {
        partyModels.clear();
        partyModels.addAll(database.ViewSearchCustomerData(null, currentFilter));
        customerAdapter.notifyDataSetChanged();
    }

}