package com.example.demo_company;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

import kotlinx.coroutines.selects.SelectUnbiasedKt;

public class Cashbook_Activity extends AppCompatActivity {

    int mDay;
    int mMonth;
    int mYear;
    String dateTime = "";

    EditText Et_CAmount, Et_CT_Notes, Et_CBill_No, Et_CTDate,Et_Company_Id;

    Button SUBMIT, Delete, pick_img, get_img;

    ImageView preview_img, clear_img,back3;

    RadioGroup Rg_CTransaction;

    int editCashbookId = 0;

    DataHelper dataHelper;

    PrefManager manager;

    Bitmap imgBitmap;

    String ImageName;

    String oldImageName = null;

    int companyId;
    boolean isCashIn = false;

    RadioButton debit,credit;



    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cashbook);

        Intent intent = getIntent();
        isCashIn = intent.getBooleanExtra("isCashIn", false);



        dataHelper = new DataHelper(Cashbook_Activity.this);
        manager = new PrefManager(Cashbook_Activity.this);

        Et_CAmount = findViewById(R.id.Et_CAmount);
        Et_CT_Notes = findViewById(R.id.Et_CT_Notes);
        Et_CBill_No = findViewById(R.id.Et_CBill_No);
        Et_CTDate = findViewById(R.id.Et_CTDate);
//        Et_Company_Id = findViewById(R.id.Et_Company_Id);
        SUBMIT = findViewById(R.id.SUBMIT);
        Delete = findViewById(R.id.Delete);
        pick_img = findViewById(R.id.pick_img);
        get_img = findViewById(R.id.get_img);
        preview_img = findViewById(R.id.preview_img);
        clear_img = findViewById(R.id.clear_img);
        Rg_CTransaction = findViewById(R.id.Rg_CTransaction);
        back3 = findViewById(R.id.back3);
        debit = findViewById(R.id.debit);
        credit = findViewById(R.id.credit);
        if (isCashIn)
        {
            credit.setChecked(true);
        }
        else {
            debit.setChecked(true);
        }
        Et_CTDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StartdatePicker();
            }
        });


        if (intent.hasExtra("CASHBOOK_ID") && intent.getIntExtra("CASHBOOK_ID", 0) > 0) {
            editCashbookId = intent.getIntExtra("CASHBOOK_ID", 0);
            setData();
        }
        initToobar();



        SUBMIT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                CashbookModel cashbookModel = new CashbookModel();
                cashbookModel.setAmount(Double.parseDouble(Et_CAmount.getText().toString()));
                cashbookModel.setTransaction_Notes(Et_CT_Notes.getText().toString());
                cashbookModel.setBill_Number(Et_CBill_No.getText().toString());
                cashbookModel.setTransaction_Date(Et_CTDate.getText().toString());
                cashbookModel.setCompany_Id(manager.getInt("COMPANY_ID"));

                if (imgBitmap != null) {
                    ImageName = "img_" + System.currentTimeMillis() + ".png";
                    File file = saveImgToCache(imgBitmap, ImageName);
                    if (new File(file, ImageName).exists()) {
                        cashbookModel.setBill_Img(ImageName);
                    }
                }


                RadioButton radioButton = findViewById(Rg_CTransaction.getCheckedRadioButtonId());
                if (radioButton != null) {
                    cashbookModel.setTransaction_Type(radioButton.getText().toString());
                }

                if (editCashbookId > 0) {

                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE" + editCashbookId);

                    dataHelper.UpdateCashbookData(cashbookModel, editCashbookId);
                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE" + editCashbookId);
                    if (cashbookModel.getBill_Img() != null && oldImageName != null) {
                        deleteImage();
                    }
                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE" + editCashbookId);
//                    Intent intent = new Intent(Cashbook_Activity.this, Cashbook_Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                      finish();
                } else {

                    Log.d("my", "SUBMIT BUTTON CLICK:: INSERT CODE WILL EXECUTE: " + editCashbookId);

                    Log.w("my", "camount :- " + Et_CAmount.getText());
                    Log.w("my", "cnotes :- " + Et_CT_Notes.getText());
                    Log.w("my", "cbillno :- " + Et_CBill_No.getText());
                    Log.w("my", "cdate :- " + Et_CTDate.getText());
//                    Log.w("my", "ccompanyid :- " + Et_Company_Id.getText());

                    cashbookModel.setCashbook_Id(manager.getInt("CASHBOOK_ID"));
                    cashbookModel.setCompany_Id(manager.getInt("COMPANY_ID"));

                    dataHelper.InsertCashbookData(cashbookModel);

//                    Intent intent = new Intent(Cashbook_Activity.this, Cashbook_Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                      finish();
                }


            }
        });

        Delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Cashbook_Activity.this);
                builder.setTitle("Delete Transaction");
                builder.setMessage("Are you sure you want to delete this transaction ?");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        boolean success = dataHelper.deleteCashbookDataById(editCashbookId);
                        if (success)
                        {
                            finish();
                        }
                        else {
                            Toast.makeText(Cashbook_Activity.this, "Unable to delete transaction data. Please try again.", Toast.LENGTH_SHORT).show();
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
        });
        pick_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImageUri();
            }
        });

