import { useRuntimeConfig } from "nuxt/app";
import type { WarVictim } from "~/model/types/Profile";

export const warVictimsService = {
    /**
     * Fonction pour créer une victime de guerre.
     * @param warVictim - Les informations de la victime à créer.
     */
    async createWarVictim(warVictim: WarVictim) {
        try {
            const config = useRuntimeConfig();
            console.log(JSON.stringify(warVictim));
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
                body: JSON.stringify(warVictim),
            });
    
            if (response.statusCode !== 201) {
                console.warn("Statut inattendu reçu:", response.statusCode, response.message);
                throw new Error(response.message || 'Erreur inattendue lors de la création de la victime de guerre');
            }
    
            return response;
    
        } catch (err) {
            console.error("Erreur attrapée dans le catch:", err);
            throw err;
        }
    },

    /**
   * Fonction pour sauvegarder les profils sélectionnés.
   * @param profileIds - Un tableau contenant les IDs des profils à sauvegarder.
   */
    async saveSelectedProfiles(profileIds: number[]) {
        try {
        const config = useRuntimeConfig();
        const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/save-selected`, {
            method: "POST",
            headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
            },
            body: JSON.stringify({ profileIds }),
        });

        // Vérifiez le statut de la réponse
        if (response?.statusCode !== 200) {
            throw new Error(response.message || "Erreur lors de la sauvegarde des profils sélectionnés.");
        }

        console.log("Profils sélectionnés sauvegardés avec succès:", response);
        return response;
        } catch (err) {
        console.error("Erreur lors de la sauvegarde des profils sélectionnés :", err);
        throw err;
        }
    },

    /**
     * Fonction pour obtenir les détails d'une victime de guerre par ID.
     * @param victimId - L'ID de la victime à récupérer.
     */
    async getWarVictimById(victimId: string) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/${victimId}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });
    
            console.log(response?.data?.warVictim);
            return response?.data?.warVictim;
        } catch (err) {
            console.error("Erreur lors de la récupération de la victime de guerre :", err);
            throw err;
        }
    },

    /**
     * Fonction pour mettre à jour une victime de guerre.
     * @param victimId - L'ID de la victime à mettre à jour.
     * @param warVictim - Les informations mises à jour de la victime.
     */
    async updateWarVictim(victimId: string, warVictim: WarVictim) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/${victimId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
                body: JSON.stringify(warVictim),
            });

            return response;
        } catch (err) {
            console.error("Erreur lors de la mise à jour de la victime de guerre :", err);
            throw err;
        }
    },

    /**
     * Fonction pour supprimer une victime de guerre.
     * @param victimId - L'ID de la victime à supprimer.
     */
    async deleteWarVictim(victimId: number) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/${victimId}`, {
                method: "DELETE",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });
    
            // Vérifiez si le statut de la réponse est 200
            if (response.statusCode !== 200) {
                // Si le statut est différent de 200, lancez une erreur avec le message de réponse
                throw new Error(`Erreur lors de la suppression de la victime de guerre : ${response.message}`);
            }
    
            // Vous pouvez également vérifier le corps de la réponse ici si nécessaire
            // const responseData = await response.json(); // Si vous avez besoin de traiter les données
    
            return true; // Retourne true si la suppression est réussie
        } catch (err) {
            console.error("Erreur lors de la suppression de la victime de guerre :", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir la liste paginée des victimes de guerre.
     * @param page - Le numéro de la page (défaut 0).
     * @param size - La taille de la page (défaut 10).
     */
    async getWarVictims(page = 0, size = 10, record: string = "VICTIME_DE_GUERRE", region?: string) {
        try {
            const config = useRuntimeConfig();
            const params = new URLSearchParams();
            params.append('page', String(page));
            params.append('size', String(size));
            if (record) params.append('record', record);
            if (region && region.trim()) params.append('region', region.trim());

            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/paginated?${params.toString()}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });

            const warVictims = response?.data?.warVictims || [];
            const totalPages = response?.data?.totalPages || 0;
            const totalElements = response?.data?.totalElements || 0;
            const currentPage = response?.data?.currentPage || 0;

            return {
                warVictims,
                totalPages,
                totalElements,
                currentPage,
            };
        } catch (err) {
            console.error("Erreur lors de la récupération de la liste des victimes de guerre :", err);
            throw err;
        }
    },

     /**
     * Fonction pour obtenir la liste paginée des victimes de guerre.
     * @param page - Le numéro de la page (défaut 0).
     * @param size - La taille de la page (défaut 10).
     */
     async getWarVictimsDeath(page = 0, size = 10) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/deceased/paginated?page=${page}&size=${size}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });

            const warVictims = response?.data?.warVictims || [];
            const totalPages = response?.data?.totalPages || 0;
            const totalElements = response?.data?.totalElements || 0;
            const currentPage = response?.data?.currentPage || 0;

            return {
                warVictims,
                totalPages,
                totalElements,
                currentPage,
            };
        } catch (err) {
            console.error("Erreur lors de la récupération de la liste des victimes de guerre :", err);
            throw err;
        }
    },

    /**
     * Fonction pour récupérer les 10 dernières victimes de guerre créées.
     */
    async getLatestWarVictims(recordType: string, username: string) {
        try {
        // Vérifiez que les paramètres requis sont définis
        if (!recordType || !username) {
            throw new Error("Le type d'enregistrement ou le nom d'utilisateur est manquant.");
        }
    
        const config = useRuntimeConfig();
    
        // Construire l'URL
        const apiUrl = `${config.public.apiWarVictimsUrl}/war-victims/latest-victims/${recordType}?username=${username}`;
        console.log(`Appel de l'API : ${apiUrl}`); // Ajout de logs pour le débogage
    
        // Effectuer la requête
        const response = await $fetch(apiUrl, {
            method: "GET",
            headers: {
            "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
            },
        });
    
        // Vérifiez la structure de la réponse
        if (!response || !response.data) {
            throw new Error("Réponse API invalide ou inattendue.");
        }
    
        // Retournez les données des victimes de guerre
        return response.data.warVictims || [];
        } catch (err) {
        console.error("Erreur lors de la récupération des 10 dernières victimes de guerre :", err);
    
        // Ajouter une structure claire pour l'exception levée
        throw new Error(
            err instanceof Error
            ? err.message
            : "Une erreur inconnue s'est produite lors de la récupération des données."
        );
        }
    },
  

    /**
     * Fonction pour récupérer les victimes de guerre par username avec pagination.
     * @param username - Le nom d'utilisateur à rechercher.
     * @param page - Le numéro de la page (par défaut 0).
     * @param size - La taille de la page (par défaut 10).
     */
    async getWarVictimsByUsername(username: string, page = 0, size = 10) {
        try {
            const config = useRuntimeConfig();

            // Construire l'URL avec les paramètres
            const url = `${config.public.apiWarVictimsUrl}/war-victims/by-username-paginated?username=${username}&page=${page}&size=${size}`;

            // Effectuer la requête GET
            const response = await $fetch(url, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
            });

            // Extraire les données importantes
            const warVictims = response?.data?.warVictims || [];
            const totalPages = response?.data?.totalPages || 0;
            const totalElements = response?.data?.totalElements || 0;
            const currentPage = response?.data?.currentPage || 0;

            return {
                warVictims,
                totalPages,
                totalElements,
                currentPage,
            };
        } catch (err) {
            console.error("Erreur lors de la récupération des victimes de guerre par username :", err);
            throw err;
        }
    },

    async findExistingWarVictim(params: { username?: string; fullname?: string; matricule?: string; recordType?: string }) {
        const { username, fullname, matricule, recordType } = params;
        if (!username) return null;
        try {
            const { warVictims } = await this.getWarVictimsByUsername(username, 0, 1000);
            const normalize = (value?: string) => value?.trim().toLowerCase() || '';
            return warVictims.find((victim: any) => {
                if (recordType && victim.recordType !== recordType) return false;
                const sameMatricule = matricule && normalize(victim.matricule) === normalize(matricule);
                const sameFullname = fullname && normalize(victim.fullname) === normalize(fullname);
                return sameMatricule || sameFullname;
            }) || null;
        } catch (err) {
            console.error("Erreur lors de la recherche d'un profil existant :", err);
            return null;
        }
    },

        /**
         * Fonction pour sauvegarder le profil sélectionné.
         * @param profileId - L'ID du profil à sauvegarder.
         */
        async validateProfile(profileId: number) {
            try {
                const config = useRuntimeConfig();
                const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/save-selected`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                    },
                    body: JSON.stringify({ profileId }), // Transmettre directement l'ID au lieu d'un tableau
                });
    
                // Vérifiez le statut de la réponse
                if (response?.statusCode !== 200) {
                    throw new Error(response.message || "Erreur lors de la sauvegarde du profil sélectionné.");
                }
    
                console.log("Profil sélectionné sauvegardé avec succès:", response);
                return response;
            } catch (err) {
                console.error("Erreur lors de la sauvegarde du profil sélectionné :", err);
                throw err;
            }
        },

    /**
     * Fonction pour rejeter un profil de victime de guerre.
     * @param profileId - L'ID du profil à rejeter.
     */
    async rejectProfile(profileId: number, rejectObservation: string) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/${profileId}/reject`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json", // Indiquer que le corps est en JSON
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
                body: JSON.stringify({ observation: rejectObservation }), // Envoi de l'observation dans le body
            });

            // Vérifiez si le statut de la réponse est 200
            if (response.statusCode !== 200) {
                throw new Error(`Erreur lors du rejet du profil de victime de guerre : ${response.message}`);
            }

            console.log("Profil rejeté avec succès :", response);
            return response;
        } catch (err) {
            console.error("Erreur lors du rejet du profil de victime de guerre :", err);
            throw err;
        }
    },

    /**
     * Fonction pour obtenir un token d'accès administrateur.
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
    },

    /**
     * Fonction pour exporter les victimes de guerre au format Excel.
     * @param recordType - Le type d'enregistrement à exporter (par exemple, "VICTIME_DE_GUERRE").
     */
    async exportWarVictimsToExcel(recordType: string) {
        try {
            const config = useRuntimeConfig();
            const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/export/excel?recordType=${recordType}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                },
                // L'ajout de `responseType: 'blob'` peut être nécessaire pour gérer le type de réponse binaire
                responseType: 'blob'
            });

            // Créer un lien pour télécharger le fichier
            const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.style.display = 'none';
            a.href = url;
            a.download = `cacvg_${recordType}.xlsx`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            return true; // Retourne true si l'exportation est réussie
        } catch (err) {
            console.error("Erreur lors de l'exportation des cacvg :", err);
            throw err;
        }
    },

        /**
     * Fonction pour importer des victimes de guerre depuis un fichier Excel en fonction du type d'enregistrement.
     * @param file - Le fichier Excel contenant les données des victimes de guerre.
     * @param recordType - Le type d'enregistrement (par exemple, "VICTIME_DE_GUERRE").
     */
        async importWarVictimsFromExcel(file: File, recordType: string) {
            try {
                const config = useRuntimeConfig();
                const formData = new FormData();
                formData.append("file", file);
                formData.append("recordType", recordType); // Ajout du recordType au formulaire
    
                const response = await $fetch(`${config.public.apiWarVictimsUrl}/war-victims/import/excel`, {
                    method: "POST",
                    headers: {
                        "Authorization": `Bearer ${await this.getAdminAccessToken()}`,
                    },
                    body: formData,
                });
    
                // Gérer la réponse du backend
                if (response?.statusCode !== 200) {
                    throw new Error(response.message || "Erreur lors de l'importation des victimes de guerre.");
                }
    
                return response;
            } catch (err) {
                console.error("Erreur lors de l'importation des victimes de guerre depuis Excel :", err);
                throw err;
            }
        },

        /**
   * Fonction pour obtenir les statistiques des victimes de guerre pour un utilisateur spécifique.
   * @param username - Le nom d'utilisateur.
   * @param startDate - La date de début (optionnelle).
   * @param endDate - La date de fin (optionnelle).
   */
  async getStatisticsByUsername(username: string, startDate?: string, endDate?: string) {
    try {
      const config = useRuntimeConfig();
      const params = new URLSearchParams();

      if (startDate) params.append('startDate', startDate);
      if (endDate) params.append('endDate', endDate);

      const url = `${config.public.apiWarVictimsUrl}/war-victims/statistics/${username}?${params.toString()}`;

      // Appel de l'API backend
      const response = await $fetch(url, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${await this.getAdminAccessToken()}`,
        },
      });

      if (!response || !response.data) {
        throw new Error('Réponse API invalide ou inattendue.');
      }

      return response.data; // Retourner les statistiques
    } catch (err) {
      console.error('Erreur lors de la récupération des statistiques par utilisateur :', err);
      throw err;
    }
  },

  /**
   * Fonction pour obtenir les statistiques globales des victimes de guerre.
   * @param startDate - La date de début (optionnelle).
   * @param endDate - La date de fin (optionnelle).
   */
  async getStatistics(startDate?: string, endDate?: string) {
    try {
      const config = useRuntimeConfig();
      const params = new URLSearchParams();

      if (startDate) params.append('startDate', startDate);
      if (endDate) params.append('endDate', endDate);

      const url = `${config.public.apiWarVictimsUrl}//war-victims/statistics?${params.toString()}`;

      // Appel de l'API backend
      const response = await $fetch(url, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${await this.getAdminAccessToken()}`,
        },
      });

      if (!response || !response.data) {
        throw new Error('Réponse API invalide ou inattendue.');
      }

      return response.data; // Retourner les statistiques
    } catch (err) {
      console.error('Erreur lors de la récupération des statistiques globales :', err);
      throw err;
    }
  },
};
