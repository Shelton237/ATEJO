export interface Attachment {
    fileName: string;
    contentType: string;
    data?: string;
    size?: number;
}

export interface Profile {
    id: number;
    fullname: string;
    birthPlace?: string;
    profession?: string;
    grade?: string;
    phoneNumber?: string;
    photoBase64?: string;
    type: "Civil" | "Soldat";
    birthDate?: string;
    deathDate?: string;
    deathMessage?: string;
    residenceRegion?: string;
    residenceOrigin?: string;
    residentialDepartment?: string;
    retirementActNumber?: string;
    occupationOrReconversionActivity?: string;
    civilDiploma?: string;
    militaryDiploma?: string;
    campaignOrMilitaryOperation?: string;
    healthStatus?: string;
    gender: "Masculin" | "Feminin";
    matricule?: string;
    username?: string;
    userFullname?: string;
    recordType: "VICTIME_DE_GUERRE" | "ANCIEN_COMBATTANT" | "MORT_EN_OPERATIONS";
    isDeath: boolean;
    isSelected?: boolean;
    rejectionObservation?: string;
    documents?: Attachment[];
}

export class ProfileImplementation implements Profile {
    id: number;
    fullname: string;
    profession?: string;
    grade?: string;
    phoneNumber?: string;
    photoBase64?: string;
    type: "Civil" | "Soldat";
    birthDate?: string;
    deathDate?: string;
    deathMessage?: string;
    residenceRegion?: string;
    residenceOrigin?: string;
    residentialDepartment?: string;
    retirementActNumber?: string;
    occupationOrReconversionActivity?: string;
    civilDiploma?: string;
    militaryDiploma?: string;
    campaignOrMilitaryOperation?: string;
    healthStatus?: string;
    gender: "Masculin" | "Feminin";
    matricule?: string;
    username?: string;
    userFullname?: string;
    recordType: "VICTIME_DE_GUERRE" | "ANCIEN_COMBATTANT" | "MORT_EN_OPERATIONS";
    isDeath: boolean = false;
    isSelected?: boolean;
    rejectionObservation?: string;
    documents?: Attachment[];

    constructor(init: Omit<Profile, 'isDeath'> & { isDeath?: boolean }) {
        const currentUser = JSON.parse(localStorage.getItem("CURRENT_USER") || '{}');
        
        // Assign default values for `username` and `userFullname` if not provided
        this.username = init.username ?? currentUser.username ?? 'User';
        this.userFullname = init.userFullname ?? currentUser.role ?? 'Role';

        Object.assign(this, init);
        this.isDeath = init.isDeath ?? false;
        this.documents = init.documents ?? [];
    }
}

export type WarVictim = Profile;
