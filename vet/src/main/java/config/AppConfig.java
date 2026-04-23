package config;

import java.util.Properties;
import java.io.InputStream;
import  java.io.IOException;

public class AppConfig {

    private static AppConfig instance;
    private final Properties dbProps = new Properties();
    private final Properties appProps = new Properties();

    //------------------------------------------------------

    private void load( String filename, Properties target){
        try(InputStream is = getClass().getClassLoader().getResourceAsStream(filename)){
            if (is == null) throw new RuntimeException("no se encontró " + filename);
            target.load(is);
        }catch (IOException e){
            throw  new RuntimeException("error cargando " + filename, e);
        }
    }
    //----------------------------------------------------------------
    private  AppConfig(){

        load("database.properties", dbProps);
        load("app.properties", appProps);
    }
    //---------------------------------------------------------------

    public static  AppConfig getInstance(){
        if (instance == null){
            synchronized (AppConfig.class){
                if (instance == null) instance= new AppConfig();
            }
        }
        return instance;
    }

    //---------------------------------------------------------------
    // ── DB getters ──
    public String getDbUrl()      { return dbProps.getProperty("db.url"); }
    public String getDbUser()     { return dbProps.getProperty("db.user"); }
    public String getDbPassword() { return dbProps.getProperty("db.password"); }
    public String getDbDriver()   { return dbProps.getProperty("db.driver"); }

    // ── App getters ──
    public String getAppName()    { return appProps.getProperty("app.name"); }
    public String getViewType()   { return appProps.getProperty("view.type", "console"); }
}


