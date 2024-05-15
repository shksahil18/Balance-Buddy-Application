//package com.example.demo_company;
//
//import android.content.Context;
//import android.content.Intent;
//import android.net.Uri;
//import android.view.LayoutInflater;
//import android.view.MenuItem;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.PopupMenu;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.khatabuddy.DashboardActivity;
//
//import java.io.File;
//import java.util.List;
//
//public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.MyViewHolder>{
//
//    Context context;
//
//    List<CompanyModel> companyModelList;
//
//    onClickListner clickListner;
//
//    public RecyclerAdapter(Context context, List<CompanyModel> companyModels, onClickListner clickListner) {
//        this.context = context;
//        this.companyModelList = companyModels;
//        this.clickListner = clickListner;
//    }
//
//
//    public interface onClickListner
//    {
//        void onItemClick(CompanyModel companyModel, int position, View v);
//    }
//
//
//    @NonNull
//    @Override
//    public RecyclerAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view;
//        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//        view = layoutInflater.inflate(R.layout.recycle_layout, null);
//
//        MyViewHolder myViewHolder = new MyViewHolder(view);
//        return myViewHolder;
//
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull RecyclerAdapter.MyViewHolder holder, int position) {
//        holder.cId.setText(""+companyModelList.get(position).getCompany_Id());
//        holder.CName.setText("Name :- "+companyModelList.get(position).getCompany_Name());
//        holder.CPhoneNo.setText("Mobile No :- "+companyModelList.get(position).getCompany_Phone_No());
//        holder.CEmail.setText("Email :- "+companyModelList.get(position).getCompany_Email());
//        holder.CAddress.setText("Address :- "+companyModelList.get(position).getCompany_Address());
//        getImage(holder.company_img, companyModelList.get(position).getCompany_img());
//        holder.onbind(companyModelList.get(position), position);
//
//    }
//
//    @Override
//    public int getItemCount() {
//        return companyModelList.size();
//    }
//
//    public class MyViewHolder extends RecyclerView.ViewHolder {
//
//        TextView cId,CName,CPhoneNo,CEmail,CAddress;
//
//        ImageView  company_img,Remind;
//
//        Button delete, mainLayout;
//
//        public MyViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            cId = itemView.findViewById(R.id.textview1);
//            CName = itemView.findViewById(R.id.textview2);
//            CPhoneNo = itemView.findViewById(R.id.textview3);
//            CEmail = itemView.findViewById(R.id.textview4);
//            CAddress = itemView.findViewById(R.id.textview5);
//            mainLayout = itemView.findViewById(R.id.mainLayout);
//            delete = itemView.findViewById(R.id.delete);
//            company_img = itemView.findViewById(R.id.company_img);
//            Remind = itemView.findViewById(R.id.Remind);
//
//        }
//
//        public void onbind(CompanyModel companyModel, int position) {
//            mainLayout.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                        clickListner.onItemClick(companyModel, position, v);
//                    }
//            });
//            delete.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(companyModel,position,v);
//                }
//            });
//            Remind.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    popupmenu(v, position);
//                }
//            });
//        }
//    }
//
//    private void popupmenu(View v, int position) {
//        PopupMenu popupMenu = new PopupMenu(context, v);
//        popupMenu.getMenuInflater().inflate(R.menu.remind, popupMenu.getMenu());
//        popupMenu.show();
//        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
//            @Override
//            public boolean onMenuItemClick(MenuItem item) {
//                String s= "+91"+companyModelList.get(position).getCompany_Phone_No();
//                s = s.replace("+", "").replace(" ", "");
//                if (item.getItemId() == R.id.whatsapp) {
//
//                    Intent sendIntent = new Intent("android.intent.action.MAIN");
//                    sendIntent.putExtra("jid",s + "@s.whatsapp.net");
//                    sendIntent.putExtra(Intent.EXTRA_TEXT, "sMessage");
//                    sendIntent.setAction(Intent.ACTION_SEND);
//                    sendIntent.setPackage("com.whatsapp");
//                    sendIntent.setType("text/plain");
//                    context.startActivity(sendIntent);
//
//                }
//                if(item.getItemId() == R.id.msg){
//
//                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + s));
//                    intent.putExtra("sms_body", "message");
//                    context.startActivity(intent);
//
//                }
//
//                if(item.getItemId() == R.id.call){
//
//                    Intent callIntent = new Intent(Intent.ACTION_DIAL);
//                    callIntent.setData(Uri.parse("tel:" + s));
//                    context.startActivity(callIntent);
//
//                }
//                return true;
//            }
//        });
//    }
//
//    private void getImage(ImageView imageView, String student_image)
//    {
//        File cachePath = null;
//        try {
//            cachePath = new File(context.getFilesDir(), "images/" + student_image);
//            if (cachePath.exists())
//            {
//                imageView.setImageURI(Uri.fromFile(cachePath));
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//}
