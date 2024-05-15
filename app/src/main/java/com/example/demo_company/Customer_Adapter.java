package com.example.demo_company;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.khatabuddy.Customer_Data_Activity;

import java.io.File;
import java.util.List;

public class Customer_Adapter extends RecyclerView.Adapter<Customer_Adapter.MyCustomViewHolder>{

    Context context;

    List<PartyTransactionModel> transactionModelList;

    onClickListner clickListner;
    public Customer_Adapter(Customer_Data_Activity customerDataActivity, List<PartyTransactionModel> partyTransactionModels, onClickListner clickListner) {

        this.context = customerDataActivity;
        this.transactionModelList = partyTransactionModels;
        this.clickListner = clickListner;
    }

    public interface onClickListner {
        void onItemClick(PartyTransactionModel partyTransactionModel, int position, View v);
    }

    @NonNull
    @Override
    public Customer_Adapter.MyCustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view;
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = layoutInflater.inflate(R.layout.transaction_recycler_layout, null);

        Customer_Adapter.MyCustomViewHolder myCustomViewHolder = new Customer_Adapter.MyCustomViewHolder(view);
        return myCustomViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull Customer_Adapter.MyCustomViewHolder holder, int position) {
        holder.BillNo.setText(transactionModelList.get(position).getParty_name() + " (Bill No :-"+transactionModelList.get(position).getBill_Number() + ")");
        holder.TDate.setText(""+transactionModelList.get(position).getTransaction_Date());
        if(transactionModelList.get(position).getTransaction_Type().equals("Debit"))
        {
            holder.Payment.setText(""+transactionModelList.get(position).getAmount());
            holder.Purchase.setText("");
        }
        else {
            holder.Purchase.setText(""+transactionModelList.get(position).getAmount());
            holder.Payment.setText("");
        }


        getImage(holder.bill_img,transactionModelList.get(position).getBill_Image());
        holder.onBind(transactionModelList.get(position),position);
    }

    @Override
    public int getItemCount() {
        return transactionModelList.size();
    }

    public class MyCustomViewHolder extends RecyclerView.ViewHolder {

        Button delete, mainLayout;

        ImageView bill_img;

        TextView TId, PId, Amount, Ttype,TNotes, BillNo, TDate,Purchase,Payment;

        CardView transactionlayout;
        public MyCustomViewHolder(View itemView) {
            super(itemView);

            TDate = itemView.findViewById(R.id.textview1);
            BillNo = itemView.findViewById(R.id.party_name);
            Purchase = itemView.findViewById(R.id.textview3);
            Payment = itemView.findViewById(R.id.textview4);
            bill_img = itemView.findViewById(R.id.bill_img);
            transactionlayout = itemView.findViewById(R.id.transactionlayout);

        }

        public void onBind(PartyTransactionModel partyTransactionModel, int position) {
            transactionlayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clickListner.onItemClick(partyTransactionModel, position, v);
                }
            });
        }

    }

    private void getImage(ImageView imageView, String bill_image)
    {
        File cachePath = null;
        try {
            if (bill_image != null && bill_image.length() > 0)
            {
                cachePath = new File(context.getFilesDir(), "images/" + bill_image);
                imageView.setVisibility(View.VISIBLE);

                if (cachePath.exists())
                {
                    imageView.setImageURI(Uri.fromFile(cachePath));
                }
            }
            else {
                imageView.setVisibility(View.GONE);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

