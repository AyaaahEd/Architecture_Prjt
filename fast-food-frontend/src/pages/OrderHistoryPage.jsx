import { useState, useEffect } from 'react';
import orderService from '../api/orderService';
import { useAuth } from '../context/AuthContext';
import { Package, Clock, CheckCircle, Truck, XCircle } from 'lucide-react';

export default function OrderHistoryPage() {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const { user } = useAuth();

    useEffect(() => {
        if (user) {
            fetchOrders();
        }
    }, [user]);

    const fetchOrders = async () => {
        try {
            const data = await orderService.getMyOrders(user.id || 1); // Fallback ID
            setOrders(data);
        } catch (error) {
            console.error("Failed to fetch orders", error);
        } finally {
            setLoading(false);
        }
    };

    const getStatusColor = (status) => {
        switch (status) {
            case 'CREATED': return 'text-blue-600 bg-blue-50';
            case 'CONFIRMED': return 'text-indigo-600 bg-indigo-50';
            case 'PREPARING': return 'text-orange-600 bg-orange-50';
            case 'READY': return 'text-purple-600 bg-purple-50';
            case 'IN_DELIVERY': return 'text-yellow-600 bg-yellow-50';
            case 'DELIVERED': return 'text-green-600 bg-green-50';
            case 'CANCELLED': return 'text-red-600 bg-red-50';
            default: return 'text-gray-600 bg-gray-50';
        }
    };

    const getStatusIcon = (status) => {
        switch (status) {
            case 'DELIVERED': return <CheckCircle className="w-5 h-5" />;
            case 'IN_DELIVERY': return <Truck className="w-5 h-5" />;
            case 'CANCELLED': return <XCircle className="w-5 h-5" />;
            default: return <Clock className="w-5 h-5" />;
        }
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center h-64">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
            </div>
        );
    }

    return (
        <div className="space-y-6">
            <h1 className="text-3xl font-bold text-gray-800">Order History</h1>

            {orders.length === 0 ? (
                <div className="text-center py-20 bg-gray-50 rounded-xl border border-dashed border-gray-300">
                    <Package className="w-16 h-16 mx-auto text-gray-300 mb-4" />
                    <p className="text-gray-500 text-lg">No past orders found.</p>
                </div>
            ) : (
                <div className="grid gap-6">
                    {orders.map(order => (
                        <div key={order.id} className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
                            <div className="flex flex-col md:flex-row justify-between md:items-center gap-4 mb-4 border-b border-gray-50 pb-4">
                                <div>
                                    <div className="text-sm text-gray-500 mb-1">Order #{order.id}</div>
                                    <div className="font-bold text-lg text-gray-800">
                                        {/* Ideally get restaurant name from order details if available, or fetch it */}
                                        Restaurant #{order.restaurantId}
                                    </div>
                                    <div className="text-sm text-gray-500">
                                        {new Date(order.createdAt).toLocaleDateString()} at {new Date(order.createdAt).toLocaleTimeString()}
                                    </div>
                                </div>
                                <div className={`px-4 py-2 rounded-full font-bold flex items-center gap-2 w-fit ${getStatusColor(order.status)}`}>
                                    {getStatusIcon(order.status)}
                                    {order.status}
                                </div>
                            </div>

                            <div className="space-y-2">
                                {order.items && order.items.map(item => (
                                    <div key={item.id} className="flex justify-between text-gray-600 text-sm">
                                        <span>{item.quantity}x Item #{item.menuItemId}</span>
                                        <span>${(item.price * item.quantity).toFixed(2)}</span>
                                    </div>
                                ))}
                            </div>

                            <div className="border-t border-gray-100 mt-4 pt-4 flex justify-between items-center">
                                <span className="text-gray-600">Total</span>
                                <span className="font-bold text-xl text-blue-600">${order.totalPrice.toFixed(2)}</span>
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}
