package com.example.khatabuddy.Report;

import android.content.Context;
import android.content.Intent;

import com.example.demo_company.CashbookModel;
import com.example.demo_company.CompanyModel;
import com.example.demo_company.DataHelper;
import com.example.demo_company.PartyModel;
import com.example.demo_company.PartyTransactionModel;
import com.example.demo_company.PrefManager;
import com.example.khatabuddy.Util.Tools;
import com.example.khatabuddy.Util.Utils;
import com.example.khatabuddy.ViewPdf;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.List;

public class PrintReport {

    private File docsFolder,pdfFile;
    private Context context;

    BaseFont text_font, rupee_font;

    DataHelper database;

    PrefManager manager;
    public PrintReport(Context context, DataHelper database) {
        this.context = context;
        this.database = database;

        manager = new PrefManager(this.context);
        docsFolder = new File(context.getFilesDir() + "/Documents");
        if (!docsFolder.exists()) {
            docsFolder.mkdir();
        }


        try {

            byte[] f1 = Tools.getFont(this.context, "open_sans.ttf");
            byte[] f2 = Tools.getFont(this.context, "arial.ttf");


            text_font = BaseFont.createFont("open_sans.ttf", BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,false, f1, null);
            rupee_font = BaseFont.createFont("arial.ttf", BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED,false, f2, null);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }catch (Exception e) {
            e.printStackTrace();
        }


    }

    public void generateCustomerReport(List<PartyModel> partyModels)
    {
        String pdfname = "customer_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (partyModels!=null && !partyModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Customer Name", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will give", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will get", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (PartyModel p : partyModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getParty_Name(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getcAmount() - p.getdAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(amount > 0 ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(amount > 0 ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(amount > 0 ? "" : "" + Math.abs(amount), new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(amount > 0 ?  new Phrase(" ") : ph);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();
            openFile();


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    public void generateSupplierReport(List<PartyModel> partyModels)
    {
        String pdfname = "supplier_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (partyModels!=null && !partyModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Supplier Name", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will give", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will get", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (PartyModel p : partyModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getParty_Name(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getcAmount() - p.getdAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(amount > 0 ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(amount > 0 ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(amount > 0 ? "" : "" + Math.abs(amount), new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(amount > 0 ?  new Phrase(" ") : ph);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();

            openFile();


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    public void generateCustomerDataReport(List<PartyTransactionModel> partyTransactionModels)
    {
        String pdfname = "CustomerData_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (partyTransactionModels !=null && !partyTransactionModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Bill No", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will give", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will get", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (PartyTransactionModel p : partyTransactionModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getBill_Number(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Credit") ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Credit") ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Debit") ? "" + Math.abs(amount) : "" , new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Debit") ?  ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();

            openFile();

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    public void generateSupplierDataReport(List<PartyTransactionModel> partyTransactionModels)
    {
        String pdfname = "SupplierData_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (partyTransactionModels !=null && !partyTransactionModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Bill No", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will give", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("You will get", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (PartyTransactionModel p : partyTransactionModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getBill_Number(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Credit") ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Credit") ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Debit") ? "" + Math.abs(amount) : "" , new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Debit") ?  ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();
            openFile();

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    public void generateCashbookReport(List<CashbookModel> cashbookModels)
    {
        String pdfname = "cashbook_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (cashbookModels !=null && !cashbookModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Notes", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Cash In", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Cash Out", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (CashbookModel p : cashbookModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getTransaction_Notes(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Credit") ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Credit") ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Debit") ? "" + Math.abs(amount) : "" , new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Debit") ?  ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();

            openFile();


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    public void generateCashbookDataReport(List<CashbookModel> cashbookModels)
    {
        String pdfname = "cashbookData_report.pdf";
        pdfFile = new File(docsFolder.getAbsolutePath(), pdfname);



        CompanyModel companyModel = this.database.getCompanyRecordByID(manager.getInt("COMPANY_ID"));
        try {
            OutputStream output = new FileOutputStream(pdfFile);
            Document document = new Document(PageSize.A4);


            PdfWriter writer = PdfWriter.getInstance(document, output);
            document.open();


            PdfPTable table1 = new PdfPTable(1);
            table1.setWidthPercentage(100);
            table1.setWidths(new float[]{1f});
            table1.getDefaultCell().setBorder(0);
            // new BaseColor(220, 103, 32)

            PdfPCell cell;

            if (companyModel != null) {
                cell = new PdfPCell(new Phrase(companyModel.getCompany_Name(), new Font(text_font, 14, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);

                if (companyModel.getCompany_Address() != null && companyModel.getCompany_Address().trim().length() > 0) {

                    cell = new PdfPCell(new Phrase(companyModel.getCompany_Address(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                    table1.addCell(cell);
                }

                cell = new PdfPCell(new Phrase("Report Date: " + Utils.convertDateToString(Calendar.getInstance().getTime()), new Font(text_font, 12, Font.NORMAL)));
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
//            cell.setPaddingTop(4f);
//            cell.setPaddingBottom(4f);
                table1.addCell(cell);
            }


            cell = new PdfPCell(new Phrase(" ", new Font(text_font, 12, Font.NORMAL)));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setPaddingTop(4f);
            cell.setPaddingBottom(4f);
            table1.addCell(cell);

            if (cashbookModels !=null && !cashbookModels.isEmpty())
            {

                PdfPTable table_data = new PdfPTable(4);
                table_data.setWidthPercentage(100);
                table_data.setWidths(new float[]{0.4f, 1.4f, 1.1f, 1.1f});
                table_data.getDefaultCell().setBorder(0);

                float cell_padding = 6f;
                cell = new PdfPCell(new Phrase("Sr. No.", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Notes", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Cash In", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);

                cell = new PdfPCell(new Phrase("Cash Out", new Font(text_font, 12, Font.BOLD)));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.BOX);
                cell.setPaddingTop(cell_padding);
                cell.setPaddingBottom(cell_padding);
                cell.setBackgroundColor(new BaseColor(188,202,202));
                table_data.addCell(cell);



                int srno = 1;
                for (CashbookModel p : cashbookModels)
                {


                    cell = new PdfPCell(new Phrase("" +srno, new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    cell = new PdfPCell(new Phrase(p.getTransaction_Notes(), new Font(text_font, 12, Font.NORMAL)));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    double amount = p.getAmount();
                    Phrase ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(67,161,70))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Credit") ? "" + amount : "", new Font(text_font, 12, Font.NORMAL,  new BaseColor(67,161,70))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Credit") ? ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);

                    ph = new Phrase();
                    ph.add(new Phrase("₹ ", new Font(rupee_font, 12,  Font.NORMAL,  new BaseColor(244,67,54))));
                    ph.add(new Phrase(p.getTransaction_Type().equals("Debit") ? "" + Math.abs(amount) : "" , new Font(text_font, 12, Font.NORMAL,  new BaseColor(244,67,54))));

                    cell = new PdfPCell(p.getTransaction_Type().equals("Debit") ?  ph : new Phrase(" "));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                    cell.setBorder(Rectangle.BOX);
                    cell.setPaddingTop(8f);
                    cell.setPaddingBottom(8f);
                    table_data.addCell(cell);


                    srno++;

                }


                cell = new PdfPCell(table_data);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setPaddingTop(4f);
                cell.setPaddingBottom(4f);
                table1.addCell(cell);


            }


            document.add(table1);
            document.close();

            openFile();


        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }

    }

    private void openFile()
    {
        Intent  intent = new Intent(context, ViewPdf.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("FILE_URL", pdfFile.getAbsolutePath());
        context.startActivity(intent);
    }
}
