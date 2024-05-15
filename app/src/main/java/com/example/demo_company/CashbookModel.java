package com.example.demo_company;

import javax.xml.transform.sax.SAXResult;

public class CashbookModel {

    int Cashbook_Id;

    double Amount;

    String Transaction_Type;

    String Transaction_Notes;

    String Bill_Number;

    String Bill_Img;

    String Transaction_Date;

    int Company_Id;

    double CashITAmount;

    double CashOTAmount;

    public int getCashbook_Id() {
        return Cashbook_Id;
    }

    public void setCashbook_Id(int cashbook_Id) {
        Cashbook_Id = cashbook_Id;
    }

    public double getAmount() {
        return Amount;
    }

    public void setAmount(double amount) {
        Amount = amount;
    }

    public String getTransaction_Type() {
        return Transaction_Type;
    }

    public void setTransaction_Type(String transaction_Type) {
        Transaction_Type = transaction_Type;
    }

    public String getTransaction_Notes() {
        return Transaction_Notes;
    }

    public void setTransaction_Notes(String transaction_Notes) {
        Transaction_Notes = transaction_Notes;
    }

    public String getBill_Number() {
        return Bill_Number;
    }

    public void setBill_Number(String bill_Number) {
        Bill_Number = bill_Number;
    }

    public String getBill_Img() {
        return Bill_Img;
    }

    public void setBill_Img(String bill_Img) {
        Bill_Img = bill_Img;
    }

    public String getTransaction_Date() {
        return Transaction_Date;
    }

    public void setTransaction_Date(String transaction_Date) {
        Transaction_Date = transaction_Date;
    }

    public int getCompany_Id() {
        return Company_Id;
    }

    public void setCompany_Id(int company_Id) {
        Company_Id = company_Id;
    }

    public double getCashITAmount() {
        return CashITAmount;
    }

    public void setCashITAmount(double cashITAmount) {
        CashITAmount = cashITAmount;
    }

    public double getCashOTAmount() {
        return CashOTAmount;
    }

    public void setCashOTAmount(double cashOTAmount) {
        CashOTAmount = cashOTAmount;
    }
}
