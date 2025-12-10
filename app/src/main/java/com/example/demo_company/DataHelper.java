package com.example.demo_company;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.List;

public class DataHelper extends SQLiteOpenHelper {

    public static String dbname = "Company_Registration.db";

    public static String company_table = "Company_Registration_Table";
    public static String party_table = "Party_Form_Table";
    public static String party_transaction_table = "Party_Transaction_Table";
    public static String cashbook_table = "Cashbook_Table";
    public static String setting_table = "Setting_Table";


    public static int database_version = 4;

    public DataHelper(Context context) {
        super(context, dbname, null, database_version);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + company_table + " (" +
                "company_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "company_name TEXT," +
                "company_phone_no TEXT," +
                "company_email TEXT," +
                "company_address TEXT," +
                "is_default TINYINT," +
                "company_img TEXT)";
        db.execSQL(sql);

        String sql1 = "CREATE TABLE " + party_table + "(" +
                "party_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "party_name TEXT," +
                "party_type TEXT," +
                "party_number TEXT," +
                "party_email TEXT," +
                "party_address TEXT," +
                "party_govid INTEGER," +
                "company_id INTEGER,"+
                "isPinned  INTEGER )";
        db.execSQL(sql1);

        String sql2 = "CREATE TABLE " + party_transaction_table + "(" +
                "transaction_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "party_id INTEGER," +
                "amount REAL," +
                "transaction_type TEXT," +
                "transaction_notes TEXT," +
                "bill_number TEXT," +
                "bill_image TEXT," +
                "transaction_date DATE," +
                "company_id INTEGER)";
        db.execSQL(sql2);

        String sql3 = "CREATE TABLE " + cashbook_table + "(" +
                "cashbook_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "amount REAl," +
                "transaction_type TEXT," +
                "transaction_notes TEXT," +
                "bill_number TEXT," +
                "bill_image TEXT," +
                "transaction_date DATE," +
                "company_id INTEGER)";
        db.execSQL(sql3);

        db.execSQL("INSERT INTO " + company_table+ " (company_name, company_phone_no, company_email, " +
                " company_address, is_default, company_img) VALUES ('Khata Buddy', '', '', '', 1, '');");

        db.execSQL("CREATE TABLE " + setting_table + "(" +
                "setting_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "setting_name REAl," +
                "setting_value TEXT)");

        db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('ENABLE_AUTO_BACKUP', 'false');");
        db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('LAST_LOCAL_BACKUP_TIME', 'NONE');");
        db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('MANUAL_BACKUP_DAYS', '7');");
        db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('AUTO_BACKUP_DAYS', '7');");

        Calendar c = Calendar.getInstance();
        SimpleDateFormat dateformat = new SimpleDateFormat("dd MMM yyyy hh:mm");
        String datetime = dateformat.format(c.getTime());
        db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('APP_INSTALL_TIME','"+datetime+"');");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old_version, int new_version) {
        Log.d("=========>> ", "=============onUpgrade ::: old_version :: "+ old_version);
        Log.d("=========>> ", "=============onUpgrade ::: "+ new_version);
        if (old_version < 2)
        {
            db.execSQL("CREATE TABLE " + setting_table + "(" +
                    "setting_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "setting_name REAl," +
                    "setting_value TEXT)");

            db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('ENABLE_AUTO_BACKUP', 'false');");
            db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('LAST_LOCAL_BACKUP_TIME', 'NONE');");
            db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('MANUAL_BACKUP_DAYS', '7');");
            db.execSQL("INSERT INTO " + setting_table+ " (setting_name, setting_value) VALUES ('AUTO_BACKUP_DAYS', '7');");
        }
        if (old_version <= 3)
        {
            db.beginTransaction();
            db.execSQL("ALTER TABLE " + party_table + " ADD COLUMN  isPinned INTEGER default 0");
            db.setTransactionSuccessful();
            db.endTransaction();
        }
    }

    public int insertData(CompanyModel companyModel) {

        int id = 0;
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("company_name", companyModel.getCompany_Name());
        contentValues.put("company_phone_no", companyModel.getCompany_Phone_No());
        contentValues.put("company_email", companyModel.getCompany_Email());
        contentValues.put("company_address", companyModel.getCompany_Address());
        contentValues.put("is_default", companyModel.getIs_default());
        contentValues.put("company_img", companyModel.getCompany_img());

        if (companyModel.getIs_default() == 1) {
            ContentValues cv = new ContentValues();
            cv.put("is_default", 0);
            db.update(company_table, cv, null, null);
        }

        id = (int) db.insert(company_table, null, contentValues);
        db.close();
        return id;
    }
    private int getId(SQLiteDatabase db, String qry) {
        int returnId = 0;
        Cursor cursor = db.rawQuery(qry, null);
        if (cursor.moveToFirst()) {
            returnId = cursor.getInt(0);
        }
        return returnId;
    }

