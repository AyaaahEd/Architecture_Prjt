import api from './axiosConfig';

const restaurantService = {
    getAllRestaurants: async () => {
        const response = await api.get('/api/restaurants');
        return response.data;
    },

    getOpenRestaurants: async () => {
        const response = await api.get('/api/restaurants/open');
        return response.data;
    },

    getRestaurantById: async (id) => {
        const response = await api.get(`/api/restaurants/${id}`);
        return response.data;
    },

    getMenu: async (restaurantId, availableOnly = true) => {
        const endpoint = availableOnly
            ? `/api/restaurants/${restaurantId}/menu/available`
            : `/api/restaurants/${restaurantId}/menu`;
        const response = await api.get(endpoint);
        return response.data;
    }
};

export default restaurantService;
