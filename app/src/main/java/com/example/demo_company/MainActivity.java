//package com.example.demo_company;
//
//import android.content.Intent;
//import android.net.Uri;
//import android.os.Bundle;
//import android.view.MenuItem;
//import android.view.View;
//import android.view.Menu;
//import android.widget.Button;
//import android.widget.ImageView;
//
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import com.google.android.material.snackbar.Snackbar;
//import com.google.android.material.navigation.NavigationView;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.ActionBar;
//import androidx.appcompat.app.ActionBarDrawerToggle;
//import androidx.appcompat.widget.Toolbar;
//import androidx.core.view.GravityCompat;
//import androidx.navigation.NavController;
//import androidx.navigation.Navigation;
//import androidx.navigation.ui.AppBarConfiguration;
//import androidx.navigation.ui.NavigationUI;
//import androidx.drawerlayout.widget.DrawerLayout;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.example.demo_company.databinding.ActivityMainBinding;
//
//public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
//    Button COMPANY, PARTY, TRANSACTION, CASHBOOK,CUSTOMER,SUPPLIER;
//    DrawerLayout drawer_layout;
//    NavigationView nav_view;
//    FloatingActionButton searchview;
//    PrefManager manager;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_main);
//        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
//        setSupportActionBar(toolbar);
//        drawer_layout = findViewById(R.id.drawer_layout);
//        nav_view = findViewById(R.id.nav_view);
//
//
//        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
//                this, drawer_layout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
//        toggle.setDrawerIndicatorEnabled(true);
//        drawer_layout.addDrawerListener(toggle);
//
//        toggle.syncState();
//        nav_view.setNavigationItemSelectedListener(this);
//
//        manager = new PrefManager(MainActivity.this);
//        COMPANY = findViewById(R.id.COMPANY);
//        searchview = findViewById(R.id.searchview);
//        PARTY = findViewById(R.id.PARTY);
////        TRANSACTION = findViewById(R.id.TRANSACTION);
//        CASHBOOK = findViewById(R.id.CASHBOOK);
//        CUSTOMER = findViewById(R.id.CUSTOMER);
//        SUPPLIER = findViewById(R.id.SUPPLIER);
//
//        COMPANY.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//
//                Intent intent = new Intent(MainActivity.this, Recycler_Activity.class);
//                startActivity(intent);
//
//            }
//        });
////
////        CUSTOMER.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                Intent intent = new Intent(MainActivity.this, Recycler_View_Activity.class);
////                intent.putExtra("isCustomer", true);
////                startActivity(intent);
////            }
////        });
////
////        SUPPLIER.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                Intent intent = new Intent(MainActivity.this, Recycler_View_Activity.class);
////                intent.putExtra("isSupplier", true);
////                startActivity(intent);
////            }
////        });
//
////        TRANSACTION.setOnClickListener(new View.OnClickListener() {
////            @Override
////            public void onClick(View v) {
////                Intent intent = new Intent(MainActivity.this, P_Transaction_Recycler_Activity.class);
////                startActivity(intent);
////            }
////        });
//
//        CASHBOOK.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MainActivity.this, Cashbook_Recycler_Activity.class);
//                startActivity(intent);
//            }
//        });
//        manager.setString("DEMO", "HELLLO");
//        manager.setString("testing", "world");
//        manager.setBoolean("FLAG", true);
//
//        searchview.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(MainActivity.this, SearchActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//
//            }
//        });
//    }
//
//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        // Inflate the menu; this adds items to the action bar if it is present.
//        getMenuInflater().inflate(R.menu.main, menu);
//        return true;
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//
//        if (item.getItemId() == R.id.share) {
//
//            String PACKAGE_NAME = getPackageName();
//            try {
//                Intent i = new Intent("android.intent.action.SEND");
//                i.setType("text/plain");
//                i.putExtra("android.intent.extra.SUBJECT", "Khatabook - Manage Account");
//                i.putExtra("android.intent.extra.TEXT", "\nI have found one amazing Khatabook - Manage Account Application with unique features. Try this " + "https://play.google.com/store/apps/details?id=" + PACKAGE_NAME);
//                startActivity(Intent.createChooser(i, "Share via"));
//            } catch (Exception e) {
//            }
//        } else if (item.getItemId() == R.id.rateus) {
//            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
//
//        } else if (item.getItemId() == R.id.privacypolicy) {
//            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://tryoninfosoft.com/billing_buddy_privacy_policy.html")));
//
//        } else if (item.getItemId() == R.id.contactus) {
//            startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:totryoninfosoft@gmail.com")));
//
//        } else if (item.getItemId() == R.id.call) {
//            Intent callIntent = new Intent(Intent.ACTION_DIAL);
//            callIntent.setData(Uri.parse("tel:" + "73598 28186"));
//            startActivity(callIntent);
//
//
//        }
//
//        return super.onOptionsItemSelected(item);
//    }
//
//    @Override
//    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
//        int id = item.getItemId();
//        if (id == R.id.BackUp) {
//
//            Intent intent = new Intent(MainActivity.this, Recycler_Activity.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//            startActivity(intent);
//
//        } else if (id == R.id.Setting) {
//
////            Intent intent = new Intent(MainActivity.this, Recycler_View_Activity.class);
////            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
////            startActivity(intent);
//
//        }
//
//        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
//        drawer.closeDrawer(GravityCompat.START);
//        return true;
//    }
//}


