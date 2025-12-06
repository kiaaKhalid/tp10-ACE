package ma.projet.restclient;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activité principale de l'application de gestion des comptes bancaires.
 * 
 * Cette activité permet de:
 * - Visualiser la liste des comptes
 * - Ajouter de nouveaux comptes
 * - Modifier des comptes existants
 * - Supprimer des comptes
 * - Basculer entre les formats JSON et XML
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
public class MainActivity extends AppCompatActivity 
        implements CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {
    
    // Constantes
    private static final String FORMAT_JSON = "JSON";
    private static final String FORMAT_XML = "XML";
    private static final String TYPE_COMPTE_COURANT = "COURANT";
    private static final String TYPE_COMPTE_EPARGNE = "EPARGNE";
    private static final String FORMAT_DATE = "yyyy-MM-dd";
    
    // Composants UI
    private RecyclerView listeComptesVue;
    private CompteAdapter adaptateurComptes;
    private RadioGroup groupeFormatSelection;
    private FloatingActionButton boutonAjoutFlottant;
    
    // Variables d'état
    private String formatActuel = FORMAT_JSON;

    /**
     * Méthode appelée lors de la création de l'activité.
     * Initialise l'interface utilisateur et charge les données initiales.
     * 
     * @param etatSauvegarde État précédemment sauvegardé de l'activité
     */
    @Override
    protected void onCreate(Bundle etatSauvegarde) {
        super.onCreate(etatSauvegarde);
        setContentView(R.layout.activity_main);

        initialiserComposantsUI();
        configurerListeComptes();
        configurerSelectionFormat();
        configurerBoutonAjout();
        chargerDonneesInitiales();
    }

    /**
     * Initialise toutes les références aux composants de l'interface utilisateur.
     */
    private void initialiserComposantsUI() {
        listeComptesVue = findViewById(R.id.recyclerView);
        groupeFormatSelection = findViewById(R.id.formatGroup);
        boutonAjoutFlottant = findViewById(R.id.fabAdd);
    }

    /**
     * Configure le RecyclerView pour afficher la liste des comptes.
     * Initialise le LayoutManager et l'adaptateur.
     */
    private void configurerListeComptes() {
        listeComptesVue.setLayoutManager(new LinearLayoutManager(this));
        adaptateurComptes = new CompteAdapter(this, this);
        listeComptesVue.setAdapter(adaptateurComptes);
    }

    /**
     * Configure le sélecteur de format (JSON/XML).
     * Recharge les données lorsque le format change.
     */
    private void configurerSelectionFormat() {
        groupeFormatSelection.setOnCheckedChangeListener((groupe, idSelectionne) -> {
            formatActuel = (idSelectionne == R.id.radioJson) ? FORMAT_JSON : FORMAT_XML;
            actualiserListeComptes(formatActuel);
        });
    }

    /**
     * Configure le bouton d'ajout flottant.
     * Affiche le dialogue de création de compte lors du clic.
     */
    private void configurerBoutonAjout() {
        boutonAjoutFlottant.setOnClickListener(vue -> afficherDialogueCreationCompte());
    }

    /**
     * Charge les données initiales au format JSON.
     */
    private void chargerDonneesInitiales() {
        actualiserListeComptes(FORMAT_JSON);
    }

    /**
     * Actualise la liste des comptes affichés depuis l'API.
     * 
     * @param formatDemande Le format de données à utiliser (JSON ou XML)
     */
    private void actualiserListeComptes(String formatDemande) {
        CompteRepository depotComptes = new CompteRepository(formatDemande);
        
        depotComptes.getAllCompte(new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> appel, Response<List<Compte>> reponse) {
                traiterReponseListeComptes(reponse);
            }

            @Override
            public void onFailure(Call<List<Compte>> appel, Throwable erreur) {
                afficherMessageUtilisateur("Erreur de chargement: " + erreur.getMessage());
            }
        });
    }

    /**
     * Traite la réponse de l'API contenant la liste des comptes.
     * 
     * @param reponseApi La réponse HTTP contenant les comptes
     */
    private void traiterReponseListeComptes(Response<List<Compte>> reponseApi) {
        if (reponseApi.isSuccessful() && reponseApi.body() != null) {
            List<Compte> listeComptes = reponseApi.body();
            runOnUiThread(() -> adaptateurComptes.updateData(listeComptes));
        }
    }

    /**
     * Affiche le dialogue permettant de créer un nouveau compte.
     */
    private void afficherDialogueCreationCompte() {
        AlertDialog.Builder constructeurDialogue = new AlertDialog.Builder(MainActivity.this);
        View vueDialogue = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText champSaisiesolde = vueDialogue.findViewById(R.id.etSolde);
        RadioGroup groupeTypeCompte = vueDialogue.findViewById(R.id.typeGroup);

        constructeurDialogue.setView(vueDialogue)
                .setTitle("Ajouter un compte")
                .setPositiveButton("Ajouter", (dialogue, choix) -> {
                    executerCreationCompte(champSaisiesolde, groupeTypeCompte);
                })
                .setNegativeButton("Annuler", null);

        AlertDialog dialogue = constructeurDialogue.create();
        dialogue.show();
    }

    /**
     * Exécute la création d'un nouveau compte avec les données saisies.
     * 
     * @param champSolde Le champ contenant le solde saisi
     * @param groupeType Le groupe de boutons radio pour le type de compte
     */
    private void executerCreationCompte(EditText champSolde, RadioGroup groupeType) {
        String valeurSolde = champSolde.getText().toString();
        String categorieCompte = determinerTypeCompte(groupeType);
        String dateCreation = obtenirDateActuelleFormatee();
        
        Compte nouveauCompte = new Compte(null, Double.parseDouble(valeurSolde), 
                                         categorieCompte, dateCreation);
        envoyerNouveauCompte(nouveauCompte);
    }

    /**
     * Détermine le type de compte sélectionné dans le groupe de boutons radio.
     * 
     * @param groupeType Le groupe de boutons radio
     * @return Le type de compte (COURANT ou EPARGNE)
     */
    private String determinerTypeCompte(RadioGroup groupeType) {
        return (groupeType.getCheckedRadioButtonId() == R.id.radioCourant) 
                ? TYPE_COMPTE_COURANT : TYPE_COMPTE_EPARGNE;
    }

    /**
     * Obtient la date actuelle formatée selon le pattern défini.
     * 
     * @return La date actuelle au format yyyy-MM-dd
     */
    private String obtenirDateActuelleFormatee() {
        Calendar calendrier = Calendar.getInstance();
        SimpleDateFormat formateurDate = new SimpleDateFormat(FORMAT_DATE, Locale.getDefault());
        return formateurDate.format(calendrier.getTime());
    }

    /**
     * Envoie un nouveau compte à l'API pour création.
     * 
     * @param compteACreer Le compte à créer
     */
    private void envoyerNouveauCompte(Compte compteACreer) {
        CompteRepository depotComptes = new CompteRepository(FORMAT_JSON);
        
        depotComptes.addCompte(compteACreer, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> appel, Response<Compte> reponse) {
                if (reponse.isSuccessful()) {
                    afficherMessageUtilisateur("Compte créé avec succès");
                    actualiserListeComptes(formatActuel);
                }
            }

            @Override
            public void onFailure(Call<Compte> appel, Throwable erreur) {
                afficherMessageUtilisateur("Échec de la création du compte");
            }
        });
    }

    /**
     * Callback appelé lors du clic sur le bouton de modification d'un compte.
     * 
     * @param compteSelectionne Le compte à modifier
     */
    @Override
    public void onUpdateClick(Compte compteSelectionne) {
        afficherDialogueModificationCompte(compteSelectionne);
    }

    /**
     * Affiche le dialogue permettant de modifier un compte existant.
     * 
     * @param compteAModifier Le compte à modifier
     */
    private void afficherDialogueModificationCompte(Compte compteAModifier) {
        AlertDialog.Builder constructeurDialogue = new AlertDialog.Builder(MainActivity.this);
        View vueDialogue = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);

        EditText champSaisieSolde = vueDialogue.findViewById(R.id.etSolde);
        RadioGroup groupeTypeCompte = vueDialogue.findViewById(R.id.typeGroup);
        
        preremplirFormulaireModification(champSaisieSolde, groupeTypeCompte, compteAModifier);

        constructeurDialogue.setView(vueDialogue)
                .setTitle("Modifier un compte")
                .setPositiveButton("Modifier", (dialogue, choix) -> {
                    executerModificationCompte(compteAModifier, champSaisieSolde, groupeTypeCompte);
                })
                .setNegativeButton("Annuler", null);

        AlertDialog dialogue = constructeurDialogue.create();
        dialogue.show();
    }

    /**
     * Prérempli le formulaire de modification avec les données existantes du compte.
     * 
     * @param champSolde Le champ du solde
     * @param groupeType Le groupe de type de compte
     * @param donnees Le compte contenant les données à afficher
     */
    private void preremplirFormulaireModification(EditText champSolde, RadioGroup groupeType, 
                                                 Compte donnees) {
        champSolde.setText(String.valueOf(donnees.getSolde()));
        
        if (TYPE_COMPTE_COURANT.equalsIgnoreCase(donnees.getType())) {
            groupeType.check(R.id.radioCourant);
        } else if (TYPE_COMPTE_EPARGNE.equalsIgnoreCase(donnees.getType())) {
            groupeType.check(R.id.radioEpargne);
        }
    }

    /**
     * Exécute la modification d'un compte avec les nouvelles données saisies.
     * 
     * @param compteOriginal Le compte original à modifier
     * @param champSolde Le champ contenant le nouveau solde
     * @param groupeType Le groupe de type de compte
     */
    private void executerModificationCompte(Compte compteOriginal, EditText champSolde, 
                                          RadioGroup groupeType) {
        String nouveauSolde = champSolde.getText().toString();
        String nouveauType = determinerTypeCompte(groupeType);
        
        compteOriginal.setSolde(Double.parseDouble(nouveauSolde));
        compteOriginal.setType(nouveauType);
        
        envoyerModificationCompte(compteOriginal);
    }

    /**
     * Envoie les modifications d'un compte à l'API.
     * 
     * @param compteModifie Le compte avec les modifications à sauvegarder
     */
    private void envoyerModificationCompte(Compte compteModifie) {
        CompteRepository depotComptes = new CompteRepository(FORMAT_JSON);
        
        depotComptes.updateCompte(compteModifie.getId(), compteModifie, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> appel, Response<Compte> reponse) {
                if (reponse.isSuccessful()) {
                    afficherMessageUtilisateur("Compte modifié avec succès");
                    actualiserListeComptes(formatActuel);
                }
            }

            @Override
            public void onFailure(Call<Compte> appel, Throwable erreur) {
                afficherMessageUtilisateur("Échec de la modification du compte");
            }
        });
    }

    /**
     * Callback appelé lors du clic sur le bouton de suppression d'un compte.
     * 
     * @param compteSelectionne Le compte à supprimer
     */
    @Override
    public void onDeleteClick(Compte compteSelectionne) {
        afficherDialogueConfirmationSuppression(compteSelectionne);
    }

    /**
     * Affiche un dialogue de confirmation avant la suppression d'un compte.
     * 
     * @param compteASupprimer Le compte dont la suppression doit être confirmée
     */
    private void afficherDialogueConfirmationSuppression(Compte compteASupprimer) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation de suppression")
                .setMessage("Êtes-vous certain de vouloir supprimer ce compte ? Cette action est irréversible.")
                .setPositiveButton("Confirmer", (dialogue, choix) -> 
                    executerSuppressionCompte(compteASupprimer))
                .setNegativeButton("Annuler", null)
                .show();
    }

    /**
     * Exécute la suppression d'un compte via l'API.
     * 
     * @param compteASupprimer Le compte à supprimer
     */
    private void executerSuppressionCompte(Compte compteASupprimer) {
        CompteRepository depotComptes = new CompteRepository(FORMAT_JSON);
        
        depotComptes.deleteCompte(compteASupprimer.getId(), new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> appel, Response<Void> reponse) {
                if (reponse.isSuccessful()) {
                    afficherMessageUtilisateur("Compte supprimé avec succès");
                    actualiserListeComptes(formatActuel);
                }
            }

            @Override
            public void onFailure(Call<Void> appel, Throwable erreur) {
                afficherMessageUtilisateur("Échec de la suppression du compte");
            }
        });
    }

    /**
     * Affiche un message Toast à l'utilisateur.
     * Assure l'exécution sur le thread UI principal.
     * 
     * @param messageTexte Le message à afficher
     */
    private void afficherMessageUtilisateur(String messageTexte) {
        runOnUiThread(() -> 
            Toast.makeText(MainActivity.this, messageTexte, Toast.LENGTH_LONG).show()
        );
    }
}