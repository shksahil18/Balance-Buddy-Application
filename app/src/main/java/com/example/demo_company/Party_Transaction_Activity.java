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
import android.widget.TextView;
import android.widget.Toast;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;

import org.jetbrains.annotations.TestOnly;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

public class Party_Transaction_Activity extends AppCompatActivity {

    int mDay;
    int mMonth;
    int mYear;
    String dateTime = "";

    EditText Et_PTId, Et_PTAmount, Et_TNotes, Et_Bill_No, Et_TDate, Et_Company_Id;

    Button SUBMIT, delete, pick_img, get_img;

    RadioGroup Rg_PTransaction;

    ImageView preview_img,clear_img,back2;

    int editTransactionId = 0;

    DataHelper dataHelper;

    PrefManager manager;

    Bitmap imgBitmap;

    String ImageName;

    String oldImageName = null;
    int partyid, companyId;

    String partyName = null;
    RadioButton credit, debit;

    TextView Purchase,Payment;

    boolean PURCHASE = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_party_transaction);

        dataHelper = new DataHelper(Party_Transaction_Activity.this);
        manager = new PrefManager(Party_Transaction_Activity.this);

        Intent intent = getIntent();

        partyid = intent.getIntExtra("PARTY_ID", 0);
        partyName = intent.hasExtra("PARTY_NAME") ? intent.getStringExtra("PARTY_NAME") : null;


        initToobar();
        Et_PTId = findViewById(R.id.Et_PTId);
        back2 = findViewById(R.id.back2);
        Et_PTAmount = findViewById(R.id.Et_PTAmount);
        Et_TNotes = findViewById(R.id.Et_TNotes);
        Et_Bill_No = findViewById(R.id.Et_Bill_No);
        Et_TDate = findViewById(R.id.Et_TDate);
//        Et_Company_Id = findViewById(R.id.Et_Company_Id);
        SUBMIT = findViewById(R.id.SUBMIT);
        delete = findViewById(R.id.delete);
        pick_img = findViewById(R.id.pick_img);
        get_img = findViewById(R.id.get_img);
        Rg_PTransaction = findViewById(R.id.Rg_PTransaction);
        preview_img = findViewById(R.id.preview_img);
        clear_img = findViewById(R.id.clear_img);
        debit = findViewById(R.id.debit);
        credit = findViewById(R.id.credit);
        Purchase = findViewById(R.id.textview3);
        Payment = findViewById(R.id.textview4);
        Et_PTId.setText("" + partyid);


        Et_TDate.setText(Utils.convertDateToStandardFormat(Calendar.getInstance().getTime()));
        Et_TDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StartdatePicker();
            }
        });


        boolean isCashIn = intent.getBooleanExtra("IS_CASHIN", false);



       if(isCashIn)
       {
           credit.setChecked(true);
       }
       else
       {
           debit.setChecked(true);
       }
        if (intent.hasExtra("TRANSACTION_ID") && intent.getIntExtra("TRANSACTION_ID", 0) > 0) {
            setData(intent.getIntExtra("TRANSACTION_ID", 0));
        }

//        Log.w("my", "partyid:-" + partyid);
//        Log.w("my", "companyId:-" + companyId);


        SUBMIT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                PartyTransactionModel partyTransactionModel = new PartyTransactionModel();
                partyTransactionModel.setParty_Id(partyid);
                partyTransactionModel.setAmount(Double.parseDouble(Et_PTAmount.getText().toString()));
                partyTransactionModel.setTransaction_Notes(Et_TNotes.getText().toString());
                partyTransactionModel.setBill_Number(Et_Bill_No.getText().toString());
                partyTransactionModel.setTransaction_Date(Et_TDate.getText().toString());
                partyTransactionModel.setCompany_Id(manager.getInt("COMPANY_ID"));