    public int InsertData(PartyModel partyModel) {
        int id = 0;
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("party_name", partyModel.getParty_Name());
        contentValues.put("party_type", partyModel.getParty_Type());
        contentValues.put("party_number", partyModel.getParty_Number());
        contentValues.put("party_email", partyModel.getParty_Email());
        contentValues.put("party_address", partyModel.getParty_Address());
        contentValues.put("party_govid", partyModel.getParty_Govid());
        contentValues.put("company_id", partyModel.getCompanyId());
        contentValues.put("isPinned",partyModel.isPinned);


        id=(int)db.insert(party_table, null, contentValues);
        db.close();
        return id;
    }

    public void InsertPartyTransactionData(PartyTransactionModel partyTransactionModel) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("party_id", partyTransactionModel.getParty_Id());
        contentValues.put("amount", partyTransactionModel.getAmount());
        contentValues.put("transaction_type", partyTransactionModel.getTransaction_Type());
        contentValues.put("transaction_notes", partyTransactionModel.getTransaction_Notes());
        contentValues.put("bill_number", partyTransactionModel.getBill_Number());
        contentValues.put("bill_image", partyTransactionModel.getBill_Image());
        contentValues.put("transaction_date", Utils.convertAppToDBFormat(partyTransactionModel.getTransaction_Date()));
        contentValues.put("company_id", partyTransactionModel.getCompany_Id());

        db.insert(party_transaction_table, null, contentValues);
        db.close();
    }

    public void InsertCashbookData(CashbookModel cashbookModel) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
