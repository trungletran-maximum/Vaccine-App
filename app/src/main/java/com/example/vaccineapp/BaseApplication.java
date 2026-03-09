package com.example.vaccineapp;
import android.app.Application;
import android.content.Context;
import com.example.vaccineapp.utils.LocaleHelper;
public class BaseApplication extends Application {
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.setLocale(base));
    }
}
