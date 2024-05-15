package com.example.khatabuddy.Adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.demo_company.CompanyModel;
import com.example.demo_company.R;
import com.example.khatabuddy.DashboardActivity;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.MyViewHolder>{

    Context context;

    List<CompanyModel> companyModelList;

    onClickListner clickListner;

    public CompanyAdapter(DashboardActivity dashboardActivity, List<CompanyModel> companyModels, onClickListner clickListner) {
        this.context = dashboardActivity;
        this.companyModelList = companyModels;
        this.clickListner = clickListner;
    }

    public interface onClickListner
    {
        void onItemClick(CompanyModel companyModel, int position, View v);
    }

    @NonNull
    @Override
    public CompanyAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        view = layoutInflater.inflate(R.layout.company_recycler_layout, null);

        CompanyAdapter.MyViewHolder myViewHolder = new CompanyAdapter.MyViewHolder(view);
        return myViewHolder;


    }

    @Override
    public void onBindViewHolder(@NonNull CompanyAdapter.MyViewHolder holder, int position) {

//        holder.cId.setText(""+companyModelList.get(position).getCompany_Id());
        holder.company_name.setText(""+companyModelList.get(position).getCompany_Name());
        holder.customer_ec.setText("Customer:"+companyModelList.get(position).getCustomer_ec());
        holder.supplier_ec.setText("Supplier:"+companyModelList.get(position).getSupplier_ec());
        holder.status.setText(""+ ((companyModelList.get(position).getIs_default() == 1) ? "Active" : "Deactive"));
        getImage(holder.companyimage, companyModelList.get(position).getCompany_img());

        if (companyModelList.get(position).getIs_default() == 1)
        {
            holder.companyItem.setStrokeWidth(3);
        }
        else {
            holder.companyItem.setStrokeWidth(0);
        }
        holder.onbind(companyModelList.get(position), position);

    }


    @Override
    public int getItemCount() {
        return companyModelList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView cId,company_name,customer_ec,supplier_ec,status;

        ImageView company_img,company_popup_menuitem,companyimage;

        Button delete, mainLayout;
        MaterialCardView companyItem;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            cId = itemView.findViewById(R.id.textview1);
            company_name = itemView.findViewById(R.id.company_name);
            customer_ec = itemView.findViewById(R.id.customer_ec);
            supplier_ec = itemView.findViewById(R.id.supplier_ec);
            company_img = itemView.findViewById(R.id.company_img);
            company_popup_menuitem = itemView.findViewById(R.id.company_popup_menuitem);
            delete = itemView.findViewById(R.id.delete);
            mainLayout = itemView.findViewById(R.id.mainLayout);
            status = itemView.findViewById(R.id.status);
            companyimage = itemView.findViewById(R.id.companyimage);
            companyItem = itemView.findViewById(R.id.companyItem);
        }

        public void onbind(CompanyModel companyModel, int position) {
            mainLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clickListner.onItemClick(companyModel, position, v);
                }
            });
            companyItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clickListner.onItemClick(companyModel, position, v);
                }
            });
            delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    clickListner.onItemClick(companyModel,position,v);
                }
            });
            company_popup_menuitem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                    popupmenu(v, position);
                    clickListner.onItemClick(companyModel,position,v);
                }
            });
        }

    }



    private void getImage(ImageView imageView, String student_image)
    {
        File cachePath = null;
        try {
            cachePath = new File(context.getFilesDir(), "images/" + student_image);
            if (cachePath.exists())
            {
                imageView.setImageURI(Uri.fromFile(cachePath));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