//        contentValues.put("cashbook_id", cashbookModel.getCashbook_Id());
        contentValues.put("amount", cashbookModel.getAmount());
        contentValues.put("transaction_type", cashbookModel.getTransaction_Type());
        contentValues.put("transaction_notes", cashbookModel.getTransaction_Notes());
        contentValues.put("bill_number", cashbookModel.getBill_Number());
        contentValues.put("bill_image", cashbookModel.getBill_Img());
        contentValues.put("transaction_date", Utils.convertAppToDBFormat(cashbookModel.getTransaction_Date()));
        contentValues.put("company_id", cashbookModel.getCompany_Id());

        db.insert(cashbook_table, null, contentValues);
        db.close();
    }

    public List<PartyModel> ViewCustomerData() {
        List<PartyModel> partyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                " WHERE p.party_type = 'Customer' " +
                " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";
               // " ORDER BY p.isPinned DESC, p.name ASC";

        Cursor cursor = db.rawQuery(sql1, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyModel partyModel = new PartyModel();
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));
            partyModel.setcAmount(cursor.getDouble(9));
            partyModel.setdAmount(cursor.getDouble(8));
            partyModel.setRecordCount(cursor.getInt(10));

            partyModels.add(partyModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return partyModels;
    }

    public List<PartyModel> ViewSearchCustomerData(String searchTerm,String orderBy) {
        List<PartyModel> partyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        String sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                " WHERE p.party_type = 'Customer' " +
                " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";

        if (searchTerm != null && searchTerm.length() > 0)
        {
            sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                    " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                    " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                    " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                    " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                    " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                    " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                    " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                    " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                    " WHERE (p.party_name like '%"+searchTerm+"%' OR p.party_number like '%"+ searchTerm+"%' ) " +
                    " AND  p.party_type = 'Customer' " +
                    " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";

        }

        if (orderBy != null && orderBy.length() > 0)
        {
            sql1 += " ORDER BY " + orderBy;

        }

        Cursor cursor = db.rawQuery(sql1, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyModel partyModel = new PartyModel();
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));
            partyModel.setcAmount(cursor.getDouble(9));
            partyModel.setdAmount(cursor.getDouble(8));
            partyModel.setRecordCount(cursor.getInt(10));

            partyModels.add(partyModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return partyModels;
    }

    public List<PartyModel> ViewSupplierData() {
        List<PartyModel> partyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                " WHERE p.party_type = 'Supplier' " +
                " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";
        Cursor cursor = db.rawQuery(sql1, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyModel partyModel = new PartyModel();
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));
            partyModel.setcAmount(cursor.getDouble(9));
            partyModel.setdAmount(cursor.getDouble(8));
            partyModel.setRecordCount(cursor.getInt(10));

            partyModels.add(partyModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return partyModels;
    }

    public List<PartyModel> ViewSearchSupplierData(String searchTerm,String orderBy) {
        List<PartyModel> partyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                " WHERE p.party_type = 'Supplier' " +
                " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";


        if (searchTerm != null && searchTerm.length() > 0)
        {
            sql1 = "SELECT p.*, d.debitAmount, c.creditAmount, r.rcount FROM " + party_table + " p " +
                    " LEFT JOIN (SELECT COUNT(*) as rcount , party_id, company_id FROM "+party_transaction_table+" GROUP BY party_id) as r" +
                    " ON p.party_id = r.party_id AND p.company_id = r.company_id  " +
                    " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id, company_id " +
                    " FROM  "+party_transaction_table+" WHERE transaction_type = 'Debit' GROUP BY party_id) d " +
                    " ON p.party_id = d.party_id AND p.company_id = d.company_id " +
                    " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id, company_id " +
                    " FROM  "+party_transaction_table+" WHERE transaction_type = 'Credit' GROUP BY party_id) c " +
                    " ON p.party_id = c.party_id AND p.company_id = c.company_id " +
                    " WHERE (p.party_name like '%"+searchTerm+"%' OR p.party_number like '%"+ searchTerm+"%' ) " +
                    " AND  p.party_type = 'Supplier' " +
                    " AND p.company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";
        }

        if (orderBy != null && orderBy.length() > 0)
        {
            sql1 += " ORDER BY " + orderBy;

        }

        Cursor cursor = db.rawQuery(sql1, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyModel partyModel = new PartyModel();
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));
            partyModel.setcAmount(cursor.getDouble(9));
            partyModel.setdAmount(cursor.getDouble(8));
            partyModel.setRecordCount(cursor.getInt(10));

            partyModels.add(partyModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return partyModels;
    }

    public List<PartyModel> getSearchPartyData(String searchText) {
        List<PartyModel> partyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql1 = "SELECT * FROM " + party_table + " " +
                " WHERE party_name LIKE '%"+ searchText+ "%' AND company_id = (SELECT company_id FROM " + company_table + " WHERE is_default = 1) ";

        Cursor cursor = db.rawQuery(sql1, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyModel partyModel = new PartyModel();
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));

            partyModels.add(partyModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return partyModels;
    }

    public List<CompanyModel> viewData() {
        List<CompanyModel> companyModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT c.*, IFNULL(cCount.customer, 0) as customer, " +
                "IFNULL(sCount.supplier, 0) as supplier FROM " + company_table + " as c " +
                " LEFT JOIN (SELECT COUNT(*) as customer, company_id FROM Party_Form_Table " +
                " WHERE party_type = 'Customer' GROUP BY company_id ) as cCount ON c.company_id = cCount.company_id " +
                " LEFT JOIN (SELECT COUNT(*) as supplier, company_id FROM Party_Form_Table " +
                " WHERE party_type = 'Supplier' GROUP BY company_id ) as sCount ON c.company_id = sCount.company_id ";

        Cursor cursor = db.rawQuery(sql, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            CompanyModel companyModel = new CompanyModel();
            companyModel.setCompany_Id(cursor.getInt(0));
            companyModel.setCompany_Name(cursor.getString(1));
            companyModel.setCompany_Phone_No(cursor.getString(2));
            companyModel.setCompany_Email(cursor.getString(3));
            companyModel.setCompany_Address(cursor.getString(4));
            companyModel.setIs_default(cursor.getInt(5));
            companyModel.setCompany_img(cursor.getString(6));
            companyModel.setCustomer_ec(cursor.getInt(7));
            companyModel.setSupplier_ec(cursor.getInt(8));


            companyModels.add(companyModel);
            cursor.moveToNext();
        }

        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return companyModels;
    }

    public List<PartyTransactionModel> viewPartyTransactionData(int partyId, int companyId) {
        List<PartyTransactionModel> partyTransactionModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql2 = "SELECT pt.*, p.party_name FROM " + party_transaction_table + " pt" +
                " LEFT JOIN " + party_table + " p ON pt.party_id = p.party_id " +
                " WHERE pt.party_id = "+partyId+" AND pt.company_id = " + companyId;

//        String sql2 = "SELECT * FROM " + party_transaction_table + " " +
//                " WHERE company_id = (SELECT company_id FROM "+company_table+" WHERE is_default = 1)";

        Cursor cursor = db.rawQuery(sql2, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyTransactionModel partyTransactionModel = new PartyTransactionModel();
            partyTransactionModel.setTransaction_Id(cursor.getInt(0));
            partyTransactionModel.setParty_Id(cursor.getInt(1));
            partyTransactionModel.setAmount(cursor.getDouble(2));
            partyTransactionModel.setTransaction_Type(cursor.getString(3));
            partyTransactionModel.setTransaction_Notes(cursor.getString(4));
            partyTransactionModel.setBill_Number(cursor.getString(5));
            partyTransactionModel.setBill_Image(cursor.getString(6));
            partyTransactionModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(7)));
            partyTransactionModel.setCompany_Id(cursor.getInt(8));
            partyTransactionModel.setParty_name(cursor.getString(9));
