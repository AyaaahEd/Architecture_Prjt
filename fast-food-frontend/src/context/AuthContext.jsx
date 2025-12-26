import { createContext, useState, useEffect, useContext } from 'react';
import authService from '../api/authService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [token, setToken] = useState(localStorage.getItem('token'));
    const [loading, setLoading] = useState(true);
    const [isAuthenticated, setIsAuthenticated] = useState(false);

    useEffect(() => {
        const initAuth = async () => {
            if (token) {
                try {
                    const validation = await authService.validateToken(token);
                    if (validation.valid) {
                        setIsAuthenticated(true);
                        // Fetch user info if needed, or use info from validation
                        // validation.username, validation.role
                        setUser({ username: validation.username, role: validation.role });
                    } else {
                        logout();
                    }
                } catch (error) {
                    console.error("Token validation failed", error);
                    logout();
                }
            }
            setLoading(false);
        };

        initAuth();
    }, [token]);

    const login = async (credentials) => {
        try {
            const data = await authService.login(credentials);
            if (data.success && data.token) {
                localStorage.setItem('token', data.token);
                setToken(data.token);
                setUser({ username: data.username, role: data.role });
                setIsAuthenticated(true);
                return { success: true };
            } else {
                return { success: false, message: data.message };
            }
        } catch (error) {
            return {
                success: false,
                message: error.response?.data?.message || "Login failed"
            };
        }
    };

    const register = async (userData) => {
        try {
            const data = await authService.register(userData);
            return data; // { success: true, message: ... }
        } catch (error) {
            return {
                success: false,
                message: error.response?.data?.message || "Registration failed"
            };
        }
    }

    const logout = () => {
        localStorage.removeItem('token');
        setToken(null);
        setUser(null);
        setIsAuthenticated(false);
    };

    return (
        <AuthContext.Provider value={{ user, token, isAuthenticated, login, logout, register, loading }}>
            {!loading && children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
