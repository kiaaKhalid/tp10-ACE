package ma.projet.restclient.repository;

import ma.projet.restclient.api.CompteService;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;
import ma.projet.restclient.config.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository gérant l'accès aux données des comptes bancaires.
 * Sert d'interface entre la couche de présentation et l'API REST.
 * 
 * Cette classe encapsule toute la logique d'accès aux données distantes
 * et gère les appels réseau via Retrofit.
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
public class CompteRepository {
    
    /**
     * Service Retrofit pour les appels API
     */
    private final CompteService serviceApi;
    
    /**
     * Format de données utilisé (JSON ou XML)
     */
    private final String formatDonnees;

    /**
     * Constructeur initialisant le repository avec le format de données spécifié.
     * 
     * @param typeConvertisseur Le type de convertisseur à utiliser ("JSON" ou "XML")
     */
    public CompteRepository(String typeConvertisseur) {
        this.serviceApi = RetrofitClient.getClient(typeConvertisseur)
                .create(CompteService.class);
        this.formatDonnees = typeConvertisseur;
    }

    /**
     * Récupère tous les comptes bancaires depuis l'API.
     * La méthode adapte automatiquement le format de réponse (JSON ou XML).
     * 
     * @param gestionnairReponse Le callback pour traiter la réponse asynchrone
     */
    public void getAllCompte(Callback<List<Compte>> gestionnairReponse) {
        if (estFormatJson()) {
            recupererComptesJson(gestionnairReponse);
        } else {
            recupererComptesXml(gestionnairReponse);
        }
    }

    /**
     * Récupère un compte spécifique par son identifiant.
     * 
     * @param identifiantRecherche L'ID du compte à récupérer
     * @param gestionnairReponse Le callback pour traiter la réponse
     */
    public void getCompteById(Long identifiantRecherche, Callback<Compte> gestionnairReponse) {
        Call<Compte> appelApi = serviceApi.getCompteById(identifiantRecherche);
        appelApi.enqueue(gestionnairReponse);
    }

    /**
     * Ajoute un nouveau compte dans le système.
     * 
     * @param compteACreer Le compte à ajouter
     * @param gestionnairReponse Le callback pour traiter la réponse
     */
    public void addCompte(Compte compteACreer, Callback<Compte> gestionnairReponse) {
        Call<Compte> appelApi = serviceApi.addCompte(compteACreer);
        appelApi.enqueue(gestionnairReponse);
    }

    /**
     * Met à jour un compte existant.
     * 
     * @param identifiantCible L'ID du compte à modifier
     * @param compteMisAJour Le compte avec les nouvelles données
     * @param gestionnairReponse Le callback pour traiter la réponse
     */
    public void updateCompte(Long identifiantCible, Compte compteMisAJour, 
                           Callback<Compte> gestionnairReponse) {
        Call<Compte> appelApi = serviceApi.updateCompte(identifiantCible, compteMisAJour);
        appelApi.enqueue(gestionnairReponse);
    }

    /**
     * Supprime un compte du système.
     * 
     * @param identifiantSupprimer L'ID du compte à supprimer
     * @param gestionnairReponse Le callback pour traiter la réponse
     */
    public void deleteCompte(Long identifiantSupprimer, Callback<Void> gestionnairReponse) {
        Call<Void> appelApi = serviceApi.deleteCompte(identifiantSupprimer);
        appelApi.enqueue(gestionnairReponse);
    }

    /**
     * Vérifie si le format de données actuel est JSON.
     * 
     * @return true si le format est JSON, false sinon
     */
    private boolean estFormatJson() {
        return "JSON".equals(formatDonnees);
    }

    /**
     * Récupère les comptes au format JSON.
     * 
     * @param gestionnairReponse Le callback pour traiter la liste des comptes
     */
    private void recupererComptesJson(Callback<List<Compte>> gestionnairReponse) {
        Call<List<Compte>> appelApi = serviceApi.getAllCompteJson();
        appelApi.enqueue(gestionnairReponse);
    }

    /**
     * Récupère les comptes au format XML et les transforme en liste.
     * 
     * @param gestionnairReponse Le callback pour traiter la liste des comptes
     */
    private void recupererComptesXml(Callback<List<Compte>> gestionnairReponse) {
        Call<CompteList> appelApi = serviceApi.getAllCompteXml();
        appelApi.enqueue(new Callback<CompteList>() {
            @Override
            public void onResponse(Call<CompteList> call, Response<CompteList> reponse) {
                if (reponse.isSuccessful() && reponse.body() != null) {
                    List<Compte> listeComptes = reponse.body().getComptes();
                    gestionnairReponse.onResponse(null, Response.success(listeComptes));
                }
            }

            @Override
            public void onFailure(Call<CompteList> call, Throwable erreur) {
                gestionnairReponse.onFailure(null, erreur);
            }
        });
    }
}