import { useFetch, useRuntimeConfig } from "nuxt/app";
import type { LoginCredentials } from "~/model/types/LoginCredentials";

export const authService = {
    /**
     * Fonction pour connecter un utilisateur via Keycloak.
     * @param credentials - Les identifiants de connexion (username, password).
     */
    async login(credentials: LoginCredentials) {
        try {
            const config = useRuntimeConfig();

            // Construire les données du corps pour le login
            const body = new URLSearchParams();
            body.append("username", credentials.username);
            body.append("password", credentials.password);
            body.append("grant_type", "password");
            body.append("client_id", `${config.public.clientID}`); // Client ID
            body.append("client_secret", `${config.public.clientSecret}`); // Secret du client

            // Appel de l'API Keycloak pour obtenir le token
            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/realms/${config.public.realm}/protocol/openid-connect/token`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                },
                body: body.toString(),
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value;
        } catch (err) {
            console.error("Login error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour déconnecter un utilisateur via Keycloak.
     * @param refreshToken - Le token d'actualisation de l'utilisateur à déconnecter.
     */
    async logout(refreshToken: string) {
        try {
            const config = useRuntimeConfig();

            // Construire les données du corps pour le logout
            const body = new URLSearchParams();
            body.append("client_id", `${config.public.clientID}`); // Client ID
            body.append("client_secret", `${config.public.clientSecret}`); // Secret du client
            body.append("refresh_token", refreshToken); // Token d'actualisation pour le logout

            // Appel de l'API Keycloak pour déconnecter l'utilisateur
            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/realms/${config.public.realm}/protocol/openid-connect/logout`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                },
                body: body.toString(),
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value;
        } catch (err) {
            console.error("Logout error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir un token d'accès administrateur via Keycloak.
     * @param adminCredentials - Les identifiants de connexion pour l'administrateur (username, password).
     */
    async getAdminAccessToken(refreshToken: string) {
        try {
            const config = useRuntimeConfig();
            const adminClientId = config.public.adminClientID || config.public.clientID;
            const adminClientSecret = config.public.adminClientSecret || config.public.clientSecret;
    
            // Construire les données du corps pour le refresh token
            const body = new URLSearchParams();
            body.append("refresh_token", refreshToken); // Le refresh token est passé en paramètre
            body.append("grant_type", "refresh_token"); // Corriger le type de grant
            body.append("client_id", adminClientId); // Client ID pour le client admin
            body.append("client_secret", adminClientSecret); // Secret du client admin
    
            // Appel de l'API Keycloak pour obtenir un nouveau token d'accès administrateur
            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/realms/${config.public.realm}/protocol/openid-connect/token`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                },
                body: body.toString(),
            });
    
            if (error.value) {
                throw new Error(error.value.message);
            }
    
            return data.value; // Retourner le nouveau token d'accès
        } catch (err) {
            console.error("Error getting admin access token:", err);
            throw err;
        }
    }    
};
