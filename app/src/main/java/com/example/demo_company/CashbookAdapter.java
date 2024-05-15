//package com.example.demo_company;
//
//import android.content.Context;
//import android.net.Uri;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.io.File;
//import java.util.List;
//
//public class CashbookAdapter extends RecyclerView.Adapter<CashbookAdapter.MyCustomViewHolder>{
//
//    Context context;
//
//    List<CashbookModel> cashbookModelList;
//    onClickListner clickListner;
//
//    public CashbookAdapter(Context context, List<CashbookModel> cashbookModels, onClickListner clickListner) {
//        this.context = context;
//        this.cashbookModelList = cashbookModels;
//        this.clickListner = clickListner;
//    }
//
//
//    public interface onClickListner{
//        void onItemClick(CashbookModel cashbookModel, int position, View v);
//    }
//    @NonNull
//    @Override
//    public CashbookAdapter.MyCustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view;
//        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//        view = layoutInflater.inflate(R.layout.cashbook_recycler_layout, null);
//
//        CashbookAdapter.MyCustomViewHolder myCustomViewHolder = new CashbookAdapter.MyCustomViewHolder(view);
//        return myCustomViewHolder;
//
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull CashbookAdapter.MyCustomViewHolder holder, int position) {
//
//        holder.CBID.setText("Id :- "+cashbookModelList.get(position).getCashbook_Id());
//        holder.Amount.setText("Amount :-"+cashbookModelList.get(position).getAmount());
//        holder.Ttype.setText("Transaction Type :-"+cashbookModelList.get(position).getTransaction_Type());
//        holder.TNotes.setText("Transaction Notes :-"+cashbookModelList.get(position).getTransaction_Notes());
//        holder.BillNo.setText("Bill No :-"+cashbookModelList.get(position).getBill_Number());
//        holder.TDate.setText("Transaction Date :-"+cashbookModelList.get(position).getTransaction_Date());
//        holder.CompanyID.setText("Company Id :-"+cashbookModelList.get(position).getCompany_Id());
//        holder.onBind(cashbookModelList.get(position),position);
//        getImage(holder.bill_img,cashbookModelList.get(position).getBill_Img());
//
//    }
//
//    @Override
//    public int getItemCount() {
//        return cashbookModelList.size();
//    }
//
//    public class MyCustomViewHolder extends RecyclerView.ViewHolder {
//
//        Button delete, mainLayout;
//
//        ImageView bill_img;
//
//        TextView CBID,Amount,Ttype,TNotes,BillNo,TDate,CompanyID;
//        public MyCustomViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            CBID = itemView.findViewById(R.id.textview1);
//            Amount = itemView.findViewById(R.id.textview2);
//            Ttype = itemView.findViewById(R.id.textview3);
//            TNotes = itemView.findViewById(R.id.textview4);
//            BillNo = itemView.findViewById(R.id.textview5);
//            TDate = itemView.findViewById(R.id.textview6);
//            mainLayout = itemView.findViewById(R.id.mainLayout);
//            delete = itemView.findViewById(R.id.delete);
//            bill_img = itemView.findViewById(R.id.bill_img);
//            CompanyID = itemView.findViewById(R.id.textview7);
//
//        }
//
//        public void  onBind(CashbookModel cashbookModel, int position){
//            mainLayout.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(cashbookModel, position, v);
//                }
//            });
//
//            delete.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(cashbookModel, position, v);
//                }
//            });
//        }
//    }
//
//    private void getImage(ImageView imageView, String bill_image)
//    {
//        File cachePath = null;
//        try {
//            cachePath = new File(context.getFilesDir(), "images/" + bill_image);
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
