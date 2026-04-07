<template>
    <div v-if="message" :class="`alert ${alertClass}`" role="alert">
      <svg
        xmlns="http://www.w3.org/2000/svg"
        class="h-6 w-6 shrink-0 stroke-current"
        fill="none"
        viewBox="0 0 24 24">
        <path
          v-if="type === 'success'"
          stroke-linecap="round"
          stroke-linejoin="round"
          stroke-width="2"
          d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"
        />
        <path
          v-else
          stroke-linecap="round"
          stroke-linejoin="round"
          stroke-width="2"
          d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z"
        />
      </svg>
      <span>{{ message }}</span>
    </div>
  </template>
  
  <script>
  export default {
    props: {
      type: {
        type: String,
        default: 'success',
        validator: (value) => ['success', 'error'].includes(value),
      },
      message: {
        type: String,
        required: true,
      },
    },
    computed: {
      alertClass() {
        return this.type === 'success' ? 'alert-success mb-2' : 'alert-error mb-2';
      },
    },
  };
  </script>
  
  <style scoped>
  .alert {
    display: flex;
    align-items: center;
    padding: 1rem;
    border-radius: 0.375rem;
    font-weight: 500;
  }
  
  .alert-success {
    background-color: #d1fae5;
    color: #065f46;
  }
  
  .alert-error {
    background-color: #fee2e2;
    color: #b91c1c;
  }
  </style>  