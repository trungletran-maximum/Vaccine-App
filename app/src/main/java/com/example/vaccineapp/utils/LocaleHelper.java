package com.example.vaccineapp.utils;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.preference.PreferenceManager;

import java.util.Locale;

public class LocaleHelper {

    private static final String LANGUAGE_KEY = "app_language";

    /**
     * Áp dụng ngôn ngữ đã lưu trong SharedPreferences.
     * Gọi hàm này TRƯỚC setContentView() trong mỗi Activity.
     */
    public static Context setLocale(Context context) {
        String language = PreferenceManager.getDefaultSharedPreferences(context)
                .getString(LANGUAGE_KEY, "vi"); // Mặc định là tiếng Việt
        return updateResources(context, language);
    }

    /**
     * Thay đổi ngôn ngữ và áp dụng ngay.
     * Sau khi gọi hàm này, bạn nên restart Activity hoặc App.
     */
    public static void changeLanguage(Context context, String languageCode) {
        PreferenceManager.getDefaultSharedPreferences(context)
                .edit()
                .putString(LANGUAGE_KEY, languageCode)
                .apply();

        updateResources(context, languageCode);
    }

    /**
     * Cập nhật cấu hình ngôn ngữ cho Context.
     */
    private static Context updateResources(Context context, String language) {
        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            configuration.setLayoutDirection(locale);
            return context.createConfigurationContext(configuration);
        } else {
            configuration.locale = locale;
            configuration.setLayoutDirection(locale);
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }
}
