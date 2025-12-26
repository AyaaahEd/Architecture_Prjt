import { createContext, useContext, useState, useEffect } from 'react';

const CartContext = createContext(null);

export const CartProvider = ({ children }) => {
    const [cart, setCart] = useState(() => {
        const savedCart = localStorage.getItem('cart');
        return savedCart ? JSON.parse(savedCart) : { items: [], restaurantId: null, restaurantName: '' };
    });

    useEffect(() => {
        localStorage.setItem('cart', JSON.stringify(cart));
    }, [cart]);

    const addToCart = (item, restaurantId, restaurantName) => {
        setCart(prevCart => {
            // Check if adding from a different restaurant
            if (prevCart.restaurantId && prevCart.restaurantId !== restaurantId) {
                if (!window.confirm("Adding items from a different restaurant will clear your current cart. Continue?")) {
                    return prevCart;
                }
                // Clear and add new
                return {
                    restaurantId,
                    restaurantName,
                    items: [{ ...item, quantity: 1 }]
                };
            }

            // Same restaurant or empty cart
            const existingItemIndex = prevCart.items.findIndex(i => i.id === item.id);
            if (existingItemIndex >= 0) {
                const newItems = [...prevCart.items];
                newItems[existingItemIndex].quantity += 1;
                return { ...prevCart, restaurantId, restaurantName, items: newItems };
            } else {
                return {
                    ...prevCart,
                    restaurantId,
                    restaurantName,
                    items: [...prevCart.items, { ...item, quantity: 1 }]
                };
            }
        });
    };

    const removeFromCart = (itemId) => {
        setCart(prevCart => {
            const newItems = prevCart.items.filter(i => i.id !== itemId);
            return {
                ...prevCart,
                items: newItems,
                restaurantId: newItems.length === 0 ? null : prevCart.restaurantId,
                restaurantName: newItems.length === 0 ? '' : prevCart.restaurantName
            };
        });
    };

    const updateQuantity = (itemId, delta) => {
        setCart(prevCart => {
            const newItems = prevCart.items.map(item => {
                if (item.id === itemId) {
                    const newQty = item.quantity + delta;
                    return newQty > 0 ? { ...item, quantity: newQty } : null;
                }
                return item;
            }).filter(Boolean);

            return {
                ...prevCart,
                items: newItems,
                restaurantId: newItems.length === 0 ? null : prevCart.restaurantId,
                restaurantName: newItems.length === 0 ? '' : prevCart.restaurantName
            };
        });
    };

    const clearCart = () => {
        setCart({ items: [], restaurantId: null, restaurantName: '' });
    };

    const cartTotal = cart.items.reduce((total, item) => total + (item.price * item.quantity), 0);
    const cartCount = cart.items.reduce((count, item) => count + item.quantity, 0);

    return (
        <CartContext.Provider value={{ cart, addToCart, removeFromCart, updateQuantity, clearCart, cartTotal, cartCount }}>
            {children}
        </CartContext.Provider>
    );
};

export const useCart = () => useContext(CartContext);
