package domain;

public class Client extends BaseEntity {
    private String nom;
    private String telephone;

    public Client(String id, String nom, String telephone) {
        super();
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; touch(); }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; touch(); }

    @Override
    public String toString() {
        return "Client{id='" + id + "', nom='" + nom + "', tel='" + telephone + "'}";
    }
}
