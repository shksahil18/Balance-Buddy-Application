package com.example.demo_company;

public class PartyModel {

    int Party_Id;

    String Party_Type;

    String Party_Name;

    String Party_Number;

    String Party_Email;

    String Party_Address;

    int Party_Govid;

    int CompanyId;

    double cAmount;
    double dAmount;
    int recordCount;

    public Boolean getPinned() {
        return isPinned;
    }

    public void setPinned(Boolean pinned) {
        isPinned = pinned;
    }

    Boolean isPinned;

    public int getCompanyId() {
        return CompanyId;
    }

    public void setCompanyId(int companyId) {
        CompanyId = companyId;
    }

    public int getParty_Id() {
        return Party_Id;
    }

    public void setParty_Id(int party_Id) {
        Party_Id = party_Id;
    }

    public String getParty_Type() {
        return Party_Type;
    }

    public void setParty_Type(String party_Type) {
        Party_Type = party_Type;
    }

    public String getParty_Name() {
        return Party_Name;
    }

    public void setParty_Name(String party_Name) {
        Party_Name = party_Name;
    }

    public String getParty_Number() {
        return Party_Number;
    }

    public void setParty_Number(String party_Number) {
        Party_Number = party_Number;
    }

    public String getParty_Email() {
        return Party_Email;
    }

    public void setParty_Email(String party_Email) {
        Party_Email = party_Email;
    }

    public String getParty_Address() {
        return Party_Address;
    }

    public void setParty_Address(String party_Address) {
        Party_Address = party_Address;
    }

    public int getParty_Govid() {
        return Party_Govid;
    }

    public void setParty_Govid(int party_Govid) {
        Party_Govid = party_Govid;
    }


    public int getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(int recordCount) {
        this.recordCount = recordCount;
    }

    public double getcAmount() {
        return cAmount;
    }

    public void setcAmount(double cAmount) {
        this.cAmount = cAmount;
    }

    public double getdAmount() {
        return dAmount;
    }

    public void setdAmount(double dAmount) {
        this.dAmount = dAmount;
    }
}
