import config.AppConfig;
import controller.MainController;
import view.ConsoleView;
import view.SwingView;
import view.View;

public class Main {

    public static void main(String[] args) {
        AppConfig app = AppConfig.getInstance();

        View view;
        String viewType = app.getViewType().toLowerCase();
        if (viewType.equals("swing")) {
            view = new SwingView();
        } else {
            view = new ConsoleView();
        }

        MainController controller = new MainController(view);
        controller.run();
    }
}