//            partyTransactionModel.setTamount(cursor.getDouble(9));


            partyTransactionModels.add(partyTransactionModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return partyTransactionModels;
    }

    public List<PartyTransactionModel> customerTransactionReport(int companyId, String start_date, String end_date) {
        List<PartyTransactionModel> partyTransactionModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql2 = "SELECT pt.*, p.party_name FROM " + party_transaction_table + " pt " +
                " LEFT JOIN " + party_table + " p ON pt.party_id = p.party_id " +
                " WHERE " +
                " pt.party_id in (SELECT party_id FROM "+party_table+" WHERE party_type = 'Customer' AND company_id = "+companyId+" )" +
                " AND  pt.transaction_date >=   '" +  Utils.convertAppToDBFormat(start_date) + "' " +
                " AND pt.transaction_date <= '" +   Utils.convertAppToDBFormat(end_date) + "' " +
                " AND pt.company_id = " + companyId;

        Log.d("==========>>> >QUERY ", "=============>>> "+sql2);
//        String sql2 = "SELECT * FROM " + party_transaction_table + " " +
//                " WHERE company_id = (SELECT company_id FROM "+company_table+" WHERE is_default = 1)";

        Cursor cursor = db.rawQuery(sql2, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyTransactionModel partyTransactionModel = new PartyTransactionModel();
            partyTransactionModel.setTransaction_Id(cursor.getInt(0));
            partyTransactionModel.setParty_Id(cursor.getInt(1));
            partyTransactionModel.setAmount(cursor.getDouble(2));
            partyTransactionModel.setTransaction_Type(cursor.getString(3));
            partyTransactionModel.setTransaction_Notes(cursor.getString(4));
            partyTransactionModel.setBill_Number(cursor.getString(5));
            partyTransactionModel.setBill_Image(cursor.getString(6));
            partyTransactionModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(7)));
            partyTransactionModel.setCompany_Id(cursor.getInt(8));
            partyTransactionModel.setParty_name(cursor.getString(9));
//            partyTransactionModel.setTamount(cursor.getDouble(9));


            partyTransactionModels.add(partyTransactionModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return partyTransactionModels;
    }

    public List<PartyTransactionModel> supplierTransactionReport(int companyId,String start_date, String end_date) {
        List<PartyTransactionModel> partyTransactionModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql2 ="SELECT pt.*, p.party_name FROM " + party_transaction_table + " as pt " +
                "LEFT JOIN "  + party_table + " p ON pt.party_id = p.party_id " +
                " WHERE " +
                " pt.party_id in (SELECT party_id FROM "+party_table+" WHERE party_type = 'Supplier' AND company_id = "+companyId+" )" +
                " AND  pt.transaction_date >=   '" +  Utils.convertAppToDBFormat(start_date) + "' " +
                " AND pt.transaction_date <= '" +   Utils.convertAppToDBFormat(end_date) + "' " +
                " AND pt.company_id = " + companyId;


//        String sql2 = "SELECT * FROM " + party_transaction_table + " " +
//                " WHERE company_id = (SELECT company_id FROM "+company_table+" WHERE is_default = 1)";

        Cursor cursor = db.rawQuery(sql2, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            PartyTransactionModel partyTransactionModel = new PartyTransactionModel();
            partyTransactionModel.setTransaction_Id(cursor.getInt(0));
            partyTransactionModel.setParty_Id(cursor.getInt(1));
            partyTransactionModel.setAmount(cursor.getDouble(2));
            partyTransactionModel.setTransaction_Type(cursor.getString(3));
            partyTransactionModel.setTransaction_Notes(cursor.getString(4));
            partyTransactionModel.setBill_Number(cursor.getString(5));
            partyTransactionModel.setBill_Image(cursor.getString(6));
            partyTransactionModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(7)));
            partyTransactionModel.setCompany_Id(cursor.getInt(8));
            partyTransactionModel.setParty_name(cursor.getString(9));
