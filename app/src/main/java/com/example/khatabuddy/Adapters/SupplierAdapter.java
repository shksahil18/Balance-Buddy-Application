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

import com.example.demo_company.PartyModel;
import com.example.demo_company.Party_Form_Activity;
import com.example.demo_company.R;
import com.example.khatabuddy.Util.Tools;

import java.util.List;

public class SupplierAdapter extends RecyclerView.Adapter<SupplierAdapter.MyViewHolder>{

    Context context;

    List<PartyModel> partyModelList;

    onClicklistner clicklistner;

    public SupplierAdapter(Context supplierRecyclerView, List<PartyModel> partyModels,onClicklistner clicklistner) {
        this.context = supplierRecyclerView;
        this.partyModelList = partyModels;
        this.clicklistner = clicklistner;
    }



    public interface onClicklistner{
        void onItemClick(PartyModel partyModel, int position, View v);
    }

    @NonNull
    @Override
    public SupplierAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = layoutInflater.inflate(R.layout.supplier_item_layout, null);

        SupplierAdapter.MyViewHolder myViewHolder = new SupplierAdapter.MyViewHolder(view);
        return myViewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierAdapter.MyViewHolder holder, int position) {

        holder.supplier_name.setText(""+partyModelList.get(position).getParty_Name());
        holder.entrycount.setText("Entry :" +partyModelList.get(position).getRecordCount());
//        holder.amount.setText("" +partyModelList.get(position).gettAmount());
//        holder.status.setText("" +partyModelList.get(position));
        double amount = partyModelList.get(position).getcAmount() - partyModelList.get(position).getdAmount();
        holder.amount.setText("" + Tools.formatter.format(Math.abs(amount)));
        if (amount > 0)
        {
            holder.amount.setTextColor(Color.parseColor("#43A146"));
            holder.status.setText("You will get");
        }
        else {
            holder.amount.setTextColor(Color.parseColor("#F44336"));
            holder.status.setText("You will give");
        }
        holder.onBind(partyModelList.get(position), position);
    }

    @Override
    public int getItemCount() {
        return partyModelList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView supplier_name,entrycount,amount,status;

        ImageView remind;

        CardView supplierlayout;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            supplier_name = itemView.findViewById(R.id.supplier_name);
            entrycount = itemView.findViewById(R.id.entrycount);
            amount = itemView.findViewById(R.id.amount);
            status = itemView.findViewById(R.id.status);
            remind = itemView.findViewById(R.id.remind);
            supplierlayout = itemView.findViewById(R.id.supplierlayout);
        }

        public void onBind( PartyModel partyModel, int position)
        {
            remind.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    popupmenu(v, position,partyModel);
                }
            });
            supplierlayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clicklistner.onItemClick(partyModel,position,v);
                }
            });
        }

        private void popupmenu(View v, int position, PartyModel partyModel) {
            PopupMenu popupMenu = new PopupMenu(context, v);
            popupMenu.getMenuInflater().inflate(R.menu.remind_1, popupMenu.getMenu());
            popupMenu.show();
            popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item){
                    if (item.getItemId() == R.id.edit)
                    {
                        Intent intent = new Intent(context, Party_Form_Activity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        intent.putExtra("PARTY_ID", partyModel.getParty_Id());
                        intent.putExtra("isCustomer",false);
                        context.startActivity(intent);
                    }
                    if (item.getItemId() == R.id.delete)
                    {

                    }
                    return true;
                }
            });
        }

    }
}
