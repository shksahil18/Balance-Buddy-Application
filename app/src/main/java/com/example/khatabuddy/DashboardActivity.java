package com.example.khatabuddy;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.PopupMenu;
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
import com.example.khatabuddy.fragments.CashbookFragment;
import com.example.khatabuddy.fragments.CustomerFragment;
import com.example.khatabuddy.fragments.SupplierFragment;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity  implements NavigationView.OnNavigationItemSelectedListener{

    TabLayout tab_layout;
    ViewPager2 view_pager;
    String[] fragmentsTitles = new String[]{"Customer", "Supplier", "Cashbook"};

    private FirebaseAuth mAuth;
    ViewPagerAdapter viewPagerAdapter;
    DataHelper database;

    TextView SignIn, companyNameHeader;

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

    public FragmentRefreshListener getFragmentRefreshListener() {
        return fragmentRefreshListener;
    }

    public void setFragmentRefreshListener(FragmentRefreshListener fragmentRefreshListener) {
        this.fragmentRefreshListener = fragmentRefreshListener;
    }

    private FragmentRefreshListener fragmentRefreshListener;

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

        }


        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    public interface FragmentRefreshListener{
        void onRefresh();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        database = new DataHelper(this);
        manager = new PrefManager(DashboardActivity.this);

        //demo git testing
        initToolbar();
        mAuth = FirebaseAuth.getInstance();
        tab_layout = findViewById(R.id.tab_layout);
        view_pager = findViewById(R.id.view_pager);

        customerFragment = new CustomerFragment(database);
        supplierFragment = new SupplierFragment(database);
        cashbookFragment = new CashbookFragment(database);

        viewPagerAdapter = new ViewPagerAdapter(this);
        viewPagerAdapter.addFragment(customerFragment);
        viewPagerAdapter.addFragment(supplierFragment);
        viewPagerAdapter.addFragment(cashbookFragment);
        view_pager.setAdapter(viewPagerAdapter);

        new TabLayoutMediator(tab_layout, view_pager,
                new TabLayoutMediator.TabConfigurationStrategy() {
                    @Override public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                        tab.setText(fragmentsTitles[position]);
                    }
                }).attach();

    }

    private void initToolbar()
    {
        toolbar = findViewById(R.id.toolbar);
        initNavigationBar();
        companyRl = findViewById(R.id.companyRl);
        companyName = findViewById(R.id.companyName);

        companyModels = database.viewData();
        for (CompanyModel c : companyModels)
        {
            if (c.getIs_default() == 1)
            {
                companyName.setText("" + c.getCompany_Name());
                companyNameHeader.setText("" + c.getCompany_Name());
            }
        }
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
        RelativeLayout companyEdit = header.findViewById(R.id.companyEdit);
        ImageView userImage = header.findViewById(R.id.userImage);
        TextView userName = header.findViewById(R.id.userName);

        if (manager.getString("USERNAME" , null) != null)
        {
            userName.setText(manager.getString("USERNAME", ""));
        }
        Log.d("=======>>> PROFILE ::", "=================>> " + manager.getString("USERPROFILE" , null));
        if (manager.getString("USERPROFILE" , null) != null)
        {
            Picasso.get().load(manager.getString("USERPROFILE", ""))
                    .error(R.mipmap.ic_launcher_round).into(userImage);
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

            Intent intent = googleSignInClient.getSignInIntent();

            startActivityForResult(intent, 100);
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

    }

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


    private void popupmenu(View v, CompanyModel companyModel, int position) {
        PopupMenu popupMenu = new PopupMenu(this, v);
        popupMenu.getMenuInflater().inflate(R.menu.company_popup_menu, popupMenu.getMenu());
        popupMenu.show();
        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.setActive) {
                    boolean flag = database.setCurrentCompanyActive(companyModel.getCompany_Id());
                    if (flag)
                    {
                        manager.setInt("COMPANY_ID", companyModel.getCompany_Id());
                        manager.setString("COMPANY_NAME", companyModel.getCompany_Name());
                        companyName.setText("" + companyModel.getCompany_Name());
                        companyModels.clear();
                        companyModels.addAll(database.viewData());
                        companyAdapter.notifyDataSetChanged();
                        updateFragment();
                    }

                }
                else if(item.getItemId() == R.id.editCompany){

                    Intent intent = new Intent(DashboardActivity.this,Comapny_Form_Activity.class);
                    intent.putExtra("COMPANY_ID", companyModel.getCompany_Id());
                    startActivity(intent);
                }

                else if(item.getItemId() == R.id.deleteCompany){

                    AlertDialog.Builder builder=new AlertDialog.Builder(DashboardActivity.this);
                    builder.setTitle("Delete Company");
                    builder.setMessage("Are you sure you want to delete this company?");
                    builder.setPositiveButton("yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String imageName = companyModel.getCompany_img();
                            database.deleteCompanyDataByID(companyModel.getCompany_Id());
                            companyAdapter.notifyDataSetChanged();
                            deleteImage(imageName);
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
                return true;
            }
        });
    }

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
    }
}