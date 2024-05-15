package com.example.khatabuddy.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demo_company.CashbookModel;
import com.example.demo_company.PartyModel;
import com.example.demo_company.R;
import com.example.khatabuddy.Util.Tools;

import java.util.List;

public class CashbookAdapter extends RecyclerView.Adapter<CashbookAdapter.MyViewHolder>{

    Context context;

    List<CashbookModel> cashbookModelList;
    onClicklistner clicklistner;

    public CashbookAdapter(Context context, List<CashbookModel> cashbookModels, onClicklistner clicklistner) {
        this.context = context;
        this.cashbookModelList = cashbookModels;
        this.clicklistner = clicklistner;
    }


    public interface onClicklistner{
        void onItemClick(CashbookModel cashbookModel, int position, View v);
    }

    @NonNull
    @Override
    public CashbookAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = layoutInflater.inflate(R.layout.cashbook_item_layout, null);

        CashbookAdapter.MyViewHolder myViewHolder = new CashbookAdapter.MyViewHolder(view);
        return myViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull CashbookAdapter.MyViewHolder holder, int position) {

        holder.transaction_notes.setText("" +cashbookModelList.get(position).getTransaction_Notes());

        if (cashbookModelList.get(position).getTransaction_Type().equals("Debit"))
        {
            holder.debit.setText(""+ Tools.formatter.format(cashbookModelList.get(position).getAmount()));
            holder.credit.setText("");

        }
        else {
            holder.credit.setText(""+Tools.formatter.format(cashbookModelList.get(position).getAmount()));
            holder.debit.setText("");
        }
        holder.onBind(cashbookModelList.get(position), position);

    }

    @Override
    public int getItemCount() {
        return cashbookModelList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView remind;

        TextView transaction_notes,amount,debit,credit;

        CardView cashbooklayout;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            remind = itemView.findViewById(R.id.remind);
            transaction_notes = itemView.findViewById(R.id.transaction_notes);
            amount = itemView.findViewById(R.id.amount);
            debit = itemView.findViewById(R.id.debit);
            credit = itemView.findViewById(R.id.credit);
            cashbooklayout = itemView.findViewById(R.id.cashbooklayout);
        }

        public void onBind(CashbookModel cashbookModel, int position){
            remind.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    popupmenu(v, position);
                }
            });
            cashbooklayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clicklistner.onItemClick(cashbookModel,position,v);
                }
            });

        }

        private void popupmenu(View v, int position) {
            PopupMenu popupMenu = new PopupMenu(context, v);
            popupMenu.getMenuInflater().inflate(R.menu.remind, popupMenu.getMenu());
            popupMenu.show();
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    String s= "";
                    s = s.replace("+", "").replace(" ", "");
                    if (item.getItemId() == R.id.whatsapp) {

                        Intent sendIntent = new Intent("android.intent.action.MAIN");
                        sendIntent.putExtra("jid",s + "@s.whatsapp.net");
                        sendIntent.putExtra(Intent.EXTRA_TEXT, "sMessage");
                        sendIntent.setAction(Intent.ACTION_SEND);
                        sendIntent.setPackage("com.whatsapp");
                        sendIntent.setType("text/plain");
                        context.startActivity(sendIntent);

                    }
                    if(item.getItemId() == R.id.msg){

                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + s));
                        intent.putExtra("sms_body", "message");
                        context.startActivity(intent);

                    }

                    if(item.getItemId() == R.id.call){

                        Intent callIntent = new Intent(Intent.ACTION_DIAL);
                        callIntent.setData(Uri.parse("tel:" + s));
                        context.startActivity(callIntent);

                    }
                    return true;
                }
            });
        }

    }
}
