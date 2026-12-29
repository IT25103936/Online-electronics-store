<script setup lang="ts">
import { ref, computed, onMounted, watch, triggerRef } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useCartStore } from '../../stores/cartStore'
import { useNotificationStore } from '../../stores/notificationStore'
import { productService } from '../../services/productService'
import { customBuildService } from '../../services/customBuildService'
import PrimaryButton from '../../components/common/PrimaryButton.vue'
import backgroundImage from '../../assets/images/vecteezy_abstract-blur-shopping-mall_2795585.jpg'
import {
  Cpu,
  Tv,
  Layers,
  HardDrive,
  CircuitBoard,
  Zap,
  Wind,
  ShieldCheck,
  CheckCircle2,
  Sparkles,
  TrendingUp,
  AlertTriangle,
  FileText,
  Printer,
  Sliders,
  Flame,
  Gamepad2,
  Video,
  BrainCircuit,
  Briefcase,
  X,
  ExternalLink,
  ChevronRight,
  Info,
  PackageCheck,
  PackageX,
  Database,
  RefreshCw
} from 'lucide-vue-next'

/* =========================================================
   INTERFACES & TYPES
   ========================================================= */

interface ComponentOption {
  id: string
  name: string
  price: number
  watts: number
  perfScore: number
  brand?: string
  specLabel?: string
  description?: string
  stockQty: number
  inDatabase?: boolean
  catalogProductId?: string
}

interface Category {
  key: string
  label: string
  subtitle: string
  icon: any
  options: ComponentOption[]
}

interface MLPredictionResult {
  predicted_price: number
  range_low: number
  range_high: number
  currency: string
  total_watts: number
  system_perf: number
  model_confidence: string
  r2_score: number
  mape: number
  month_index: number
  market_index: number
  market_inflation_pct: number
  is_ml_predicted: boolean
  breakdown: Record<string, number>
  bottleneck: {
    status: string
    note: string
    cpu_score: number
    gpu_score: number
  }
  feature_importance: Array<{
    feature: string
    share_pct: number
  }>
}

interface ExtraOption {
  id: string
  name: string
  price: number
  desc: string
}

/* =========================================================
   STATE & ACTIVE TAB
   ========================================================= */

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()
const notificationStore = useNotificationStore()

const activeTab = ref<'configure' | 'insights' | 'quotes'>('configure')
const targetResolution = ref<'1080p' | '1440p' | '4k'>('1440p')
const buildTier = ref<'budget' | 'balanced' | 'enthusiast'>('balanced')
const assemblyFeeOption = ref<'diy' | 'pro'>('pro')
const monthIndex = ref<number>(23) // 23 = current market in trained model
const isOrdering = ref(false)
const showQuoteModal = ref(false)

// Extra Options State
const selectedOS = ref<string>('os-none')
const selectedWarranty = ref<string>('war-1')
const selectedTheme = ref<string>('theme-black')
const selectedCables = ref<string>('cable-std')

/* =========================================================
   HARDWARE CATALOG (WITH REAL INVENTORY STOCK LEVELS)
   ========================================================= */

const categories = ref<Category[]>([
  {
    key: 'cpu',
    label: 'Processor (CPU)',
    subtitle: 'High IPC multi-core processors',
    icon: Cpu,
    options: [
      {
        id: 'cpu-1',
        name: 'Intel Core i5-13400F / AMD Ryzen 5 7600',
        price: 57000,
        watts: 65,
        perfScore: 58,
        specLabel: '6C/12T • 4.4GHz • 65W TDP',
        description: 'Great competitive gaming and everyday productivity.',
        stockQty: 0,
        catalogProductId: 'P020'
      },
      {
        id: 'cpu-2',
        name: 'Intel Core i7-14700K / AMD Ryzen 7 7800X3D',
        price: 122000,
        watts: 125,
        perfScore: 88,
        specLabel: '8C/16T 3D V-Cache • 5.0GHz • 125W',
        description: 'Top-tier gaming chip with lowest frametime latency.',
        stockQty: 0,
        catalogProductId: 'P019'
      },
      {
        id: 'cpu-3',
        name: 'Intel Core i9-14900K / AMD Ryzen 9 7950X3D',
        price: 175000,
        watts: 253,
        perfScore: 98,
        specLabel: '16C/32T Flagship • 5.7GHz • 253W Max',
        description: 'Ultimate workstation powerhouse for 4K video and ray-tracing.',
        stockQty: 0,
        catalogProductId: 'P021'
      }
    ]
  },

  {
    key: 'gpu',
    label: 'Graphics Card (GPU)',
    subtitle: 'Powers gaming framerates & AI acceleration',
    icon: Tv,
    options: [
      {
        id: 'gpu-1',
        name: 'NVIDIA GeForce RTX 4060 8GB / AMD RX 7600',
        price: 125500,
        watts: 115,
        perfScore: 48,
        specLabel: '8GB GDDR6 • DLSS 3 Frame Gen • 115W',
        description: 'Flawless 1080p high-refresh gaming and esports.',
        stockQty: 0,
        catalogProductId: 'P015'
      },
      {
        id: 'gpu-2',
        name: 'NVIDIA GeForce RTX 4070 Super 12GB / RX 7800 XT',
        price: 275000,
        watts: 220,
        perfScore: 78,
        specLabel: '12GB GDDR6X • 1440p Sweet Spot • 220W',
        description: 'Maximum settings 1440p gaming with full Ray Tracing.',
        stockQty: 0,
        catalogProductId: 'P022'
      },
      {
        id: 'gpu-3',
        name: 'NVIDIA GeForce RTX 4080 Super 16GB / RX 7900 XTX',
        price: 450000,
        watts: 320,
        perfScore: 92,
        specLabel: '16GB GDDR6X • 4K High Refresh • 320W',
        description: 'Enthusiast 4K gaming and heavy 3D rendering.',
        stockQty: 0,
        catalogProductId: 'P018'
      },
      {
        id: 'gpu-4',
        name: 'NVIDIA GeForce RTX 4090 24GB Flagship',
        price: 900000,
        watts: 450,
        perfScore: 100,
        specLabel: '24GB G6X • Supreme AI & 4K Titan • 450W',
        description: 'The pinnacle of consumer GPU performance & AI inference.',
        stockQty: 0,
        catalogProductId: 'P017'
      }
    ]
  },

  {
    key: 'ram',
    label: 'High-Speed Memory (RAM)',
    subtitle: 'Low-latency dual channel DDR5 memory',
    icon: Layers,
    options: [
      {
        id: 'ram-1',
        name: '16GB (2x8GB) DDR5 5600MHz High-Speed',
        price: 85000,
        watts: 10,
        perfScore: 45,
        specLabel: '16GB Dual Channel • CL36',
        description: 'Standard memory kit for everyday gaming.',
        stockQty: 0,
        catalogProductId: 'P023'
      },
      {
        id: 'ram-2',
        name: '32GB (2x16GB) DDR5 6000MHz Low-Latency CL30',
        price: 150000,
        watts: 15,
        perfScore: 80,
        specLabel: '32GB Dual Channel • EXPO/XMP CL30',
        description: 'Optimal latency kit for high FPS stability.',
        stockQty: 0,
        catalogProductId: 'P024'
      },
      {
        id: 'ram-3',
        name: '64GB (2x32GB) DDR5 6400MHz Extreme High-Cap',
        price: 349000,
        watts: 20,
        perfScore: 96,
        specLabel: '64GB Dual Channel • Heavy Workloads',
        description: 'Ideal for 4K video editing, heavy virtual machines, and 3D scenes.',
        stockQty: 0,
        catalogProductId: 'P025'
      }
    ]
  },

  {
    key: 'storage',
    label: 'Fast NVMe Storage',
    subtitle: 'Lightning fast OS boot & game load times',
    icon: HardDrive,
    options: [
      {
        id: 'storage-1',
        name: '1TB PCIe Gen4 NVMe M.2 SSD (5000MB/s)',
        price: 38000,
        watts: 7,
        perfScore: 65,
        specLabel: '1TB NVMe • Gen4 Speed',
        description: 'Fast storage for OS and several AAA titles.',
        stockQty: 0,
        catalogProductId: 'P026'
      },
      {
        id: 'storage-2',
        name: '2TB PCIe Gen4 Ultra NVMe SSD (7000MB/s)',
        price: 80000,
        watts: 8,
        perfScore: 88,
        specLabel: '2TB NVMe • 7000MB/s Read',
        description: 'Sweet spot for large game libraries and media caches.',
        stockQty: 0,
        catalogProductId: 'P027'
      },
      {
        id: 'storage-3',
        name: '4TB PCIe Gen5 Next-Gen Extreme NVMe SSD',
        price: 250000,
        watts: 12,
        perfScore: 99,
        specLabel: '4TB NVMe • 12000MB/s Blazing Speed',
        description: 'Uncompromising storage speed with maximum capacity.',
        stockQty: 0,
        catalogProductId: 'P028'
      }
    ]
  },

  {
    key: 'motherboard',
    label: 'Motherboard',
    subtitle: 'Robust power delivery and connectivity',
    icon: CircuitBoard,
    options: [
      {
        id: 'mb-1',
        name: 'AMD B650 / Intel B760 WiFi Gaming ATX',
        price: 60000,
        watts: 30,
        perfScore: 62,
        specLabel: 'PCIe 4.0 • WiFi 6E • 12+2 VRM',
        description: 'Reliable board with all essential ports and wireless.',
        stockQty: 0,
        catalogProductId: 'P029'
      },
      {
        id: 'mb-2',
        name: 'AMD X670E / Intel Z790 Gaming Pro WiFi',
        price: 130000,
        watts: 45,
        perfScore: 86,
        specLabel: 'PCIe 5.0 • WiFi 7 • 16+2+1 VRM',
        description: 'Heavy duty VRM and dual Gen5 slots for overclocking.',
        stockQty: 0,
        catalogProductId: 'P030'
      },
      {
        id: 'mb-3',
        name: 'Flagship ASUS ROG / Aorus Master Z790/X670E',
        price: 215000,
        watts: 60,
        perfScore: 98,
        specLabel: 'Extreme 20+2 Power Stages • 10G LAN',
        description: 'Enthusiast motherboard built for extreme performance.',
        stockQty: 0,
        catalogProductId: 'P031'
      }
    ]
  },

  {
    key: 'power',
    label: 'Power Supply (PSU)',
    subtitle: 'Stable and efficient power delivery',
    icon: Zap,
    options: [
      {
        id: 'psu-1',
        name: '650W 80+ Bronze Semi-Modular PSU',
        price: 20000,
        watts: 0,
        perfScore: 50,
        specLabel: '650W • 80+ Bronze Certified',
        description: 'Solid power supply for budget builds.',
        stockQty: 0,
        catalogProductId: 'P032'
      },
      {
        id: 'psu-2',
        name: '850W 80+ Gold ATX 3.0 PCIe 5.0 Modular',
        price: 38000,
        watts: 0,
        perfScore: 82,
        specLabel: '850W • 80+ Gold • 12VHPWR Native',
        description: 'ATX 3.0 compliant for modern NVIDIA graphics cards.',
        stockQty: 0,
        catalogProductId: 'P033'
      },
      {
        id: 'psu-3',
        name: '1000W 80+ Titanium ATX 3.0 Extreme Modular',
        price: 85000,
        watts: 0,
        perfScore: 96,
        specLabel: '1000W • 80+ Titanium • 10-Yr Warranty',
        description: 'Flawless efficiency and maximum safety headroom.',
        stockQty: 0,
        catalogProductId: 'P034'
      }
    ]
  },

  {
    key: 'cooling',
    label: 'Cooling & Chassis',
    subtitle: 'Thermal management and acoustic silence',
    icon: Wind,
    options: [
      {
        id: 'cool-1',
        name: 'High-Performance Air Cooler + Mid-Tower Mesh Case',
        price: 35000,
        watts: 15,
        perfScore: 55,
        specLabel: 'Dual Tower Air • 4x 120mm Fans',
        description: 'Excellent acoustic air cooling and high airflow.',
        stockQty: 0,
        catalogProductId: 'P035'
      },
      {
        id: 'cool-2',
        name: '240mm ARGB Liquid AIO + Tempered Glass ATX Case',
        price: 55000,
        watts: 25,
        perfScore: 82,
        specLabel: '240mm Liquid Cooler • ARGB Sync',
        description: 'Sleek glass chassis with quiet liquid cooling.',
        stockQty: 0,
        catalogProductId: 'P036'
      },
      {
        id: 'cool-3',
        name: '360mm LCD Display AIO + Panoramic Dual-Chamber Case',
        price: 110000,
        watts: 35,
        perfScore: 98,
        specLabel: '360mm LCD Screen Pump • Dual-Chamber',
        description: 'Showcase aesthetics with real-time temperature display.',
        stockQty: 0,
        catalogProductId: 'P037'
      }
    ]
  }
])

