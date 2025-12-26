import api from './axiosConfig';

const authService = {
    register: async (userData) => {
        const response = await api.post('/auth/register', userData);
        return response.data;
    },

    login: async (credentials) => {
        const response = await api.post('/auth/token', credentials);
        return response.data;
    },

    validateToken: async (token) => {
        const response = await api.get(`/auth/validate?token=${token}`);
        return response.data;
    },

    getUserInfo: async (username) => {
        const response = await api.get(`/auth/user/${username}`);
        return response.data;
    }
};

export default authService;
