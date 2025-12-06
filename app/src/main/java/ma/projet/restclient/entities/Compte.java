package ma.projet.restclient.entities;

import org.simpleframework.xml.Element;
import org.simpleframework.xml.Root;
import javax.xml.bind.annotation.XmlElement;

/**
 * Entité représentant un compte bancaire dans le système.
 * Cette classe est utilisée pour la sérialisation/désérialisation JSON et XML.
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
@Root(name = "item", strict = false)
public class Compte {
    
    /**
     * Identifiant unique du compte bancaire
     */
    @Element(name = "id")
    private Long identifiant;

    /**
     * Montant disponible sur le compte
     */
    @Element(name = "solde")
    private double montantSolde;

    /**
     * Type de compte (COURANT ou EPARGNE)
     */
    @Element(name = "type")
    private String typeCompte;

    /**
     * Date de création du compte au format yyyy-MM-dd
     */
    @Element(name = "dateCreation")
    private String dateOuverture;

    /**
     * Constructeur par défaut requis pour la sérialisation XML
     */
    public Compte() {}

    /**
     * Constructeur avec paramètres pour créer un nouveau compte
     * 
     * @param identifiantCompte L'identifiant du compte (peut être null pour un nouveau compte)
     * @param montantInitial Le solde initial du compte
     * @param categorieCompte Le type de compte (COURANT ou EPARGNE)
     * @param dateCreation La date de création du compte
     */
    public Compte(Long identifiantCompte, double montantInitial, String categorieCompte, String dateCreation) {
        this.identifiant = identifiantCompte;
        this.montantSolde = montantInitial;
        this.typeCompte = categorieCompte;
        this.dateOuverture = dateCreation;
    }

    /**
     * Obtient l'identifiant du compte
     * 
     * @return L'identifiant unique du compte
     */
    @XmlElement(name = "id")
    public Long getId() { 
        return identifiant; 
    }

    /**
     * Obtient le solde du compte
     * 
     * @return Le montant disponible sur le compte
     */
    @XmlElement(name = "solde")
    public double getSolde() { 
        return montantSolde; 
    }

    /**
     * Obtient le type du compte
     * 
     * @return Le type de compte (COURANT ou EPARGNE)
     */
    @XmlElement(name = "type")
    public String getType() { 
        return typeCompte; 
    }

    /**
     * Obtient la date de création du compte
     * 
     * @return La date d'ouverture du compte
     */
    @XmlElement(name = "dateCreation")
    public String getDateCreation() { 
        return dateOuverture; 
    }

    /**
     * Définit l'identifiant du compte
     * 
     * @param nouvelIdentifiant Le nouvel identifiant à assigner
     */
    public void setId(Long nouvelIdentifiant) {
        this.identifiant = nouvelIdentifiant;
    }

    /**
     * Définit le solde du compte
     * 
     * @param nouveauMontant Le nouveau montant du solde
     */
    public void setSolde(double nouveauMontant) {
        this.montantSolde = nouveauMontant;
    }

    /**
     * Définit le type du compte
     * 
     * @param nouveauType Le nouveau type de compte
     */
    public void setType(String nouveauType) {
        this.typeCompte = nouveauType;
    }

    /**
     * Définit la date de création du compte
     * 
     * @param nouvelleDateCreation La nouvelle date de création
     */
    public void setDateCreation(String nouvelleDateCreation) {
        this.dateOuverture = nouvelleDateCreation;
    }

    /**
     * Représentation textuelle du compte
     * 
     * @return Une chaîne de caractères décrivant le compte
     */
    @Override
    public String toString() {
        return "Compte{" +
                "identifiant=" + identifiant +
                ", montantSolde=" + montantSolde +
                ", typeCompte='" + typeCompte + '\'' +
                ", dateOuverture='" + dateOuverture + '\'' +
                '}';
    }
}