import api from './api.ts';

export interface DealItem {
    dealId: string;
    productId: string;
    productName: string;
    productOriginalPrice: number;
    productImage: string;
    discountPercentage: number;
    badgeText: string;
    startDate?: string;
    endDate?: string;
    enabled?: boolean;
}

export interface DealPayload {
    productId?: string;
    productIds?: string[];
    categoryId?: string;
    discountPercentage: number;
    badgeText?: string;
    startDate: string;
    endDate: string;
    enabled?: boolean;
}

export const dealService = {
    async getAll(): Promise<DealItem[]> {
        const res = await api.get('/deals');
        const list = Array.isArray(res.data) ? res.data : (res.data?.data || res.data?.content || []);
        return list.map((d: any) => ({
            dealId: d.dealId || d.id || '',
            productId: d.productId || '',
            productName: d.productName || '',
            productOriginalPrice: Number(d.productOriginalPrice || 0),
            productImage: d.productImage || '',
            discountPercentage: Number(d.discountPercentage ?? d.discount ?? 0),
            badgeText: d.badgeText || 'FLASH DEAL',
            startDate: d.startDate || '',
            endDate: d.endDate || '',
            enabled: d.enabled !== false
        }));
    },

    async getById(dealId: string): Promise<DealItem> {
        const res = await api.get(`/deals/${dealId}`);
        const d = res.data;
        return {
            dealId: d.dealId || d.id || '',
            productId: d.productId || '',
            productName: d.productName || '',
            productOriginalPrice: Number(d.productOriginalPrice || 0),
            productImage: d.productImage || '',
            discountPercentage: Number(d.discountPercentage ?? d.discount ?? 0),
            badgeText: d.badgeText || 'FLASH DEAL',
            startDate: d.startDate || '',
            endDate: d.endDate || '',
            enabled: d.enabled !== false
        };
    },

    async create(payload: DealPayload): Promise<any> {
        const res = await api.post('/deals', payload);
        return res.data;
    },

    async createBulk(payload: DealPayload): Promise<any> {
        const res = await api.post('/deals/bulk', payload);
        return res.data;
    },

    async update(dealId: string, payload: DealPayload): Promise<any> {
        const res = await api.put(`/deals/${dealId}`, payload);
        return res.data;
    },

    async delete(dealId: string): Promise<void> {
        await api.delete(`/deals/${dealId}`);
    }
};
