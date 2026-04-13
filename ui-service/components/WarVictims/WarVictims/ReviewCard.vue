<script setup lang="ts">
import type { Profile } from '~/model/types/Profile'
defineProps<{ profile: Profile }>()
</script>

<template>
  <div class="card bg-base-100 shadow">
    <div class="card-body space-y-2">
      <div class="flex flex-wrap gap-2">
        <span class="badge badge-outline">{{ profile.recordType }}</span>
        <span v-if="profile.profession" class="badge badge-outline">{{ profile.profession }}</span>
        <span v-if="(profile as any).grade" class="badge badge-outline">{{ (profile as any).grade }}</span>
        <span v-if="profile.residenceRegion" class="badge badge-outline">{{ profile.residenceRegion }}</span>
      </div>
      <div class="grid md:grid-cols-2 gap-4">
        <div>
          <h3 class="font-semibold">Identité</h3>
          <p>{{ profile.fullname }}</p>
          <p v-if="profile.gender">{{ profile.gender }}</p>
          <p v-if="profile.birthDate">Né(e) le {{ profile.birthDate }}</p>
          <p v-if="profile.birthPlace">à {{ profile.birthPlace }}</p>
        </div>
        <div>
          <h3 class="font-semibold">Service</h3>
          <p v-if="profile.matricule">Matricule: {{ profile.matricule }}</p>
          <p v-if="profile.campaignOrMilitaryOperation">Campagne: {{ profile.campaignOrMilitaryOperation }}</p>
          <p v-if="profile.healthStatus">Santé: {{ profile.healthStatus }}</p>
          <p v-if="profile.deathDate">Décès: {{ profile.deathDate }}</p>
          <p v-if="profile.deathMessage" class="text-sm text-gray-600">{{ profile.deathMessage }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

