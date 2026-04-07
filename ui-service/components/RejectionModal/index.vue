<template>
    <div
      v-if="visible"
      class="fixed inset-0 bg-gray-800 bg-opacity-50 flex items-center justify-center z-50"
    >
      <div class="bg-white rounded-lg shadow-lg w-full max-w-lg p-6">
        <!-- Titre du modal -->
        <h2 class="text-lg font-semibold mb-4">{{ title }}</h2>
  
        <!-- Contenu principal -->
        <div class="mb-4">
          <slot>
            <p>{{ message }}</p>
          </slot>
        </div>
  
        <!-- Boutons d'action -->
        <div class="flex justify-end space-x-2">
          <button
            @click="$emit('close')"
            class="btn btn-secondary"
          >
            Annuler
          </button>
          <button
            @click="submit"
            class="btn btn-danger"
          >
            Rejeter
          </button>
        </div>
      </div>
    </div>
  </template>
  
  <script setup lang="ts">
  import { defineProps, defineEmits } from 'vue';
  
  // Props du composant
  defineProps({
    visible: {
      type: Boolean,
      required: true,
    },
    title: {
      type: String,
      default: 'Confirmer le rejet',
    },
    message: {
      type: String,
      default: 'Êtes-vous sûr de vouloir rejeter cet élément ?',
    },
  });
  
  // Émissions d'événements
  defineEmits(['close', 'submit']);
  
  // Méthode de soumission
  const submit = () => {
    // Émettre l'événement de soumission
    emit('submit');
  };
  </script>
  
  <style scoped>
  /* Style personnalisé pour le modal */
  .bg-gray-800 {
    background-color: rgba(31, 41, 55, 0.8); /* Couleur semi-transparente */
  }
  
  .btn {
    padding: 0.5rem 1rem;
    font-size: 1rem;
    border-radius: 0.375rem;
    font-weight: 600;
  }
  
  .btn-secondary {
    background-color: #e5e7eb;
    color: #374151;
  }
  
  .btn-danger {
    background-color: #ef4444;
    color: #ffffff;
  }
  
  .btn-secondary:hover {
    background-color: #d1d5db;
  }
  
  .btn-danger:hover {
    background-color: #dc2626;
  }
  </style>  