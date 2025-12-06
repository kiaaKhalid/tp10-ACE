package ma.projet.restclient.entities;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;
import java.util.List;

/**
 * Classe conteneur pour une liste de comptes bancaires.
 * Utilisée pour la désérialisation de réponses XML contenant plusieurs comptes.
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
@Root(name = "List", strict = false)
public class CompteList {
    
    /**
     * Collection de tous les comptes bancaires
     */
    @ElementList(inline = true, entry = "item")
    private List<Compte> listeDesComptes;

    /**
     * Récupère la liste des comptes
     * 
     * @return La collection de comptes bancaires
     */
    public List<Compte> getComptes() {
        return listeDesComptes;
    }

    /**
     * Définit la liste des comptes
     * 
     * @param nouvelleListeComptes La nouvelle collection de comptes à assigner
     */
    public void setComptes(List<Compte> nouvelleListeComptes) {
        this.listeDesComptes = nouvelleListeComptes;
    }
}