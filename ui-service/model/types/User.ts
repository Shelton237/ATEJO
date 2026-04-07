export interface User {
    id: number;                           // Identifiant unique de l'utilisateur
    fullname: string;                     // Nom complet de l'utilisateur
    type: 'User' | 'Admin';               // Type d'utilisateur (utilisateur ou admin)
    role: 'Administrateurs' | 'Opérateurs' | 'Consultants'; // Rôle de l'utilisateur
    password: string;                     // Mot de passe de l'utilisateur
    residenceRegion?: string;             // Région de résidence (facultatif)
    
    // Ajouts basés sur l'objet JSON fourni
    firstName: string;                    // Prénom de l'utilisateur
    lastName: string;                     // Nom de famille de l'utilisateur
    username: string;                     // Nom d'utilisateur
    email: string;                        // Adresse email
    emailVerified: boolean;               // Statut de vérification de l'email
    enabled: boolean;                     // Statut de l'utilisateur (activé/désactivé)
    credentials: {                        // Informations d'identification
        type: string;                     // Type de mot de passe
        value: string;                    // Valeur du mot de passe
        temporary: boolean;                // Indique si le mot de passe est temporaire
    }[];
    attributes?: {                       // Attributs personnalisés (facultatif)
        [key: string]: string;            // Clé-valeur pour les attributs personnalisés
    };
}