//        get_img.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (ImageName != null) {
//                    getImage();
//                } else {
//                    Toast.makeText(Cashbook_Activity.this, "Image Name is Missing.", Toast.LENGTH_SHORT).show();
//                }
//            }
//        });

        clear_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                preview_img.setImageResource(R.drawable.ic_add_image);
            }
        });

        back3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(Cashbook_Activity.this, Cashbook_Recycler_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
                finish();
            }
        });
    }

    private void initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setElevation(0);
        actionBar.setTitle(isCashIn ? "Cash In" : "Cash Out");
    }

    @Override
    public boolean onOptionsItemSelected( @NonNull MenuItem item ) {

        if (item.getItemId() == android.R.id.home)
        {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    public void openImageUri() {
        CropImageOptions cropImageOptions = new CropImageOptions();
        cropImageOptions.guidelines = CropImageView.Guidelines.ON;
        cropImageOptions.outputCompressFormat = Bitmap.CompressFormat.PNG;
        cropImageOptions.outputRequestHeight = 250;
        cropImageOptions.outputRequestWidth = 250;
        cropImageOptions.outputRequestSizeOptions = CropImageView.RequestSizeOptions.RESIZE_INSIDE;
        cropImage.launch(new CropImageContractOptions(null, cropImageOptions));
    }

    private ActivityResultLauncher<CropImageContractOptions> cropImage = registerForActivityResult(
            new CropImageContract(),
            new ActivityResultCallback<CropImageView.CropResult>() {
                @Override
                public void onActivityResult(CropImageView.CropResult result) {

                    Uri uriContent = result.getUriContent();
                    Log.d("========>> ", "==========>>> URI CONTENT :: " + uriContent);
                    if (uriContent != null) {
                        try {
                            imgBitmap = MediaStore.Images.Media.getBitmap(Cashbook_Activity.this.getContentResolver(), uriContent);
                            preview_img.setImageBitmap(imgBitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

    public File saveImgToCache(Bitmap bitmap, String name) {
        File cachePath = null;
        String fileName = "img";
        if (!TextUtils.isEmpty(name)) {
            fileName = name;
        }
        try {
            Log.d("===============>> ", "=================>> this.getCacheDir() :: " + this.getFilesDir());
            cachePath = new File(this.getFilesDir(), "images");
            cachePath.mkdirs();

            FileOutputStream stream = new FileOutputStream(cachePath + "/" + fileName);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();
        } catch (IOException e) {
            Log.e("TAG", "saveImgToCache error: " + bitmap, e);
        }
        return cachePath;
    }

    private void getImage(String path) {

        if (path != null) {
            File cachePath = null;
            try {
                cachePath = new File(this.getFilesDir(), "images/" + path);
                if (cachePath.exists()) {
                    preview_img.setImageURI(Uri.fromFile(cachePath));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void setData() {

        Log.d("my", "=================>>> Cashbook_Id :: " + editCashbookId);
        Log.w("my", "COMPANY_ID " + manager.getInt("COMPANY_ID"));
        CashbookModel cashbookModel = dataHelper.getCashbookRecordById(editCashbookId);

        Log.w("my","getCashbook_Id"+cashbookModel.getCashbook_Id());
        Log.w("my","getCompany_Id"+cashbookModel.getCompany_Id());

        if (cashbookModel != null) {
            Et_CAmount.setText("" + cashbookModel.getAmount());
            Et_CT_Notes.setText("" + cashbookModel.getTransaction_Notes());
            Et_CBill_No.setText("" + cashbookModel.getBill_Number());
            Et_CTDate.setText("" + cashbookModel.getTransaction_Date());
            if (cashbookModel.getTransaction_Type().equals("Debit")){
                isCashIn = false;
                debit.setChecked(true);
            }
            else {
                isCashIn = true;
               credit.setChecked(true);
            }
//            Et_Company_Id.setText("" + cashbookModel.getCompany_Id());

            oldImageName = cashbookModel.getBill_Img();
            getImage(cashbookModel.getBill_Img());

            SUBMIT.setText("Update");
            Delete.setVisibility(View.VISIBLE);

        }
    }

    private void deleteImage() {
        File cachePath = null;
        try {
            cachePath = new File(this.getFilesDir(), "images/" + oldImageName);
            if (cachePath.exists()) {
                cachePath.delete();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("WrongConstant")
    public void StartdatePicker() {
        Calendar c = Calendar.getInstance();

        if (Et_CTDate.getText() != null && Et_CTDate.getText().toString().trim().length() > 0)
        {
            String[] date_parts = Et_CTDate.getText().toString().trim().split("-");
            Log.d("==========>>> ", "=========== DATE PARTS ::: " + date_parts);

            this.mYear = Integer.parseInt(date_parts[2]);
            this.mMonth = Integer.parseInt(date_parts[1]) - 1;
            this.mDay = Integer.parseInt(date_parts[0]);



        }
        else {

            this.mYear = c.get(1);
            this.mMonth = c.get(2);
            this.mDay = c.get(5);
        }

        Log.d("==========>>> ", "=========== DATE  this.mYear ::: " +  this.mYear);
        Log.d("==========>>> ", "=========== DATE  this.mMonth ::: " +  this.mMonth);
        Log.d("==========>>> ", "=========== DATE  this.mDay ::: " +  this.mDay);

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
                Cashbook_Activity addExpenseActivity = Cashbook_Activity.this;
                StringBuilder sb5 = new StringBuilder();

                sb5.append(fd);
                String str3 = "-";
                sb5.append(str3);
                sb5.append(fm);
                sb5.append(str3);
                sb5.append(year);
                addExpenseActivity.dateTime = sb5.toString();
                Cashbook_Activity.this.Et_CTDate.setText(Cashbook_Activity.this.dateTime);
            }
        }, this.mYear, this.mMonth, this.mDay);
        datePickerDialog.show();
    }




}
