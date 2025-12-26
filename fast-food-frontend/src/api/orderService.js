import api from './axiosConfig';

const orderService = {
    createOrder: async (orderData) => {
        // orderData: { restaurantId, items: [{menuItemId, quantity, price}], totalPrice, deliveryAddress }
        const response = await api.post('/api/orders', orderData);
        return response.data;
    },

    getMyOrders: async (userId) => {
        const response = await api.get(`/api/orders/user/${userId}`);
        return response.data;
    },

    getOrderById: async (id) => {
        const response = await api.get(`/api/orders/${id}`);
        return response.data;
    },

    updateStatus: async (id, status) => {
        const response = await api.put(`/api/orders/${id}/status`, { status });
        return response.data;
    }
};

export default orderService;
