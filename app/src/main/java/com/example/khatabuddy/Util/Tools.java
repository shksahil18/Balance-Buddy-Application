package com.example.khatabuddy.Util;

import static com.example.demo_company.DataHelper.dbname;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.example.demo_company.DataHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Tools {

    public static NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public static byte[] getFont(Context context, String fileName)
    {
        try {
            InputStream stream = context.getAssets().open(fileName);

            int size = stream.available();
            byte[] buffer = new byte[size];
            stream.read(buffer);
            stream.close();
            return  buffer;
        } catch (IOException e) {
            // Handle exceptions here
            return  null;
        }

    }

    public static boolean copyFile(InputStream input, OutputStream output) {
        try {
            byte[] buf = new byte[1024];
            int len;
            while ((len = input.read(buf)) > 0) {
                output.write(buf, 0, len);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (input != null)
                    input.close();
                if (output != null)
                    output.close();
            } catch (Exception e) {
            }
        }
        return true;
    }

    public static void backup(Context context, String outFileName, DataHelper database) {

        //database path
        final String inFileName = context.getDatabasePath(dbname).toString();
        try {

            File dbFile = new File(inFileName);

            FileInputStream fis = new FileInputStream(dbFile);
            // Open the empty db as the output stream
            FileOutputStream fs = new FileOutputStream(outFileName);

            // Transfer bytes from the input file to the output file
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                fs.write(buffer, 0, length);
            }

            // Close the streams
            fs.flush();
            fs.close();
            fis.close();
            Calendar c = Calendar.getInstance();
            SimpleDateFormat dateformat = new SimpleDateFormat("dd MMM yyyy hh:mm");
            String datetime = dateformat.format(c.getTime());
            database.setSetting("LAST_LOCAL_BACKUP_TIME", datetime);

            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", new File(outFileName));
            Intent share = new Intent();
            share.setAction(Intent.ACTION_SEND);
            share .setType("vnd.android.cursor.dir/email");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            context.startActivity(share);




        } catch (Exception e) {
            Toast.makeText(context, "Unable to backup database. Retry", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}
