<script setup lang="ts">
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount,
  watch
} from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../../services/api'
import { useCartStore } from '../../stores/cartStore'
import { useNotificationStore } from '../../stores/notificationStore'
import type { Product } from '../../components/product/ProductCard.vue'
import backgroundImage from '../../assets/images/vecteezy_abstract-blur-shopping-mall_2795585.jpg'
import {
  Flame,
  Zap,
  Tag,
  Clock,
  ShoppingCart,
  CheckCircle2,
  Eye,
  Star,
  Search,
  ArrowRight,
  ShieldCheck,
  Package,
  Layers,
  X,
  Sparkles,
  Percent,
  AlertCircle
} from 'lucide-vue-next'

/* =========================================================
   TYPES
========================================================= */

interface DealProduct extends Product {
  originalPrice: number
  discountPercentage: number
  badgeText: string
  endDate?: string
  features?: string[]
  stockQty?: number
  inStock: boolean
}

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()
const notificationStore = useNotificationStore()

/* =========================================================
   STATE
========================================================= */

const activeTab = ref<'all' | 'flash' | 'clearance' | 'bundles'>('all')
const selectedCategory = ref<string>('All')
const searchQuery = ref('')
const sortBy = ref<'highest' | 'price-low' | 'price-high'>('highest')
const isLoading = ref(false)
const addingToCartId = ref<string | number | null | undefined>(null)

const selectedDeal = ref<DealProduct | null>(null)
const showDealModal = ref(false)

/* =========================================================
   COUNTDOWN TIMER (HOURS, MINUTES, SECONDS)
========================================================= */

const remainingTime = ref({
  hours: 14,
  minutes: 38,
  seconds: 42
})

let countdownTimer: ReturnType<typeof setInterval> | null = null

const startCountdown = () => {
  countdownTimer = setInterval(() => {
    if (remainingTime.value.seconds > 0) {
      remainingTime.value.seconds--
      return
    }
    remainingTime.value.seconds = 59
    if (remainingTime.value.minutes > 0) {
      remainingTime.value.minutes--
      return
    }
    remainingTime.value.minutes = 59
    if (remainingTime.value.hours > 0) {
      remainingTime.value.hours--
      return
    }
    remainingTime.value = {
      hours: 23,
      minutes: 59,
      seconds: 59
    }
  }, 1000)
}

/* =========================================================
   CURATED BASELINE DEALS (100% REAL DATABASE PRODUCT IDs)
========================================================= */

const catalogBaselineDeals: DealProduct[] = [
  {
    id: 'deal-p018',
    productId: 'P018',
    name: 'NVIDIA GeForce RTX 4080 Super 16GB',
    category: 'Graphic Cards',
    price: 200000,
    originalPrice: 245000,
    discountPercentage: 18,
    image: 'https://easypc.com.ph/cdn/shop/files/Asus_TUF_Nvidia_Geforce_RTX_4080_Super_TUF-RTX4080S-O16G-GAMING_16GB_256bit_GDDR6_Videocard-a_2048x.png?v=1718961322',
    rating: 4.9,
    reviewCount: 42,
    inStock: true,
    stockQty: 10,
    badgeText: 'FLASH DEAL',
    features: ['16GB GDDR6X VRAM', 'Ada Lovelace Architecture', 'DLSS 3.5 & Ray Tracing', 'PCIe 4.0 Support']
  },
  {
    id: 'deal-p017',
    productId: 'P017',
    name: 'NVIDIA GeForce RTX 4090 24GB',
    category: 'Graphic Cards',
    price: 240000,
    originalPrice: 290000,
    discountPercentage: 17,
    image: 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTexJzi_C5Pv8ZFD3HRcpqTHH6POHUVsQTUi7L85ynniA&s=10',
    rating: 5.0,
    reviewCount: 88,
    inStock: true,
    stockQty: 4,
    badgeText: 'CLEARANCE',
    features: ['24GB GDDR6X Flagship Memory', 'Extreme 4K/8K Gaming', '3rd Gen RT Cores', 'Titan-Class Performance']
  },
  {
    id: 'deal-p014',
    productId: 'P014',
    name: 'Razer BlackWidow V4 Gaming Keyboard',
    category: 'Gaming',
    price: 38500,
    originalPrice: 46000,
    discountPercentage: 16,
    image: 'https://assets2.razerzone.com/images/pnx.assets/15a61357c60ce56933e11b25f937e271/razer-blackwidow-v4-media-keys-desktop.webp',
    rating: 4.8,
    reviewCount: 39,
    inStock: true,
    stockQty: 7,
    badgeText: 'HOT OFFER',
    features: ['Razer Green Mechanical Switches', 'Chroma RGB Underglow', 'Multi-Function Roller', 'Magnetic Wrist Rest']
  },
  {
    id: 'deal-p010',
    productId: 'P010',
    name: 'Sony WH-1000XM5 Wireless Headphones',
    category: 'Audio',
    price: 95000,
    originalPrice: 115000,
    discountPercentage: 17,
    image: 'https://img.drz.lazcdn.com/static/lk/p/1429e6fa59ba9769575c4a03f50ad939.jpg_720x720q80.jpg',
    rating: 4.9,
    reviewCount: 65,
    inStock: true,
    stockQty: 7,
    badgeText: 'FLASH DEAL',
    features: ['Industry-Leading Active Noise Cancelling', '30-Hour Battery Life', 'Auto NC Optimizer', 'Hi-Res Audio Wireless']
  },
  {
    id: 'deal-p005',
    productId: 'P005',
    name: 'ASUS TUF Gaming F15',
    category: 'Laptops',
    price: 285000,
    originalPrice: 335000,
    discountPercentage: 15,
    image: 'https://www.tulipcom.lk/public/dbimages/product/1697084985_pdt_1.jpg',
    rating: 4.7,
    reviewCount: 34,
    inStock: true,
    stockQty: 19,
    badgeText: 'BUNDLE SAVER',
    features: ['Intel Core i7 Processor', 'GeForce RTX Graphics', '144Hz FHD IPS Display', 'Military-Grade Durability']
  },
  {
    id: 'deal-p016',
    productId: 'P016',
    name: 'Asus Zenbook 14 OLED',
    category: 'Laptops',
    price: 345000,
    originalPrice: 410000,
    discountPercentage: 16,
    image: 'https://luxuryx.lk/storage/stock_images/2608/GepZzugv017JP5xuxT8jMALb7CU3rgMX6JtkYgaW.webp',
    rating: 4.9,
    reviewCount: 22,
    inStock: true,
    stockQty: 8,
    badgeText: 'CLEARANCE',
    features: ['OLED Lumina 3K Display', 'Ryzen AI Processor', 'Ultra-Slim 1.2kg Chassis', '16GB RAM + 1TB SSD']
  }
]

