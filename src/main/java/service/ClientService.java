package service;
import domain.Client;
import repository.Repository;
import java.util.*;

public class ClientService {
    private final Repository<Client> repo;

    public ClientService(Repository<Client> repo) { this.repo = repo; }

    public Client creerClient(String id, String nom, String telephone) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id requis");
        if (nom == null || nom.isBlank()) throw new IllegalArgumentException("Nom requis");
        if (telephone == null || telephone.isBlank()) throw new IllegalArgumentException("Téléphone requis");
        Client c = new Client(id, nom, telephone);
        repo.create(c); repo.save();
        return c;
    }

    public Optional<Client> obtenirClient(String id) { return repo.read(id); }
    public List<Client> listerClients() { return repo.readAll(); }

    public Client modifierClient(String id, String nouveauNom, String nouveauTel) {
        Client c = repo.read(id).orElseThrow(() -> new NoSuchElementException("Client introuvable"));
        if (nouveauNom != null && !nouveauNom.isBlank()) c.setNom(nouveauNom);
        if (nouveauTel != null && !nouveauTel.isBlank()) c.setTelephone(nouveauTel);
        repo.update(c); repo.save();
        return c;
    }

    public boolean supprimerClient(String id) {
        boolean ok = repo.delete(id);
        repo.save();
        return ok;
    }
}
