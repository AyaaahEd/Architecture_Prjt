import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import restaurantService from '../api/restaurantService';
import { useCart } from '../context/CartContext';
import { Star, Clock, MapPin, Plus, ArrowLeft } from 'lucide-react';

export default function RestaurantDetailPage() {
    const { id } = useParams();
    const navigate = useNavigate();
    const { addToCart } = useCart();

    const [restaurant, setRestaurant] = useState(null);
    const [menu, setMenu] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchData();
    }, [id]);

    const fetchData = async () => {
        try {
            const [restaurantData, menuData] = await Promise.all([
                restaurantService.getRestaurantById(id),
                restaurantService.getMenu(id, true) // Get available items
            ]);
            setRestaurant(restaurantData);
            setMenu(menuData);
        } catch (error) {
            console.error("Failed to fetch restaurant details", error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddToCart = (item) => {
        addToCart(item, restaurant.id, restaurant.name);
        // Optional: Show toast notification
    };

    if (loading) {
        return (
            <div className="flex justify-center items-center h-64">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
            </div>
        );
    }

    if (!restaurant) {
        return <div className="text-center py-10">Restaurant not found</div>;
    }

    return (
        <div className="space-y-8">
            {/* Header / Hero */}
            <div className="relative h-64 md:h-80 rounded-2xl overflow-hidden shadow-lg">
                <img
                    src={`https://source.unsplash.com/1200x400/?restaurant,food,${restaurant.cuisineType}`}
                    alt={restaurant.name}
                    className="w-full h-full object-cover"
                    onError={(e) => {
                        e.target.onerror = null;
                        e.target.src = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=1200&q=80";
                    }}
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/40 to-transparent flex flex-col justify-end p-6 md:p-10 text-white">
                    <button
                        onClick={() => navigate('/restaurants')}
                        className="absolute top-6 left-6 bg-white/20 hover:bg-white/30 p-2 rounded-full backdrop-blur-sm transition-colors"
                    >
                        <ArrowLeft className="w-6 h-6 text-white" />
                    </button>

                    <h1 className="text-4xl font-bold mb-2">{restaurant.name}</h1>
                    <div className="flex flex-wrap items-center gap-4 text-sm md:text-base text-gray-200">
                        <span className="bg-white/20 px-3 py-1 rounded-full backdrop-blur-md border border-white/10">{restaurant.cuisineType}</span>
                        <div className="flex items-center gap-1">
                            <Star className="w-4 h-4 text-yellow-400 fill-current" />
                            <span>4.5 (500+ ratings)</span>
                        </div>
                        <div className="flex items-center gap-1">
                            <Clock className="w-4 h-4" />
                            <span>20-30 min</span>
                        </div>
                        <div className="flex items-center gap-1">
                            <MapPin className="w-4 h-4" />
                            <span>{restaurant.address}</span>
                        </div>
                    </div>
                </div>
            </div>

            {/* Menu Sections */}
            <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-6">Menu</h2>

                {menu.length === 0 ? (
                    <p className="text-gray-500 text-center py-10">No menu items available at the moment.</p>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {menu.map(item => (
                            <div key={item.id} className="bg-white rounded-xl shadow-sm border border-gray-100 p-4 flex gap-4 hover:shadow-md transition-shadow">
                                <div className="w-24 h-24 bg-gray-100 rounded-lg overflow-hidden flex-shrink-0">
                                    <img
                                        src={`https://source.unsplash.com/200x200/?food,${item.name}`}
                                        alt={item.name}
                                        className="w-full h-full object-cover"
                                        onError={(e) => {
                                            e.target.onerror = null;
                                            e.target.src = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=200&q=80";
                                        }}
                                    />
                                </div>
                                <div className="flex-1 flex flex-col justify-between">
                                    <div>
                                        <h3 className="font-bold text-gray-800 line-clamp-1">{item.name}</h3>
                                        <p className="text-sm text-gray-500 line-clamp-2 mt-1">{item.description || 'Delicious food item ready for you.'}</p>
                                    </div>
                                    <div className="flex items-center justify-between mt-3">
                                        <span className="font-bold text-blue-600">${item.price.toFixed(2)}</span>
                                        <button
                                            onClick={() => handleAddToCart(item)}
                                            className="bg-blue-600 hover:bg-blue-700 text-white p-2 rounded-full shadow-lg shadow-blue-500/30 transition-all hover:scale-105 active:scale-95"
                                        >
                                            <Plus className="w-5 h-5" />
                                        </button>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}
