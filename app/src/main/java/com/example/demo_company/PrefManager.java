package com.example.demo_company;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private static final String PREF_NAME ="com.example.demo_company";

    public PrefManager(Context context) {
        this.pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.editor = this.pref.edit();
    }

    public void setInt(String key, int value)
    {
        this.editor.putInt(key, value);
        this.editor.commit();
    }

    public int getInt(String key)
    {
        return  this.pref.getInt(key, 0);
    }

    public void setString(String key, String value)
    {
        this.editor.putString(key, value);
        this.editor.commit();
    }

    public String getString(String key, String defaultVal)
    {
        return  this.pref.getString(key, defaultVal);

    }

    public void setBoolean(String key, boolean value)
    {
        this.editor.putBoolean(key, value);
        this.editor.commit();
    }

    public boolean getBoolean(String key, boolean defaultVal)
    {
        return  this.pref.getBoolean(key, defaultVal);
    }
}
