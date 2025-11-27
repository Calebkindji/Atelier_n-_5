package domain;

public class Compte extends BaseEntity {
    private String clientId;
    private double solde;

    public Compte(String id, String clientId, double soldeInitial) {
        super();
        this.id = id;
        this.clientId = clientId;
        this.solde = soldeInitial;
    }

    public String getClientId() { return clientId; }
    public double getSolde() { return solde; }

    public void crediter(double montant) {
        if (montant <= 0) throw new IllegalArgumentException("Montant invalide");
        this.solde += montant; touch();
    }

    public void debiter(double montant) {
        if (montant <= 0) throw new IllegalArgumentException("Montant invalide");
        if (montant > solde) throw new IllegalStateException("Solde insuffisant");
        this.solde -= montant; touch();
    }

    @Override
    public String toString() {
        return "Compte{id='" + id + "', clientId='" + clientId + "', solde=" + solde + "}";
    }
}