const deals = ref<DealProduct[]>([...catalogBaselineDeals])

/* =========================================================
   FETCH DEALS & CATALOG PRODUCTS FROM BACKEND
========================================================= */

const fetchDeals = async () => {
  isLoading.value = true
  try {
    const [dealsRes, productsRes] = await Promise.allSettled([
      api.get('/deals'),
      api.get('/products')
    ])

    const dealList: any[] = dealsRes.status === 'fulfilled' && dealsRes.value?.data
      ? (Array.isArray(dealsRes.value.data) ? dealsRes.value.data : dealsRes.value.data?.content || [])
      : []

    const productList: any[] = productsRes.status === 'fulfilled' && productsRes.value?.data
      ? (Array.isArray(productsRes.value.data) ? productsRes.value.data : productsRes.value.data?.content || [])
      : []

    // Map products by productId for accurate categories, stock, images & pricing
    const productMap = new Map<string, any>()
    productList.forEach(p => {
      if (p.productId) {
        productMap.set(String(p.productId), p)
      }
    })

    if (dealList.length > 0) {
      const mappedBackendDeals: DealProduct[] = dealList.map((deal: any) => {
        const pid = String(deal.productId || deal.dealId)
        const matchedProd = productMap.get(pid)

        const originalPrice = Number(deal.productOriginalPrice || matchedProd?.price || 0)
        const discountPercentage = Number(deal.discountPercentage || 12)
        const discountedPrice = discountPercentage > 0
          ? Math.round(originalPrice * (1 - discountPercentage / 100))
          : originalPrice

        const stock = matchedProd ? Number(matchedProd.stockQty ?? matchedProd.stockQuantity ?? 1) : 5
        const category = matchedProd?.categoryName || matchedProd?.category || 'Special Deals'
        const image = deal.productImage || matchedProd?.images?.[0] || 'https://images.unsplash.com/photo-1587202372775-e229f172b9d7?w=600&q=80'

        return {
          id: `deal-${pid}`,
          productId: pid,
          name: deal.productName || matchedProd?.name || 'Exclusive Promotional Product',
          category,
          price: discountedPrice > 0 ? discountedPrice : originalPrice,
          originalPrice: originalPrice > 0 ? originalPrice : Math.round(discountedPrice * 1.2),
          discountPercentage: discountPercentage > 0 ? discountPercentage : 12,
          image,
          rating: 4.9,
          reviewCount: 38,
          inStock: stock > 0,
          stockQty: stock,
          badgeText: deal.badgeText || 'FLASH DEAL',
          endDate: deal.endDate,
          features: matchedProd?.discription
            ? [matchedProd.discription.slice(0, 60)]
            : ['Official Manufacturer Warranty', 'Guaranteed Genuine Hardware', 'Fast Safe Delivery']
        }
      })

      // Merge backend deals with verified baseline drops that are not already listed
      const backendPids = new Set(mappedBackendDeals.map(d => d.productId))
      const supplemental = catalogBaselineDeals
        .filter(d => !backendPids.has(d.productId))
        .map(d => {
          const matchedProd = productMap.get(String(d.productId || ''))
          if (matchedProd) {
            const stock = Number(matchedProd.stockQty ?? matchedProd.stockQuantity ?? d.stockQty ?? 5)
            return {
              ...d,
              stockQty: stock,
              inStock: stock > 0,
              image: matchedProd.images?.[0] || d.image,
              category: matchedProd.categoryName || d.category
            }
          }
          return d
        })

      deals.value = [...mappedBackendDeals, ...supplemental]
    } else {
      // If /deals empty, enrich baseline items with catalog stock
      deals.value = catalogBaselineDeals.map(d => {
        const matchedProd = productMap.get(String(d.productId || ''))
        if (matchedProd) {
          const stock = Number(matchedProd.stockQty ?? matchedProd.stockQuantity ?? d.stockQty ?? 5)
          return {
            ...d,
            stockQty: stock,
            inStock: stock > 0,
            image: matchedProd.images?.[0] || d.image,
            category: matchedProd.categoryName || d.category
          }
        }
        return d
      })
    }
  } catch (error) {
    console.warn('Backend deals unavailable, using verified catalog baseline:', error)
    deals.value = [...catalogBaselineDeals]
  } finally {
    isLoading.value = false
    syncRouteQuery()
  }
}

