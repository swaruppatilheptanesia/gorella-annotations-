# ApexCharts Installation Guide for Vue 3 + Quasar

Complete guide to install and configure ApexCharts in your Vue 3 + Quasar Framework project.

---

## 📦 Installation

### Step 1: Install Required Packages

Run one of the following commands in your project root:

```bash
# Using NPM
npm install --save apexcharts vue3-apexcharts

# Using Yarn
yarn add apexcharts vue3-apexcharts

# Using PNPM
pnpm add apexcharts vue3-apexcharts
```

**Package Versions:**
- `apexcharts`: Core ApexCharts library (latest: ~3.45.x)
- `vue3-apexcharts`: Vue 3 wrapper for ApexCharts (latest: ~1.5.x)

---

## 🔧 Configuration Options

You have **3 options** for registering ApexCharts in your Quasar project:

### **Option 1: Global Registration (Recommended for Multiple Charts)**

Register ApexCharts globally so you can use it in any component.

#### File: `src/boot/apexcharts.js`

Create a new boot file:

```javascript
// src/boot/apexcharts.js
import { boot } from 'quasar/wrappers'
import VueApexCharts from 'vue3-apexcharts'

export default boot(({ app }) => {
  app.use(VueApexCharts)
})
```

#### File: `quasar.config.js`

Add the boot file to your Quasar config:

```javascript
// quasar.config.js
module.exports = function (/* ctx */) {
  return {
    // ... other config
    
    boot: [
      'apexcharts'  // Add this line
    ],
    
    // ... rest of config
  }
}
```

#### Usage in Components:

```vue
<template>
  <apexchart
    type="bar"
    height="350"
    :options="chartOptions"
    :series="series"
  />
</template>

<script>
import { ref } from 'vue'

export default {
  setup() {
    const series = ref([{
      name: 'Sales',
      data: [30, 40, 45, 50, 49, 60, 70, 91]
    }])
    
    const chartOptions = ref({
      chart: {
        type: 'bar'
      },
      xaxis: {
        categories: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug']
      }
    })
    
    return { series, chartOptions }
  }
}
</script>
```

---

### **Option 2: Component Registration (Recommended for Few Charts)**

Register ApexCharts only in components that need it.

#### Usage in Component:

```vue
<template>
  <apexchart
    type="line"
    height="350"
    :options="chartOptions"
    :series="series"
  />
</template>

<script>
import { ref } from 'vue'
import VueApexCharts from 'vue3-apexcharts'

export default {
  components: {
    apexchart: VueApexCharts
  },
  
  setup() {
    const series = ref([{
      name: 'Revenue',
      data: [10, 41, 35, 51, 49, 62, 69, 91, 148]
    }])
    
    const chartOptions = ref({
      chart: {
        type: 'line'
      },
      xaxis: {
        categories: ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep']
      }
    })
    
    return { series, chartOptions }
  }
}
</script>
```

---

### **Option 3: Composable Pattern (Advanced)**

Create a reusable composable for ApexCharts.

#### File: `src/composables/useApexChart.js`

```javascript
// src/composables/useApexChart.js
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import ApexCharts from 'apexcharts'

export function useApexChart(chartRef, options, series) {
  const chart = ref(null)
  
  const initChart = () => {
    if (chartRef.value && options.value) {
      chart.value = new ApexCharts(chartRef.value, {
        ...options.value,
        series: series.value
      })
      chart.value.render()
    }
  }
  
  const updateChart = () => {
    if (chart.value) {
      chart.value.updateOptions(options.value)
      chart.value.updateSeries(series.value)
    }
  }
  
  const destroyChart = () => {
    if (chart.value) {
      chart.value.destroy()
      chart.value = null
    }
  }
  
  onMounted(() => {
    initChart()
  })
  
  onBeforeUnmount(() => {
    destroyChart()
  })
  
  watch([options, series], () => {
    updateChart()
  }, { deep: true })
  
  return {
    chart,
    updateChart,
    destroyChart
  }
}
```

#### Usage:

```vue
<template>
  <div ref="chartContainer"></div>
</template>

<script>
import { ref } from 'vue'
import { useApexChart } from 'src/composables/useApexChart'

export default {
  setup() {
    const chartContainer = ref(null)
    
    const options = ref({
      chart: { type: 'bar' },
      xaxis: { categories: ['A', 'B', 'C'] }
    })
    
    const series = ref([{
      name: 'Sales',
      data: [30, 40, 35]
    }])
    
    const { chart } = useApexChart(chartContainer, options, series)
    
    return { chartContainer }
  }
}
</script>
```

