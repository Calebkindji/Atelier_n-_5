package service;
import domain.Compte;
import repository.Repository;
import java.util.*;

public class CompteService {
    private final Repository<Compte> repo;

    public CompteService(Repository<Compte> repo) { this.repo = repo; }

    public Compte ouvrirCompte(String id, String clientId, double soldeInitial) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Id requis");
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("ClientId requis");
        if (soldeInitial < 0) throw new IllegalArgumentException("Solde initial invalide");
        Compte c = new Compte(id, clientId, soldeInitial);
        repo.create(c); repo.save();
        return c;
    }

    public Optional<Compte> obtenirCompte(String id) { return repo.read(id); }
    public List<Compte> listerComptes() { return repo.readAll(); }

    public Compte crediter(String id, double montant) {
        Compte c = repo.read(id).orElseThrow(() -> new NoSuchElementException("Compte introuvable"));
        c.crediter(montant);
        repo.update(c); repo.save();
        return c;
    }

    public Compte debiter(String id, double montant) {
        Compte c = repo.read(id).orElseThrow(() -> new NoSuchElementException("Compte introuvable"));
        c.debiter(montant);
        repo.update(c); repo.save();
        return c;
    }

    public boolean fermerCompte(String id) {
        boolean ok = repo.delete(id);
        repo.save();
        return ok;
    }
}
