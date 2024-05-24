package com.example.demo_company;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.example.khatabuddy.DashboardActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class Comapny_Form_Activity extends AppCompatActivity {

    EditText Et_Cname,Et_C_Phone_No,Et_C_Email,Et_C_Address;

    Button SUBMIT,Delete,pick_img, get_img ;

    DataHelper dataHelper;

    int editCompanyId = 0;

    CheckBox checkBox ;

    Bitmap imgBitmap;
    String ImageName;

    String oldImageName = null;

    ImageView preview_img, clear_img;
    PrefManager manager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comapny_form);
        initToobar();
        dataHelper = new DataHelper(Comapny_Form_Activity.this);
        manager = new PrefManager(Comapny_Form_Activity.this);
        Et_Cname = findViewById(R.id.Et_Cname);
        Et_C_Phone_No = findViewById(R.id.Et_C_Phone_No);
        Et_C_Email = findViewById(R.id.Et_C_Email);
        Et_C_Address = findViewById(R.id.Et_C_Address);
        SUBMIT = findViewById(R.id.SUBMIT);
        Delete = findViewById(R.id.Delete);
        checkBox = findViewById(R.id.check);
        pick_img = findViewById(R.id.pick_img);
        get_img = findViewById(R.id.get_img);
        preview_img = findViewById(R.id.preview_img);
        clear_img = findViewById(R.id.clear_img);




        Intent intent = getIntent();
        if (intent.hasExtra("COMPANY_ID") && intent.getIntExtra("COMPANY_ID", 0) > 0)
        {
            setData(intent.getIntExtra("COMPANY_ID", 0));
        }



        SUBMIT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                CompanyModel companyModel = new CompanyModel();
                companyModel.setCompany_Name(Et_Cname.getText().toString());
                companyModel.setCompany_Phone_No(Et_C_Phone_No.getText().toString());
                companyModel.setCompany_Email(Et_C_Email.getText().toString());
                companyModel.setCompany_Address(Et_C_Address.getText().toString());

                if (imgBitmap != null) {
                    ImageName = "img_" + System.currentTimeMillis() + ".png";
                    File file = saveImgToCache(imgBitmap, ImageName);
                    if (new File(file, ImageName).exists()) {
                        companyModel.setCompany_img(ImageName);
                    }
                }
                if(checkBox.isChecked()) {
                    companyModel.setIs_default(1);
                }
                else{
                    companyModel.setIs_default(0);
                }


                if(editCompanyId >0){

                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE"  +editCompanyId);

                    int result = dataHelper.updateData(companyModel, editCompanyId);

                    if (result > 0 && companyModel.getIs_default() == 1)
                    {
                        manager.setInt("COMPANY_ID", editCompanyId);
                    }
                    if (companyModel.getCompany_img() != null && oldImageName != null) {
                        deleteImage();
                    }
//                    Intent intent = new Intent(Comapny_Form_Activity.this, Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                    finish();
                }
                else {

                    Log.d("=========", "SUBMIT BUTTON CLICK:: INSERT CODE WILL EXECUTE: " + editCompanyId);
                    Log.w("my", "cname :- " + Et_Cname.getText());
                    Log.w("my", "cphoneno :- " + Et_C_Phone_No.getText());
                    Log.w("my", "cemail :- " + Et_C_Email.getText());
                    Log.w("my", "caddress :- " + Et_C_Address.getText());

                    int id = dataHelper.insertData(companyModel);
                    if (id > 0 && companyModel.getIs_default() == 1)
                    {
                        manager.setInt("COMPANY_ID", id);
                    }


//                    Intent intent = new Intent(Comapny_Form_Activity.this, Recycler_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                    finish();
                }



    }
        });

//        VIEW.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                Intent intent = new Intent(Comapny_Form_Activity.this, Recycler_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });
        Delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(Comapny_Form_Activity.this);
                builder.setTitle("Delete Company");
                builder.setMessage("Are you sure you want to delete this company ?");
                builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                        boolean isDeletePossible = dataHelper.isCompanyDeletePossible(editCompanyId);
                        if (isDeletePossible)
                        {
                            boolean success = dataHelper.deleteCompanyDataByID(editCompanyId);
                            if(success)
                            {
                                CompanyModel  companyModel = dataHelper.getCompanyRecordByDefaultCompany();
                                if (companyModel != null)
                                {
                                    manager.setInt("COMPANY_ID", companyModel.getCompany_Id());
                                    manager.setString("COMPANY_NAME", companyModel.getCompany_Name());
                                }
                                Toast.makeText(Comapny_Form_Activity.this, "Company Deleted Successfully.", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(Comapny_Form_Activity.this, DashboardActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                startActivity(intent);
                                finish();
                            }
                            else {
                                Toast.makeText(Comapny_Form_Activity.this, "Unable to delete company. Please try again.", Toast.LENGTH_SHORT).show();
                            }
                        }
                        else {
                            Toast.makeText(Comapny_Form_Activity.this, "Company Cannot be Delete Because related transaction already exists.", Toast.LENGTH_LONG).show();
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

        get_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ImageName != null) {
                    getImage();
                } else {
                    Toast.makeText(Comapny_Form_Activity.this, "Image Name is Missing.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        clear_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                preview_img.setImageResource(R.drawable.ic_add_image);
            }
        });

        boolean flag = manager.getBoolean("FLAG", false);
        Log.d("=========>>> ", "================ FLAG ::: " + flag);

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
                    if (uriContent != null)
                    {
                        try {
                            imgBitmap = MediaStore.Images.Media.getBitmap(Comapny_Form_Activity.this.getContentResolver(), uriContent);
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

    private void getImage()
    {
        File cachePath = null;
        try {
            cachePath = new File(this.getFilesDir(), "images/" + ImageName);
            if (cachePath.exists())
            {
                preview_img.setImageURI(Uri.fromFile(cachePath));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void setData(int companyId) {
        Log.d("==========>>>","=================>>> CompanyId :: " + companyId);
        CompanyModel companyModel = dataHelper.getCompanyRecordByID(companyId);
        if (companyModel !=null)
        {
            Et_Cname.setText("" + companyModel.getCompany_Name());
            Et_C_Phone_No.setText("" + companyModel.getCompany_Phone_No());
            Et_C_Email.setText("" + companyModel.getCompany_Email());
            Et_C_Address.setText(""+ companyModel.getCompany_Address());

            editCompanyId = companyModel.getCompany_Id();
            oldImageName = companyModel.getCompany_img();
            getImage();
            editCompanyId = companyModel.getCompany_Id();

            SUBMIT.setText("Update");
            Delete.setVisibility(View.VISIBLE);


        }

    }
    private void deleteImage()
    {
        File cachePath = null;
        try {
            cachePath = new File(this.getFilesDir(), "images/" + oldImageName);
            if (cachePath.exists())
            {
                cachePath.delete();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void  initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setElevation(0);
        actionBar.setTitle("Company");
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

}