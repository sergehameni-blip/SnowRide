import controller.GestionnaireController;
import controller.MenuController;
import controller.UsagerController;
import repository.DomaineRepository;
import repository.FileDomaineRepository;
import service.DomaineService;
import service.GestionService;
import service.RechercheService;
import view.ConsoleView;
import view.GestionnaireView;
import view.SnowRideGUI;
import view.UsagerView;

import java.awt.GraphicsEnvironment;
import java.io.OutputStream;
import java.io.PrintStream;

public class Main {

    public static void main(String[] args) {
        boolean forceCli = args.length > 0 && "--cli".equalsIgnoreCase(args[0]);
        boolean hasGui = !forceCli && !GraphicsEnvironment.isHeadless();

        SnowRideGUI gui = null;
        if (hasGui) {
            try {
                gui = new SnowRideGUI();
                gui.setVisible(true);

                // Redirige la sortie standard vers la fois le terminal physique et la fenêtre Swing
                PrintStream guiOut = gui.getPrintStream();
                PrintStream consoleOut = System.out;
                PrintStream combinedOut = new PrintStream(new OutputStream() {
                    @Override
                    public void write(int b) {
                        consoleOut.write(b);
                        guiOut.write(b);
                    }
                    @Override
                    public void write(byte[] b, int off, int len) {
                        consoleOut.write(b, off, len);
                        guiOut.write(b, off, len);
                    }
                }, true);
                System.setOut(combinedOut);
            } catch (Exception e) {
                gui = null; // Rempli console si erreur
            }
        }

        // 1. Couche Persistance (Repository)
        DomaineRepository repository = new FileDomaineRepository();

        // 2. Couche Métier (Services)
        DomaineService domaineService = new DomaineService(repository);
        RechercheService rechercheService = new RechercheService(domaineService);
        GestionService gestionService = new GestionService(domaineService);

        // 3. Couche Présentation (Views)
        ConsoleView consoleView = new ConsoleView(gui);
        UsagerView usagerView = new UsagerView();
        GestionnaireView gestionnaireView = new GestionnaireView();

        // 4. Couche Contrôle (Controllers)
        UsagerController usagerController = new UsagerController(
                domaineService, rechercheService, consoleView, usagerView);

        GestionnaireController gestionnaireController = new GestionnaireController(
                domaineService, rechercheService, gestionService, consoleView, gestionnaireView);

        MenuController menuController = new MenuController(
                domaineService, consoleView, usagerController, gestionnaireController, usagerView);

        // 5. Lancement de l'application
        try {
            menuController.demarrer();
        } finally {
            consoleView.fermer();
        }
    }
}