//            partyTransactionModel.setTamount(cursor.getDouble(9));


            partyTransactionModels.add(partyTransactionModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return partyTransactionModels;
    }


    public List<CashbookModel> viewCashbookData() {
        List<CashbookModel> cashbookModels = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();
        String sql3 = "SELECT * FROM " + cashbook_table + " " +
                " WHERE company_id = (SELECT company_id FROM " + company_table + " WHERE is_Default = 1 ) ";

        Cursor cursor = db.rawQuery(sql3, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            CashbookModel cashbookModel = new CashbookModel();
            cashbookModel.setCashbook_Id(cursor.getInt(0));
            cashbookModel.setAmount(cursor.getDouble(1));
            cashbookModel.setTransaction_Type(cursor.getString(2));
            cashbookModel.setTransaction_Notes(cursor.getString(3));
            cashbookModel.setBill_Number(cursor.getString(4));
            cashbookModel.setBill_Img(cursor.getString(5));
            cashbookModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(6)));
            cashbookModel.setCompany_Id(cursor.getInt(7));
//            cashbookModel.setCashOTAmount(cursor.getInt(8));
//            cashbookModel.setCashITAmount(cursor.getInt(9));

            cashbookModels.add(cashbookModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return cashbookModels;
    }

    public int updateData(CompanyModel companyModel, int company_Id) {
        int result = 0;
        SQLiteDatabase db = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("company_name", companyModel.getCompany_Name());
        contentValues.put("company_phone_no", companyModel.getCompany_Phone_No());
        contentValues.put("company_email", companyModel.getCompany_Email());
        contentValues.put("company_address", companyModel.getCompany_Address());
        contentValues.put("is_default", companyModel.getIs_default());
        if (companyModel.getIs_default() == 1) {
            ContentValues cv = new ContentValues();
            cv.put("is_default", 0);
            db.update(company_table, cv, null, null);
        }
        contentValues.put("company_img", companyModel.getCompany_img());

        result = db.update(company_table, contentValues, "company_id = ?", new String[]{String.valueOf(company_Id)});
        db.close();
        return result;
    }

    public void UpdateData(PartyModel partyModel, int party_Id) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("party_name", partyModel.getParty_Name());
        contentValues.put("party_type", partyModel.getParty_Type());
        contentValues.put("party_number", partyModel.getParty_Number());
        contentValues.put("party_email", partyModel.getParty_Email());
        contentValues.put("party_address", partyModel.getParty_Address());
        contentValues.put("party_govid", partyModel.getParty_Govid());
