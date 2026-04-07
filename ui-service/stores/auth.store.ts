import { navigateTo, useCookie } from "nuxt/app";
import { defineStore } from "pinia";
import type { LoginCredentials } from "~/model/types/LoginCredentials";
import { authService } from "~/services/authService";
import { jwtDecode } from "jwt-decode"; // Corrected import

export const useAuthStore = defineStore('auth.store', {
    state() {
        return {
            tokens: null as string | null | undefined,
            currentUser: null as { username: string; password: string; role?: string } | null,
        };
    },

    getters: {
        token(): string | null | undefined {
            return useCookie("TOKEN").value || this.tokens;
        },

        isAuthenticated(): boolean {
            return !!this.token;
        },

        getCurrentUser(): { username: string; password: string; role?: string } | null {
            if (this.currentUser !== null) {
                return this.currentUser;
            }
            const storedUser = localStorage.getItem("CURRENT_USER");
            if (storedUser !== null) {
                this.currentUser = JSON.parse(storedUser) as { username: string; password: string; role?: string };
                return this.currentUser;
            }
            return null;
        },
    },

    actions: {
        async login(credentials: LoginCredentials) {
            try {
                console.log(credentials);
                const response = await authService.login(credentials);
                
                // Store tokens and user data
                this.tokens = response.access_token;
                const decodedToken = this.decodeToken(response.access_token);
                console.log(decodedToken);

                // Role prioritization order
                const rolePriority = ["admin", "operator", "consultant"];
                let role = "consultant"; // Default role if none of the prioritized roles are found

                // Check for roles in priority order
                if (decodedToken && decodedToken.resource_access && decodedToken.resource_access.atejo && decodedToken.resource_access.atejo.roles) {
                    const roles = decodedToken.resource_access.atejo.roles;
                    role = rolePriority.find(r => roles.includes(r)) || "consultant"; // Set role based on priority
                    console.log("Assigned role:", role);
                } else {
                    console.error('La propriété roles est absente ou mal structurée dans le token.');
                }

                credentials = { ...credentials, role };
                this.currentUser = credentials;

                const refreshToken = response.refresh_token;

                // Store the user in localStorage
                localStorage.setItem("CURRENT_USER", JSON.stringify(credentials));

                // Store the access_token in a secure cookie
                useCookie("TOKEN", { secure: true, sameSite: "none" }).value = this.tokens;

                // Store the refresh_token in localStorage
                localStorage.setItem("REFRESH_TOKEN", refreshToken);

                // Redirect the user to the dashboard
                navigateTo("/dashboard");

            } catch (err) {
                console.error("Login error:", err);
                throw err;
            }
        },

        async logout() {
            try {
                // Get the refresh token from localStorage
                const refreshToken = localStorage.getItem("REFRESH_TOKEN");
                
                // Call authService to log out using the refresh token
                await authService.logout(refreshToken);

                // Remove user data
                localStorage.removeItem("CURRENT_USER");
                localStorage.removeItem("REFRESH_TOKEN"); // Remove the refresh token
                this.currentUser = null;
                this.tokens = null;
                useCookie("TOKEN", { secure: true, sameSite: "none" }).value = null; // Remove the access_token cookie

                navigateTo("/auth/login");
            } catch (err) {
                console.error("Logout error:", err);
                throw err;
            }
        },

        decodeToken(token: string) {
            try {
                return jwtDecode(token);
            } catch (error) {
                console.error('Erreur lors du décodage du token:', error);
                return null;
            }
        },
    },
});