/* =========================================================
   ADDITIONAL CUSTOMIZATION OPTIONS
   ========================================================= */

const osOptions: ExtraOption[] = [
  { id: 'os-none', name: 'No OS (Pre-boot UEFI Ready)', price: 0, desc: 'Install your own OS via USB flash drive' },
  { id: 'os-win11h', name: 'Windows 11 Home 64-Bit Genuine', price: 22000, desc: 'Licensed digital key, drivers installed & fully updated' },
  { id: 'os-win11p', name: 'Windows 11 Pro 64-Bit + Pro Tuning', price: 35000, desc: 'BitLocker, Remote Desktop, and complete thermal stress testing' }
]

const warrantyOptions: ExtraOption[] = [
  { id: 'war-1', name: '1-Year Official Component Warranty', price: 0, desc: 'Standard manufacturer replacement warranty' },
  { id: 'war-2', name: '2-Year Nexus Care+ Onsite Support', price: 15000, desc: 'Free annual dust cleaning, thermal paste repasting & priority hotline' },
  { id: 'war-3', name: '3-Year VIP Extreme Warranty', price: 32000, desc: 'Zero-wait immediate part replacement and doorstep technician pickup' }
]

const themeOptions: ExtraOption[] = [
  { id: 'theme-black', name: 'Stealth Obsidian Black', price: 0, desc: 'Classic matte black clean aesthetic' },
  { id: 'theme-white', name: 'Glacier Pure Snow White Edition', price: 8500, desc: 'All-white interior chassis, fans, and wiring match' },
  { id: 'theme-rgb', name: 'Cyberpunk Neon RGB Glow Edition', price: 12500, desc: 'Magnetic ARGB diffused LED strips & controller' }
]

const cableOptions: ExtraOption[] = [
  { id: 'cable-std', name: 'Standard Factory OEM Cabling', price: 0, desc: 'Clean zip-tied OEM PSU cables' },
  { id: 'cable-braided', name: 'Premium Braided Sleeved Cables + Thermal Grizzly', price: 7500, desc: 'High-density custom sleeved cables with cable combs and Kryonaut paste' }
]

/* =========================================================
   TIER PRESETS
   ========================================================= */

const tiers = {
  budget: {
    cpu: 'cpu-1',
    gpu: 'gpu-1',
    ram: 'ram-1',
    storage: 'storage-1',
    motherboard: 'mb-1',
    power: 'psu-1',
    cooling: 'cool-1'
  },
  balanced: {
    cpu: 'cpu-2',
    gpu: 'gpu-2',
    ram: 'ram-2',
    storage: 'storage-2',
    motherboard: 'mb-1',
    power: 'psu-2',
    cooling: 'cool-2'
  },
  enthusiast: {
    cpu: 'cpu-3',
    gpu: 'gpu-3',
    ram: 'ram-2', // Default ram-2 (in stock) so enthusiast starts in-stock, user can switch to ram-3 to test out-of-stock
    storage: 'storage-2', // Default storage-2 (in stock)
    motherboard: 'mb-3',
    power: 'psu-3',
    cooling: 'cool-3'
  }
} as const

const selections = ref<Record<string, string>>({
  ...tiers.balanced
})

function applyPreset(tier: keyof typeof tiers) {
  buildTier.value = tier
  selections.value = { ...tiers[tier] }
}

function applyGoalPreset(goal: 'esports' | 'aaa' | 'creator' | 'ai' | 'office') {
  if (goal === 'esports') {
    applyPreset('budget')
    targetResolution.value = '1080p'
    selectedOS.value = 'os-win11h'
  } else if (goal === 'aaa') {
    applyPreset('balanced')
    targetResolution.value = '1440p'
    selections.value.gpu = 'gpu-2'
    selectedOS.value = 'os-win11h'
  } else if (goal === 'creator') {
    applyPreset('balanced')
    selections.value.ram = 'ram-2'
    selections.value.storage = 'storage-2'
    targetResolution.value = '1440p'
    selectedOS.value = 'os-win11p'
  } else if (goal === 'ai') {
    applyPreset('enthusiast')
    selections.value.gpu = 'gpu-4'
    selections.value.ram = 'ram-2'
    selections.value.storage = 'storage-2'
    targetResolution.value = '4k'
    selectedOS.value = 'os-win11p'
  } else if (goal === 'office') {
    applyPreset('budget')
    targetResolution.value = '1080p'
    selectedOS.value = 'os-win11h'
  }
}

/* =========================================================
   COMPUTED SELECTION ITEMS & STOCK VALIDATION
   ========================================================= */

const selectedItems = computed(() =>
  categories.value.flatMap(category => {
    const option = category.options.find(item => item.id === selections.value[category.key])
    return option
      ? [
          {
            cat: category.label,
            key: category.key,
            ...option
          }
        ]
      : []
  })
)

// Real-time Stock Check for all chosen components directly from the product database
const outOfStockItems = computed(() => {
  return selectedItems.value.filter(item => !item.inDatabase || (item.stockQty ?? 0) <= 0)
})

const isAllInStock = computed(() => {
  return selectedItems.value.length > 0 && outOfStockItems.value.length === 0
})

/* =========================================================
   RETAIL FORMULA PRICE BREAKDOWN
   ========================================================= */

const baseHardwarePrice = computed(() =>
  selectedItems.value.reduce((sum, item) => sum + item.price, 0)
)

const assemblyFee = computed(() =>
  assemblyFeeOption.value === 'pro' ? 7500 : 0
)

const extrasPrice = computed(() => {
  let sum = 0
  const os = osOptions.find(o => o.id === selectedOS.value)
  if (os) sum += os.price
  const war = warrantyOptions.find(w => w.id === selectedWarranty.value)
  if (war) sum += war.price
  const th = themeOptions.find(t => t.id === selectedTheme.value)
  if (th) sum += th.price
  const cb = cableOptions.find(c => c.id === selectedCables.value)
  if (cb) sum += cb.price
  return sum
})

const totalRetailPrice = computed(
  () => baseHardwarePrice.value + assemblyFee.value + extrasPrice.value
)

/* =========================================================
   POWER COMPUTATION
   ========================================================= */

const totalPowerDrawWatts = computed(
  () => selectedItems.value.reduce((sum, item) => sum + item.watts, 0) + 25
)

const selectedPsuCapacity = computed(() => {
  const power = selections.value.power
  if (power === 'psu-1') return 650
  if (power === 'psu-2') return 850
  return 1000
})

const recommendedPsuWattage = computed(
  () => Math.ceil((totalPowerDrawWatts.value * 1.35) / 50) * 50
)

const isPowerAdequate = computed(
  () => selectedPsuCapacity.value >= totalPowerDrawWatts.value * 1.15
)

const powerPercent = computed(() =>
  Math.min((totalPowerDrawWatts.value / selectedPsuCapacity.value) * 100, 100)
)

/* =========================================================
   PERFORMANCE & ESTIMATED FPS
   ========================================================= */

const systemPerformanceScore = computed(() => {
  if (!selectedItems.value.length) return 0
  return Math.round(
    selectedItems.value.reduce((sum, item) => sum + item.perfScore, 0) /
      selectedItems.value.length
  )
})

const estimatedFps = computed(() => {
  const gpu = selectedItems.value.find(item => item.id.startsWith('gpu'))?.perfScore ?? 50
  const cpu = selectedItems.value.find(item => item.id.startsWith('cpu'))?.perfScore ?? 50

  let fps = gpu * 1.7 + cpu * 0.4
  if (targetResolution.value === '1080p') fps *= 1.35
  if (targetResolution.value === '4k') fps *= 0.58
  return Math.round(fps)
})

