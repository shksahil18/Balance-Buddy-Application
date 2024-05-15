package com.example.demo_company;

public class PartyTransactionModel {

    int Transaction_Id;

    int Party_Id;
    double Amount;

    String Transaction_Type;

    String Transaction_Notes;

    String Bill_Number;

    String Bill_Image;

    String Transaction_Date;

    int Company_Id;

    double Tamount;

    String party_name;

    public String getParty_name() {
        return party_name;
    }

    public void setParty_name(String party_name) {
        this.party_name = party_name;
    }

    public int getTransaction_Id() {
        return Transaction_Id;
    }

    public void setTransaction_Id(int transaction_Id) {
        Transaction_Id = transaction_Id;
    }

    public int getParty_Id() {
        return Party_Id;
    }

    public void setParty_Id(int party_Id) {
        Party_Id = party_Id;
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

    public String getBill_Image() {
        return Bill_Image;
    }

    public void setBill_Image(String bill_Image) {
        Bill_Image = bill_Image;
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

    public double getTamount() {
        return Tamount;
    }

    public void setTamount(double tamount) {
        Tamount = tamount;
    }
}
