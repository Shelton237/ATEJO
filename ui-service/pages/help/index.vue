<script setup lang="ts">
const handleLogout = async () => {
  await useAuthStore().logout();
}
</script>

<template>
  <div class="min-h-screen lg:h-screen relative transition-all">
    <!-- Header section with logo, title, and navigation -->
    <Header title="AIDE" />

    <!-- Main help content -->
    <div class="min-h-screen pt-[96px] flex">
      <div class="container py-10">
        <!-- Page title and breadcrumbs -->
        <div class="flex flex-col mb-5">
          <h3 class="text-5xl text-black font-genesize">SUPPORT & AIDE</h3>
          <div class="flex italic text-sm">
            <NuxtLink to="/dashboard" class="bg-black text-white px-4 py-0.5">Accueil</NuxtLink>
            <NuxtLink to="/help" class="px-4 bg-gray-default py-0.5">AIDE</NuxtLink>
          </div>
        </div>

        <!-- Help content sections for different user roles and modules -->
        <div class="flex gap-10 mb-10">
          <!-- Administrator Help Section -->
          <div class="flex-1">
            <h4 class="text-3xl font-bold mb-4">Administrateurs</h4>
            <p>
              En tant qu'administrateur, vous avez accès aux fonctionnalités de gestion des utilisateurs, de contrôle d'accès, 
              et de modification des données sensibles. Consultez cette section pour des instructions détaillées sur 
              l'ajout, la modification et la suppression des comptes d'utilisateurs, ainsi que pour la configuration 
              des autorisations d'accès.
            </p>
          </div>

          <!-- Operator Help Section -->
          <div class="flex-1">
            <h4 class="text-3xl font-bold mb-4">Opérateurs</h4>
            <p>
              En tant qu'opérateur, vous êtes chargé de la saisie et de la mise à jour des informations des anciens combattants, 
              des victimes de guerre et des morts en opérations. Consultez cette section pour des étapes sur la gestion des 
              enregistrements et la mise à jour des informations dans chaque module.
            </p>
          </div>
        </div>

        <div class="flex gap-10 mb-10">
          <!-- Consultant Help Section -->
          <div class="flex-1">
            <h4 class="text-3xl font-bold mb-4">Consultants</h4>
            <p>
              En tant que consultant, vous pouvez consulter les données pour des analyses et générer des rapports. 
              Retrouvez ici des guides sur les outils de recherche avancée, de filtrage des informations et de génération de rapports 
              statistiques.
            </p>
          </div>

          <!-- General FAQ Section -->
          <div class="flex-1">
            <h4 class="text-3xl font-bold mb-4">Questions Fréquemment Posées</h4>
            <p>
              Consultez cette section pour obtenir des réponses aux questions courantes concernant l'utilisation de l'application, 
              l'accès aux différentes fonctionnalités et la résolution des problèmes fréquents.
            </p>
          </div>
        </div>

        <!-- Footer with copyright information -->
        <div class="font-bold text-center">Copyright &copy; 
          <span class="text-black/90">Ministère de la Défense du Cameroun | SED/CAVG</span> by ZTechnologies
        </div>
      </div>
    </div>
  </div>
</template>
