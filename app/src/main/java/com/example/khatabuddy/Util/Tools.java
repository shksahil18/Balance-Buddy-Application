package com.example.khatabuddy.Util;

import android.content.Context;

import java.io.IOException;
import java.io.InputStream;
import java.text.NumberFormat;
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

}
