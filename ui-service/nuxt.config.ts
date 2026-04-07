// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
    compatibilityDate: '2024-04-03',
    modules: ["@pinia/nuxt", '@formkit/nuxt'],
    alias: {'@': '<srcDir/>'},
    css: ['~/assets/scss/main.scss'],
    postcss: {
        plugins: {
            tailwindcss: {},
            autoprefixer: {}
        }
    },
    formkit: {
        autoImport: true,
    },
    runtimeConfig: {
        // Valeurs par défaut orientées dev local
        apiKeycloakUrl: process.env.API_KEYCLOAK_URL || 'http://localhost:8080',
        adminClientId: process.env.ADMIN_CLIENT_ID || process.env.CLIENT_ID || 'atejo',
        adminClientSecret: process.env.ADMIN_CLIENT_SECRET || process.env.CLIENT_SECRET || '',
        public : {
            apiKeycloakUrl : process.env.API_KEYCLOAK_URL || 'http://localhost:8080',
            apiWarVictimsUrl : process.env.API_BACKEND_URL_DEFAULT || 'http://localhost:8084',
            realm : process.env.REALM || 'cacvg',
            clientSecret : process.env.CLIENT_SECRET || '',
            clientID : process.env.CLIENT_ID || 'atejo',
            adminClientID: process.env.ADMIN_CLIENT_ID || process.env.CLIENT_ID || 'atejo',
            adminClientSecret: process.env.ADMIN_CLIENT_SECRET || process.env.CLIENT_SECRET || ''
        }
    },
    nitro: {
      devProxy: {
        '/api': process.env.API_BACKEND_URL,
      },
    },
})
