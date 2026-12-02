package credentialmanager;

import credentialmanager.controller.ItemController;
import credentialmanager.model.Credential;
import credentialmanager.model.CredentialRepository;
import credentialmanager.model.InMemoryCredentialRepository;
import credentialmanager.view.ItemView;

import javax.swing.SwingUtilities;

/**
 * @author Jordan Parmer, Nathan Samms
 *
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CredentialRepository repo = new InMemoryCredentialRepository();

            seed(repo);

            ItemView view = new ItemView();
            new ItemController(repo, view);
            view.setVisible(true);
        });
    }

    private static void seed(CredentialRepository repo) {
        repo.save(new Credential("https://mail.example.com", "jordan.demo", "Tr0ub4dor&3-demo", "Personal email", 90, true));
        repo.save(new Credential("https://bank.example.net", "jdemo1234", "c0rrect-Horse-bat#7", "Checking account", 60, true));
        repo.save(new Credential("https://shop.example.org", "jordan@example.org", "Pa55w0rd!shop", "", 120, false));
        repo.save(new Credential("https://streaming.example.tv", "family-plan", "Str3am1ng-Fake-99", "Shared with family", 180, false));
        repo.save(new Credential("https://school.example.edu", "jdemo", "Sch00l-Demo-Pw!1", "Course portal", 90, true));
        repo.save(new Credential("https://github.example.dev", "jordan-dev", "gh-Fake-T0ken_2026", "Two-factor enabled", 90, true));
        repo.save(new Credential("https://cloud.example.io", "jordan.demo", "Cl0ud-St0rage!42", "Backups", 365, false));
        repo.save(new Credential("https://forum.example.net", "jd_forum", "F0rum-Demo-Only-7", "", 365, false));
        repo.save(new Credential("https://utility.example.com", "acct-55501", "Ut1lity-Bill-Pay#5", "Electric bill", 120, false));
        repo.save(new Credential("https://travel.example.org", "j.demo", "Tr@vel-Fake-Login-8", "Airline points", 150, false));
    }
}