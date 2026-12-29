import { productService } from './productService';

export interface ComponentOption {
  id: string;
  name: string;
  price: number;
  watts: number;
  perfScore: number;
  brand?: string;
  specLabel?: string;
  description?: string;
  stockQty: number;
  inDatabase?: boolean;
  catalogProductId?: string;
}

export interface Category {
  key: string;
  label: string;
  subtitle: string;
  icon?: any;
  options: ComponentOption[];
}

export interface MLPredictionRequest {
  cpu: string;
  gpu: string;
  ram: string;
  storage: string;
  motherboard: string;
  power: string;
  cooling: string;
  resolution?: string;
  pro_assembly?: boolean;
  preset?: string;
  month_index?: number;
}

export interface MLPredictionResult {
  predicted_price: number;
  range_low: number;
  range_high: number;
  currency: string;
  total_watts: number;
  system_perf: number;
  model_confidence: string;
  r2_score: number;
  mape: number;
  month_index: number;
  market_index: number;
  market_inflation_pct: number;
  is_ml_predicted: boolean;
  breakdown: Record<string, number>;
  bottleneck: {
    status: string;
    note: string;
    cpu_score: number;
    gpu_score: number;
  };
  feature_importance: Array<{
    feature: string;
    share_pct: number;
  }>;
}

const FASTAPI_URL = import.meta.env.VITE_PC_PRICE_API_URL || 'http://127.0.0.1:8000';

export const customBuildService = {
  /**
   * Request real-time ML price prediction from the FastAPI service
   */
  async predictPrice(payload: MLPredictionRequest): Promise<MLPredictionResult> {
    const res = await fetch(`${FASTAPI_URL}/predict`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    if (!res.ok) throw new Error(`ML API status ${res.status}`);
    return await res.json();
  },

  /**
   * Health check for the ML service
   */
  async checkMlHealth(): Promise<boolean> {
    try {
      const res = await fetch(`${FASTAPI_URL}/health`);
      return res.ok;
    } catch {
      return false;
    }
  },

  /**
   * Synchronize hardware component stock & pricing strictly from the product database
   */
  async syncCatalogStock<T extends { options: ComponentOption[] }>(currentCategories: T[]): Promise<T[]> {
    let prods: any[] = [];
    try {
      prods = await productService.getAll();
    } catch (err) {
      const res = await fetch('http://localhost:8080/api/products');
      if (res.ok) prods = await res.json();
    }

    if (!Array.isArray(prods) || prods.length === 0) {
      return currentCategories;
    }

    const pMap = new Map<string, any>();
    prods.forEach((p: any) => {
      const pid = String(p.productId || p.id || '').trim().toUpperCase();
      if (pid) {
        pMap.set(pid, {
          productId: pid,
          name: p.name,
          price: Number(p.price || 0),
          stockQty: Number(p.stockQty ?? p.stockQuantity ?? p.stock ?? 0),
          description: p.description || p.discription || '',
          brand: p.brand || ''
        });
      }
    });

    return currentCategories.map(cat => ({
      ...cat,
      options: cat.options.map(opt => {
        const catId = String(opt.catalogProductId || '').trim().toUpperCase();
        const dbItem = catId ? pMap.get(catId) : null;

        if (dbItem) {
          return {
            ...opt,
            name: dbItem.name || opt.name,
            price: dbItem.price > 0 ? dbItem.price : opt.price,
            stockQty: dbItem.stockQty,
            inDatabase: true,
            description: dbItem.description || opt.description,
            brand: dbItem.brand || opt.brand
          };
        } else {
          return {
            ...opt,
            stockQty: 0,
            inDatabase: false
          };
        }
      })
    }));
  }
};