---

## 🎨 Chart Types & Examples

### 1. Bar Chart

```vue
<template>
  <apexchart
    type="bar"
    height="300"
    :options="barOptions"
    :series="barSeries"
  />
</template>

<script>
import { ref } from 'vue'

export default {
  setup() {
    const barSeries = ref([{
      name: 'Budget',
      data: [44, 55, 41, 67, 22]
    }, {
      name: 'Actual',
      data: [53, 32, 33, 52, 13]
    }])
    
    const barOptions = ref({
      chart: {
        type: 'bar',
        height: 300
      },
      plotOptions: {
        bar: {
          horizontal: false,
          columnWidth: '55%',
          borderRadius: 5
        }
      },
      dataLabels: {
        enabled: false
      },
      stroke: {
        show: true,
        width: 2,
        colors: ['transparent']
      },
      xaxis: {
        categories: ['Jan', 'Feb', 'Mar', 'Apr', 'May']
      },
      fill: {
        opacity: 1
      },
      tooltip: {
        y: {
          formatter: (val) => `₹${val}L`
        }
      }
    })
    
    return { barSeries, barOptions }
  }
}
</script>
```

### 2. Donut Chart

```vue
<template>
  <apexchart
    type="donut"
    height="300"
    :options="donutOptions"
    :series="donutSeries"
  />
</template>

<script>
import { ref } from 'vue'

export default {
  setup() {
    const donutSeries = ref([44, 55, 13, 33])
    
    const donutOptions = ref({
      chart: {
        type: 'donut'
      },
      labels: ['Completed', 'In Progress', 'On Hold', 'Not Started'],
      colors: ['#4CAF50', '#2196F3', '#FF9800', '#9E9E9E'],
      legend: {
        position: 'bottom'
      },
      responsive: [{
        breakpoint: 480,
        options: {
          chart: {
            width: 200
          },
          legend: {
            position: 'bottom'
          }
        }
      }]
    })
    
    return { donutSeries, donutOptions }
  }
}
</script>
```

### 3. Line Chart

```vue
<template>
  <apexchart
    type="line"
    height="300"
    :options="lineOptions"
    :series="lineSeries"
  />
</template>

<script>
import { ref } from 'vue'

export default {
  setup() {
    const lineSeries = ref([{
      name: 'Progress',
      data: [10, 25, 45, 60, 75, 85, 90]
    }])
    
    const lineOptions = ref({
      chart: {
        type: 'line',
        zoom: {
          enabled: false
        }
      },
      dataLabels: {
        enabled: false
      },
      stroke: {
        curve: 'smooth',
        width: 3
      },
      markers: {
        size: 6
      },
      xaxis: {
        categories: ['Week 1', 'Week 2', 'Week 3', 'Week 4', 'Week 5', 'Week 6', 'Week 7']
      },
      colors: ['#2196F3']
    })
    
    return { lineSeries, lineOptions }
  }
}
</script>
```

### 4. Range Bar (Timeline/Gantt)

```vue
<template>
  <apexchart
    type="rangeBar"
    height="400"
    :options="timelineOptions"
    :series="timelineSeries"
  />
</template>

<script>
import { ref } from 'vue'

export default {
  setup() {
    const timelineSeries = ref([{
      name: 'Foundation',
      data: [{
        x: 'Task 1',
        y: [
          new Date('2025-01-01').getTime(),
          new Date('2025-01-31').getTime()
        ]
      }]
    }, {
      name: 'Structure',
      data: [{
        x: 'Task 2',
        y: [
          new Date('2025-02-01').getTime(),
          new Date('2025-04-30').getTime()
        ]
      }]
    }])
    
    const timelineOptions = ref({
      chart: {
        type: 'rangeBar'
      },
      plotOptions: {
        bar: {
          horizontal: true,
          barHeight: '50%'
        }
      },
      xaxis: {
        type: 'datetime'
      },
      colors: ['#4CAF50', '#2196F3']
    })
    
    return { timelineSeries, timelineOptions }
  }
}
</script>
```

---

## 🎯 Integration with Your SO Dashboard Components

### For SOProgressChart.vue

