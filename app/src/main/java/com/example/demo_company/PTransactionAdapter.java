package com.example.demo_company;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.khatabuddy.Customer_Data_Activity;
import com.example.khatabuddy.Util.Tools;

import java.io.File;
import java.util.List;

public class PTransactionAdapter extends RecyclerView.Adapter<PTransactionAdapter.MyCustomViewHolder> {

    Context context;

    List<PartyTransactionModel> transactionModelList;

    onClickListner listner;


    public PTransactionAdapter(Context context, List<PartyTransactionModel> partyTransactionModels, onClickListner listner) {
        this.context = context;
        this.transactionModelList = partyTransactionModels;
        this.listner = listner;
    }


    public interface onClickListner {
        void onItemClick(PartyTransactionModel partyTransactionModel, int position, View v);
    }

    @NonNull
    @Override
    public PTransactionAdapter.MyCustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view;
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = layoutInflater.inflate(R.layout.transaction_recycler_layout, null);

        PTransactionAdapter.MyCustomViewHolder myCustomViewHolder = new PTransactionAdapter.MyCustomViewHolder(view);
        return myCustomViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull PTransactionAdapter.MyCustomViewHolder holder, int position) {

//        holder.PId.setText(""+transactionModelList.get(position).getParty_Id());
//        holder.TId.setText(""+transactionModelList.get(position).getTransaction_Id());
//        holder.Amount.setText("Amount :-"+transactionModelList.get(position).getAmount());
//        holder.Ttype.setText("Transaction Type :-"+transactionModelList.get(position).getTransaction_Type());
//        holder.TNotes.setText("Transaction Notes :-"+transactionModelList.get(position).getTransaction_Notes());
        holder.BillNo.setText("Bill No :-"+transactionModelList.get(position).getBill_Number());
        holder.TDate.setText(""+transactionModelList.get(position).getTransaction_Date());
//        holder.Purchase.setText(""+transactionModelList.get(position).getAmount());
//        holder.Payment.setText(""+transactionModelList.get(position).getAmount());

        if(transactionModelList.get(position).getTransaction_Type().equals("Debit"))
        {
            holder.Payment.setText(""+ Tools.formatter.format(transactionModelList.get(position).getAmount()));
            holder.Purchase.setText("");
        }
        else {
            holder.Purchase.setText(""+Tools.formatter.format(transactionModelList.get(position).getAmount()));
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

        public MyCustomViewHolder(@NonNull View itemView) {
            super(itemView);

//            TId = itemView.findViewById(R.id.textview1);
//            PId = itemView.findViewById(R.id.textview2);
//            Amount = itemView.findViewById(R.id.textview3);
//            Ttype = itemView.findViewById(R.id.textview4);
//            TNotes = itemView.findViewById(R.id.textview5);
//            BillNo = itemView.findViewById(R.id.textview6);
//            TDate = itemView.findViewById(R.id.textview7);
//            mainLayout = itemView.findViewById(R.id.mainLayout);
//            delete = itemView.findViewById(R.id.delete);
//            bill_img = itemView.findViewById(R.id.bill_img);
            TDate = itemView.findViewById(R.id.textview1);
            BillNo = itemView.findViewById(R.id.party_name);
            Purchase = itemView.findViewById(R.id.textview3);
            Payment = itemView.findViewById(R.id.textview4);
            bill_img = itemView.findViewById(R.id.bill_img);
            transactionlayout = itemView.findViewById(R.id.transactionlayout);

        }

        public void onBind(PartyTransactionModel partyTransactionModel, int position) {
//            mainLayout.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    listner.onItemClick(partyTransactionModel, position, v);
//                }
//            });
//            delete.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    listner.onItemClick(partyTransactionModel, position, v);
//                }
//            });
            transactionlayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listner.onItemClick(partyTransactionModel, position, v);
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