//                partyTransactionModel.setCompany_Id(Et_Company_Id.getId());

                if (imgBitmap != null) {
                    ImageName = "img_" + System.currentTimeMillis() + ".png";
                    File file = saveImgToCache(imgBitmap, ImageName);
                    if (new File(file, ImageName).exists()) {
                        partyTransactionModel.setBill_Image(ImageName);
                    }
                }

                RadioButton radioButton = findViewById(Rg_PTransaction.getCheckedRadioButtonId());
                if (radioButton != null) {
                    partyTransactionModel.setTransaction_Type(radioButton.getText().toString());
                }

                if (editTransactionId > 0) {

                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE" + editTransactionId);
                    partyTransactionModel.setCompany_Id(manager.getInt("COMPANY_ID"));

                    dataHelper.UpdatePartyTransactionData(partyTransactionModel, editTransactionId);

                    if (partyTransactionModel.getBill_Image() != null && oldImageName != null) {
                        deleteImage();
                    }

//                    Intent intent = new Intent(Party_Transaction_Activity.this, P_Transaction_Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                    finish();
                } else {

                    Log.d("=========", "SUBMIT BUTTON CLICK:: INSERT CODE WILL EXECUTE: " + editTransactionId);

                    Log.w("my", "tid :- " + Et_PTId.getText());
                    Log.w("my", "tamount :- " + Et_PTAmount.getText());
                    Log.w("my", "tbillno :- " + Et_Bill_No.getText());
                    Log.w("my", "tadte :- " + Et_TDate.getText());
//                    Log.w("my", "tcompanyid :- " + Et_Company_Id.getText());

                    partyTransactionModel.setCompany_Id(manager.getInt("COMPANY_ID"));
                    partyTransactionModel.setTransaction_Id(manager.getInt("TRANSACTION_ID"));

                    dataHelper.InsertPartyTransactionData(partyTransactionModel);

//                    Intent intent = new Intent(Party_Transaction_Activity.this, P_Transaction_Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                    finish();
                }

            }
        });

        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Party_Transaction_Activity.this);
                builder.setTitle("Delete Transaction");
                builder.setMessage("Are you sure you want to delete this transaction ?");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        boolean success = dataHelper.deletePartyTransactionDataById(editTransactionId);
                        if (success)
                        {
                            finish();
                        }
                        else {
                            Toast.makeText(Party_Transaction_Activity.this, "Unable to delete transaction data. Please try again.", Toast.LENGTH_SHORT).show();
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
//
//                if (ImageName != null) {
//                    getImage();
//                } else {
//                    Toast.makeText(Party_Transaction_Activity.this, "Image Name is Missing.", Toast.LENGTH_SHORT).show();
//                }
//
//            }
//        });

        clear_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                preview_img.setImageResource(R.drawable.ic_add_image);
            }
        });

        back2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(Party_Transaction_Activity.this, P_Transaction_Recycler_Activity.class);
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
        actionBar.setTitle(partyName != null ? partyName : "Transaction");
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
                            imgBitmap = MediaStore.Images.Media.getBitmap(Party_Transaction_Activity.this.getContentResolver(), uriContent);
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

        if (path !=null) {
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

    private void setData(int transactionId) {
//        Log.d("==========>>>", "=================>>> TransactionId :: " + transactionId);
//        Log.w("my", "COMPANY_ID " + manager.getInt("COMPANY_ID"));

        PartyTransactionModel partyTransactionModel = dataHelper.getPartyTransactionRecordById(transactionId);

//        Log.w("my", "getParty_Id " + partyTransactionModel.getParty_Id());
//        Log.w("my", "getCompany_Id " + partyTransactionModel.getCompany_Id());
//        Log.w("my", "getTransaction_Id " + partyTransactionModel.getTransaction_Id());

        if (partyTransactionModel != null) {
            Et_PTId.setText("" + partyTransactionModel.getParty_Id());
            Et_PTAmount.setText("" + partyTransactionModel.getAmount());
            Et_TNotes.setText("" + partyTransactionModel.getTransaction_Notes());
            Et_Bill_No.setText("" + partyTransactionModel.getBill_Number());
            Et_TDate.setText("" + partyTransactionModel.getTransaction_Date());
//            Et_Company_Id.setText("" + partyTransactionModel.getCompany_Id());

            editTransactionId = partyTransactionModel.getTransaction_Id();
            oldImageName = partyTransactionModel.getBill_Image();
            getImage(partyTransactionModel.getBill_Image());

            SUBMIT.setText("Update");
            delete.setVisibility(View.VISIBLE);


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

    public void StartdatePicker() {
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
                Party_Transaction_Activity addExpenseActivity = Party_Transaction_Activity.this;
                StringBuilder sb5 = new StringBuilder();

                sb5.append(fd);
                String str3 = "-";
                sb5.append(str3);
                sb5.append(fm);
                sb5.append(str3);
                sb5.append(year);
                addExpenseActivity.dateTime = sb5.toString();
                Party_Transaction_Activity.this.Et_TDate.setText(Party_Transaction_Activity.this.dateTime);
            }
        }, this.mYear, this.mMonth, this.mDay);
        datePickerDialog.show();
    }


}

