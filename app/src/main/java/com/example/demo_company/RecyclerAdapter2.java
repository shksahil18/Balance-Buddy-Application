//package com.example.demo_company;
//
//import android.content.Context;
//import android.content.Intent;
//import android.net.Uri;
//import android.provider.Telephony;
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
//import java.util.List;
//
//public class RecyclerAdapter2 extends RecyclerView.Adapter<RecyclerAdapter2.MyViewHolder> {
//
//    Context context;
//
//    List<PartyModel> partyModelList;
//
//    onClickListner clickListner;
//
//
//    public RecyclerAdapter2(Context context, List<PartyModel> partyModels, onClickListner clickListner) {
//        this.context = context;
//        this.partyModelList = partyModels;
//        this.clickListner = clickListner;
//    }
//
//    public interface onClickListner {
//        void onItemClick(PartyModel partyModel, int position, View v);
//    }
//
//    @NonNull
//    @Override
//    public RecyclerAdapter2.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view;
//        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
//        view = layoutInflater.inflate(R.layout.recycler_playout, null);
//
//        MyViewHolder myViewHolder = new RecyclerAdapter2.MyViewHolder(view);
//        return myViewHolder;
//    }
//
//
//    @Override
//    public void onBindViewHolder(@NonNull RecyclerAdapter2.MyViewHolder holder, int position) {
//        holder.PId.setText("" + partyModelList.get(position).getParty_Id());
//        holder.PType.setText("Party Type :- " + partyModelList.get(position).getParty_Type());
//        holder.PName.setText("Party Name :-" + partyModelList.get(position).getParty_Name());
//        holder.PNumber.setText("Party Mobile No :-" + partyModelList.get(position).getParty_Number());
//        holder.PEmail.setText("Party Email :- " + partyModelList.get(position).getParty_Email());
//        holder.PAddress.setText("Party Address :-" + partyModelList.get(position).getParty_Address());
//        holder.PGovid.setText("Government Id :-" + partyModelList.get(position).getParty_Govid());
//        holder.onBind(partyModelList.get(position), position);
//
//    }
//
//    @Override
//    public int getItemCount() {
//        return partyModelList.size();
//    }
//
//    public class MyViewHolder extends RecyclerView.ViewHolder {
//
//        TextView PId, PType, PName, PNumber, PEmail, PAddress, PGovid;
//
//        ImageView remind;
//
//        Button mainLayout1, delete1, selectParty;
//
//        public MyViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            PId = itemView.findViewById(R.id.textview1);
//            PType = itemView.findViewById(R.id.textview2);
//            PName = itemView.findViewById(R.id.textview3);
//            PNumber = itemView.findViewById(R.id.textview4);
//            PEmail = itemView.findViewById(R.id.textview5);
//            PAddress = itemView.findViewById(R.id.textview6);
//            PGovid = itemView.findViewById(R.id.textview7);
//            mainLayout1 = itemView.findViewById(R.id.mainLayout1);
//            delete1 = itemView.findViewById(R.id.delete1);
//            remind = itemView.findViewById(R.id.remind);
//            selectParty = itemView.findViewById(R.id.selectParty);
//        }
//
//        public void onBind(PartyModel partyModel, int position) {
//            mainLayout1.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(partyModel, position, v);
//                }
//            });
//            delete1.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(partyModel, position, v);
//                }
//            });
//            remind.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    popupmenu(v, position);
//                }
//            });
//            selectParty.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    clickListner.onItemClick(partyModel, position, v);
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
//                String s= "+91"+partyModelList.get(position).getParty_Number();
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
//                     context.startActivity(callIntent);
//
//                }
//                return true;
//            }
//        });
//    }
//
//}
//
