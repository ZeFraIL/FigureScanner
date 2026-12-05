package zeev.fraiman.figurescanner;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.LocaleList;

import java.util.Locale;

public class LocaleHelper {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_LANGUAGE = "selected_language";

    public static final String LANG_ENGLISH = "en";
    public static final String LANG_RUSSIAN = "ru";
    public static final String LANG_UKRAINIAN = "uk";
    public static final String LANG_POLISH = "pl";
    public static final String LANG_CZECH = "cs";

    public static Context setLocale(Context context, String language) {
        persistLanguage(context, language);
        return updateResources(context, language);
    }

    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, LANG_ENGLISH);
    }

    public static String getLanguageDisplayName(String langCode) {
        switch (langCode) {
            case LANG_RUSSIAN:
                return "Russian";
            case LANG_UKRAINIAN:
                return "Ukrainian";
            case LANG_POLISH:
                return "Polish";
            case LANG_CZECH:
                return "Czech";
            case LANG_ENGLISH:
            default:
                return "English";
        }
    }

    private static void persistLanguage(Context context, String language) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public static Context updateResources(Context context, String language) {
        Locale locale = new Locale.Builder().setLanguage(language).build();
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());

        configuration.setLocale(locale);
        LocaleList localeList = new LocaleList(locale);
        LocaleList.setDefault(localeList);
        configuration.setLocales(localeList);
        return context.createConfigurationContext(configuration);
    }
}
