<script setup lang="ts">
import type { LoginCredentials } from "~/model/types/LoginCredentials";
import { ref } from "vue";

const isPasswordVisible = ref(false);
const errorMessage = ref(""); // Variable réactive pour afficher les messages d'erreur

const togglePasswordVisibility = () => {
  isPasswordVisible.value = !isPasswordVisible.value;
};

const handleSubmit = async (data: LoginCredentials) => {
  errorMessage.value = ""; // Réinitialiser le message d'erreur
  try {
    // Simuler un délai pour imiter le traitement côté serveur
    await new Promise((resolve) => setTimeout(resolve, 1000));

    // Tenter de se connecter via le store d'authentification
    await useAuthStore().login(data);
  } catch (error) {
    // Gérer l'erreur et définir le message d'erreur
    if (error.response && error.response.data) {
      const responseData = error.response.data;
      if (responseData.error && responseData.error_description) {
        errorMessage.value = responseData.error_description; // Affiche une description de l'erreur
      } else {
        errorMessage.value = "Une erreur s'est produite. Veuillez réessayer.";
      }
    } else {
      errorMessage.value = "Une erreur inattendue s'est produite. Veuillez vérifier votre connexion.";
    }
  }
};
</script>

<template>
  <div class="flex min-h-screen">
    <div class="flex-1 hidden lg:flex justify-center items-center hero-bg text-white relative overflow-hidden">
      <div class="text-center select-none">
        <div class="font-black text-[135px] flex items-center justify-between gap-5 leading-none">
          <span>A</span>
          <span>T</span>
          <span>E</span>
          <span>J</span>
          <span>O</span>
        </div>
        <p class="text-xl font-bold mb-5">Application de Tenue A Jour du Fichier National des</p>
        <div class="font-black text-5xl tracking-widest">ACVG</div>
      </div>
    </div>
    <div class="flex-1 flex flex-col">
      <div class="py-8 md:py-10 px-5 md:px-24 flex items-center justify-end">
        <NuxtLink to="/help" class="inline-flex gap-0.5 font-bold underline hover:text-black">
          <IconHelp/>
          <span>Aide</span>
        </NuxtLink>
      </div>

      <div class="flex-1 flex items-center justify-center flex-col w-full max-w-[350px] px-4 mx-auto">
        <div class="mb-5 flex flex-col items-center">
          <img src="~/assets/images/logo.png" alt="Logo ATEJO" class="w-24 md:w-28">
          <h1 class="font-genesize text-5xl font-normal text-black">Connexion</h1>
        </div>
        <FormKit type="form" :actions="false" :config="{validationVisibility:'submit'}" :incomplete-message="false"
                 #default="{state}" @submit="handleSubmit">
          <FormKit type="text" id="username" name="username" label="Nom d'utilisateur"
                   placeholder="Entrer votre nom d'utilisateur" validation="required" prefix-icon="user"
                   :classes="{input:'pl-11'}"></FormKit>
          <FormKit :type="isPasswordVisible ? 'text':'password'" id="password" name="password" label="Mot de passe"
                   placeholder="Entrer votre mot de passe" validation="required" prefix-icon="password"
                   :suffix-icon="isPasswordVisible ? 'eye':'eyeClosed'"
                   @suffix-icon-click="togglePasswordVisibility" :classes="{input:'pl-11 pr-10'}"></FormKit>
          <div class="text-red-500 text-sm mt-2" v-if="errorMessage">
            {{ errorMessage }}
          </div>
          <button class="btn btn-primary btn-block mt-5">
            <span v-if="state.loading" class="loading loading-bars"></span>
            <span>Connexion</span>
          </button>
        </FormKit>
      </div>

      <div class="py-8 md:py-10 text-center px-5 flex items-center justify-center">
        <p>copyright &copy; <span class="text-black/70 font-semibold">
          Ministère de la défense du Cameroun | SED/CAVG</span> by ZTechnologies</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Fond d'accueil: b�timent SED/CACVG (jaune) + anciens combattants (bleu-gris, flout�s) */
.hero-bg::before {
  content: '';
  position: absolute;
  inset: 0;
  z-index: 0;
  /* Image charg�e depuis /public/images/home-hero.jpg */
  background-image:
    linear-gradient(135deg, rgba(255,246,164,0.55), rgba(77,96,121,0.55)),
    url('/images/home-hero.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  /* Duotone + flou l�ger sur les figures */
  filter: grayscale(55%) saturate(85%) blur(2px);
  background-blend-mode: multiply, normal;
}

.hero-bg > * {
  position: relative;
  z-index: 1;
}
</style>


