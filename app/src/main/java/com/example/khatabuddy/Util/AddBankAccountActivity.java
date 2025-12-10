package com.example.khatabuddy.Util;


import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.demo_company.DataHelper;
import com.example.demo_company.PrefManager;
import com.example.demo_company.R;
import com.example.khatabuddy.Util.Utils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.util.Calendar;


public class AddBankAccountActivity extends AppCompatActivity {

    int mDay;
    int mMonth;
    int mYear;
    String dateTime = "";
    EditText Et_Bank_Account, Et_Bank_name, Et_OpeningBalance, Et_Date;

    Switch Upi_Qr_Code, Bank_Acc_Details;

    Button btn_Cancel, btn_Save;
    DataHelper dataHelper;

    PrefManager manager;
    ImageView payment_qr;

    Random random;

    String transaction_id = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_bank_account);
        random = new Random(999999);
        Et_Bank_Account = findViewById(R.id.Et_Bank_Account);
        Et_Bank_name = findViewById(R.id.Et_Bank_name);
        Et_OpeningBalance = findViewById(R.id.Et_OpeningBalance);
        Et_Date = findViewById(R.id.Et_Date);
        Upi_Qr_Code = findViewById(R.id.Upi_Qr_Code);
        Bank_Acc_Details = findViewById(R.id.Bank_Acc_Details);
        btn_Cancel = findViewById(R.id.btn_Cancel);
        btn_Save = findViewById(R.id.btn_Save);
        payment_qr = findViewById(R.id.payment_qr);


        Et_Date.setText(Utils.convertDateToStandardFormat(Calendar.getInstance().getTime()));
        Et_Date.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StartdatePicker();
            }
        });

        transaction_id = "KHATABUDDY" + random.nextInt();

        btn_Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });


        btn_Save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String amount = Et_OpeningBalance.getText().toString();
                if (amount != null && !amount.isEmpty()) {
                    double amt = Double.parseDouble(amount);


                    BarcodeEncoder be = new BarcodeEncoder();
                    try {
                        Bitmap qr = be.encodeBitmap("upi://pay?pa=9898142887@pthdfc&pn=Pragnesh+Sureshchandra+Kapadia&am="+amt+"&tr=" + transaction_id + "&cu=INR", BarcodeFormat.QR_CODE, 1024, 1024);

                        if (qr != null) {
                            payment_qr.setImageBitmap(qr);
                        }
                    } catch (WriterException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });




//
//    private void saveBankDetails() {
//        String account = etBankAccount.getText().toString().trim();
//        String bankName = etBankName.getText().toString().trim();
//        String balance = etOpeningBalance.getText().toString().trim();
//        String date = etDate.getText().toString().trim();
//
//        if (account.isEmpty() || bankName.isEmpty() || balance.isEmpty() || date.isEmpty()) {
//            Toast.makeText(this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        boolean printQr = switchQrCode.isChecked();
//        boolean printBankInfo = switchBankInfo.isChecked();

//        // You can store these in DB or SharedPreferences or use them as needed
//        String msg = "Account Saved:\n"
//                + "Account No: " + account + "\n"
//                + "Bank Name: " + bankName + "\n"
//                + "Opening Balance: " + balance + "\n"
//                + "Date: " + date + "\n"
//                + "Print QR: " + (printQr ? "Yes" : "No") + "\n"
//                + "Print Bank Info: " + (printBankInfo ? "Yes" : "No");
//
//        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
//    }



    }

    private void StartdatePicker() {
        Calendar c = Calendar.getInstance();
        this.mYear = c.get(1);
        this.mMonth = c.get(2);
        this.mDay = c.get(5);
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
                int month = monthOfYear + 1;
                StringBuilder sb = new StringBuilder();
                String str = "";
                sb.append(str);
                sb.append(month);
                String fm = sb.toString();
                StringBuilder sb2 = new StringBuilder();
                sb2.append(str);
                sb2.append(dayOfMonth);
                String fd = sb2.toString();
                String str2 = "0";
                if (monthOfYear < 10) {
                    StringBuilder sb3 = new StringBuilder();
                    sb3.append(str2);
                    sb3.append(month);
                    fm = sb3.toString();
                }
                if (dayOfMonth < 10) {
                    StringBuilder sb4 = new StringBuilder();
                    sb4.append(str2);
                    sb4.append(dayOfMonth);
                    fd = sb4.toString();
                }
                AddBankAccountActivity addExpenseActivity = AddBankAccountActivity.this;
                StringBuilder sb5 = new StringBuilder();

                sb5.append(fd);
                String str3 = "-";
                sb5.append(str3);
                sb5.append(fm);
                sb5.append(str3);
                sb5.append(year);
                addExpenseActivity.dateTime = sb5.toString();
                AddBankAccountActivity.this.Et_Date.setText(AddBankAccountActivity.this.dateTime);
            }
        }, this.mYear, this.mMonth, this.mDay);
        datePickerDialog.show();
    }


}