/* =========================================================
   SYNCHRONIZE ROUTE QUERY PARAMS (FROM NAVBAR / URL)
========================================================= */

const syncRouteQuery = () => {
  const catParam = route.query.category as string | undefined
  const tabParam = route.query.tab as string | undefined

  if (tabParam && ['all', 'flash', 'clearance', 'bundles'].includes(tabParam)) {
    activeTab.value = tabParam as any
  }

  if (catParam) {
    const lower = catParam.toLowerCase()
    if (lower === 'clearance') {
      activeTab.value = 'clearance'
      selectedCategory.value = 'All'
    } else if (lower === 'flash') {
      activeTab.value = 'flash'
      selectedCategory.value = 'All'
    } else if (lower === 'bundles') {
      activeTab.value = 'bundles'
      selectedCategory.value = 'All'
    } else if (lower === 'gaming') {
      selectedCategory.value = categories.value.includes('Gaming') ? 'Gaming' : 'All'
    } else if (lower === 'components') {
      if (categories.value.includes('Graphic Cards')) {
        selectedCategory.value = 'Graphic Cards'
      } else if (categories.value.includes('Computer Accessories')) {
        selectedCategory.value = 'Computer Accessories'
      } else {
        selectedCategory.value = 'All'
      }
    } else {
      const matched = categories.value.find(c => c.toLowerCase() === lower)
      if (matched) {
        selectedCategory.value = matched
      }
    }
  }
}

watch(
  () => route.query,
  () => {
    syncRouteQuery()
  }
)

/* =========================================================
   FILTER & SORT
========================================================= */

const categories = computed(() => {
  const set = new Set<string>()
  deals.value.forEach(deal => {
    if (deal.category) {
      set.add(deal.category)
    }
  })
  return ['All', ...Array.from(set).sort()]
})

const categoryCount = (cat: string) => {
  if (cat === 'All') return deals.value.length
  return deals.value.filter(d => d.category === cat).length
}

const tabCounts = computed(() => {
  const all = deals.value.length
  const flash = deals.value.filter(d => d.badgeText === 'FLASH DEAL' || d.badgeText === 'HOT OFFER').length
  const clearance = deals.value.filter(d => d.badgeText === 'CLEARANCE').length
  const bundles = deals.value.filter(d => d.badgeText === 'BUNDLE SAVER').length
  return { all, flash, clearance, bundles }
})

