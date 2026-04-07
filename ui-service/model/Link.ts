export interface Link {
    path: string;            // Chemin du lien
    label: string;           // Texte affiché pour le lien
    cssClass?: string;       // Classe CSS pour le style du lien
    isExternal?: boolean;    // Indique si le lien est externe (optionnel)
}
  