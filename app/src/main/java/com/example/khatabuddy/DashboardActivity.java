package com.example.khatabuddy;

import static com.example.demo_company.DataHelper.dbname;
import static com.example.khatabuddy.BackUp_Activity.REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.demo_company.Comapny_Form_Activity;
import com.example.demo_company.CompanyModel;
import com.example.demo_company.DataHelper;
import com.example.demo_company.PrefManager;
import com.example.demo_company.R;
import com.example.khatabuddy.Adapters.CompanyAdapter;
import com.example.khatabuddy.Adapters.ViewPagerAdapter;
import com.example.khatabuddy.Util.AddBankAccountActivity;
//import com.example.khatabuddy.Util.CustomPlanActivity;
import com.example.khatabuddy.Util.DriveServiceHelper;
import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;
import com.example.khatabuddy.fragments.CashbookFragment;
import com.example.khatabuddy.fragments.CustomerFragment;
import com.example.khatabuddy.fragments.SupplierFragment;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.api.client.extensions.android.http.AndroidHttp;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.appcompat.widget.SwitchCompat;
import com.google.android.material.navigation.NavigationView;


public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    TabLayout tab_layout;
    ViewPager2 view_pager;
    String[] fragmentsTitles = new String[]{"Customer", "Supplier", "Cashbook"};

    private FirebaseAuth mAuth;
    ViewPagerAdapter viewPagerAdapter;
    DataHelper database;

    TextView SignIn, companyNameHeader;

    SwitchCompat nightmode_switch;
    GoogleSignInClient googleSignInClient;

    Toolbar toolbar;
    RelativeLayout companyRl;
    DrawerLayout drawer_layout;
    NavigationView nav_view;
    List<CompanyModel> companyModels = new ArrayList<>();

    CompanyAdapter companyAdapter;
    TextView companyName;

    PrefManager manager;

    Fragment customerFragment, supplierFragment, cashbookFragment;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;


    public FragmentRefreshListener getFragmentRefreshListener() {
        return fragmentRefreshListener;
    }

    public void setFragmentRefreshListener(FragmentRefreshListener fragmentRefreshListener) {
        this.fragmentRefreshListener = fragmentRefreshListener;
    }

    private FragmentRefreshListener fragmentRefreshListener;
    GoogleSignInAccount account;
    Drive googleDriveService;
    private DriveServiceHelper mDriveServiceHelper;
    ProgressDialog progress;

    boolean isNightMode = false;


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.BackUp) {

            Intent intent = new Intent(DashboardActivity.this, BackUp_Activity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);

        } else if (id == R.id.Setting) {

            Intent intent = new Intent(DashboardActivity.this, Settings_Activity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);

        }else if(id == R.id.Payment){
            Intent intent = new Intent(DashboardActivity.this, AddBankAccountActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;



        //DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        //drawer.closeDrawer(GravityCompat.START);
        //return true;
    }

    public interface FragmentRefreshListener{
        void onRefresh();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

       // SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        //boolean darkModeOn = prefs.getBoolean("dark_mode", false);


        setContentView(R.layout.activity_dashboard);






        database = new DataHelper(this);
        manager = new PrefManager(DashboardActivity.this);

        mAuth = FirebaseAuth.getInstance();
        account = GoogleSignIn.getLastSignedInAccount(DashboardActivity.this);
        initToolbar();


        Log.d("========>> ", "===========>> :: AppCompatDelegate.getDefaultNightMode() :: " + AppCompatDelegate.getDefaultNightMode());
        if (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES)
        {
            isNightMode = true;
            nightmode_switch.setOnCheckedChangeListener(null);
            nightmode_switch.setChecked(true);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            nightmode_switch.setOnCheckedChangeListener(changeListener);
        }
        else {
            isNightMode = false;
            nightmode_switch.setOnCheckedChangeListener(null);
            nightmode_switch.setChecked(false);
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            nightmode_switch.setOnCheckedChangeListener(changeListener);
        }
        tab_layout = findViewById(R.id.tab_layout);
        view_pager = findViewById(R.id.view_pager);

        customerFragment = new CustomerFragment();
        supplierFragment = new SupplierFragment();
        cashbookFragment = new CashbookFragment();

        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPagerAdapter.addFragment(customerFragment);
        viewPagerAdapter.addFragment(supplierFragment);
        viewPagerAdapter.addFragment(cashbookFragment);
        view_pager.setAdapter(viewPagerAdapter);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

       // NavigationView navigationView = findViewById(R.id.nav_view);
        //View headerView = navigationView.getHeaderView(0);
        //darkModeSwitch = headerView.findViewById(R.id.darkModeSwitch);

        //darkModeSwitch.setChecked(nightMode);

//        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
//            SharedPreferences.Editor editor = sharedPreferences.edit();
//            if (isChecked) {
//                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
//                editor.putBoolean("NightMode", true);
//            } else {
//                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
//                editor.putBoolean("NightMode", false);
//            }
//            editor.apply();
//        });
     //   toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
       // drawerLayout.addDrawerListener(toggle);
        //toggle.syncState();

        //getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        //navigationView.setNavigationItemSelectedListener(this);



        new TabLayoutMediator(tab_layout, view_pager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(fragmentsTitles[position]);
                    }
                }).attach();

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        executor.execute(() -> {
            //Background work here
            handler.post(() -> {
                //UI Thread work here
                doWeTakeDriveBackup();
            });
        });




    }


    private void initToolbar()
    {
        toolbar = findViewById(R.id.toolbar);
        initNavigationBar();
        companyRl = findViewById(R.id.companyRl);
        companyName = findViewById(R.id.companyName);


        companyRl.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCompany();
            }
        });
    }

    private void initNavigationBar()
    {
        drawer_layout = findViewById(R.id.drawer_layout);
        nav_view = findViewById(R.id.nav_view);
        View header = nav_view.getHeaderView(0);
        SignIn = header.findViewById(R.id.SignIn);
        companyNameHeader = header.findViewById(R.id.companyNameHeader);
        nightmode_switch = header.findViewById(R.id.nightmode_switch);
        RelativeLayout companyEdit = header.findViewById(R.id.companyEdit);
        ImageView userImage = header.findViewById(R.id.userImage);
        TextView userName = header.findViewById(R.id.userName);
        TextView SignIn = header.findViewById(R.id.SignIn);

//        Log.d("=======>>> account ::", "=================>> " + account);
//        Log.d("=======>>> account ::", "=======account.isExpired()==========>> " + account.isExpired());
//        Log.d("=======>>> account ::", "=======account.getDisplayName()==========>> " + account.getDisplayName());
        if (account != null)
        {

            if (account.getDisplayName() != null)
            {
                userName.setText(account.getDisplayName() != null ? account.getDisplayName() : "Guest");
            }
//            Log.d("=======>>> PROFILE ::", "=================>> " + manager.getString("USERPROFILE" , null));
            if (account.getPhotoUrl() != null)
            {
                Picasso.get().load(account.getPhotoUrl())
                        .error(R.mipmap.ic_launcher_round).into(userImage);
            }
            SignIn.setText("Sign Out");
        }
        else {
            SignIn.setText("Sign In");
        }


        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer_layout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        toggle.setDrawerIndicatorEnabled(true);


        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));
        drawer_layout.addDrawerListener(toggle);

        toggle.syncState();
        nav_view.setNavigationItemSelectedListener(this);

        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(DashboardActivity.this, googleSignInOptions);

        SignIn.setOnClickListener((View.OnClickListener) view -> {

            if (account != null)
            {
                googleSignInClient.signOut();
                account = null;
                displayToast("Signing Out Successfully.");
                startActivity(new Intent(DashboardActivity.this, DashboardActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                finish();
            }
            else {
                Intent intent = googleSignInClient.getSignInIntent();
                startActivityForResult(intent, 100);
            }
        });

        companyEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //company edit activity
                Intent intent = new Intent(DashboardActivity.this,Comapny_Form_Activity.class);
                intent.putExtra("COMPANY_ID", manager.getInt("COMPANY_ID"));
                startActivity(intent);
            }
        });





        nightmode_switch.setOnCheckedChangeListener(changeListener);

    }


    CompoundButton.OnCheckedChangeListener changeListener = new CompoundButton.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
            if (isChecked)
            {
                isNightMode = true;
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            else {
                isNightMode = false;
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        }
    };

    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100) {
            Task<GoogleSignInAccount> signInAccountTask = GoogleSignIn.getSignedInAccountFromIntent(data);
            if (signInAccountTask.isSuccessful()) {
                String s = "Google sign in successful";
                displayToast(s);
                try {
                    GoogleSignInAccount googleSignInAccount = signInAccountTask.getResult(ApiException.class);
                    if (googleSignInAccount != null) {
                        AuthCredential authCredential = GoogleAuthProvider.getCredential(googleSignInAccount.getIdToken(), null);
                        mAuth.signInWithCredential(authCredential).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    manager.setString("USERNAME", task.getResult().getUser().getDisplayName());
                                    manager.setString("USERPROFILE", String.valueOf(task.getResult().getUser().getPhotoUrl()));
                                    manager.setBoolean("isLoggedIn", true);

                                    startActivity(new Intent(DashboardActivity.this, DashboardActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                                    finish();
                                    displayToast("Firebase authentication successful");
                                } else {
                                    displayToast("Authentication Failed :" + task.getException().getMessage());
                                }
                            }
                        });
                    }
                } catch (ApiException e) {
                    e.printStackTrace();
                }
            }
        }
        else if (requestCode == REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP) {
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
                    mDriveServiceHelper = new DriveServiceHelper(DashboardActivity.this, googleDriveService);
                    createFile();
                } catch (ApiException e) {
                    // Google Sign In failed, update UI appropriately
                    e.printStackTrace();
                }