const filteredDeals = computed(() => {
  return deals.value.filter(deal => {
    // 1. Tab filter
    if (activeTab.value === 'flash' && !(deal.badgeText === 'FLASH DEAL' || deal.badgeText === 'HOT OFFER')) {
      return false
    }
    if (activeTab.value === 'clearance' && deal.badgeText !== 'CLEARANCE') {
      return false
    }
    if (activeTab.value === 'bundles' && deal.badgeText !== 'BUNDLE SAVER') {
      return false
    }

    // 2. Category filter
    if (selectedCategory.value !== 'All' && deal.category !== selectedCategory.value) {
      return false
    }

    // 3. Search query
    if (searchQuery.value.trim()) {
      const q = searchQuery.value.toLowerCase().trim()
      const matchName = deal.name.toLowerCase().includes(q)
      const matchBadge = deal.badgeText.toLowerCase().includes(q)
      const matchCat = (deal.category || '').toLowerCase().includes(q)
      if (!matchName && !matchBadge && !matchCat) return false
    }

    return true
  }).sort((a, b) => {
    if (sortBy.value === 'highest') {
      return (b.discountPercentage || 0) - (a.discountPercentage || 0)
    }
    if (sortBy.value === 'price-low') {
      return a.price - b.price
    }
    if (sortBy.value === 'price-high') {
      return b.price - a.price
    }
    return 0
  })
})

const maxDiscountPercent = computed(() => {
  if (deals.value.length === 0) return 25
  return Math.max(...deals.value.map(d => Math.round(d.discountPercentage || 0)))
})

/* =========================================================
   ACTIONS
========================================================= */

const handleAddToCart = async (product: DealProduct) => {
  if (!product.inStock || (product.stockQty !== undefined && product.stockQty <= 0)) {
    notificationStore.error('Product is currently out of stock')
    return
  }

  addingToCartId.value = product.id
  try {
    const targetId = String(product.productId || product.id)

    // Register deal originalPrice so cart and checkout accurately calculate discount
    try {
      const registry = JSON.parse(localStorage.getItem('deal_registry') || '{}')
      registry[targetId] = {
        productId: targetId,
        name: product.name,
        price: product.price,
        originalPrice: product.originalPrice,
        discountPercentage: product.discountPercentage
      }
      localStorage.setItem('deal_registry', JSON.stringify(registry))
    } catch { }

    await cartStore.addItem(targetId, 1)
    notificationStore.success(`${product.name} added to cart with deal discount!`)
  } catch (error: any) {
    notificationStore.error(
      error?.response?.data?.message || 'Failed to add deal item to cart'
    )
  } finally {
    addingToCartId.value = null
  }
}

const openDealDetails = (deal: DealProduct) => {
  selectedDeal.value = deal
  showDealModal.value = true
}

