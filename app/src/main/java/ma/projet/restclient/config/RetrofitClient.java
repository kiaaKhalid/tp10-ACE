package ma.projet.restclient.config;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

/**
 * Client Retrofit singleton pour gérer les communications HTTP avec le serveur.
 * Supporte les formats JSON et XML pour la sérialisation des données.
 * 
 * @author KIAA Khalid
 * @version 2.0
 * @since 2025-12-06
 */
public class RetrofitClient {
    
    /**
     * URL de base de l'API REST
     * Note: 10.0.2.2 est l'adresse localhost pour l'émulateur Android
     */
    private static final String URL_BASE_API = "http://10.0.2.2:8082/";
    
    /**
     * Instance singleton de Retrofit
     */
    private static Retrofit instanceRetrofit = null;
    
    /**
     * Format de données actuellement configuré (JSON ou XML)
     */
    private static String formatActuel = null;

    /**
     * Obtient ou crée une instance de Retrofit configurée pour le format spécifié.
     * Cette méthode implémente le pattern Singleton avec réinitialisation en cas
     * de changement de format.
     * 
     * @param typeConvertisseur Le type de convertisseur à utiliser ("JSON" ou "XML")
     * @return Une instance configurée de Retrofit
     */
    public static Retrofit getClient(String typeConvertisseur) {
        // Vérifie si une nouvelle instance est nécessaire
        if (instanceRetrofit == null || !typeConvertisseur.equals(formatActuel)) {
            formatActuel = typeConvertisseur;
            instanceRetrofit = construireRetrofit(typeConvertisseur);
        }
        return instanceRetrofit;
    }

    /**
     * Construit une nouvelle instance de Retrofit avec le convertisseur approprié.
     * 
     * @param formatDonnees Le format de données à utiliser ("JSON" ou "XML")
     * @return Une nouvelle instance de Retrofit configurée
     */
    private static Retrofit construireRetrofit(String formatDonnees) {
        Retrofit.Builder constructeur = new Retrofit.Builder()
                .baseUrl(URL_BASE_API);

        if ("JSON".equals(formatDonnees)) {
            constructeur.addConverterFactory(GsonConverterFactory.create());
        } else if ("XML".equals(formatDonnees)) {
            constructeur.addConverterFactory(SimpleXmlConverterFactory.createNonStrict());
        }

        return constructeur.build();
    }
}