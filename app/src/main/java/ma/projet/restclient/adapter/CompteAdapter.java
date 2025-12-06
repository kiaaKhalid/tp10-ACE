package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.restclient.R;
import ma.projet.restclient.entities.Compte;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur RecyclerView pour afficher la liste des comptes bancaires.
 * Gère l'affichage et les interactions utilisateur (modification et suppression).
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {
    
    /**
     * Interface de callback pour la suppression d'un compte
     */
    public interface OnDeleteClickListener {
        /**
         * Appelé lorsqu'un utilisateur clique sur le bouton de suppression
         * 
         * @param compteASupprimer Le compte à supprimer
         */
        void onDeleteClick(Compte compteASupprimer);
    }
    
    /**
     * Interface de callback pour la modification d'un compte
     */
    public interface OnUpdateClickListener {
        /**
         * Appelé lorsqu'un utilisateur clique sur le bouton de modification
         * 
         * @param compteAModifier Le compte à modifier
         */
        void onUpdateClick(Compte compteAModifier);
    }

    /**
     * Liste des comptes bancaires à afficher
     */
    private List<Compte> collectionComptes;
    
    /**
     * Gestionnaire d'événements pour la suppression
     */
    private final OnDeleteClickListener gestionnaireSupression;
    
    /**
     * Gestionnaire d'événements pour la modification
     */
    private final OnUpdateClickListener gestionnaireModification;

    /**
     * Constructeur de l'adaptateur.
     * 
     * @param ecouteurSuppression Listener pour gérer les suppressions
     * @param ecouteurModification Listener pour gérer les modifications
     */
    public CompteAdapter(OnDeleteClickListener ecouteurSuppression, 
                        OnUpdateClickListener ecouteurModification) {
        this.collectionComptes = new ArrayList<>();
        this.gestionnaireSupression = ecouteurSuppression;
        this.gestionnaireModification = ecouteurModification;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup conteneurParent, int typeVue) {
        View vueElement = LayoutInflater.from(conteneurParent.getContext())
                .inflate(R.layout.item_compte, conteneurParent, false);
        return new CompteViewHolder(vueElement);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder detenteurVue, int positionElement) {
        Compte compteCourant = collectionComptes.get(positionElement);
        detenteurVue.lierDonnees(compteCourant);
    }

    @Override
    public int getItemCount() {
        return collectionComptes.size();
    }

    /**
     * Met à jour la liste des comptes affichés.
     * 
     * @param nouvellesDonnees La nouvelle liste de comptes à afficher
     */
    public void updateData(List<Compte> nouvellesDonnees) {
        this.collectionComptes.clear();
        this.collectionComptes.addAll(nouvellesDonnees);
        notifyDataSetChanged();
    }

    /**
     * ViewHolder pour contenir et gérer les vues d'un élément compte.
     * Optimise les performances en réutilisant les vues.
     */
    class CompteViewHolder extends RecyclerView.ViewHolder {
        private final TextView champIdentifiant;
        private final TextView champSolde;
        private final TextView champType;
        private final TextView champDate;
        private final View boutonSupprimer;
        private final View boutonModifier;

        /**
         * Constructeur du ViewHolder.
         * 
         * @param vueElement La vue racine de l'élément
         */
        public CompteViewHolder(@NonNull View vueElement) {
            super(vueElement);
            champIdentifiant = vueElement.findViewById(R.id.tvId);
            champSolde = vueElement.findViewById(R.id.tvSolde);
            champType = vueElement.findViewById(R.id.tvType);
            champDate = vueElement.findViewById(R.id.tvDate);
            boutonSupprimer = vueElement.findViewById(R.id.btnDelete);
            boutonModifier = vueElement.findViewById(R.id.btnEdit);
        }

        /**
         * Lie les données d'un compte aux vues.
         * Configure également les listeners pour les boutons d'action.
         * 
         * @param donneeCompte Le compte dont les données doivent être affichées
         */
        public void lierDonnees(Compte donneeCompte) {
            afficherInformationsCompte(donneeCompte);
            configurerEvenementsClics(donneeCompte);
        }

        /**
         * Affiche les informations du compte dans les vues appropriées.
         * 
         * @param donneeCompte Le compte à afficher
         */
        private void afficherInformationsCompte(Compte donneeCompte) {
            champIdentifiant.setText("ID: " + donneeCompte.getId());
            champSolde.setText(String.format("Solde: %.2f", donneeCompte.getSolde()));
            champType.setText("Type: " + donneeCompte.getType());
            champDate.setText("Date: " + donneeCompte.getDateCreation());
        }

        /**
         * Configure les événements de clic sur les boutons d'action.
         * 
         * @param donneeCompte Le compte associé aux actions
         */
        private void configurerEvenementsClics(Compte donneeCompte) {
            boutonSupprimer.setOnClickListener(vue -> {
                if (gestionnaireSupression != null) {
                    gestionnaireSupression.onDeleteClick(donneeCompte);
                }
            });
            
            boutonModifier.setOnClickListener(vue -> {
                if (gestionnaireModification != null) {
                    gestionnaireModification.onUpdateClick(donneeCompte);
                }
            });
        }
    }
}