//        contentValues.put("party_id", partyModel.getParty_Id());

        db.update(party_table, contentValues, "party_id = ?", new String[]{String.valueOf(party_Id)});
        db.close();
    }

    public void UpdatePartyTransactionData(PartyTransactionModel partyTransactionModel, int transaction_Id) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("party_id", partyTransactionModel.getParty_Id());
        contentValues.put("amount", partyTransactionModel.getAmount());
        contentValues.put("transaction_type", partyTransactionModel.getTransaction_Type());
        contentValues.put("transaction_notes", partyTransactionModel.getTransaction_Notes());
        contentValues.put("bill_number", partyTransactionModel.getBill_Number());
        contentValues.put("bill_image", partyTransactionModel.getBill_Image());
        contentValues.put("transaction_date", Utils.convertAppToDBFormat(partyTransactionModel.getTransaction_Date()));
        contentValues.put("company_id", partyTransactionModel.getCompany_Id());

        db.update(party_transaction_table, contentValues, "transaction_id = ?", new String[]{String.valueOf(transaction_Id)});
        db.close();
    }

    public void UpdateCashbookData(CashbookModel cashbookModel, int cashbook_Id) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues contentValues = new ContentValues();
        contentValues.put("amount", cashbookModel.getAmount());
        contentValues.put("transaction_type", cashbookModel.getTransaction_Type());
        contentValues.put("transaction_notes", cashbookModel.getTransaction_Notes());
        contentValues.put("bill_number", cashbookModel.getBill_Number());
        contentValues.put("bill_image", cashbookModel.getBill_Img());
        contentValues.put("transaction_date", Utils.convertAppToDBFormat(cashbookModel.getTransaction_Date()));
        contentValues.put("company_id", cashbookModel.getCompany_Id());

        db.update(cashbook_table, contentValues, "cashbook_id = ?", new String[]{String.valueOf(cashbook_Id)});
        db.close();
    }


    public boolean deleteCompanyDataByID(int companyId) {
        SQLiteDatabase db = getWritableDatabase();

        int recordDeleted = db.delete(company_table, "company_id = ?", new String[]{String.valueOf(companyId)});

        String sql = "SELECT * FROM " + company_table;
        Cursor cursor = db.rawQuery(sql, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {

                ContentValues contentValues = new ContentValues();
                contentValues.put("is_default", 1);
                db.update(company_table, contentValues,
                        "company_id = ?", new String[]{String.valueOf(cursor.getInt(0))});
            }
            else {
                db.execSQL("INSERT INTO " + company_table+ " (company_name, company_phone_no, company_email, " +
                        " company_address, is_default, company_img) VALUES ('Khata Buddy', '', '', '', 1, '');");
            }
        }
        else {
            db.execSQL("INSERT INTO " + company_table+ " (company_name, company_phone_no, company_email, " +
                    " company_address, is_default, company_img) VALUES ('Khata Buddy', '', '', '', 1, '');");
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();




        return recordDeleted > 0;
    }

    public boolean deletePartyDataByID(int partyID) {
        SQLiteDatabase db = getWritableDatabase();

        int recordDeleted = db.delete(party_table, "party_id = ?", new String[]{String.valueOf(partyID)});

        db.close();
        return recordDeleted > 0;
    }

    public boolean deletePartyTransactionDataById(int partytransactionId) {
        SQLiteDatabase db = getWritableDatabase();

        int recordDeleted = db.delete(party_transaction_table, "transaction_id = ?", new String[]{String.valueOf(partytransactionId)});

        db.close();

        return recordDeleted > 0;

    }

    public boolean deleteCashbookDataById(int cashbookId) {
        SQLiteDatabase db = getWritableDatabase();

        int recordDeleted =  db.delete(cashbook_table, "cashbook_id = ?", new String[]{String.valueOf(cashbookId)});

        db.close();
        return recordDeleted > 0;
    }

    public CompanyModel getCompanyRecordByID(int companyId) {
        CompanyModel companyModel = new CompanyModel();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + company_table + " WHERE company_id = ? ";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(companyId)});
        if (cursor.moveToFirst()) {
            companyModel.setCompany_Id(cursor.getInt(0));
            companyModel.setCompany_Name(cursor.getString(1));
            companyModel.setCompany_Phone_No(cursor.getString(2));
            companyModel.setCompany_Email(cursor.getString(3));
            companyModel.setCompany_Address(cursor.getString(4));
            companyModel.setIs_default(cursor.getInt(5));
            companyModel.setCompany_img(cursor.getString(6));

        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return companyModel;
    }

    public CompanyModel getCompanyRecordByDefaultCompany() {
        CompanyModel companyModel = new CompanyModel();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + company_table + " WHERE is_default = 1 ";

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            companyModel.setCompany_Id(cursor.getInt(0));
            companyModel.setCompany_Name(cursor.getString(1));
            companyModel.setCompany_Phone_No(cursor.getString(2));
            companyModel.setCompany_Email(cursor.getString(3));
            companyModel.setCompany_Address(cursor.getString(4));
            companyModel.setIs_default(cursor.getInt(5));
            companyModel.setCompany_img(cursor.getString(6));

        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return companyModel;
    }

    public PartyModel getPartyRecordByID(int partyId) {
        PartyModel partyModel = new PartyModel();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + party_table + " WHERE party_id = ? ";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(partyId)});
        if (cursor.moveToFirst()) {
            partyModel.setParty_Id(cursor.getInt(0));
            partyModel.setParty_Name(cursor.getString(1));
            partyModel.setParty_Type(cursor.getString(2));
            partyModel.setParty_Number(cursor.getString(3));
            partyModel.setParty_Email(cursor.getString(4));
            partyModel.setParty_Address(cursor.getString(5));
            partyModel.setParty_Govid(cursor.getInt(6));

        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return partyModel;

    }

    public PartyTransactionModel getPartyTransactionRecordById(int partytransactionId) {

        PartyTransactionModel partyTransactionModel = new PartyTransactionModel();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + party_transaction_table + " WHERE transaction_id = ? ";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(partytransactionId)});
        if (cursor.moveToFirst()) {
            partyTransactionModel.setTransaction_Id(cursor.getInt(0));
            partyTransactionModel.setParty_Id(cursor.getInt(1));
            partyTransactionModel.setAmount(cursor.getDouble(2));
            partyTransactionModel.setTransaction_Type(cursor.getString(3));
            partyTransactionModel.setTransaction_Notes(cursor.getString(4));
            partyTransactionModel.setBill_Number(cursor.getString(5));
            partyTransactionModel.setBill_Image(cursor.getString(6));
            partyTransactionModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(7)));
            partyTransactionModel.setCompany_Id(cursor.getInt(8));

        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return partyTransactionModel;

    }

    public CashbookModel getCashbookRecordById(int cashbookId) {
        CashbookModel cashbookModel = new CashbookModel();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT * FROM " + cashbook_table + " WHERE cashbook_id = ? ";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(cashbookId)});
        if (cursor.moveToFirst()) {
            cashbookModel.setCashbook_Id(cursor.getInt(0));
            cashbookModel.setAmount(cursor.getDouble(1));
            cashbookModel.setTransaction_Type(cursor.getString(2));
            cashbookModel.setTransaction_Notes(cursor.getString(3));
            cashbookModel.setBill_Number(cursor.getString(4));
            cashbookModel.setBill_Img(cursor.getString(5));
            cashbookModel.setTransaction_Date(Utils.convertDBtoAppFormat(  cursor.getString(6)));
            cashbookModel.setCompany_Id(cursor.getInt(7));
        }
            if (cursor != null) {
                cursor.close();
            }

            db.close();

            return cashbookModel;

    }

    public boolean setCurrentCompanyActive(int companyId) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("is_default", 0);
        db.update(company_table, cv, null, null);

        ContentValues contentValues = new ContentValues();
        contentValues.put("is_default", 1);

        int record = db.update(company_table, contentValues,
                "company_id = ?", new String[]{String.valueOf(companyId)});
        db.close();

        return record > 0;
    }

    public double getTotalAmount(int partyId, int companyId) {
        double totalAmount = 0;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT p.*, d.debitAmount, c.creditAmount FROM " + party_table + " p " +
                " LEFT JOIN (SELECT SUM(amount) as debitAmount, party_id " +
                " FROM  "+party_transaction_table+" " +
                " WHERE party_id = "+partyId+" AND company_id = "+companyId+" " +
                " AND transaction_type = 'Debit') d " +
                " ON p.party_id = d.party_id " +
                " LEFT JOIN (SELECT SUM(amount) as creditAmount, party_id " +
                " FROM  "+party_transaction_table+" " +
                " WHERE party_id = "+partyId+" AND company_id = "+companyId+" " +
                " AND transaction_type = 'Credit') c " +
                " ON p.party_id = c.party_id " +
                " WHERE p.party_id =  "+partyId+" " +
                " AND p.company_id = "+companyId+"";

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            double debitAmout = cursor.getDouble(8);
            double creditAmout = cursor.getDouble(9);

            totalAmount = creditAmout - debitAmout;
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();
        return totalAmount;
    }

    public List<Double> getCashTotalAmount(int companyId) {
        List<Double> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT  c.creditTotal, d.debitTotal FROM Cashbook_Table ct " +
                "LEFT JOIN (SELECT SUM(amount) as creditTotal, company_id FROM Cashbook_Table " +
                "WHERE transaction_type = 'Credit' " +
                "GROUP BY company_id) c ON ct.company_id = c.company_id " +
                "LEFT JOIN (SELECT SUM(amount) as debitTotal, company_id FROM Cashbook_Table " +
                "WHERE transaction_type = 'Debit' " +
                "GROUP BY company_id) d ON ct.company_id = d.company_id " +
                "WHERE ct.company_id = "+companyId+ "" +
                " GROUP BY ct.company_id";

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            double cashInTotal = cursor.getDouble(0);
            double cashOutTotal = cursor.getDouble(1);
            list.add(cashInTotal);
            list.add(cashOutTotal);
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();
        return list;
    }

    public List<Double> getCashbookDataAmount(int companyId, String start_date, String end_date) {
        List<Double> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String sql = "SELECT  c.creditTotal, d.debitTotal FROM Cashbook_Table ct " +
                "LEFT JOIN (SELECT SUM(amount) as creditTotal, company_id FROM Cashbook_Table " +
                "WHERE transaction_type = 'Credit' " +
                " AND transaction_date >=   '" +  Utils.convertAppToDBFormat(start_date) + "' " +
                " AND transaction_date <= '" +   Utils.convertAppToDBFormat(end_date) + "' "+
                "GROUP BY company_id) c ON ct.company_id = c.company_id " +
                "LEFT JOIN (SELECT SUM(amount) as debitTotal, company_id FROM Cashbook_Table " +
                "WHERE transaction_type = 'Debit' " +
                " AND transaction_date >=   '" +  Utils.convertAppToDBFormat(start_date) + "' " +
                " AND transaction_date <= '" +   Utils.convertAppToDBFormat(end_date) + "' "+
                "GROUP BY company_id) d ON ct.company_id = d.company_id " +
                " WHERE ct.company_id = "+companyId+ " " +
                " GROUP BY ct.company_id";

        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            double cashInTotal = cursor.getDouble(0);
            double cashOutTotal = cursor.getDouble(1);
            list.add(cashInTotal);
            list.add(cashOutTotal);
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();
        return list;
    }

    public List<CashbookModel> cashbookTransactionReport(int companyId, String startDate, String endDate) {
        List<CashbookModel> cashbookModels = new ArrayList<>();


        SQLiteDatabase db = getReadableDatabase();
        String sql3 = "SELECT * FROM " + cashbook_table + " " +
                " WHERE company_id = " + companyId+ " " +
                " AND  transaction_date >=   '" +  Utils.convertAppToDBFormat(startDate) + "' " +
                " AND transaction_date <= '" +   Utils.convertAppToDBFormat(endDate) + "' ";

        Cursor cursor = db.rawQuery(sql3, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {

            CashbookModel cashbookModel = new CashbookModel();
            cashbookModel.setCashbook_Id(cursor.getInt(0));
            cashbookModel.setAmount(cursor.getDouble(1));
            cashbookModel.setTransaction_Type(cursor.getString(2));
            cashbookModel.setTransaction_Notes(cursor.getString(3));
            cashbookModel.setBill_Number(cursor.getString(4));
            cashbookModel.setBill_Img(cursor.getString(5));
            cashbookModel.setTransaction_Date(Utils.convertDBtoAppFormat(cursor.getString(6)));
            cashbookModel.setCompany_Id(cursor.getInt(7));
//            cashbookModel.setCashOTAmount(cursor.getInt(8));
//            cashbookModel.setCashITAmount(cursor.getInt(9));

            cashbookModels.add(cashbookModel);
            cursor.moveToNext();
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return cashbookModels;
    }

    public String getPartyNumber(int partyId) {
        String number = null;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT party_number FROM " + party_table + " WHERE party_id = " + partyId;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            number = cursor.getString(0);
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();
        return number;

    }

    public boolean isPartyDeletePossible(int partyId) {
        boolean possible = false;
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + party_transaction_table + " WHERE party_id = " + partyId;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            possible = cursor.getInt(0) == 0;
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return possible;
    }

    public boolean isCompanyDeletePossible(int companyId) {
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + party_table + " WHERE company_id = " + companyId;
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            if (cursor.getInt(0) > 0)
            {
                return false;
            }
        }
        if (cursor != null) {
            cursor.close();
        }

        sql = "SELECT COUNT(*) FROM " + party_transaction_table + " WHERE company_id = " + companyId;
        cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            if (cursor.getInt(0) > 0)
            {
                return false;
            }
        }
        if (cursor != null) {
            cursor.close();
        }

        sql = "SELECT COUNT(*) FROM " + cashbook_table + " WHERE company_id = " + companyId;
        cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            if (cursor.getInt(0) > 0)
            {
                return false;
            }
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();

        return true;
    }

    public void setSetting(String setting_name, String value) {
        SQLiteDatabase db = getWritableDatabase();

        String sql = "SELECT setting_value FROM " + setting_table + " WHERE setting_name = '" + setting_name + "' LIMIT 1";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                ContentValues cv = new ContentValues();
                cv.put("setting_value", value);
                db.update(setting_table, cv, "setting_name = ?", new String[]{setting_name});
            } else {
                ContentValues cv = new ContentValues();
                cv.put("setting_name", setting_name);
                cv.put("setting_value", value);
                db.insert(setting_table, null, cv);
            }

            if (cursor != null) {
                cursor.close();
            }
        }
        else {
            ContentValues cv = new ContentValues();
            cv.put("setting_name", setting_name);
            cv.put("setting_value", value);
            db.insert(setting_table, null, cv);
        }



        db.close();
    }

    public String getSetting(String setting_name) {
        String returnval = "";

        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT setting_value FROM " + setting_table + " WHERE setting_name = '" + setting_name + "' LIMIT 1";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            returnval = cursor.getString(0) ;
        }
        if (cursor != null) {
            cursor.close();
        }

        db.close();

        return  returnval;
    }

    public boolean insertPlan(double income, double expense, double investment, String recommendation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("income", income);
        values.put("expense", expense);
        values.put("investment", investment);
        values.put("recommendation", recommendation);
        long result = db.insert("financial_plan", null, values);
        return result != -1;
    }

}

