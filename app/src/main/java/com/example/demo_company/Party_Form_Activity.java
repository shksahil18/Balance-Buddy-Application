package com.example.demo_company;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;

import kotlinx.coroutines.selects.SelectUnbiasedKt;

public class Party_Form_Activity extends AppCompatActivity {

    EditText Et_PName,Et_PNumber,Et_PEmail,Et_PAddress,Et_PGovid;

    RadioGroup Rg_Party;

    Button SUBMIT,VIEW;

    RadioButton customer,supplier;
    DataHelper dataHelper ;

    int editPartyID = 0;
    PrefManager manager;

    ImageView back1;
    boolean isCustomer = false;
    TextInputLayout pname;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_party_form);

        dataHelper = new DataHelper(Party_Form_Activity.this);
        manager = new PrefManager(Party_Form_Activity.this);

        if (manager.getInt("COMPANY_ID") <= 0)
        {
            Toast.makeText(this, "Company Id is Not Set", Toast.LENGTH_SHORT).show();
            finish();
        }
        isCustomer = getIntent().getBooleanExtra("isCustomer", false);



        initToobar();
        Et_PName = findViewById(R.id.Et_PName);

        back1 = findViewById(R.id.back1);
        Et_PNumber = findViewById(R.id.Et_PNumber);
        Et_PEmail = findViewById(R.id.Et_PEmail);
        Et_PAddress = findViewById(R.id.Et_PAddress);
        Et_PGovid = findViewById(R.id.Et_PGovid);
        Rg_Party = findViewById(R.id.Rg_Party);
        SUBMIT = findViewById(R.id.SUBMIT);
        VIEW = findViewById(R.id.VIEW);
        customer = findViewById(R.id.customer);
        supplier = findViewById(R.id.supplier);


        pname = findViewById(R.id.pname);
        if(isCustomer)
        {
            customer.setChecked(true);

        }
        else
        {
            supplier.setChecked(true);
        }
        Intent intent = getIntent();
        if (intent.hasExtra("PARTY_ID") && intent.getIntExtra("PARTY_ID", 0) > 0)
        {
//            Log.w("my","krnparty"+intent.getIntExtra("PARTY_ID",0));
            manager.setInt("PARTY_ID", intent.getIntExtra("PARTY_ID",0));
            setData(intent.getIntExtra("PARTY_ID", 0));
        }



        SUBMIT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                PartyModel partyModel = new PartyModel();
                partyModel.setParty_Name(Et_PName.getText().toString());
                partyModel.setParty_Number(Et_PNumber.getText().toString());
                partyModel.setParty_Email(Et_PEmail.getText().toString());
                partyModel.setParty_Address(Et_PAddress.getText().toString());
                partyModel.setParty_Govid(Integer.parseInt(Et_PGovid.getText().toString()));

                partyModel.setCompanyId(manager.getInt("COMPANY_ID"));
                RadioButton radioButton = findViewById(Rg_Party.getCheckedRadioButtonId());
                if (radioButton !=null)
                {
                    partyModel.setParty_Type(radioButton.getText().toString());

                    Log.w("my","Rg_Party:-"+radioButton.getText().toString());
                }

                if(editPartyID >0){

                    Log.w("========>", "SUBMIT BUTTON CLICK:: UPDATE CODE WILL EXECUTE"  +editPartyID);



                    dataHelper.UpdateData(partyModel, editPartyID);

                    finish();

//                    Intent intent = new Intent(Party_Form_Activity.this, Recycler_View_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                }
                else {

                    Log.d("=========", "SUBMIT BUTTON CLICK:: INSERT CODE WILL EXECUTE: " + editPartyID);

                    Log.w("my", "pname :- " + Et_PName.getText());
                    Log.w("my", "pnumber :- " + Et_PNumber.getText());
                    Log.w("my", "pemail :- " + Et_PEmail.getText());
                    Log.w("my", "paddress :- " + Et_PAddress.getText());
                    Log.w("my", "pgovid :- " + Et_PGovid.getText());


//                    dataHelper.InsertData(partyModel);

                   dataHelper.InsertData(partyModel);
//                    if (id > 0 && partyModel.getParty_Id() == 1)
//                    {
//
//                    }


//                    Intent intent = new Intent(Party_Form_Activity.this, Recycler_View_Activity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                    startActivity(intent);
                    finish();
                }


            }
        });

//        VIEW.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(Party_Form_Activity.this, Recycler_View_Activity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                startActivity(intent);
//            }
//        });



        back1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Intent intent = new Intent(Party_Form_Activity.this, Recycler_View_Activity.class);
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
        actionBar.setTitle(isCustomer ? "Customer" : "Supplier");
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

    private void setData(int partyId){
        PartyModel partyModel = dataHelper.getPartyRecordByID(partyId);
        if (partyModel !=null)
        {
            Et_PName.setText("" + partyModel.getParty_Name());
            Et_PNumber.setText("" + partyModel.getParty_Number());
            Et_PEmail.setText("" + partyModel.getParty_Email());
            Et_PAddress.setText(""+ partyModel.getParty_Address());
            Et_PGovid.setText(""+ partyModel.getParty_Govid());

            editPartyID = partyModel.getParty_Id();



            SUBMIT.setText("Update");

        }

    }
}