// Game specific benchmarks at target resolution
const gameFpsEstimates = computed(() => {
  const base = estimatedFps.value
  return [
    { name: 'Cyberpunk 2077 (Ray Tracing Ultra)', fps: Math.round(base * 0.62), color: 'text-yellow-600', badge: 'AAA Heavy' },
    { name: 'Call of Duty: Warzone (Ultra)', fps: Math.round(base * 1.05), color: 'text-orange-600', badge: 'Battle Royale' },
    { name: 'Valorant / CS2 (Esports Competitive)', fps: Math.round(base * 2.8), color: 'text-cyan-600', badge: 'High-FPS' },
    { name: 'GTA V / GTA VI Ready (Very High)', fps: Math.round(base * 1.25), color: 'text-emerald-600', badge: 'Open World' },
    { name: 'Fortnite (Unreal Engine 5 Nanite)', fps: Math.round(base * 0.95), color: 'text-blue-600', badge: 'Competitive' }
  ]
})

/* =========================================================
   FASTAPI ML PRICE PREDICTOR INTEGRATION
   ========================================================= */

const mlPrediction = ref<MLPredictionResult | null>(null)
const isMlLoading = ref(false)
const isMlOnline = ref(true)
const mlError = ref<string | null>(null)
let debounceTimer: ReturnType<typeof setTimeout> | null = null

const fetchMLPrediction = async () => {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(async () => {
    isMlLoading.value = true
    mlError.value = null
    try {
      const payload = {
        cpu: selections.value.cpu || 'cpu-2',
        gpu: selections.value.gpu || 'gpu-2',
        ram: selections.value.ram || 'ram-2',
        storage: selections.value.storage || 'storage-2',
        motherboard: selections.value.motherboard || 'mb-1',
        power: selections.value.power || 'psu-2',
        cooling: selections.value.cooling || 'cool-2',
        resolution: targetResolution.value,
        pro_assembly: assemblyFeeOption.value === 'pro',
        preset: buildTier.value,
        month_index: Number(monthIndex.value)
      }

      const data = await customBuildService.predictPrice(payload)
      mlPrediction.value = data
      isMlOnline.value = true
    } catch (err: any) {
      console.warn('FastAPI ML prediction unavailable, fallback to retail formula:', err)
      isMlOnline.value = false
      mlError.value = err?.message || 'ML Engine Offline'
    } finally {
      isMlLoading.value = false
    }
  }, 90)
}

// Watch selections and extra options to trigger live predictions
watch(
  [selections, assemblyFeeOption, targetResolution, buildTier, monthIndex],
  () => {
    fetchMLPrediction()
  },
  { deep: true }
)

/* =========================================================
   FINAL COMBINED VALUATION
   ========================================================= */

const effectivePredictedPrice = computed(() => {
  if (mlPrediction.value) {
    return mlPrediction.value.predicted_price + extrasPrice.value
  }
  return totalRetailPrice.value
})

const effectiveRangeLow = computed(() => {
  if (mlPrediction.value) {
    return mlPrediction.value.range_low + extrasPrice.value
  }
  return Math.round(totalRetailPrice.value * 0.95)
})

const effectiveRangeHigh = computed(() => {
  if (mlPrediction.value) {
    return mlPrediction.value.range_high + extrasPrice.value
  }
  return Math.round(totalRetailPrice.value * 1.05)
})

/* =========================================================
   SAVED QUOTES & ACTIONS
   ========================================================= */

interface SavedQuote {
  quoteId: string
  tier: string
  resolution: string
  totalPrice: number
  mlPredictedPrice: number | null
  retailPrice: number
  fps: number
  powerWatts: number
  date: string
  selections: Record<string, string>
  assembly: string
  inStock: boolean
  extras: {
    os: string
    warranty: string
    theme: string
    cables: string
  }
}

const savedQuotes = ref<SavedQuote[]>([])

const loadSavedQuotes = () => {
  try {
    const existing = JSON.parse(localStorage.getItem('saved_quotes') || '[]')
    savedQuotes.value = existing
  } catch {
    savedQuotes.value = []
  }
}

const restoreQuote = (q: SavedQuote) => {
  selections.value = { ...q.selections }
  buildTier.value = q.tier as any
  targetResolution.value = q.resolution as any
  assemblyFeeOption.value = q.assembly as any
  if (q.extras) {
    selectedOS.value = q.extras.os || 'os-none'
    selectedWarranty.value = q.extras.warranty || 'war-1'
    selectedTheme.value = q.extras.theme || 'theme-black'
    selectedCables.value = q.extras.cables || 'cable-std'
  }
  activeTab.value = 'configure'
  notificationStore.success(`Quote #${q.quoteId} restored into configurator!`, 'Quote Loaded')
}

const removeQuote = (id: string) => {
  savedQuotes.value = savedQuotes.value.filter(q => q.quoteId !== id)
  localStorage.setItem('saved_quotes', JSON.stringify(savedQuotes.value))
  notificationStore.info(`Quote #${id} deleted.`)
}

const handleSaveQuote = () => {
  const quoteId = `NR-${Math.floor(10000 + Math.random() * 90000)}`
  const newQuote: SavedQuote = {
    quoteId,
    tier: buildTier.value,
    resolution: targetResolution.value,
    assembly: assemblyFeeOption.value,
    retailPrice: totalRetailPrice.value,
    mlPredictedPrice: mlPrediction.value?.predicted_price || null,
    totalPrice: effectivePredictedPrice.value,
    fps: estimatedFps.value,
    powerWatts: totalPowerDrawWatts.value,
    inStock: isAllInStock.value,
    date: new Date().toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }),
    selections: { ...selections.value },
    extras: {
      os: selectedOS.value,
      warranty: selectedWarranty.value,
      theme: selectedTheme.value,
      cables: selectedCables.value
    }
  }

  savedQuotes.value.unshift(newQuote)
  localStorage.setItem('saved_quotes', JSON.stringify(savedQuotes.value.slice(0, 15)))
  notificationStore.success(`Quote #${quoteId} saved! Total: ${money(effectivePredictedPrice.value)}`, 'Quote Saved')
}

const handleOrderBuild = async () => {
  if (!isAllInStock.value) {
    notificationStore.warning(
      `Cannot add to cart: ${outOfStockItems.value.map(i => i.name).join(', ')} is out of stock in your product database. Saved as quote instead.`,
      'Out of Stock in Database'
    )
    handleSaveQuote()
    return
  }

  isOrdering.value = true
  try {
    const buildSpec = {
      id: `RIG-${Date.now().toString(36).toUpperCase()}`,
      tier: buildTier.value,
      resolution: targetResolution.value,
      assembly: assemblyFeeOption.value,
      assemblyFee: assemblyFee.value,
      items: selectedItems.value,
      retailPrice: totalRetailPrice.value,
      mlPredictedPrice: mlPrediction.value?.predicted_price || null,
      totalPrice: effectivePredictedPrice.value,
      fps: estimatedFps.value,
      powerWatts: totalPowerDrawWatts.value,
      monthIndex: monthIndex.value,
      inStock: true,
      extras: {
        os: selectedOS.value,
        warranty: selectedWarranty.value,
        theme: selectedTheme.value,
        cables: selectedCables.value
      },
      createdAt: new Date().toISOString()
    }
    localStorage.setItem('custom_rig_build', JSON.stringify(buildSpec))

    // Add selected in-stock catalog products to cart
    let addedCount = 0
    for (const item of selectedItems.value) {
      if (item.catalogProductId) {
        try {
          await cartStore.addItem(item.catalogProductId, 1)
          addedCount++
        } catch (err: any) {
          console.warn(`Could not add ${item.catalogProductId} to cart:`, err)
        }
      }
    }

    if (addedCount > 0) {
      notificationStore.success(
        `Custom PC configuration (${addedCount} hardware components) added to cart! Redirecting to checkout...`,
        'Custom Rig Ordered'
      )
    } else {
      notificationStore.info('Custom build saved. Redirecting to cart...', 'Custom Rig')
    }

    setTimeout(() => {
      router.push('/cart')
    }, 600)
  } catch (err: any) {
    notificationStore.error('Could not complete custom build order. Please try again.')
  } finally {
    isOrdering.value = false
  }
}

const money = (val: number) => `LKR ${Math.round(val).toLocaleString('en-LK')}`

/* =========================================================
   REAL-TIME PRODUCT DATABASE INVENTORY SYNCHRONIZATION
   ========================================================= */

const isInventoryLoading = ref(false)
const isInventorySynced = ref(false)
const inventoryLastSynced = ref<string | null>(null)
const inventorySyncError = ref<string | null>(null)

