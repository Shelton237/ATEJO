<script setup lang="ts">
import { computed } from 'vue';
import { Bar } from 'vue-chartjs';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Tooltip,
  Legend,
} from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, BarElement, Tooltip, Legend);

const props = defineProps<{
  data: { label: string; count: number }[];
  color?: string;
}>();

const chartData = computed(() => ({
  labels: props.data.map((d) => d.label),
  datasets: [
    {
      label: 'Dossiers',
      data: props.data.map((d) => d.count),
      backgroundColor: props.color ?? '#4D6079',
      borderRadius: 6,
      borderSkipped: false,
    },
  ],
}));

const chartOptions = {
  indexAxis: 'y' as const,
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { display: false },
    tooltip: {
      callbacks: {
        label: (ctx: any) => ` ${ctx.parsed.x} dossiers`,
      },
    },
  },
  scales: {
    x: {
      grid: { color: '#f1f5f9' },
      ticks: { font: { family: 'Inter', size: 11 }, color: '#64748b' },
    },
    y: {
      grid: { display: false },
      ticks: { font: { family: 'Inter', size: 12 }, color: '#334155' },
    },
  },
};
</script>

<template>
  <div class="relative h-64">
    <Bar :data="chartData" :options="chartOptions" />
  </div>
</template>
