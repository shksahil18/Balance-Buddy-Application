package com.example.khatabuddy;

import static com.example.demo_company.DataHelper.dbname;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.example.demo_company.DataHelper;
import com.example.demo_company.R;
import com.example.khatabuddy.Adapters.BackupAdapter;
import com.example.khatabuddy.Util.DriveServiceHelper;
import com.example.khatabuddy.Util.Tools;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class BackUp_Activity extends AppCompatActivity {

    Button takeBackUp, restoreBackup, takeBackupGdrive, restoreBackupGdrive;
    DataHelper dataHelper;

    private DriveServiceHelper mDriveServiceHelper;


    public static final int REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP = 1010;
    public static final int REQUEST_CODE_SIGN_IN_FOR_RESTORE_BACKUP = 2020;

    GoogleSignInAccount account;

    ProgressDialog progress;

    Drive googleDriveService;
    List<File> files;

    BackupAdapter backupAdapter;
    RelativeLayout no_data;
    MaterialButton signin;
    RecyclerView backupRecycler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_back_up);
        initToobar();
        files = new ArrayList<>();
        dataHelper = new DataHelper(BackUp_Activity.this);
        takeBackUp = findViewById(R.id.takeBackup);
        restoreBackup = findViewById(R.id.restoreBackup);
        takeBackupGdrive = findViewById(R.id.takeBackupGdrive);
        restoreBackupGdrive = findViewById(R.id.restoreBackupGdrive);
        no_data = findViewById(R.id.no_data);
        signin = findViewById(R.id.signin);

        account = GoogleSignIn.getLastSignedInAccount(BackUp_Activity.this);


        backupRecycler = findViewById(R.id.backupRecycler);

        backupAdapter = new BackupAdapter(BackUp_Activity.this, files, onItemClickListener2);
        LinearLayoutManager layoutManager1 = new LinearLayoutManager(this);

        backupRecycler.setLayoutManager(layoutManager1);
        backupRecycler.setHasFixedSize(false);
        backupRecycler.setAdapter(backupAdapter);

        takeBackUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBackup();
            }
        });

        restoreBackup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDatabaseBackup();
            }
        });

        signin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signIn();
            }
        });