Already uses ApexCharts - just needs installation:

```vue
<script>
import VueApexCharts from 'vue3-apexcharts'

export default {
  components: {
    apexchart: VueApexCharts
  }
}
</script>
```

### For SOBudgetChart.vue

Already configured - works after installation.

### For SORiskChart.vue

Already configured - works after installation.

### For SOTimelineChart.vue

Already configured - works after installation.

---

## 🔧 Common Configuration Options

### Responsive Charts

```javascript
const options = {
  chart: {
    type: 'bar'
  },
  responsive: [{
    breakpoint: 1024,
    options: {
      chart: {
        height: 300
      }
    }
  }, {
    breakpoint: 768,
    options: {
      chart: {
        height: 250
      },
      legend: {
        position: 'bottom'
      }
    }
  }]
}
```

### Dark Mode Support

```javascript
const options = {
  chart: {
    type: 'bar'
  },
  theme: {
    mode: 'dark', // or 'light'
    palette: 'palette1' // palette1 to palette10
  }
}
```

### Animations

```javascript
const options = {
  chart: {
    type: 'bar',
    animations: {
      enabled: true,
      easing: 'easeinout',
      speed: 800,
      animateGradually: {
        enabled: true,
        delay: 150
      },
      dynamicAnimation: {
        enabled: true,
        speed: 350
      }
    }
  }
}
```

### Toolbar Customization

```javascript
const options = {
  chart: {
    type: 'line',
    toolbar: {
      show: true,
      tools: {
        download: true,
        selection: true,
        zoom: true,
        zoomin: true,
        zoomout: true,
        pan: true,
        reset: true
      }
    }
  }
}
```

---

## 🐛 Troubleshooting

### Issue 1: Component Not Found

**Error:** `Failed to resolve component: apexchart`

**Solution:**
```bash
# Reinstall packages
npm install --save apexcharts vue3-apexcharts

# Clear cache
rm -rf node_modules package-lock.json
npm install

# Restart dev server
quasar dev
```

### Issue 2: Chart Not Rendering

**Problem:** Chart container is empty

**Solution:**
```vue
<template>
  <!-- Ensure parent has height -->
  <div style="height: 400px">
    <apexchart
      type="line"
      height="100%"
      :options="options"
      :series="series"
    />
  </div>
</template>
```

### Issue 3: SSR Errors (if using SSR)

**Error:** `window is not defined`

**Solution:**
```javascript
// quasar.config.js
module.exports = function (ctx) {
  return {
    boot: [
      ctx.mode.ssr ? '' : 'apexcharts'  // Only load in client
    ]
  }
}
```

Or use dynamic import:

```vue
<script>
import { onMounted, ref } from 'vue'

export default {
  setup() {
    const ApexCharts = ref(null)
    
    onMounted(async () => {
      if (process.env.CLIENT) {
        const module = await import('vue3-apexcharts')
        ApexCharts.value = module.default
      }
    })
    
    return { ApexCharts }
  }
}
</script>
```

### Issue 4: Types Not Found (TypeScript)

**Solution:**
```bash
npm install --save-dev @types/apexcharts
```

```typescript
// tsconfig.json
{
  "compilerOptions": {
    "types": ["apexcharts"]
  }
}
```

---

## 📚 Resources

- **ApexCharts Docs:** https://apexcharts.com/docs/
- **Vue3 ApexCharts:** https://github.com/apexcharts/vue3-apexcharts
- **Chart Examples:** https://apexcharts.com/vue-chart-demos/
- **Quasar Docs:** https://quasar.dev/

---

## ✅ Quick Start Checklist

- [ ] Install packages: `npm install --save apexcharts vue3-apexcharts`
- [ ] Create boot file: `src/boot/apexcharts.js`
- [ ] Update `quasar.config.js` to include boot file
- [ ] Restart dev server: `quasar dev`
- [ ] Use `<apexchart>` component in templates
- [ ] Test with a simple chart
- [ ] Integrate with SO Dashboard components

---

## 🎉 You're All Set!

ApexCharts is now installed and ready to use in your Vue 3 + Quasar project. All your SO Dashboard chart components will work perfectly!

**Next Steps:**
1. Follow Option 1 (Global Registration) for easiest setup
2. Test with the bar chart example
3. Your existing chart components should work immediately
4. Customize colors and options as needed

Good luck! 🚀