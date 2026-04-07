import { useFetch, useRuntimeConfig } from "nuxt/app";
import type { User } from "~/model/types/User"; // Assurez-vous que ce type est défini

export const userService = {
    /**
     * Fonction pour créer un utilisateur via Keycloak.
     * @param user - Les informations de l'utilisateur à créer.
     */
    async createUser(user: User) {
        try {
            const config = useRuntimeConfig();

            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/admin/realms/${config.public.realm}/users`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`, // Méthode pour obtenir le token d'administrateur
                },
                body: JSON.stringify(user),
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value;
        } catch (err) {
            console.error("Create user error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir les détails d'un utilisateur par ID.
     * @param userId - L'ID de l'utilisateur à récupérer.
     */
    async getUserById(userId: string) {
        try {
            const config = useRuntimeConfig();

            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/admin/realms/${config.public.realm}/users/${userId}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value;
        } catch (err) {
            console.error("Get user error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour mettre à jour un utilisateur via Keycloak.
     * @param userId - L'ID de l'utilisateur à mettre à jour.
     * @param user - Les informations mises à jour de l'utilisateur.
     */
    async updateUser(userId: string, user: User) {
        try {
            const config = useRuntimeConfig();

            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/admin/realms/${config.public.realm}/users/${userId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
                body: JSON.stringify(user),
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value;
        } catch (err) {
            console.error("Update user error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour supprimer un utilisateur via Keycloak.
     * @param userId - L'ID de l'utilisateur à supprimer.
     */
    async deleteUser(userId: string) {
        try {
            const config = useRuntimeConfig();

            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/admin/realms/${config.public.realm}/users/${userId}`, {
                method: "DELETE",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value; // ou simplement true pour confirmer la suppression
        } catch (err) {
            console.error("Delete user error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir la liste des utilisateurs via Keycloak.
     */
    async getUsers() {
        try {
            const config = useRuntimeConfig();

            const { data, error } = await useFetch(`${config.public.apiKeycloakUrl}/admin/realms/${config.public.realm}/users`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`, // Utilisez le token d'administrateur
                },
            });

            if (error.value) {
                throw new Error(error.value.message);
            }

            return data.value; // Liste des utilisateurs
        } catch (err) {
            console.error("Get users error:", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir un token d'accès administrateur (à implémenter).
     */
    async getAdminAccessToken() {
        try {
            const config = useRuntimeConfig();
            const adminClientId = config.public.adminClientID || config.public.clientID;
            const adminClientSecret = config.public.adminClientSecret || config.public.clientSecret;
            const body = new URLSearchParams();
            body.append("client_id", adminClientId);
            body.append("client_secret", adminClientSecret);
            body.append("grant_type", "client_credentials");

            const response = await $fetch(`${config.public.apiKeycloakUrl}/realms/${config.public.realm}/protocol/openid-connect/token`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                },
                body: body.toString(),
            });

            return response.access_token;
        } catch (err) {
            console.error("Error getting admin access token:", err);
            throw err;
        }
    }
};
