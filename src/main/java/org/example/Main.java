package app;

import domain.Client;
import domain.Compte;
import repository.*;
import service.*;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Choix du stockage: TXT par défaut
        Repository<Client> clientRepo = txtClientRepo("data/clients.txt");
        Repository<Compte> compteRepo = txtCompteRepo("data/comptes.txt");

        ClientService clientService = new ClientService(clientRepo);
        CompteService compteService = new CompteService(compteRepo);

        Scanner sc = new Scanner(System.in);
        boolean continuer = true;

        while (continuer) {
            System.out.println("\n--- Menu ---");
            System.out.println("1. Créer client");
            System.out.println("2. Lister clients");
            System.out.println("3. Modifier client");
            System.out.println("4. Supprimer client");
            System.out.println("5. Ouvrir compte");
            System.out.println("6. Lister comptes");
            System.out.println("7. Créditer compte");
            System.out.println("8. Débiter compte");
            System.out.println("0. Quitter");
            System.out.print("Choix: ");

            String input = sc.nextLine().trim();

            if (input.equals("1")) {
                System.out.print("Id: "); String id = sc.nextLine();
                System.out.print("Nom: "); String nom = sc.nextLine();
                System.out.print("Téléphone: "); String tel = sc.nextLine();
                System.out.println(clientService.creerClient(id, nom, tel));
            } else if (input.equals("2")) {
                clientService.listerClients().forEach(System.out::println);
            } else if (input.equals("3")) {
                System.out.print("Id: "); String id = sc.nextLine();
                System.out.print("Nouveau nom: "); String nom = sc.nextLine();
                System.out.print("Nouveau tel: "); String tel = sc.nextLine();
                System.out.println(clientService.modifierClient(id, nom, tel));
            } else if (input.equals("4")) {
                System.out.print("Id: "); String id = sc.nextLine();
                System.out.println(clientService.supprimerClient(id) ? "Supprimé" : "Introuvable");
            } else if (input.equals("5")) {
                System.out.print("Id compte: "); String id = sc.nextLine();
                System.out.print("ClientId: "); String cid = sc.nextLine();
                System.out.print("Solde initial: "); double s = Double.parseDouble(sc.nextLine());
                System.out.println(compteService.ouvrirCompte(id, cid, s));
            } else if (input.equals("6")) {
                compteService.listerComptes().forEach(System.out::println);
            } else if (input.equals("7")) {
                System.out.print("Id compte: "); String id = sc.nextLine();
                System.out.print("Montant: "); double m = Double.parseDouble(sc.nextLine());
                System.out.println(compteService.crediter(id, m));
            } else if (input.equals("8")) {
                System.out.print("Id compte: "); String id = sc.nextLine();
                System.out.print("Montant: "); double m = Double.parseDouble(sc.nextLine());
                System.out.println(compteService.debiter(id, m));
            } else if (input.equals("0")) {
                System.out.println("Au revoir !");
                continuer = false;
            } else {
                System.out.println("Choix invalide, réessayez.");
            }
        }
    }

    // --- Wiring TXT ---
    static Repository<Client> txtClientRepo(String path) {
        return new TxtRepository<>(
                path,
                c -> c.getId() + ";" + c.getNom() + ";" + c.getTelephone(),
                line -> {
                    String[] p = line.split(";");
                    return new Client(p[0], p[1], p[2]);
                },
                Client::getId
        );
    }

    static Repository<Compte> txtCompteRepo(String path) {
        return new TxtRepository<>(
                path,
                a -> a.getId() + ";" + a.getClientId() + ";" + a.getSolde(),
                line -> {
                    String[] p = line.split(";");
                    return new Compte(p[0], p[1], Double.parseDouble(p[2]));
                },
                Compte::getId
        );
    }

    // --- Wiring JSON (bonus) ---
    static Repository<Client> gsonClientRepo(String path) {
        Type type = new TypeToken<java.util.List<Client>>() {}.getType();
        return new GsonRepository<>(path, Client::getId, type);
    }

    static Repository<Compte> gsonCompteRepo(String path) {
        Type type = new TypeToken<java.util.List<Compte>>() {}.getType();
        return new GsonRepository<>(path, Compte::getId, type);
    }
}