const formatPrice = (val: number) => {
  return new Intl.NumberFormat('en-LK', {
    style: 'currency',
    currency: 'LKR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  }).format(val)
}

onMounted(() => {
  fetchDeals()
  startCountdown()
})

onBeforeUnmount(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<template>
  <div class="relative min-h-screen bg-slate-100 text-slate-900 pb-20">

    <!-- BACKGROUND TEXTURE (LIGHT & FROSTED) -->
    <div class="fixed inset-0 pointer-events-none opacity-[0.22] bg-cover bg-center"
      :style="{ backgroundImage: `url(${backgroundImage})` }"></div>
    <div class="fixed inset-0 pointer-events-none bg-gradient-to-b from-white/90 via-slate-100/95 to-slate-100"></div>

    <!-- AMBIENT GLOW -->
    <div class="pointer-events-none fixed -top-40 right-0 w-96 h-96 rounded-full bg-blue-500/10 blur-3xl"></div>
    <div class="pointer-events-none fixed top-1/2 -left-40 w-96 h-96 rounded-full bg-cyan-400/10 blur-3xl"></div>

    <!-- MAIN CONTAINER -->
    <main class="relative z-10 w-full max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pt-8">

      <!-- ===================================================
           HERO SECTION
      ==================================================== -->
      <section
        class="relative overflow-hidden rounded-3xl border border-white/90 bg-white/80 p-6 sm:p-10 lg:p-12 shadow-2xl shadow-slate-300/25 backdrop-blur-2xl mb-8">
        <div class="relative grid grid-cols-1 lg:grid-cols-[1fr_auto] gap-8 items-center">

          <!-- Left Info -->
          <div class="max-w-3xl">
            <div
              class="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-blue-50 border border-blue-200/80 text-blue-700 text-xs font-bold mb-4">
              <span class="w-2 h-2 rounded-full bg-blue-600 animate-ping"></span>
              <span>Save Up to {{ maxDiscountPercent }}% OFF Hardware & Tech Drops</span>
            </div>

            <h1 class="text-3xl sm:text-4xl lg:text-5xl font-black text-slate-950 tracking-tight leading-tight">
              Exclusive <span class="bg-gradient-to-r from-blue-600 to-cyan-500 bg-clip-text text-transparent">Hardware
                & Tech Deals</span>.
            </h1>

            <p class="mt-4 text-sm sm:text-base text-slate-500 leading-relaxed max-w-2xl">
              Authentic promotional pricing on flagship GPUs, mechanical keyboards, laptops, smartphones, and audio gear
              directly from our catalog. Limited allocation per customer.
            </p>

            <div class="mt-6 flex flex-wrap items-center gap-3">
              <div
                class="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-blue-50/80 border border-blue-100 text-xs font-bold text-blue-700">
                <Flame class="w-4 h-4 text-orange-500" />
                <span>{{ deals.length }} Active Promotional Drops</span>
              </div>

              <div
                class="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-slate-50 border border-slate-200 text-xs font-semibold text-slate-600">
                <ShieldCheck class="w-4 h-4 text-emerald-600" />
                <span>100% Genuine Products with Warranty</span>
              </div>
            </div>
          </div>

          <!-- Right Countdown Card (LIGHT THEME - NO DARK THEME) -->
          <div
            class="rounded-2xl border border-white/90 bg-gradient-to-br from-blue-50/90 to-cyan-50/70 p-6 shadow-xl shadow-blue-500/10 min-w-[280px]">
            <div class="flex items-center justify-between mb-3">
              <span class="text-[10px] font-black uppercase tracking-widest text-slate-400">Flash Event Ends In</span>
              <span class="w-2 h-2 rounded-full bg-emerald-500"></span>
            </div>

            <!-- Ticker boxes (Frosted white) -->
            <div class="flex items-center justify-center gap-2">

              <div class="min-w-[56px] rounded-xl border border-slate-200 bg-white/90 p-2.5 text-center shadow-sm">
                <span class="font-mono text-xl font-black text-blue-600">{{ String(remainingTime.hours).padStart(2, '0')
                  }}</span>
                <p class="text-[8px] font-bold uppercase tracking-wider text-slate-400 mt-0.5">Hours</p>
              </div>

              <span class="font-black text-slate-400">:</span>

              <div class="min-w-[56px] rounded-xl border border-slate-200 bg-white/90 p-2.5 text-center shadow-sm">
                <span class="font-mono text-xl font-black text-blue-600">{{ String(remainingTime.minutes).padStart(2,
                  '0') }}</span>
                <p class="text-[8px] font-bold uppercase tracking-wider text-slate-400 mt-0.5">Minutes</p>
              </div>

              <span class="font-black text-slate-400">:</span>

              <div class="min-w-[56px] rounded-xl border border-slate-200 bg-white/90 p-2.5 text-center shadow-sm">
                <span class="font-mono text-xl font-black text-cyan-600">{{ String(remainingTime.seconds).padStart(2,
                  '0') }}</span>
                <p class="text-[8px] font-bold uppercase tracking-wider text-slate-400 mt-0.5">Seconds</p>
              </div>

            </div>

            <p class="text-center text-[10px] font-medium text-slate-500 mt-4">
              Discounts refresh automatically upon countdown expiration.
            </p>
          </div>

        </div>
      </section>

      <!-- ===================================================
           FILTER & SEARCH ROW
      ==================================================== -->
      <section class="mb-6 flex flex-col md:flex-row gap-4 items-stretch md:items-center justify-between">

        <!-- TABS (ACTIVE PILL STYLE WITH COUNTS) -->
        <div
          class="flex items-center gap-1.5 p-1.5 rounded-2xl bg-white/80 border border-white/90 shadow-lg shadow-slate-200/30 backdrop-blur-xl overflow-x-auto scrollbar-hide">
          <button @click="activeTab = 'all'" :class="[
            'px-4 py-2.5 rounded-xl text-xs font-bold transition whitespace-nowrap flex items-center gap-1.5',
            activeTab === 'all'
              ? 'bg-blue-600 text-white shadow-md shadow-blue-500/30'
              : 'text-slate-600 hover:text-blue-600 hover:bg-blue-50/60'
          ]">
            <span>All Deals</span>
            <span :class="[
              'px-1.5 py-0.5 rounded-full text-[10px] font-bold',
              activeTab === 'all' ? 'bg-white/20 text-white' : 'bg-slate-100 text-slate-500'
            ]">{{ tabCounts.all }}</span>
          </button>

          <button @click="activeTab = 'flash'" :class="[
            'px-4 py-2.5 rounded-xl text-xs font-bold transition whitespace-nowrap flex items-center gap-1.5',
            activeTab === 'flash'
              ? 'bg-blue-600 text-white shadow-md shadow-blue-500/30'
              : 'text-slate-600 hover:text-blue-600 hover:bg-blue-50/60'
          ]">
            <span>⚡ Flash Sales</span>
            <span :class="[
              'px-1.5 py-0.5 rounded-full text-[10px] font-bold',
              activeTab === 'flash' ? 'bg-white/20 text-white' : 'bg-slate-100 text-slate-500'
            ]">{{ tabCounts.flash }}</span>
          </button>

          <button @click="activeTab = 'clearance'" :class="[
            'px-4 py-2.5 rounded-xl text-xs font-bold transition whitespace-nowrap flex items-center gap-1.5',
            activeTab === 'clearance'
              ? 'bg-blue-600 text-white shadow-md shadow-blue-500/30'
              : 'text-slate-600 hover:text-blue-600 hover:bg-blue-50/60'
          ]">
            <span>Clearance Specials</span>
            <span :class="[
              'px-1.5 py-0.5 rounded-full text-[10px] font-bold',
              activeTab === 'clearance' ? 'bg-white/20 text-white' : 'bg-slate-100 text-slate-500'
            ]">{{ tabCounts.clearance }}</span>
          </button>

          <button @click="activeTab = 'bundles'" :class="[
            'px-4 py-2.5 rounded-xl text-xs font-bold transition whitespace-nowrap flex items-center gap-1.5',
            activeTab === 'bundles'
              ? 'bg-blue-600 text-white shadow-md shadow-blue-500/30'
              : 'text-slate-600 hover:text-blue-600 hover:bg-blue-50/60'
          ]">
            <span>Bundle Savers</span>
            <span :class="[
              'px-1.5 py-0.5 rounded-full text-[10px] font-bold',
              activeTab === 'bundles' ? 'bg-white/20 text-white' : 'bg-slate-100 text-slate-500'
            ]">{{ tabCounts.bundles }}</span>
          </button>
        </div>

        <!-- SEARCH & SORT -->
        <div class="flex flex-wrap items-center gap-3">
          <div class="relative min-w-[220px]">
            <Search class="absolute left-3.5 top-3 w-4 h-4 text-slate-400" />
            <input v-model="searchQuery" type="text" placeholder="Search deals..."
              class="w-full pl-10 pr-4 py-2.5 rounded-2xl bg-white/80 border border-slate-200/90 text-xs font-medium text-slate-900 placeholder:text-slate-400 shadow-sm outline-none focus:bg-white focus:border-blue-500 transition" />
          </div>

          <select v-model="sortBy"
            class="px-4 py-2.5 rounded-2xl bg-white/80 border border-slate-200/90 text-xs font-bold text-slate-800 shadow-sm outline-none transition hover:bg-white">
            <option value="highest">Biggest Savings (%)</option>
            <option value="price-low">Price: Low to High</option>
            <option value="price-high">Price: High to Low</option>
          </select>
        </div>

      </section>

      <!-- CATEGORY CHIPS (DYNAMIC BASED ON REAL CATALOG PRODUCTS) -->
      <div class="mb-8 flex items-center gap-2 overflow-x-auto scrollbar-hide py-1">
        <button v-for="cat in categories" :key="cat" @click="selectedCategory = cat" :class="[
          'px-4 py-2 rounded-xl text-xs font-bold transition whitespace-nowrap border flex items-center gap-1.5',
          selectedCategory === cat
            ? 'bg-white border-blue-500 text-blue-600 shadow-sm'
            : 'bg-white/60 border-slate-200/80 text-slate-600 hover:bg-white hover:text-slate-900'
        ]">
          <span>{{ cat }}</span>
          <span :class="[
            'px-1.5 py-0.2 rounded-full text-[10px]',
            selectedCategory === cat ? 'bg-blue-50 text-blue-600' : 'bg-slate-100 text-slate-400'
          ]">{{ categoryCount(cat) }}</span>
        </button>
      </div>

      <!-- ===================================================
           DEAL CARDS GRID
      ==================================================== -->
      <section v-if="filteredDeals.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">

        <article v-for="product in filteredDeals" :key="product.id"
          class="group relative flex flex-col justify-between rounded-3xl border border-white/90 bg-white/85 p-5 sm:p-6 shadow-xl shadow-slate-200/25 backdrop-blur-xl transition-all duration-300 hover:-translate-y-1 hover:shadow-2xl hover:shadow-blue-500/10 overflow-hidden">
          <div>
            <!-- Top Badges & Discount -->
            <div class="flex items-center justify-between gap-2 mb-3">
              <div class="flex items-center gap-1.5">
                <span :class="[
                  'px-3 py-1 rounded-full text-[10px] font-black uppercase tracking-wider',
                  product.badgeText === 'FLASH DEAL' ? 'bg-amber-50 text-amber-700 border border-amber-200' :
                    product.badgeText === 'CLEARANCE' ? 'bg-purple-50 text-purple-700 border border-purple-200' :
                      product.badgeText === 'HOT OFFER' ? 'bg-rose-50 text-rose-700 border border-rose-200' :
                        'bg-cyan-50 text-cyan-700 border border-cyan-200'
                ]">
                  {{ product.badgeText }}
                </span>

                <!-- Stock state badge -->
                <span v-if="!product.inStock || (product.stockQty !== undefined && product.stockQty <= 0)"
                  class="px-2 py-0.5 rounded-full text-[10px] font-bold bg-slate-100 text-slate-500 border border-slate-200">
                  Out of Stock
                </span>
                <span v-else-if="product.stockQty && product.stockQty <= 5"
                  class="px-2 py-0.5 rounded-full text-[10px] font-bold bg-rose-50 text-rose-600 border border-rose-200">
                  Only {{ product.stockQty }} left
                </span>
              </div>

              <span
                class="inline-flex items-center gap-1 px-2.5 py-1 rounded-xl bg-red-50 border border-red-200 text-red-700 text-xs font-black">
                -{{ Math.round(product.discountPercentage) }}% OFF
              </span>
            </div>

            <!-- Product Image -->
            <div @click="openDealDetails(product)"
              class="relative h-52 w-full rounded-2xl bg-slate-50 flex items-center justify-center p-4 cursor-pointer overflow-hidden group/img mb-4">
              <img :src="product.image" :alt="product.name"
                class="h-full w-full object-contain transition-transform duration-300 group-hover/img:scale-105" />
              <div class="absolute inset-0 bg-blue-600/5 opacity-0 group-hover/img:opacity-100 transition-opacity">
              </div>
            </div>

            <!-- Category & Title -->
            <p class="text-[10px] font-bold uppercase tracking-wider text-slate-400">
              {{ product.category }}
            </p>

            <h3 @click="openDealDetails(product)"
              class="mt-1 text-base sm:text-lg font-black text-slate-900 group-hover:text-blue-600 transition leading-snug cursor-pointer line-clamp-2">
              {{ product.name }}
            </h3>

            <!-- Rating snippet -->
            <div class="mt-2 flex items-center gap-1.5 text-xs text-slate-500">
              <div class="flex items-center text-amber-400">
                <Star class="w-3.5 h-3.5 fill-current" />
              </div>
              <span class="font-bold text-slate-700">{{ product.rating || 4.9 }}</span>
              <span class="text-slate-400">({{ product.reviewCount || 24 }})</span>
            </div>
          </div>

          <!-- Pricing & Actions -->
          <div class="mt-5 pt-4 border-t border-slate-100">
            <div class="flex items-baseline gap-2 mb-3">
              <span class="text-2xl font-black text-slate-950">{{ formatPrice(product.price) }}</span>
              <span class="text-sm font-semibold text-slate-400 line-through">{{ formatPrice(product.originalPrice)
                }}</span>
            </div>

            <div class="grid grid-cols-2 gap-2">
              <button @click="openDealDetails(product)"
                class="px-3 py-2.5 rounded-xl border border-slate-200 bg-white hover:bg-slate-50 text-slate-700 text-xs font-bold transition flex items-center justify-center gap-1.5">
                <Eye class="w-3.5 h-3.5 text-slate-500" />
                <span>Quick View</span>
              </button>

              <button @click="handleAddToCart(product)"
                :disabled="addingToCartId === product.id || !product.inStock || (product.stockQty !== undefined && product.stockQty <= 0)"
                :class="[
                  'px-3 py-2.5 rounded-xl text-xs font-bold transition flex items-center justify-center gap-1.5',
                  !product.inStock || (product.stockQty !== undefined && product.stockQty <= 0)
                    ? 'bg-slate-100 text-slate-400 cursor-not-allowed border border-slate-200'
                    : 'bg-gradient-to-r from-blue-600 to-cyan-500 text-white shadow-md shadow-blue-500/25 hover:shadow-blue-500/40 hover:-translate-y-0.5'
                ]">
                <ShoppingCart class="w-3.5 h-3.5" />
                <span>
                  {{
                    addingToCartId === product.id
                      ? 'Adding...'
                      : (!product.inStock || (product.stockQty !== undefined && product.stockQty <= 0) ? 'Out of Stock'
                        : 'Add to Cart') }} </span>
              </button>
            </div>
          </div>

        </article>

      </section>

      <!-- EMPTY STATE -->
      <section v-else
        class="rounded-3xl border border-white/90 bg-white/80 p-12 text-center shadow-xl shadow-slate-200/20 backdrop-blur-xl">
        <Package class="w-12 h-12 text-slate-400 mx-auto mb-3" />
        <h3 class="text-lg font-black text-slate-900">No Hardware Deals Found</h3>
        <p class="text-xs text-slate-500 mt-1 max-w-sm mx-auto">
          No discounts match your current category or search filters.
        </p>
        <button @click="activeTab = 'all'; selectedCategory = 'All'; searchQuery = ''"
          class="mt-4 px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-bold shadow-md shadow-blue-500/20">
          Reset Filters
        </button>
      </section>

    </main>

    <!-- ===================================================
         QUICK VIEW DEAL MODAL
    ==================================================== -->
    <div v-if="showDealModal && selectedDeal"
      class="fixed inset-0 z-[2000] flex items-center justify-center p-3 sm:p-6 overflow-y-auto bg-slate-950/60 backdrop-blur-md"
      @click.self="showDealModal = false">
      <div
        class="relative w-full max-w-2xl my-auto rounded-3xl border border-white/90 bg-white p-5 sm:p-8 shadow-2xl shadow-slate-900/30 overflow-hidden max-h-[calc(100vh-4rem)] sm:max-h-[90vh] overflow-y-auto animate-in fade-in zoom-in-95 duration-200">
        <button @click="showDealModal = false"
          class="absolute top-4 right-4 sm:top-5 sm:right-5 p-2 rounded-xl text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition z-10"
          aria-label="Close deal modal">
          <X class="w-5 h-5" />
        </button>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-6 items-center">
          <div class="h-64 rounded-2xl bg-slate-50 p-4 flex items-center justify-center">
            <img :src="selectedDeal.image" :alt="selectedDeal.name" class="h-full w-full object-contain" />
          </div>

          <div>
            <div class="flex items-center gap-2 mb-2">
              <span class="px-2.5 py-0.5 rounded-full bg-blue-50 text-blue-700 text-[10px] font-black uppercase">
                {{ selectedDeal.badgeText }}
              </span>
              <span class="text-xs text-slate-400 font-semibold">{{ selectedDeal.category }}</span>
              <span v-if="!selectedDeal.inStock || (selectedDeal.stockQty !== undefined && selectedDeal.stockQty <= 0)"
                class="px-2 py-0.5 rounded-full bg-slate-100 text-slate-500 text-[10px] font-bold">
                Out of Stock
              </span>
            </div>

            <h3 class="text-xl font-black text-slate-900 leading-snug">
              {{ selectedDeal.name }}
            </h3>

            <div class="mt-4 flex items-baseline gap-3">
              <span class="text-3xl font-black text-blue-600">{{ formatPrice(selectedDeal.price) }}</span>
              <span class="text-base text-slate-400 line-through">{{ formatPrice(selectedDeal.originalPrice) }}</span>
              <span class="px-2 py-0.5 rounded-lg bg-red-100 text-red-700 font-black text-xs">
                Save {{ Math.round(selectedDeal.discountPercentage) }}%
              </span>
            </div>

            <div v-if="selectedDeal.features && selectedDeal.features.length > 0" class="mt-4 space-y-1.5">
              <div v-for="(feat, idx) in selectedDeal.features" :key="idx"
                class="flex items-center gap-2 text-xs text-slate-600">
                <CheckCircle2 class="w-3.5 h-3.5 text-blue-600 shrink-0" />
                <span>{{ feat }}</span>
              </div>
            </div>

            <div class="mt-6 flex items-center gap-3">
              <button @click="handleAddToCart(selectedDeal); showDealModal = false"
                :disabled="!selectedDeal.inStock || (selectedDeal.stockQty !== undefined && selectedDeal.stockQty <= 0)"
                :class="[
                  'flex-1 py-3 rounded-xl text-xs font-bold transition flex items-center justify-center gap-2',
                  !selectedDeal.inStock || (selectedDeal.stockQty !== undefined && selectedDeal.stockQty <= 0)
                    ? 'bg-slate-100 text-slate-400 cursor-not-allowed border border-slate-200'
                    : 'bg-gradient-to-r from-blue-600 to-cyan-500 text-white shadow-md shadow-blue-500/25 hover:shadow-blue-500/40 hover:-translate-y-0.5'
                ]">
                <ShoppingCart class="w-4 h-4" />
                <span>
                  {{ !selectedDeal.inStock || (selectedDeal.stockQty !== undefined && selectedDeal.stockQty <= 0)
                    ? 'Out of Stock' : 'Add to Cart' }} </span>
              </button>
              <button
                @click="router.push(`/product/${selectedDeal.productId || selectedDeal.id}`); showDealModal = false"
                class="px-4 py-3 rounded-xl border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-bold transition">
                Full Specs
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
.scrollbar-hide {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.scrollbar-hide::-webkit-scrollbar {
  display: none;
}
</style>