async function syncDatabaseInventory() {
  isInventoryLoading.value = true
  inventorySyncError.value = null
  try {
    const updatedCategories = await customBuildService.syncCatalogStock(categories.value)
    // Reassign ref to trigger full reactivity in selectedItems & outOfStockItems
    categories.value = updatedCategories
    triggerRef(categories)
    isInventorySynced.value = true
    inventoryLastSynced.value = new Date().toLocaleTimeString('en-LK', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
    console.log('[Inventory Sync] Real product database inventory synced via customBuildService.')
  } catch (err: any) {
    console.error('Failed to sync inventory from database:', err)
    inventorySyncError.value = err?.message || 'Inventory sync failed'
  } finally {
    isInventoryLoading.value = false
  }
}

onMounted(async () => {
  loadSavedQuotes()
  fetchMLPrediction()
  await syncDatabaseInventory()
})
</script>

<template>
  <div class="relative min-h-screen overflow-x-hidden bg-slate-100 text-slate-900 pb-20">

    <!-- BACKGROUND TEXTURE (LIGHT & FROSTED) -->
    <div class="fixed inset-0 pointer-events-none opacity-[0.22] bg-cover bg-center"
      :style="{ backgroundImage: `url(${backgroundImage})` }"></div>
    <div class="fixed inset-0 pointer-events-none bg-gradient-to-b from-white/90 via-slate-100/95 to-slate-100"></div>

    <!-- AMBIENT GLOW -->
    <div class="pointer-events-none fixed -top-40 right-0 w-96 h-96 rounded-full bg-blue-500/10 blur-3xl"></div>
    <div class="pointer-events-none fixed top-1/2 -left-40 w-96 h-96 rounded-full bg-cyan-400/10 blur-3xl"></div>

    <!-- MAIN CONTAINER -->
    <main class="relative z-10 w-full px-4 sm:px-6 lg:px-8 pt-6">

      <!-- ===================================================
           HERO & CONTROLS HEADER
      ==================================================== -->
      <header class="mb-6">
        <div class="rounded-3xl border border-white/90 bg-white/80 p-6 sm:p-8 shadow-xl shadow-slate-300/20 backdrop-blur-2xl">
          
          <div class="flex flex-col gap-6 xl:flex-row xl:items-center xl:justify-between">
            <!-- Left Info -->
            <div class="max-w-3xl">
              <div class="inline-flex items-center gap-2 rounded-full border border-blue-200 bg-blue-50 px-3.5 py-1.5 shadow-sm">
                <span class="relative flex h-2 w-2">
                  <span class="absolute inline-flex h-full w-full animate-ping rounded-full bg-blue-400 opacity-75"></span>
                  <span class="relative inline-flex h-2 w-2 rounded-full bg-blue-600"></span>
                </span>
                <span class="text-[10px] font-black uppercase tracking-[0.18em] text-blue-700">
                  NexusRigs AI Machine Learning PC Configurator
                </span>
              </div>

              <h1 class="mt-3 text-3xl font-black tracking-tight text-slate-950 sm:text-4xl lg:text-5xl leading-tight">
                Custom PC Builder &
                <span class="bg-gradient-to-r from-blue-600 to-cyan-500 bg-clip-text text-transparent">
                  AI Price Predictor
                </span>
              </h1>

              <p class="mt-2.5 max-w-2xl text-sm leading-relaxed text-slate-500">
                Configure your custom gaming or workstation PC. Our trained machine learning model
                predicts authentic Sri Lankan market prices in real-time with <strong>99.09% R² accuracy</strong>.
              </p>
            </div>

            <!-- Right: Preset Profile Selector -->
            <div class="w-full rounded-2xl border border-white/90 bg-white/90 p-1.5 shadow-sm xl:w-auto">
              <div class="grid grid-cols-3 gap-1">
                <button
                  v-for="tier in ['budget', 'balanced', 'enthusiast'] as const"
                  :key="tier"
                  type="button"
                  @click="applyPreset(tier)"
                  class="min-w-[105px] rounded-xl px-4 py-3 text-left transition-all duration-200"
                  :class="buildTier === tier
                    ? 'bg-blue-600 text-white shadow-md shadow-blue-600/20'
                    : 'text-slate-600 hover:bg-blue-50 hover:text-slate-900'"
                >
                  <span class="block text-xs font-black capitalize">{{ tier }}</span>
                  <span class="mt-1 block text-[9px]" :class="buildTier === tier ? 'text-blue-100' : 'text-slate-400'">
                    {{ tier === 'budget' ? 'Essential 1080p' : tier === 'balanced' ? 'Optimal 1440p' : 'Extreme 4K' }}
                  </span>
                </button>
              </div>
            </div>
          </div>

          <!-- SUB-HEADER BAR: PURPOSE GOALS & ML ENGINE STATUS -->
          <div class="mt-6 flex flex-col gap-4 border-t border-slate-100 pt-5 lg:flex-row lg:items-center lg:justify-between">
            <!-- Goal Preset Chips -->
            <div class="flex flex-wrap items-center gap-2">
              <span class="text-[10px] font-black uppercase tracking-wider text-slate-400 mr-1">Quick Goals:</span>
              <button
                type="button"
                @click="applyGoalPreset('esports')"
                class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 shadow-sm transition hover:border-blue-300 hover:bg-blue-50"
              >
                <Gamepad2 class="h-3.5 w-3.5 text-blue-600" />
                <span>Esports High-FPS</span>
              </button>
              <button
                type="button"
                @click="applyGoalPreset('aaa')"
                class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 shadow-sm transition hover:border-blue-300 hover:bg-blue-50"
              >
                <Flame class="h-3.5 w-3.5 text-orange-500" />
                <span>1440p AAA Ultra</span>
              </button>
              <button
                type="button"
                @click="applyGoalPreset('creator')"
                class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 shadow-sm transition hover:border-blue-300 hover:bg-blue-50"
              >
                <Video class="h-3.5 w-3.5 text-purple-600" />
                <span>4K Content Creator</span>
              </button>
              <button
                type="button"
                @click="applyGoalPreset('ai')"
                class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-xs font-bold text-slate-700 shadow-sm transition hover:border-blue-300 hover:bg-blue-50"
              >
                <BrainCircuit class="h-3.5 w-3.5 text-cyan-600" />
                <span>AI & Deep Learning</span>
              </button>
            </div>

            <!-- Live Engine & Database Indicators -->
            <div class="flex flex-wrap items-center gap-2.5">
              <!-- FastAPI ML Model Indicator -->
              <div v-if="isMlOnline" class="inline-flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-3 py-1.5 text-xs font-bold text-emerald-800 shadow-sm">
                <span class="relative flex h-2 w-2">
                  <span class="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-400 opacity-75"></span>
                  <span class="relative inline-flex h-2 w-2 rounded-full bg-emerald-500"></span>
                </span>
                <span>FastAPI ML Model (R² 0.991)</span>
              </div>
              <div v-else class="inline-flex items-center gap-1.5 rounded-xl border border-amber-200 bg-amber-50 px-3 py-1.5 text-xs font-bold text-amber-800 shadow-sm">
                <span class="h-2 w-2 rounded-full bg-amber-400"></span>
                <span>Retail Calculator (ML Offline)</span>
              </div>

              <!-- Product Database Inventory Status -->
              <div
                v-if="isInventorySynced"
                class="inline-flex items-center gap-2 rounded-xl border border-blue-200 bg-blue-50 px-3 py-1.5 text-xs font-bold text-blue-800 shadow-sm"
              >
                <Database class="h-3.5 w-3.5 text-blue-600" />
                <span>Product DB Stock Live</span>
                <span class="text-[10px] text-blue-600 font-medium">({{ inventoryLastSynced }})</span>
                <button
                  type="button"
                  @click="syncDatabaseInventory"
                  title="Refresh stock levels from product database"
                  class="ml-1 rounded p-0.5 hover:bg-blue-100 transition"
                  :class="{ 'animate-spin': isInventoryLoading }"
                >
                  <RefreshCw class="h-3 w-3 text-blue-600" />
                </button>
              </div>
              <div
                v-else
                class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-slate-100 px-3 py-1.5 text-xs font-bold text-slate-700 shadow-sm"
              >
                <span class="h-2 w-2 rounded-full bg-slate-400 animate-spin"></span>
                <span>Connecting to Product DB...</span>
              </div>
            </div>
          </div>

          <!-- NAVIGATION TABS -->
          <div class="mt-6 flex items-center gap-2 border-t border-slate-100 pt-5">
            <button
              type="button"
              @click="activeTab = 'configure'"
              class="inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-xs font-bold transition-all"
              :class="activeTab === 'configure'
                ? 'bg-blue-600 text-white shadow-md shadow-blue-600/20'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
            >
              <Sliders class="h-4 w-4" />
              <span>1. Component Configurator</span>
            </button>

            <button
              type="button"
              @click="activeTab = 'insights'"
              class="inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-xs font-bold transition-all"
              :class="activeTab === 'insights'
                ? 'bg-blue-600 text-white shadow-md shadow-blue-600/20'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
            >
              <TrendingUp class="h-4 w-4" />
              <span>2. ML Market Analysis & Benchmarks</span>
              <span v-if="mlPrediction" class="rounded-full bg-blue-100 px-1.5 py-0.5 text-[9px] font-black text-blue-700">Live</span>
            </button>

            <button
              type="button"
              @click="activeTab = 'quotes'"
              class="inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-xs font-bold transition-all"
              :class="activeTab === 'quotes'
                ? 'bg-blue-600 text-white shadow-md shadow-blue-600/20'
                : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
            >
              <FileText class="h-4 w-4" />
              <span>3. Saved Builds & Quotes ({{ savedQuotes.length }})</span>
            </button>
          </div>

        </div>
      </header>

      <!-- ===================================================
           TAB 1: COMPONENT CONFIGURATOR
      ==================================================== -->
      <div v-show="activeTab === 'configure'" class="grid w-full items-start gap-6 xl:grid-cols-[minmax(0,1fr)_410px]">
        
        <!-- Left: Options & Components Stack -->
        <div class="min-w-0 space-y-6">

          <!-- MARKET CONDITION & FORECASTING CONTROLLER -->
          <section class="rounded-3xl border border-white/90 bg-white/80 p-5 sm:p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
              <div>
                <div class="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-2.5 py-1 text-[9px] font-black uppercase tracking-wider text-blue-700">
                  <TrendingUp class="h-3 w-3 text-blue-600" />
                  <span>Model Feature: Sri Lanka Hardware Market Index</span>
                </div>
                <h2 class="mt-1.5 text-base font-black text-slate-900">Market Timeline & Economic Inflation Forecast</h2>
                <p class="text-xs text-slate-500">The ML model accounts for dollar exchange rate, import taxes, and market supply seasonality.</p>
              </div>

              <div class="text-right">
                <span class="inline-block rounded-xl border border-blue-200 bg-blue-50 px-3 py-1.5 text-xs font-black text-blue-700 shadow-sm">
                  Month {{ monthIndex }} of 24
                  <span v-if="mlPrediction" class="ml-1 text-slate-500 font-normal">({{ mlPrediction.market_inflation_pct > 0 ? '+' : '' }}{{ mlPrediction.market_inflation_pct }}% Trend)</span>
                </span>
              </div>
            </div>

            <!-- Month Range Slider -->
            <div class="mt-5">
              <input
                type="range"
                min="0"
                max="24"
                v-model.number="monthIndex"
                class="w-full h-2 bg-slate-200 rounded-lg appearance-none cursor-pointer accent-blue-600"
              />
              <div class="mt-2 flex justify-between text-[10px] font-bold text-slate-400">
                <span>Month 0 (Historical)</span>
                <span>Month 12 (Baseline)</span>
                <span class="text-blue-600">Month 23 (Current Sri Lankan Market)</span>
                <span>Month 24 (Next Quarter)</span>
              </div>
            </div>

            <!-- Quick Timeline Buttons -->
            <div class="mt-3.5 flex flex-wrap gap-2">
              <button
                type="button"
                @click="monthIndex = 23"
                class="rounded-lg border px-2.5 py-1 text-[11px] font-bold transition"
                :class="monthIndex === 23 ? 'border-blue-300 bg-blue-50 text-blue-700' : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'"
              >
                ● Current Sri Lanka Market (Month 23)
              </button>
              <button
                type="button"
                @click="monthIndex = 24"
                class="rounded-lg border px-2.5 py-1 text-[11px] font-bold transition"
                :class="monthIndex === 24 ? 'border-blue-300 bg-blue-50 text-blue-700' : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'"
              >
                Q1 2026 Forward Forecast (Month 24)
              </button>
              <button
                type="button"
                @click="monthIndex = 12"
                class="rounded-lg border px-2.5 py-1 text-[11px] font-bold transition"
                :class="monthIndex === 12 ? 'border-blue-300 bg-blue-50 text-blue-700' : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'"
              >
                12-Month Baseline Index
              </button>
            </div>
          </section>

          <!-- CORE HARDWARE COMPONENT SECTIONS (THE 7 TRAINED CATEGORIES) -->
          <section
            v-for="cat in categories"
            :key="cat.key"
            class="overflow-hidden rounded-3xl border border-white/90 bg-white/80 shadow-xl shadow-slate-300/20 backdrop-blur-xl"
          >
            <!-- Category Header -->
            <div class="flex items-center justify-between border-b border-slate-100 px-6 py-4">
              <div class="flex items-center gap-3">
                <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
                  <component :is="cat.icon" class="h-5 w-5" />
                </div>
                <div>
                  <h2 class="text-sm font-black text-slate-900">{{ cat.label }}</h2>
                  <p class="text-[10px] text-slate-400">{{ cat.subtitle }}</p>
                </div>
              </div>

              <span class="rounded-full border border-blue-100 bg-blue-50 px-2.5 py-1 text-[10px] font-bold text-blue-700">
                {{ cat.options.length }} Model Tiers
              </span>
            </div>

            <!-- Options Grid -->
            <div
              class="grid gap-3.5 p-5 sm:grid-cols-2"
              :class="cat.options.length === 3 ? 'lg:grid-cols-3' : 'lg:grid-cols-2'"
            >
              <button
                v-for="opt in cat.options"
                :key="opt.id"
                type="button"
                @click="selections[cat.key] = opt.id"
                class="group relative flex flex-col justify-between rounded-2xl border p-4 text-left transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-blue-400"
                :class="selections[cat.key] === opt.id
                  ? 'border-blue-400 bg-blue-50/70 shadow-md shadow-blue-500/10 ring-1 ring-blue-400'
                  : 'border-white/90 bg-white/70 hover:border-blue-200 hover:bg-white/90 hover:shadow-sm'"
              >
                <!-- Top Accent Line -->
                <div
                  v-if="selections[cat.key] === opt.id"
                  class="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-blue-600 to-cyan-500 rounded-t-2xl"
                ></div>

                <div>
                  <!-- Radio & Title -->
                  <div class="flex items-start justify-between gap-2.5">
                    <div class="flex items-start gap-2.5 min-w-0">
                      <div
                        class="mt-0.5 flex h-4 w-4 shrink-0 items-center justify-center rounded-full border-2"
                        :class="selections[cat.key] === opt.id ? 'border-blue-600 bg-blue-600' : 'border-slate-300 bg-white'"
                      >
                        <div v-if="selections[cat.key] === opt.id" class="h-1.5 w-1.5 rounded-full bg-white"></div>
                      </div>

                      <div class="min-w-0">
                        <p class="text-xs font-black text-slate-900 leading-snug">{{ opt.name }}</p>
                        <p v-if="opt.specLabel" class="mt-1 text-[10px] font-semibold text-blue-600">{{ opt.specLabel }}</p>
                      </div>
                    </div>
                  </div>

                  <p v-if="opt.description" class="mt-2 text-[10px] leading-relaxed text-slate-500">
                    {{ opt.description }}
                  </p>

                  <!-- Performance Bar -->
                  <div class="mt-3 border-t border-slate-100 pt-2.5">
                    <div class="flex items-center justify-between text-[9px]">
                      <span class="font-bold text-slate-400 uppercase tracking-wider">Benchmark</span>
                      <span class="font-black" :class="selections[cat.key] === opt.id ? 'text-blue-600' : 'text-slate-500'">
                        {{ opt.perfScore }}/100
                      </span>
                    </div>
                    <div class="mt-1.5 h-1.5 w-full overflow-hidden rounded-full bg-slate-200">
                      <div
                        class="h-full rounded-full transition-all duration-300"
                        :class="selections[cat.key] === opt.id ? 'bg-gradient-to-r from-blue-600 to-cyan-500' : 'bg-slate-300'"
                        :style="{ width: `${opt.perfScore}%` }"
                      ></div>
                    </div>
                  </div>
                </div>

                <!-- Footer: Price, Watts & Stock Level -->
                <div class="mt-3.5 flex items-center justify-between border-t border-slate-100 pt-2.5">
                  <div class="flex flex-wrap items-center gap-1.5">
                    <span class="text-[9px] font-semibold text-slate-400">
                      {{ opt.watts ? `${opt.watts}W` : 'PSU' }}
                    </span>
                    <!-- LIVE DATABASE STOCK BADGE -->
                    <span
                      v-if="!opt.inDatabase"
                      class="rounded-md px-1.5 py-0.5 text-[8px] font-extrabold bg-slate-100 text-slate-500 border border-slate-200"
                    >
                      ✕ Not in Product Database
                    </span>
                    <span
                      v-else-if="opt.stockQty > 0"
                      class="rounded-md px-1.5 py-0.5 text-[8px] font-extrabold bg-emerald-50 text-emerald-700 border border-emerald-200 flex items-center gap-1"
                    >
                      <span class="h-1.5 w-1.5 rounded-full bg-emerald-500 animate-pulse"></span>
                      In Stock ({{ opt.stockQty }} in DB: {{ opt.catalogProductId }})
                    </span>
                    <span
                      v-else
                      class="rounded-md px-1.5 py-0.5 text-[8px] font-extrabold bg-amber-50 text-amber-800 border border-amber-300 flex items-center gap-1"
                    >
                      <span class="h-1.5 w-1.5 rounded-full bg-amber-500"></span>
                      Out of Stock in DB (Quote Only: {{ opt.catalogProductId }})
                    </span>
                  </div>

                  <span class="text-xs font-black text-slate-900">{{ money(opt.price) }}</span>
                </div>
              </button>
            </div>
          </section>

          <!-- TARGET RESOLUTION & GAMING PREFERENCE -->
          <section class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div class="flex items-center justify-between">
              <div>
                <p class="text-[9px] font-black uppercase tracking-wider text-blue-600">Model Feature: Resolution</p>
                <h2 class="mt-1 text-sm font-black text-slate-900">Target Gaming Resolution</h2>
                <p class="mt-0.5 text-[10px] text-slate-400">Directly drives the model's FPS & performance scaling</p>
              </div>
              <span class="rounded-full bg-blue-50 border border-blue-200 px-3 py-1 text-xs font-black text-blue-700">
                {{ targetResolution.toUpperCase() }}
              </span>
            </div>

            <div class="mt-4 grid grid-cols-3 gap-3">
              <button
                v-for="res in ['1080p', '1440p', '4k'] as const"
                :key="res"
                type="button"
                @click="targetResolution = res"
                class="rounded-2xl border p-4 text-left transition-all"
                :class="targetResolution === res
                  ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400'
                  : 'border-slate-200 bg-white hover:border-blue-200 hover:bg-slate-50'"
              >
                <div class="flex items-center justify-between">
                  <span class="text-xs font-black" :class="targetResolution === res ? 'text-blue-700' : 'text-slate-800'">
                    {{ res }}
                  </span>
                  <div
                    class="h-3.5 w-3.5 rounded-full border-2 flex items-center justify-center"
                    :class="targetResolution === res ? 'border-blue-600 bg-blue-600' : 'border-slate-300 bg-white'"
                  >
                    <div v-if="targetResolution === res" class="h-1 w-1 rounded-full bg-white"></div>
                  </div>
                </div>
                <p class="mt-1.5 text-[9px] text-slate-400">
                  {{ res === '1080p' ? 'Full HD High-Refresh' : res === '1440p' ? 'QHD High Definition' : 'Ultra HD Maximum' }}
                </p>
              </button>
            </div>
          </section>

          <!-- ASSEMBLY SERVICE -->
          <section class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div>
              <p class="text-[9px] font-black uppercase tracking-wider text-blue-600">Model Feature: Assembly</p>
              <h2 class="mt-1 text-sm font-black text-slate-900">Assembly & Stress Testing Service</h2>
              <p class="mt-0.5 text-[10px] text-slate-400">Choose between DIY component delivery or professional turnkey build</p>
            </div>

            <div class="mt-4 grid gap-3 sm:grid-cols-2">
              <button
                type="button"
                @click="assemblyFeeOption = 'diy'"
                class="rounded-2xl border p-4 text-left transition-all"
                :class="assemblyFeeOption === 'diy'
                  ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400'
                  : 'border-slate-200 bg-white hover:border-blue-200 hover:bg-slate-50'"
              >
                <div class="flex items-center justify-between">
                  <div class="flex items-center gap-3">
                    <div class="flex h-8 w-8 items-center justify-center rounded-xl bg-slate-100 text-slate-600">
                      <Briefcase class="h-4 w-4" />
                    </div>
                    <div>
                      <p class="text-xs font-black text-slate-900">Build It Yourself (DIY)</p>
                      <p class="text-[10px] text-slate-400">Boxed parts delivered to your door</p>
                    </div>
                  </div>
                  <span class="text-xs font-black text-slate-500">Free</span>
                </div>
              </button>

              <button
                type="button"
                @click="assemblyFeeOption = 'pro'"
                class="rounded-2xl border p-4 text-left transition-all"
                :class="assemblyFeeOption === 'pro'
                  ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400'
                  : 'border-slate-200 bg-white hover:border-blue-200 hover:bg-slate-50'"
              >
                <div class="flex items-center justify-between">
                  <div class="flex items-center gap-3">
                    <div class="flex h-8 w-8 items-center justify-center rounded-xl bg-blue-600 text-white shadow-sm shadow-blue-500/20">
                      <CheckCircle2 class="h-4 w-4" />
                    </div>
                    <div>
                      <p class="text-xs font-black text-slate-900">Pro Assembly & 24H Burn-In</p>
                      <p class="text-[10px] text-slate-400">BIOS flashed, thermals stress-tested</p>
                    </div>
                  </div>
                  <span class="text-xs font-black text-blue-600">LKR 7,500</span>
                </div>
              </button>
            </div>
          </section>

          <!-- MORE OPTIONS: OPERATING SYSTEM, EXTENDED WARRANTY, AESTHETICS -->
          <section class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div class="border-b border-slate-100 pb-4">
              <span class="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-2.5 py-0.5 text-[9px] font-black uppercase tracking-wider text-blue-700">
                <Sparkles class="h-3 w-3 text-blue-600" />
                <span>Custom Rigs Finishing Options</span>
              </span>
              <h2 class="mt-2 text-base font-black text-slate-900">Software, Warranty & Aesthetic Customizations</h2>
              <p class="text-xs text-slate-500">Fine-tune the operating system, care package, and aesthetics of your build.</p>
            </div>

            <!-- Operating System -->
            <div class="mt-5">
              <label class="block text-xs font-black text-slate-800 mb-2">Operating System (Pre-Installed & Activated):</label>
              <div class="grid gap-2.5 sm:grid-cols-3">
                <button
                  v-for="os in osOptions"
                  :key="os.id"
                  type="button"
                  @click="selectedOS = os.id"
                  class="rounded-xl border p-3 text-left transition"
                  :class="selectedOS === os.id ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400' : 'border-slate-200 bg-white hover:bg-slate-50'"
                >
                  <div class="flex justify-between items-center">
                    <span class="text-xs font-bold text-slate-900">{{ os.name }}</span>
                    <span class="text-[11px] font-black text-blue-600">{{ os.price ? money(os.price) : 'Included' }}</span>
                  </div>
                  <p class="mt-1 text-[9px] text-slate-400">{{ os.desc }}</p>
                </button>
              </div>
            </div>

            <!-- Extended Warranty -->
            <div class="mt-5">
              <label class="block text-xs font-black text-slate-800 mb-2">Protection & Service Package:</label>
              <div class="grid gap-2.5 sm:grid-cols-3">
                <button
                  v-for="war in warrantyOptions"
                  :key="war.id"
                  type="button"
                  @click="selectedWarranty = war.id"
                  class="rounded-xl border p-3 text-left transition"
                  :class="selectedWarranty === war.id ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400' : 'border-slate-200 bg-white hover:bg-slate-50'"
                >
                  <div class="flex justify-between items-center">
                    <span class="text-xs font-bold text-slate-900">{{ war.name }}</span>
                    <span class="text-[11px] font-black text-blue-600">{{ war.price ? money(war.price) : 'Free' }}</span>
                  </div>
                  <p class="mt-1 text-[9px] text-slate-400">{{ war.desc }}</p>
                </button>
              </div>
            </div>

            <!-- Chassis Theme & Cables -->
            <div class="mt-5 grid gap-4 sm:grid-cols-2">
              <div>
                <label class="block text-xs font-black text-slate-800 mb-2">Chassis Color Theme:</label>
                <div class="space-y-2">
                  <button
                    v-for="th in themeOptions"
                    :key="th.id"
                    type="button"
                    @click="selectedTheme = th.id"
                    class="w-full flex items-center justify-between rounded-xl border p-2.5 text-left transition"
                    :class="selectedTheme === th.id ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400' : 'border-slate-200 bg-white hover:bg-slate-50'"
                  >
                    <div>
                      <p class="text-xs font-bold text-slate-900">{{ th.name }}</p>
                      <p class="text-[9px] text-slate-400">{{ th.desc }}</p>
                    </div>
                    <span class="text-[11px] font-black text-blue-600">{{ th.price ? money(th.price) : 'Free' }}</span>
                  </button>
                </div>
              </div>

              <div>
                <label class="block text-xs font-black text-slate-800 mb-2">Custom Braided Cables & Thermal Paste:</label>
                <div class="space-y-2">
                  <button
                    v-for="cb in cableOptions"
                    :key="cb.id"
                    type="button"
                    @click="selectedCables = cb.id"
                    class="w-full flex items-center justify-between rounded-xl border p-2.5 text-left transition"
                    :class="selectedCables === cb.id ? 'border-blue-400 bg-blue-50/80 shadow-sm ring-1 ring-blue-400' : 'border-slate-200 bg-white hover:bg-slate-50'"
                  >
                    <div>
                      <p class="text-xs font-bold text-slate-900">{{ cb.name }}</p>
                      <p class="text-[9px] text-slate-400">{{ cb.desc }}</p>
                    </div>
                    <span class="text-[11px] font-black text-blue-600">{{ cb.price ? money(cb.price) : 'Free' }}</span>
                  </button>
                </div>
              </div>
            </div>
          </section>

        </div>

        <!-- Right: Sticky Live ML Valuation & Build Summary -->
        <aside class="xl:sticky xl:top-6 xl:self-start">
          <div class="overflow-hidden rounded-3xl border border-white/90 bg-white/85 shadow-2xl shadow-slate-300/25 backdrop-blur-2xl">
            
            <!-- Top Gradient Bar -->
            <div class="h-1.5 bg-gradient-to-r from-blue-600 via-cyan-500 to-indigo-500"></div>

            <!-- PRIMARY ML PREDICTION HEADER -->
            <div class="border-b border-slate-100 p-6 bg-gradient-to-b from-blue-50/30 to-transparent">
              <div class="flex items-start justify-between">
                <div>
                  <div class="flex items-center gap-2">
                    <span class="inline-flex items-center gap-1.5 rounded-full border border-blue-200 bg-blue-100/70 px-2.5 py-0.5 text-[9px] font-black uppercase tracking-wider text-blue-800">
                      <Sparkles class="h-2.5 w-2.5 text-blue-600" />
                      {{ mlPrediction ? 'AI Predicted Market Price' : 'Build Cost Summary' }}
                    </span>
                    <span v-if="isMlLoading" class="text-[9px] font-bold text-blue-500 animate-pulse">Calculating ML...</span>
                  </div>

                  <div
                    class="mt-3 text-3xl font-black tracking-tight text-slate-950 sm:text-4xl transition-opacity duration-200"
                    :class="{ 'opacity-60': isMlLoading }"
                  >
                    {{ money(effectivePredictedPrice) }}
                  </div>

                  <div class="mt-2 space-y-1">
                    <p class="text-[11px] text-slate-500">
                      Predicted Market Range:
                      <span class="font-bold text-slate-800">
                        {{ money(effectiveRangeLow) }} – {{ money(effectiveRangeHigh) }}
                      </span>
                    </p>
                    <p v-if="mlPrediction" class="text-[9px] font-semibold text-emerald-600 flex items-center gap-1.5">
                      <CheckCircle2 class="h-3 w-3 text-emerald-600" />
                      <span>96.7% Confidence • R² 0.9909 Regressor (±3.27% MAPE)</span>
                    </p>
                  </div>

                  <!-- Retail Sum Transparency Card -->
                  <div class="mt-4 flex items-center justify-between rounded-xl border border-slate-200/80 bg-slate-50/90 px-3.5 py-2.5 text-[11px]">
                    <span class="font-medium text-slate-500">Component Retail Sum + Extras:</span>
                    <span class="font-bold text-slate-900">{{ money(totalRetailPrice) }}</span>
                  </div>
                </div>

                <div class="flex h-11 w-11 items-center justify-center rounded-2xl bg-blue-600 text-white shadow-md shadow-blue-500/20">
                  <Cpu class="h-6 w-6" />
                </div>
              </div>
            </div>

            <!-- STATS (FPS & BENCHMARK) -->
            <div class="grid grid-cols-2 border-b border-slate-100 bg-white/50">
              <div class="px-5 py-4">
                <p class="text-[9px] font-black uppercase tracking-wider text-slate-400">Estimated Framerate</p>
                <p class="mt-1 text-2xl font-black text-slate-950">{{ estimatedFps }} FPS</p>
                <p class="text-[10px] text-slate-400">at {{ targetResolution.toUpperCase() }} resolution</p>
              </div>

              <div class="border-l border-slate-100 px-5 py-4">
                <p class="text-[9px] font-black uppercase tracking-wider text-slate-400">Performance Index</p>
                <p class="mt-1 text-2xl font-black text-slate-950">{{ systemPerformanceScore }}/100</p>
                <p class="text-[10px] text-slate-400">overall system benchmark</p>
              </div>
            </div>

            <!-- POWER & PSU HEADROOM -->
            <div class="border-b border-slate-100 p-5">
              <div class="flex items-center justify-between text-xs">
                <div>
                  <p class="text-[9px] font-black uppercase tracking-wider text-slate-400">Estimated Power Draw</p>
                  <p class="mt-0.5 text-xs font-black text-slate-800">
                    {{ totalPowerDrawWatts }}W <span class="text-slate-400 font-normal">/ {{ selectedPsuCapacity }}W PSU</span>
                  </p>
                </div>
                <span
                  class="rounded-full px-2.5 py-1 text-[8px] font-black"
                  :class="isPowerAdequate ? 'bg-emerald-100 text-emerald-700' : 'bg-red-100 text-red-700'"
                >
                  {{ isPowerAdequate ? 'HEALTHY HEADROOM' : 'UPGRADE PSU' }}
                </span>
              </div>

              <div class="mt-2.5 h-1.5 overflow-hidden rounded-full bg-slate-200">
                <div
                  class="h-full rounded-full transition-all duration-300"
                  :class="isPowerAdequate ? 'bg-gradient-to-r from-blue-600 to-cyan-500' : 'bg-red-500'"
                  :style="{ width: `${powerPercent}%` }"
                ></div>
              </div>
              <div class="mt-1.5 flex justify-between text-[9px] text-slate-400">
                <span>{{ Math.round(powerPercent) }}% PSU Load</span>
                <span>{{ recommendedPsuWattage }}W Recommended</span>
              </div>
            </div>

            <!-- HARDWARE SYNERGY & BOTTLENECK ADVISOR -->
            <div v-if="mlPrediction?.bottleneck" class="border-b border-slate-100 bg-slate-50/70 p-4">
              <div class="flex items-start gap-2.5">
                <CheckCircle2 v-if="mlPrediction.bottleneck.status.includes('Optimal')" class="h-4 w-4 text-emerald-600 mt-0.5 shrink-0" />
                <AlertTriangle v-else class="h-4 w-4 text-amber-500 mt-0.5 shrink-0" />
                <div>
                  <p class="text-xs font-black text-slate-800">{{ mlPrediction.bottleneck.status }}</p>
                  <p class="mt-0.5 text-[10px] text-slate-500 leading-normal">{{ mlPrediction.bottleneck.note }}</p>
                </div>
              </div>
            </div>

            <!-- WAREHOUSE STOCK STATUS BANNER -->
            <div class="border-b border-slate-100 p-4">
              <div v-if="isAllInStock" class="flex items-center gap-2.5 rounded-2xl border border-emerald-200 bg-emerald-50/90 p-3 text-xs text-emerald-900">
                <PackageCheck class="h-5 w-5 shrink-0 text-emerald-600" />
                <div>
                  <p class="font-black text-emerald-950">All {{ selectedItems.length }} Components In Stock in Database</p>
                  <p class="text-[10px] text-emerald-700 font-medium">Verified in live MySQL product database. Ready for direct order & fast turnkey assembly.</p>
                </div>
              </div>

              <div v-else class="rounded-2xl border border-amber-300 bg-amber-50/95 p-3.5 text-xs text-amber-950 space-y-2">
                <div class="flex items-center gap-2 font-black text-amber-950">
                  <PackageX class="h-5 w-5 shrink-0 text-amber-600" />
                  <span>Component(s) Out of Stock in DB (Quote Only)</span>
                </div>
                <div class="text-[11px] text-amber-900 leading-normal space-y-1">
                  <p>The following selected component(s) are currently unavailable in your product database:</p>
                  <ul class="space-y-0.5 pl-2 font-black text-amber-950">
                    <li v-for="item in outOfStockItems" :key="item.id" class="flex items-center gap-1.5">
                      <span class="text-amber-600">•</span>
                      <span>{{ item.name }}</span>
                      <span class="font-normal text-[10px] text-amber-800">
                        ({{ !item.inDatabase ? 'Not in DB' : '0 units in stock' }}: {{ item.catalogProductId }})
                      </span>
                    </li>
                  </ul>
                </div>
                <p class="text-[10px] text-amber-800/90 font-semibold bg-amber-100/70 p-2 rounded-xl border border-amber-200">
                  🔒 Direct Add to Cart is locked because items are out of stock in your product database. You can save this build as a Quote for procurement.
                </p>
              </div>
            </div>

            <!-- ITEMIZED SELECTION SUMMARY -->
            <div class="p-5">
              <div class="mb-3 flex items-center justify-between">
                <p class="text-xs font-black text-slate-900">Selected Components</p>
                <span class="rounded-full bg-slate-100 px-2 py-0.5 text-[9px] font-bold text-slate-500">
                  {{ selectedItems.length }} items
                </span>
              </div>

              <div class="max-h-[220px] overflow-y-auto rounded-2xl border border-slate-200/80 bg-slate-50/60 divide-y divide-slate-100">
                <div
                  v-for="item in selectedItems"
                  :key="item.id"
                  class="flex items-center justify-between gap-3 px-3 py-2 text-[10px]"
                >
                  <div class="min-w-0">
                    <div class="flex items-center gap-1.5">
                      <p class="text-[8px] font-black uppercase text-blue-600">{{ item.cat }}</p>
                      <span
                        class="text-[7px] font-bold px-1 rounded"
                        :class="item.inDatabase && item.stockQty > 0 ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800'"
                      >
                        {{ !item.inDatabase ? 'Not in DB' : item.stockQty > 0 ? `In Stock (${item.stockQty})` : 'Out of Stock (0)' }}
                      </span>
                      <span v-if="item.catalogProductId" class="text-[7px] text-slate-400 font-mono">
                        {{ item.catalogProductId }}
                      </span>
                    </div>
                    <p class="truncate font-bold text-slate-800">{{ item.name }}</p>
                  </div>
                  <span class="shrink-0 font-bold text-slate-900">{{ money(item.price) }}</span>
                </div>

                <!-- Extra Options Row -->
                <div v-if="extrasPrice > 0" class="flex items-center justify-between gap-3 px-3 py-2 text-[10px] bg-blue-50/40">
                  <div>
                    <p class="text-[8px] font-black uppercase text-blue-600">Custom Options</p>
                    <p class="font-bold text-slate-800">OS, Care Package & Cable Mods</p>
                  </div>
                  <span class="font-bold text-blue-700">+{{ money(extrasPrice) }}</span>
                </div>
              </div>
            </div>

            <!-- ACTIONS (DYNAMIC ADD TO CART VS SAVE QUOTE ONLY) -->
            <div class="border-t border-slate-100 bg-slate-50/80 p-5 space-y-2.5">
              
              <!-- IF ALL IN STOCK: ENABLE ADD TO CART -->
              <PrimaryButton
                v-if="isAllInStock"
                variant="cyan"
                size="lg"
                class="w-full shadow-lg shadow-cyan-500/20"
                :disabled="isOrdering"
                @click="handleOrderBuild"
              >
                {{ isOrdering ? 'Adding Build to Cart...' : 'Add to Cart (Order Custom Rig)' }}
              </PrimaryButton>

              <!-- IF ANY OUT OF STOCK: SAVE QUOTE ONLY -->
              <button
                v-else
                type="button"
                @click="handleSaveQuote"
                class="w-full rounded-2xl bg-gradient-to-r from-amber-500 to-amber-600 py-3.5 px-4 text-xs font-black text-white shadow-lg shadow-amber-500/25 transition hover:from-amber-600 hover:to-amber-700 flex items-center justify-center gap-2"
              >
                <FileText class="h-4 w-4" />
                <span>Save Quote Only (Item Out of Stock in DB)</span>
              </button>

              <div class="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  @click="handleSaveQuote"
                  class="rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-xs font-bold text-slate-700 shadow-sm transition hover:bg-slate-50"
                >
                  Save Quote
                </button>
                <button
                  type="button"
                  @click="showQuoteModal = true"
                  class="rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-xs font-bold text-slate-700 shadow-sm transition hover:bg-slate-50"
                >
                  Print / Invoice
                </button>
              </div>

              <p v-if="!isAllInStock" class="text-center text-[10px] font-bold text-amber-700 pt-0.5">
                *Direct cart checkout unavailable because items are out of stock. Save as quote for backorder.
              </p>
              <p v-else class="text-center text-[9px] text-slate-400 pt-1">
                All components available. Fast turnkey assembly within 24–48 hours.
              </p>
            </div>

          </div>
        </aside>

      </div>

      <!-- ===================================================
           TAB 2: ML MARKET INSIGHTS & GAME BENCHMARKS
      ==================================================== -->
      <div v-show="activeTab === 'insights'" class="space-y-6">
        
        <!-- Top Metrics Cards -->
        <div class="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          <div class="rounded-3xl border border-white/90 bg-white/80 p-5 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <span class="text-[10px] font-black uppercase tracking-wider text-slate-400">ML Regressor Model</span>
            <p class="mt-1 text-lg font-black text-slate-900">Gradient Boosting</p>
            <p class="mt-1 text-xs text-emerald-600 font-bold">99.09% R² Correlation</p>
          </div>

          <div class="rounded-3xl border border-white/90 bg-white/80 p-5 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <span class="text-[10px] font-black uppercase tracking-wider text-slate-400">Mean Absolute Error</span>
            <p class="mt-1 text-lg font-black text-slate-900">±3.27% MAPE</p>
            <p class="mt-1 text-xs text-slate-500">Low ~36,776 LKR variance</p>
          </div>

          <div class="rounded-3xl border border-white/90 bg-white/80 p-5 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <span class="text-[10px] font-black uppercase tracking-wider text-slate-400">Dataset Samples</span>
            <p class="mt-1 text-lg font-black text-slate-900">6,000 Configurations</p>
            <p class="mt-1 text-xs text-slate-500">Real LK market variations</p>
          </div>

          <div class="rounded-3xl border border-white/90 bg-white/80 p-5 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <span class="text-[10px] font-black uppercase tracking-wider text-slate-400">Active Market Month</span>
            <p class="mt-1 text-lg font-black text-slate-900">Month {{ monthIndex }} / 24</p>
            <p class="mt-1 text-xs text-blue-600 font-bold">Index: {{ mlPrediction?.market_index || '1.029' }}x</p>
          </div>
        </div>

        <!-- Component Valuation Contribution Breakdown & Feature Importance -->
        <div class="grid gap-6 lg:grid-cols-2">
          
          <!-- Category Cost Breakdown -->
          <div class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div class="flex items-center justify-between border-b border-slate-100 pb-3 mb-4">
              <div>
                <h3 class="text-sm font-black text-slate-900">Predicted Hardware Value Breakdown</h3>
                <p class="text-[10px] text-slate-400">Estimated value contribution per component in Sri Lanka</p>
              </div>
              <span class="text-xs font-black text-blue-600">{{ money(effectivePredictedPrice) }}</span>
            </div>

            <div v-if="mlPrediction?.breakdown" class="space-y-3">
              <div v-for="(val, catKey) in mlPrediction.breakdown" :key="catKey" class="space-y-1">
                <div class="flex justify-between text-xs">
                  <span class="font-bold text-slate-700 capitalize">{{ catKey }}</span>
                  <span class="font-black text-slate-900">{{ money(val) }}</span>
                </div>
                <div class="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    class="h-full bg-gradient-to-r from-blue-600 to-cyan-500 rounded-full"
                    :style="{ width: `${Math.min(100, (val / mlPrediction.predicted_price) * 100)}%` }"
                  ></div>
                </div>
              </div>
            </div>
          </div>

          <!-- Feature Importance (What Drives PC Price in Sri Lanka) -->
          <div class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
            <div class="border-b border-slate-100 pb-3 mb-4">
              <h3 class="text-sm font-black text-slate-900">Feature Importance Ranking</h3>
              <p class="text-[10px] text-slate-400">Relative impact of each component on total build cost (from Permutation Importance)</p>
            </div>

            <div class="space-y-3.5">
              <div
                v-for="item in mlPrediction?.feature_importance || []"
                :key="item.feature"
                class="space-y-1"
              >
                <div class="flex justify-between text-xs">
                  <span class="font-bold text-slate-800">{{ item.feature }}</span>
                  <span class="font-black text-blue-600">{{ item.share_pct }}% of Price</span>
                </div>
                <div class="h-2 w-full overflow-hidden rounded-full bg-slate-100">
                  <div
                    class="h-full bg-gradient-to-r from-indigo-500 to-blue-500 rounded-full"
                    :style="{ width: `${item.share_pct}%` }"
                  ></div>
                </div>
              </div>
            </div>
          </div>

        </div>

        <!-- Real-Time Game FPS Benchmarks -->
        <div class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
          <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-2 border-b border-slate-100 pb-4 mb-5">
            <div>
              <h3 class="text-base font-black text-slate-900">Estimated In-Game Framerates</h3>
              <p class="text-xs text-slate-500">Estimated average FPS at <strong>{{ targetResolution.toUpperCase() }}</strong> maximum settings.</p>
            </div>
            <div class="flex gap-2">
              <button
                v-for="res in ['1080p', '1440p', '4k'] as const"
                :key="res"
                type="button"
                @click="targetResolution = res"
                class="rounded-xl px-3 py-1.5 text-xs font-bold transition"
                :class="targetResolution === res ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'"
              >
                {{ res }}
              </button>
            </div>
          </div>

          <div class="grid gap-3.5 sm:grid-cols-2 lg:grid-cols-3">
            <div
              v-for="game in gameFpsEstimates"
              :key="game.name"
              class="rounded-2xl border border-slate-200/80 bg-white/90 p-4 shadow-sm"
            >
              <div class="flex justify-between items-start">
                <div>
                  <span class="rounded-md bg-slate-100 px-2 py-0.5 text-[9px] font-bold text-slate-500 uppercase">
                    {{ game.badge }}
                  </span>
                  <h4 class="mt-2 text-xs font-black text-slate-900">{{ game.name }}</h4>
                </div>
                <span class="text-xl font-black text-blue-600">{{ game.fps }} <span class="text-[10px] text-slate-400">FPS</span></span>
              </div>
            </div>
          </div>
        </div>

      </div>

      <!-- ===================================================
           TAB 3: SAVED QUOTES & RIG BUILDS
      ==================================================== -->
      <div v-show="activeTab === 'quotes'" class="space-y-6">
        
        <div class="rounded-3xl border border-white/90 bg-white/80 p-6 shadow-xl shadow-slate-300/20 backdrop-blur-xl">
          <div class="flex items-center justify-between border-b border-slate-100 pb-4 mb-5">
            <div>
              <h3 class="text-base font-black text-slate-900">Saved Custom Rig Quotes</h3>
              <p class="text-xs text-slate-500">Retrieve, load back into configurator, or order previous build snapshots.</p>
            </div>
            <button
              type="button"
              @click="handleSaveQuote"
              class="rounded-xl bg-blue-600 px-4 py-2 text-xs font-bold text-white shadow-sm hover:bg-blue-700"
            >
              + Save Current Rig
            </button>
          </div>

          <div v-if="savedQuotes.length === 0" class="py-12 text-center text-slate-400">
            <FileText class="mx-auto h-12 w-12 text-slate-300" />
            <p class="mt-2 text-sm font-bold text-slate-600">No saved quotes yet.</p>
            <p class="text-xs text-slate-400">Click "Save Quote" on the configurator page to store your build configurations.</p>
          </div>

          <div v-else class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <div
              v-for="q in savedQuotes"
              :key="q.quoteId"
              class="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm space-y-3"
            >
              <div class="flex items-start justify-between">
                <div>
                  <span class="rounded-lg bg-blue-50 px-2 py-1 text-[10px] font-black text-blue-700">
                    Quote #{{ q.quoteId }}
                  </span>
                  <p class="mt-1 text-xs text-slate-400">{{ q.date }}</p>
                </div>
                <button
                  type="button"
                  @click="removeQuote(q.quoteId)"
                  class="text-slate-400 hover:text-red-500"
                >
                  <X class="h-4 w-4" />
                </button>
              </div>

              <div>
                <p class="text-2xl font-black text-slate-900">{{ money(q.totalPrice) }}</p>
                <div class="flex items-center gap-2 mt-1">
                  <span class="text-[10px] text-slate-500">
                    {{ q.tier.toUpperCase() }} • {{ q.resolution.toUpperCase() }}
                  </span>
                  <span
                    class="rounded px-1.5 py-0.5 text-[8px] font-bold"
                    :class="q.inStock !== false ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' : 'bg-amber-50 text-amber-700 border border-amber-300'"
                  >
                    {{ q.inStock !== false ? 'Ready to Order' : 'Quote Only' }}
                  </span>
                </div>
              </div>

              <div class="flex gap-2 border-t border-slate-100 pt-3">
                <button
                  type="button"
                  @click="restoreQuote(q)"
                  class="flex-1 rounded-xl bg-blue-50 px-3 py-2 text-xs font-bold text-blue-700 hover:bg-blue-100"
                >
                  Load Rig
                </button>
                <button
                  type="button"
                  @click="restoreQuote(q); showQuoteModal = true"
                  class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-bold text-slate-600 hover:bg-slate-50"
                >
                  View Invoice
                </button>
              </div>
            </div>
          </div>
        </div>

      </div>

    </main>

    <!-- ===================================================
         INVOICE / PRINTABLE QUOTE MODAL
    ==================================================== -->
    <div
      v-if="showQuoteModal"
      class="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-sm"
    >
      <div class="relative w-full max-w-2xl overflow-hidden rounded-3xl border border-white/90 bg-white p-6 sm:p-8 shadow-2xl">
        
        <div class="flex items-start justify-between border-b border-slate-100 pb-4">
          <div>
            <div class="flex items-center gap-2">
              <span class="h-2 w-2 rounded-full bg-blue-600"></span>
              <span class="text-[10px] font-black uppercase tracking-widest text-blue-700">NexusRigs Computer Systems</span>
            </div>
            <h3 class="mt-1 text-xl font-black text-slate-900">Custom Rig Specification & Price Quote</h3>
          </div>
          <button
            type="button"
            @click="showQuoteModal = false"
            class="rounded-full p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
          >
            <X class="h-5 w-5" />
          </button>
        </div>

        <!-- Printable Body -->
        <div class="mt-5 max-h-[60vh] overflow-y-auto space-y-4 pr-1">
          <div class="flex justify-between text-xs text-slate-500 bg-slate-50 p-3 rounded-xl">
            <div>
              <p><strong>Config Tier:</strong> {{ buildTier.toUpperCase() }}</p>
              <p><strong>Resolution:</strong> {{ targetResolution.toUpperCase() }}</p>
              <p>
                <strong>Stock Availability:</strong>
                <span :class="isAllInStock ? 'text-emerald-600 font-bold ml-1' : 'text-amber-600 font-bold ml-1'">
                  {{ isAllInStock ? 'All Items In Stock' : 'Items On Backorder (Quote Only)' }}
                </span>
              </p>
            </div>
            <div class="text-right">
              <p><strong>Valuation Engine:</strong> Gradient Boosting ML</p>
              <p><strong>Date:</strong> {{ new Date().toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' }) }}</p>
            </div>
          </div>

          <table class="w-full text-left text-xs">
            <thead>
              <tr class="border-b border-slate-200 text-slate-400 font-bold">
                <th class="py-2">Category</th>
                <th class="py-2">Component Selected</th>
                <th class="py-2">Stock</th>
                <th class="py-2 text-right">Price (LKR)</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100">
              <tr v-for="item in selectedItems" :key="item.id">
                <td class="py-2.5 font-bold text-slate-500">{{ item.cat }}</td>
                <td class="py-2.5 font-medium text-slate-900">{{ item.name }}</td>
                <td class="py-2.5">
                  <span
                    class="rounded px-1.5 py-0.5 text-[8px] font-bold"
                    :class="item.stockQty > 0 ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'"
                  >
                    {{ item.stockQty > 0 ? 'In Stock' : 'Out of Stock' }}
                  </span>
                </td>
                <td class="py-2.5 text-right font-black text-slate-900">{{ money(item.price) }}</td>
              </tr>
              <tr v-if="assemblyFeeOption === 'pro'">
                <td class="py-2.5 font-bold text-slate-500">Assembly</td>
                <td class="py-2.5 font-medium text-slate-900">Professional Build & 24H Burn-in Test</td>
                <td class="py-2.5"><span class="text-[8px] font-bold text-emerald-700">Available</span></td>
                <td class="py-2.5 text-right font-black text-slate-900">LKR 7,500</td>
              </tr>
              <tr v-if="extrasPrice > 0">
                <td class="py-2.5 font-bold text-slate-500">Custom Extras</td>
                <td class="py-2.5 font-medium text-slate-900">OS, Care Warranty & Cable Mods</td>
                <td class="py-2.5"><span class="text-[8px] font-bold text-emerald-700">Available</span></td>
                <td class="py-2.5 text-right font-black text-slate-900">{{ money(extrasPrice) }}</td>
              </tr>
            </tbody>
          </table>

          <div class="border-t border-slate-200 pt-4 flex justify-between items-center">
            <div>
              <p class="text-xs text-slate-500">AI Estimated Market Valuation:</p>
              <p class="text-2xl font-black text-blue-600">{{ money(effectivePredictedPrice) }}</p>
              <p class="text-[10px] text-slate-400">Range: {{ money(effectiveRangeLow) }} – {{ money(effectiveRangeHigh) }}</p>
            </div>
            <button
              type="button"
              onclick="window.print()"
              class="inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-xs font-bold text-slate-700 shadow-sm hover:bg-slate-50"
            >
              <Printer class="h-4 w-4" />
              <span>Print Specification</span>
            </button>
          </div>
        </div>

      </div>
    </div>

  </div>
</template>