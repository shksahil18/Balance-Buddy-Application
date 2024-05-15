package com.example.demo_company;

public class CompanyModel {

    int Company_Id;

    String Company_Name;

    String Company_Phone_No;

    String Company_Email;

    String Company_Address;

    int is_default;

    String Company_img;

    int Customer_ec;

    int Supplier_ec;

    String Status;
    public String getCompany_img() {
        return Company_img;
    }

    public void setCompany_img(String company_img) {
        Company_img = company_img;
    }

    public int getIs_default() {
        return is_default;
    }

    public void setIs_default(int is_default) {
        this.is_default = is_default;
    }

    public int getCompany_Id() {
        return Company_Id;
    }

    public void setCompany_Id(int company_Id) {
        Company_Id = company_Id;
    }

    public String getCompany_Name() {
        return Company_Name;
    }

    public void setCompany_Name(String company_Name) {
        Company_Name = company_Name;
    }

    public String getCompany_Phone_No() {
        return Company_Phone_No;
    }

    public void setCompany_Phone_No(String company_Phone_No) {
        Company_Phone_No = company_Phone_No;
    }

    public String getCompany_Email() {
        return Company_Email;
    }

    public void setCompany_Email(String company_Email) {
        Company_Email = company_Email;
    }

    public String getCompany_Address() {
        return Company_Address;
    }

    public void setCompany_Address(String company_Address) {
        Company_Address = company_Address;
    }

    public int getCustomer_ec() {
        return Customer_ec;
    }

    public void setCustomer_ec(int customer_ec) {
        Customer_ec = customer_ec;
    }

    public int getSupplier_ec() {
        return Supplier_ec;
    }

    public void setSupplier_ec(int supplier_ec) {
        Supplier_ec = supplier_ec;
    }

    public String getStatus() {
        return Status;
    }

    public void setStatus(String status) {
        Status = status;
    }
}
