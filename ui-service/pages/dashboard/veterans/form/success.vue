<script setup lang="ts">
const route = useRoute();
const id = route.query.id;
const name = route.query.name;

const links = [
  { path: '/dashboard', label: 'Accueil' },
  { path: '/dashboard/veterans', label: 'ANCIEN COMBATTANT' },
  { path: '#', label: 'SUCCÈS' },
];
</script>

<template>
  <div class="min-h-screen bg-slate-50 font-sans">
    <Header title="DOSSIER ENREGISTRÉ" />
    
    <main class="max-w-4xl mx-auto py-20 px-6 text-center">
      <div class="bg-white p-12 rounded-[3rem] shadow-2xl border border-emerald-100 relative overflow-hidden">
        <!-- Decorative success background -->
        <div class="absolute top-0 left-0 w-full h-2 bg-emerald-500"></div>
        
        <div class="mb-8">
          <div class="w-24 h-24 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-6 text-4xl shadow-inner">
            <i class="fas fa-check"></i>
          </div>
          <h1 class="text-4xl font-extrabold text-[#1a2d4a] mb-2">Félicitations !</h1>
          <p class="text-slate-500 text-lg">Le dossier de <span class="font-bold text-[#1a2d4a]">{{ name }}</span> a été créé avec succès.</p>
        </div>

        <div class="bg-slate-50 rounded-2xl p-6 mb-10 border border-slate-100 inline-block px-10">
          <p class="text-xs uppercase tracking-widest font-bold text-slate-400 mb-1">Numéro de dossier (ID)</p>
          <p class="text-2xl font-mono font-bold text-[#1a2d4a]">#{{ id }}</p>
        </div>

        <div class="flex flex-col sm:flex-row justify-center gap-4">
          <NuxtLink to="/dashboard/veterans/form/add" class="btn bg-[#1a2d4a] border-none text-white px-8 rounded-xl h-14 hover:bg-[#2a3d5a] shadow-lg shadow-[#1a2d4a]/20">
            <i class="fas fa-plus mr-2"></i> Créer un autre dossier
          </NuxtLink>
          <NuxtLink to="/dashboard/veterans" class="btn btn-outline border-slate-300 text-slate-600 px-8 rounded-xl h-14 hover:bg-slate-100">
            <i class="fas fa-list mr-2"></i> Consulter la liste
          </NuxtLink>
        </div>
      </div>
      
      <p class="mt-10 text-xs text-slate-400 uppercase tracking-widest font-bold">
        Plateforme ATEJO — Ministère de la Défense
      </p>
    </main>
  </div>
</template>

<style scoped>
.btn { text-transform: none; }
</style>
