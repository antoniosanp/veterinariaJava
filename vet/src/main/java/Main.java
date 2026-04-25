import config.AppConfig;

public class Main
{
    public static void main(String[] args) {
        AppConfig app = AppConfig.getInstance();

        String db = app.getDbUrl();

        System.out.println(db);
    }
}