//        restoreBackupGdrive.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                query();
//            }
//        });


        query();
    }

    public void performBackup() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/octet-stream");
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy_HH-mm");
        final String backupFileName = sdf.format(new Date()) + ".db";
        intent.putExtra(Intent.EXTRA_TITLE, backupFileName);
        createBackupActivityLauncher.launch(intent);
    }


    private void initToobar()
    {
        ActionBar actionBar = getSupportActionBar();

        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
        actionBar.setDisplayUseLogoEnabled(true);
        actionBar.setDisplayShowHomeEnabled(true);
        actionBar.setTitle("Backup Manager");
    }

    @Override
    public boolean onCreateOptionsMenu( Menu menu ) {

        getMenuInflater().inflate(R.menu.menu_drive_backup, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected( @NonNull MenuItem item ) {

        if (item.getItemId() == android.R.id.home)
        {
            finish();
            return true;
        }
        else if (item.getItemId() == R.id.action_take_backup)
        {
            takeDriveBackup();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    ActivityResultLauncher<Intent> createBackupActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Uri backupFileUri = result.getData().getData();
                        Log.d("======>> ", "=========<>>>> BACK UP URI ::: " + backupFileUri);
                        exportDB(backupFileUri);
                        Toast.makeText(BackUp_Activity.this, "Backup has been saved!" , Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private void exportDB(Uri _backupfileuri){
        try {
            String databaseBackupFile = getApplicationContext().getDatabasePath(dbname).toString();
            java.io.File dbbackupfile = new java.io.File(databaseBackupFile);


            Uri dbFileUri = Uri.fromFile(dbbackupfile);

            InputStream inputStream = getContentResolver().openInputStream(dbFileUri);
            OutputStream outputStream = getContentResolver().openOutputStream(_backupfileuri);

            Tools.copyFile(inputStream,outputStream);

        } catch (final Exception e)
        {
            e.printStackTrace();
        }

    }



    public void pickDatabaseBackup() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        pickBackupActivityLauncher.launch(intent);
    }

    ActivityResultLauncher<Intent> pickBackupActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        try {
                            Uri uri = result.getData().getData();

                            restoreDB(uri);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

    private void restoreDB(Uri _backupfileuri){
        try {

            dataHelper.close();

            String databaseBackupFile = getApplicationContext().getDatabasePath(dbname).toString();
            java.io.File dbbackupfile = new java.io.File(databaseBackupFile);

            Uri dbFileUri = Uri.fromFile(dbbackupfile);

            InputStream inputStream = getContentResolver().openInputStream(_backupfileuri);
            OutputStream outputStream = getContentResolver().openOutputStream(dbFileUri);

            Tools.copyFile(inputStream,outputStream);

            Toast.makeText(this, "Database has been restored!" , Toast.LENGTH_SHORT).show();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }



    private void signIn() {
        GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
        startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_FOR_RESTORE_BACKUP);
    }




    private GoogleSignInClient buildGoogleSignInClient() {
        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestScopes(new Scope(DriveScopes.DRIVE_APPDATA), new Scope(DriveScopes.DRIVE_FILE))
                        .requestEmail()
                        .build();
        return GoogleSignIn.getClient(this, signInOptions);
    }




    @Override
    protected void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP) {
            // Called after user is signed in.
            if (resultCode == RESULT_OK) {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                try {

                    // Google Sign In was successful, authenticate with Firebase
                    GoogleSignInAccount account = task.getResult(ApiException.class);

                    Collection<String> scopes = new ArrayList<>();
                    scopes.add(DriveScopes.DRIVE_APPDATA);
                    scopes.add(DriveScopes.DRIVE_FILE);
                    GoogleAccountCredential credential =
                            GoogleAccountCredential.usingOAuth2(
                                    this, scopes);
                    credential.setSelectedAccount(account.getAccount());
                    googleDriveService =
                            new Drive.Builder(
                                    AndroidHttp.newCompatibleTransport(),
                                    new GsonFactory(),
                                    credential)
                                    .setApplicationName("Khata Buddy")
                                    .build();

                    // The DriveServiceHelper encapsulates all REST API and SAF functionality.
                    // Its instantiation is required before handling any onClick actions.
                    mDriveServiceHelper = new DriveServiceHelper(BackUp_Activity.this, googleDriveService);
                    createFile();
                } catch (ApiException e) {
                    // Google Sign In failed, update UI appropriately
                    e.printStackTrace();
                }
//                    connectToDrive(isBackup);
            }
        }
        else if (requestCode == REQUEST_CODE_SIGN_IN_FOR_RESTORE_BACKUP) {
            // Called after user is signed in.
            if (resultCode == RESULT_OK) {
                Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                try {

                    // Google Sign In was successful, authenticate with Firebase
                    GoogleSignInAccount account = task.getResult(ApiException.class);

                    Log.d("=======>> ", "===========>>> ACCOUNT :: " + account.getEmail());
                    Collection<String> scopes = new ArrayList<>();
                    scopes.add(DriveScopes.DRIVE_APPDATA);
                    scopes.add(DriveScopes.DRIVE_FILE);
                    GoogleAccountCredential credential =
                            GoogleAccountCredential.usingOAuth2(
                                    this, scopes);
                    credential.setSelectedAccount(account.getAccount());
                    googleDriveService =
                            new Drive.Builder(
                                    AndroidHttp.newCompatibleTransport(),
                                    new GsonFactory(),
                                    credential)
                                    .setApplicationName("Khata Buddy")
                                    .build();

                    // The DriveServiceHelper encapsulates all REST API and SAF functionality.
                    // Its instantiation is required before handling any onClick actions.
                    mDriveServiceHelper = new DriveServiceHelper(BackUp_Activity.this, googleDriveService);
                    query();
                } catch (ApiException e) {
                    // Google Sign In failed, update UI appropriately
                    e.printStackTrace();
                }
//                    connectToDrive(isBackup);
            }
        }
    }


    private void createFile() {
        showProgressBar(null);
        if (mDriveServiceHelper != null) {

            mDriveServiceHelper.createFile()
                    .addOnSuccessListener(new OnSuccessListener<String>() {
                        @Override
                        public void onSuccess(String s) {
                            Toast.makeText(BackUp_Activity.this, "Backup Stored", Toast.LENGTH_SHORT).show();
                            query();
                            dismissProgressBar();
                        }
                    })
                    .addOnFailureListener(exception -> {
//                        Log.e(TAG, "Couldn't create file.", exception);
                        dismissProgressBar();
                    });
        }
    }




    private void showProgressBar(String msg)
    {
        progress = new ProgressDialog(this);
        progress.setTitle("Loading");
        progress.setMessage(msg != null ? msg : "Wait while loading...");
        progress.setCancelable(false); // disable dismiss by tapping outside of the dialog
        progress.show();

    }

    private void dismissProgressBar()
    {
        if (progress != null && progress.isShowing())
        {
            progress.dismiss();
        }
    }


    private void query() {
        if (googleDriveService != null && mDriveServiceHelper != null) {

            mDriveServiceHelper.queryFiles()
                    .addOnSuccessListener(fileList -> {

                        if (fileList != null && fileList.getFiles() != null && fileList.getFiles().size() > 0) {
                            files.clear();
                            files.addAll(fileList.getFiles());
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    no_data.setVisibility(View.GONE);
                                    backupRecycler.setVisibility(View.VISIBLE);
                                    backupAdapter.notifyDataSetChanged();
                                }
                            });

                        } else {
                            Toast.makeText(BackUp_Activity.this, "No Backup Found On Your Google Drive.", Toast.LENGTH_SHORT).show();
                        }
                    })

                    .addOnFailureListener(exception -> exception.printStackTrace());
        }
        else {
            if (account == null) {
                no_data.setVisibility(View.VISIBLE);
                backupRecycler.setVisibility(View.GONE);
            }
            else {
                GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
                startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_FOR_RESTORE_BACKUP);
            }
        }
    }






    public void RestoreBackUpPopup() {
//        final Dialog alertDialog2 = new Dialog(BackUp_Activity.this, R.style.CustomDialog);
//        alertDialog2.setContentView(R.layout.restore_backup);
//        RecyclerView backup_files = (RecyclerView) alertDialog2.findViewById(R.id.backup_recycler);
//        ImageView close = (ImageView) alertDialog2.findViewById(R.id.close);
//
//        backupAdapter = new BackupAdapter(BackUp_Activity.this, files, onItemClickListener2);
//        LinearLayoutManager layoutManager1 = new LinearLayoutManager(this);
//
//        backup_files.setLayoutManager(layoutManager1);
//        backup_files.setHasFixedSize(false);
//        backup_files.setAdapter(backupAdapter);
//        alertDialog2.setCancelable(false);
//        alertDialog2.show();
//        close.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                alertDialog2.dismiss();
//            }
//        });



    }




    BackupAdapter.OnItemClickListener onItemClickListener2 = new BackupAdapter.OnItemClickListener() {
        @Override
        public void onItemClick(int positon, com.google.api.services.drive.model.File item, View view) {
            int id = view.getId();
            if (id == R.id.restore) {
                readFile(item.getId());
            } else if (id == R.id.delete) {
                deleteDriveFile(item, item.getId());
            }

        }
    };

    private void readFile(String fileId) {

        if (mDriveServiceHelper != null) {
            showProgressBar("Please wait while we restore your backup for you..!");
            mDriveServiceHelper.readFile(BackUp_Activity.this, fileId)
                    .addOnSuccessListener(nameAndContent -> {
                        String name = nameAndContent.first;
                        String content = nameAndContent.second;
                        if (content != null) {
                            importDB(content);
                        }
                    })
                    .addOnFailureListener(exception -> {
                        dismissProgressBar();
//                        Log.e("TAG", "Couldn't read file.", exception);
                    });
        }
    }

    private void deleteDriveFile(com.google.api.services.drive.model.File file, String fileId) {
        AtomicBoolean b = new AtomicBoolean(false);
        if (mDriveServiceHelper != null) {

            mDriveServiceHelper.deleteFile(fileId)
                    .addOnSuccessListener(aBoolean -> {
                        b.set(aBoolean);
                        if (aBoolean && files != null && backupAdapter != null) {
                            files.remove(file);
                            backupAdapter.notifyDataSetChanged();
                        }
                    })
                    .addOnFailureListener(e -> e.printStackTrace());
        }

    }




    public void importDB(String inFileName) {


        final String outFileName = getDatabasePath(dbname).toString();

        try {

            java.io.File dbFile = new java.io.File(inFileName);
            FileInputStream fis = new FileInputStream(dbFile);

            FileOutputStream fs = new FileOutputStream(outFileName);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fs.write(buffer, 0, length);
            }
            fs.flush();
            fs.close();
            fis.close();

            Toast.makeText(BackUp_Activity.this, "Import Completed", Toast.LENGTH_SHORT).show();
            dismissProgressBar();
        } catch (Exception e) {
            Toast.makeText(BackUp_Activity.this, "Unable to import database. Retry", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void takeDriveBackup()
    {
        if (googleDriveService != null && mDriveServiceHelper != null) {
            Collection<String> scopes = new ArrayList<>();
            scopes.add(DriveScopes.DRIVE_APPDATA);
            scopes.add(DriveScopes.DRIVE_FILE);
            GoogleAccountCredential credential =
                    GoogleAccountCredential.usingOAuth2(
                            this, scopes);
            credential.setSelectedAccount(account.getAccount());
            googleDriveService =
                    new Drive.Builder(
                            AndroidHttp.newCompatibleTransport(),
                            new GsonFactory(),
                            credential)
                            .setApplicationName("Khata Buddy")
                            .build();

            // The DriveServiceHelper encapsulates all REST API and SAF functionality.
            // Its instantiation is required before handling any onClick actions.
            mDriveServiceHelper = new DriveServiceHelper(BackUp_Activity.this, googleDriveService);
            createFile();
        }
        else {
            GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
            startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP);
        }
    }
}