//                    connectToDrive(isBackup);
            }
        }
    }

    private void displayToast(String s) {
        Toast.makeText(getApplicationContext(), s, Toast.LENGTH_SHORT).show();
    }

    private void showCompany()
    {
        final BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(R.layout.company_popup_layout);
        ImageView close = dialog.findViewById(R.id.close);
        RecyclerView companyRecyclerView = dialog.findViewById(R.id.companyRecyclerView);
        Button addCompany = dialog.findViewById(R.id.addCompany);
        //write company display/adapter code here

        companyRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        companyAdapter  = new CompanyAdapter(DashboardActivity.this,companyModels, clickListner);

        companyRecyclerView.setAdapter(companyAdapter);

        addCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, Comapny_Form_Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });


        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    CompanyAdapter.onClickListner clickListner = new CompanyAdapter.onClickListner()
    {

        @Override
        public void onItemClick(CompanyModel companyModel, int position, View v) {

            if (v.getId() == R.id.companyItem)
            {
//                popupmenu(v, companyModel, position);
                //CHANGE COMPANY
                boolean flag = database.setCurrentCompanyActive(companyModel.getCompany_Id());
                if (flag)
                {
                    manager.setInt("COMPANY_ID", companyModel.getCompany_Id());
                    manager.setString("COMPANY_NAME", companyModel.getCompany_Name());
                    companyName.setText("" + companyModel.getCompany_Name());
                    companyNameHeader.setText("" + companyModel.getCompany_Name());
                    Intent intent = new Intent(DashboardActivity.this, DashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                }

            }
        }
    };

    private void deleteImage(String imageName)
    {
        if (imageName != null) {
            File cachePath = null;
            try {
                cachePath = new File(this.getFilesDir(), "images/" + imageName);
                if (cachePath.exists()) {
                    cachePath.delete();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


//    private void popupmenu(View v, CompanyModel companyModel, int position) {
//        PopupMenu popupMenu = new PopupMenu(this, v);
//        popupMenu.getMenuInflater().inflate(R.menu.company_popup_menu, popupMenu.getMenu());
//        popupMenu.show();
//        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
//            @Override
//            public boolean onMenuItemClick(MenuItem item) {
//                if (item.getItemId() == R.id.setActive) {
//                    boolean flag = database.setCurrentCompanyActive(companyModel.getCompany_Id());
//                    if (flag)
//                    {
//                        manager.setInt("COMPANY_ID", companyModel.getCompany_Id());
//                        manager.setString("COMPANY_NAME", companyModel.getCompany_Name());
//                        companyName.setText("" + companyModel.getCompany_Name());
//                        companyModels.clear();
//                        companyModels.addAll(database.viewData());
//                        companyAdapter.notifyDataSetChanged();
//                        updateFragment();
//                    }
//
//                }
//                else if(item.getItemId() == R.id.editCompany){
//
//                    Intent intent = new Intent(DashboardActivity.this,Comapny_Form_Activity.class);
//                    intent.putExtra("COMPANY_ID", companyModel.getCompany_Id());
//                    startActivity(intent);
//                }
//
//                else if(item.getItemId() == R.id.deleteCompany){
//
//                    AlertDialog.Builder builder=new AlertDialog.Builder(DashboardActivity.this);
//                    builder.setTitle("Delete Company");
//                    builder.setMessage("Are you sure you want to delete this company?");
//                    builder.setPositiveButton("yes", new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            String imageName = companyModel.getCompany_img();
//                            database.deleteCompanyDataByID(companyModel.getCompany_Id());
//                            companyAdapter.notifyDataSetChanged();
//                            deleteImage(imageName);
//                        }
//                    });
//                    builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//
//                        }
//                    });
//
//                    builder.create();
//                    builder.show();
//                }
//                return true;
//            }
//        });
//    }

    private void updateFragment()
    {

        if(getFragmentRefreshListener()!=null){

            getFragmentRefreshListener().onRefresh();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("======>>", "=================>> ON RESUME OF DASHBOARD ::: " );
        companyModels.clear();

        companyModels.addAll(database.viewData());
        for (CompanyModel c : companyModels)
        {
            if (c.getIs_default() == 1)
            {
                manager.setInt("COMPANY_ID", c.getCompany_Id());
                manager.setString("COMPANY_NAME", c.getCompany_Name());
                companyName.setText("" + c.getCompany_Name());
                companyNameHeader.setText("" + c.getCompany_Name());
            }
        }
        if (companyAdapter != null)
        {
            companyAdapter.notifyDataSetChanged();
        }
    }

    private void doWeTakeDriveBackup() {
        Log.d("======>>", "=================>> doWeTakeDriveBackup::: " );
        Log.d("======>>", "=================>> doWeTakeDriveBackup::: " + database.getSetting("ENABLE_AUTO_BACKUP") );
        if (database.getSetting("ENABLE_AUTO_BACKUP").equals("true")) {
            String lasttime = database.getSetting("LAST_DRIVE_BACKUP_TIME");
            Log.d("======>>", "=================>> doWeTakeDriveBackup:: lasttime: " + lasttime );
            if (!lasttime.equals("") && !lasttime.equals("NONE")) {
                int backup_after_days = Integer.parseInt(database.getSetting("AUTO_BACKUP_DAYS"));
                long days = Utils.getDiff(lasttime, "dd MMM yyyy hh:mm");
                Log.d("======>>", "=================>> doWeTakeDriveBackup:: backup_after_days: " + backup_after_days );
                Log.d("======>>", "=================>> doWeTakeDriveBackup:: days: " + days );
                if (days >= backup_after_days) {

                    account = GoogleSignIn.getLastSignedInAccount(DashboardActivity.this);
                    Log.d("======>>", "=================>> doWeTakeDriveBackup:: account: " + account );
                    if (account == null) {
                        signIn();
                    } else {

                        Collection<String> scopes = new ArrayList<>();
                        scopes.add(DriveScopes.DRIVE_APPDATA);
                        scopes.add(DriveScopes.DRIVE_FILE);
                        GoogleAccountCredential credential =
                                GoogleAccountCredential.usingOAuth2(
                                        this, scopes);
                        credential.setSelectedAccount(account.getAccount());
                        Drive googleDriveService =
                                new com.google.api.services.drive.Drive.Builder(
                                        AndroidHttp.newCompatibleTransport(),
                                        new GsonFactory(),
                                        credential)
                                        .setApplicationName("Khata Buddy")
                                        .build();

                        mDriveServiceHelper = new DriveServiceHelper(DashboardActivity.this, googleDriveService);

                        createFile();

                    }
                }
            } else {

                account = GoogleSignIn.getLastSignedInAccount(DashboardActivity.this);
                Log.d("======>>", "=================>> doWeTakeDriveBackup:: else account: " + account );
                if (account == null) {
                    signIn();
                } else {

                    Collection<String> scopes = new ArrayList<>();
                    scopes.add(DriveScopes.DRIVE_APPDATA);
                    scopes.add(DriveScopes.DRIVE_FILE);
                    GoogleAccountCredential credential =
                            GoogleAccountCredential.usingOAuth2(
                                    this, scopes);
                    credential.setSelectedAccount(account.getAccount());
                    Drive googleDriveService =
                            new com.google.api.services.drive.Drive.Builder(
                                    AndroidHttp.newCompatibleTransport(),
                                    new GsonFactory(),
                                    credential)
                                    .setApplicationName("Khata Buddy")
                                    .build();

                    mDriveServiceHelper = new DriveServiceHelper(DashboardActivity.this, googleDriveService);

                    createFile();
                }
            }
        } else {
            Log.d("======>>", "=======>> doWeTakeDriveBackup::: else  " );
            String lasttime = database.getSetting("LAST_LOCAL_BACKUP_TIME");
            String installtime = database.getSetting("APP_INSTALL_TIME");
            Log.d("======>>", "=======>> doWeTakeDriveBackup::: else  " + lasttime );
            Log.d("======>>", "=======>> doWeTakeDriveBackup::: else installtime " + installtime );

            int backup_after_days = Integer.parseInt(database.getSetting("MANUAL_BACKUP_DAYS"));

            Log.d("======>>", "=======>> doWeTakeDriveBackup::: else backup_after_days " + backup_after_days );
            if (!lasttime.equals("") && !lasttime.equals("NONE")) {
                Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if ");
                long days = Utils.getDiff(lasttime, "dd MMM yyyy hh:mm");
                if (days >= backup_after_days) {
                    ShowBackupReminder(lasttime);
                }
            } else {
                Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first else ");
                String last_reminder = manager.getString("SET_LAST_BACKUP_REMINDER", "");

                Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if :: last_reminder " + last_reminder);
                if (!last_reminder.equals("") && !last_reminder.equals("NONE")) {
                    Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if :: last_reminder  if" );
                    long days = Utils.getDiff(last_reminder, "dd MMM yyyy hh:mm");
                    Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if :: last_reminder  if days :: " + days );
                    if (days >= 3) {
                        ShowBackupReminder(lasttime);
                    }
                }
                else {
                    Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if :: last_reminder  else ");
                    long days = Utils.getDiff(installtime, "dd MMM yyyy hh:mm");
                    Log.d("======>>", "=======>> doWeTakeDriveBackup::: else first if :: last_reminder  else days ::  " + days);
                    if (days >= backup_after_days) {
                        ShowBackupReminder("");
                    }
                }
            }
        }
    }

    public void ShowBackupReminder(String lasttime) {
        final Dialog alertDialog1 = new Dialog(DashboardActivity.this, R.style.CustomDialog);
        alertDialog1.setContentView(R.layout.backup_reminder);

        TextView last_backup = (TextView) alertDialog1.findViewById(R.id.last_backup);
        Button btnBackupEmail = (Button) alertDialog1.findViewById(R.id.btnBackupEmail);
        Button btnBackupPhone = (Button) alertDialog1.findViewById(R.id.btnBackupPhone);
        Button btnRemindLater = (Button) alertDialog1.findViewById(R.id.btnRemindLater);

        if (!lasttime.equals("")) {
            last_backup.setVisibility(View.VISIBLE);
            last_backup.setText("Last backup: " + lasttime);
        }

        alertDialog1.setCancelable(false);
        alertDialog1.show();

        btnBackupEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Date c = Calendar.getInstance().getTime();
                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
                String formattedDate = df.format(c);


                File folder = getCacheDir();;

                boolean success = true;
                if (!folder.exists())
                    success = folder.mkdirs();
                if (success) {

                    String out = folder + File.separator + formattedDate + ".db";

                    Tools.backup(DashboardActivity.this, out, database);
                }
                alertDialog1.dismiss();
            }
        });
        btnBackupPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performBackup();
                alertDialog1.dismiss();
            }
        });
        btnRemindLater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar c = Calendar.getInstance();
                SimpleDateFormat dateformat = new SimpleDateFormat("dd MMM yyyy hh:mm");
                String datetime = dateformat.format(c.getTime());
                manager.setString("SET_LAST_BACKUP_REMINDER", datetime);

                alertDialog1.dismiss();
            }
        });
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
    ActivityResultLauncher<Intent> createBackupActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Uri backupFileUri = result.getData().getData();
                        Log.d("======>> ", "=========<>>>> BACK UP URI ::: " + backupFileUri);
                        exportDB(backupFileUri);
                        Calendar c = Calendar.getInstance();
                        SimpleDateFormat dateformat = new SimpleDateFormat("dd MMM yyyy hh:mm");
                        String datetime = dateformat.format(c.getTime());
                        database.setSetting("LAST_LOCAL_BACKUP_TIME", datetime);


                        Toast.makeText(DashboardActivity.this, "Backup has been saved!" , Toast.LENGTH_SHORT).show();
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

    private void createFile() {
        showProgressBar(null);
        if (mDriveServiceHelper != null) {

            mDriveServiceHelper.createFile()
                    .addOnSuccessListener(new OnSuccessListener<String>() {
                        @Override
                        public void onSuccess(String s) {
                            Calendar c = Calendar.getInstance();
                            SimpleDateFormat dateformat = new SimpleDateFormat("dd MMM yyyy hh:mm");
                            String datetime = dateformat.format(c.getTime());
                            database.setSetting("LAST_DRIVE_BACKUP_TIME", datetime);
                            Toast.makeText(DashboardActivity.this, "Backup Stored", Toast.LENGTH_SHORT).show();
                            dismissProgressBar();
                        }
                    })
                    .addOnFailureListener(exception -> {
//                        Log.e(TAG, "Couldn't create file.", exception);
                        dismissProgressBar();
                    });
        }
    }

    private void signIn() {
        GoogleSignInClient GoogleSignInClient = buildGoogleSignInClient();
        startActivityForResult(GoogleSignInClient.getSignInIntent(), REQUEST_CODE_SIGN_IN_FOR_TAKE_BACKUP);
    }

    private GoogleSignInClient buildGoogleSignInClient() {
        GoogleSignInOptions signInOptions =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestScopes(new Scope(DriveScopes.DRIVE_APPDATA), new Scope(DriveScopes.DRIVE_FILE))
                        .requestEmail()
                        .build();
        return GoogleSignIn.getClient(this, signInOptions);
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
}