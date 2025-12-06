package ma.projet.restclient.api;

import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Interface de service Retrofit définissant les endpoints de l'API REST
 * pour la gestion des comptes bancaires.
 * 
 * Cette interface permet d'effectuer les opérations CRUD (Create, Read, Update, Delete)
 * sur les comptes, avec support des formats JSON et XML.
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
public interface CompteService {
    
    /**
     * Récupère tous les comptes bancaires au format JSON.
     * 
     * @return Un appel Retrofit contenant la liste de tous les comptes
     */
    @GET("banque/comptes")
    @Headers("Accept: application/json")
    Call<List<Compte>> getAllCompteJson();

    /**
     * Récupère tous les comptes bancaires au format XML.
     * 
     * @return Un appel Retrofit contenant la liste encapsulée de tous les comptes
     */
    @GET("banque/comptes")
    @Headers("Accept: application/xml")
    Call<CompteList> getAllCompteXml();

    /**
     * Récupère un compte spécifique par son identifiant.
     * 
     * @param identifiantCompte L'identifiant unique du compte à récupérer
     * @return Un appel Retrofit contenant le compte demandé
     */
    @GET("banque/comptes/{id}")
    Call<Compte> getCompteById(@Path("id") Long identifiantCompte);

    /**
     * Crée un nouveau compte bancaire dans le système.
     * 
     * @param nouveauCompte L'objet compte à créer contenant les informations nécessaires
     * @return Un appel Retrofit contenant le compte créé avec son ID généré
     */
    @POST("banque/comptes")
    Call<Compte> addCompte(@Body Compte nouveauCompte);

    /**
     * Met à jour les informations d'un compte existant.
     * 
     * @param identifiantCompte L'identifiant du compte à modifier
     * @param compteMisAJour L'objet compte contenant les nouvelles informations
     * @return Un appel Retrofit contenant le compte mis à jour
     */
    @PUT("banque/comptes/{id}")
    Call<Compte> updateCompte(@Path("id") Long identifiantCompte, @Body Compte compteMisAJour);

    /**
     * Supprime un compte bancaire du système.
     * 
     * @param identifiantCompte L'identifiant du compte à supprimer
     * @return Un appel Retrofit sans corps de réponse
     */
    @DELETE("banque/comptes/{id}")
    Call<Void> deleteCompte(@Path("id") Long identifiantCompte);
}