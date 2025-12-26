import { useState, useEffect } from 'react';
import restaurantService from '../api/restaurantService';
import { Search, MapPin, Clock, Star } from 'lucide-react';
import { Link } from 'react-router-dom';

export default function RestaurantListPage() {
    const [restaurants, setRestaurants] = useState([]);
    const [loading, setLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');
    const [filterOpen, setFilterOpen] = useState(false);

    useEffect(() => {
        fetchRestaurants();
    }, [filterOpen]);

    const fetchRestaurants = async () => {
        setLoading(true);
        try {
            const data = filterOpen
                ? await restaurantService.getOpenRestaurants()
                : await restaurantService.getAllRestaurants();
            setRestaurants(data);
        } catch (error) {
            console.error("Failed to fetch restaurants", error);
        } finally {
            setLoading(false);
        }
    };

    const filteredRestaurants = restaurants.filter(r =>
        r.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
        r.cuisineType.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="space-y-6">
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                <h1 className="text-3xl font-bold text-gray-800">Restaurants</h1>

                <div className="flex gap-4">
                    <div className="relative">
                        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 w-5 h-5" />
                        <input
                            type="text"
                            placeholder="Search restaurants..."
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none w-full md:w-64"
                        />
                    </div>
                    <label className="flex items-center gap-2 cursor-pointer bg-white px-4 py-2 rounded-lg border border-gray-300 hover:bg-gray-50 transition-colors select-none">
                        <input
                            type="checkbox"
                            checked={filterOpen}
                            onChange={() => setFilterOpen(!filterOpen)}
                            className="w-4 h-4 text-blue-600 rounded focus:ring-blue-500"
                        />
                        <span className="text-sm font-medium text-gray-700">Open Now Only</span>
                    </label>
                </div>
            </div>

            {loading ? (
                <div className="text-center py-20">
                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
                    <p className="mt-4 text-gray-500">Finding best spots for you...</p>
                </div>
            ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                    {filteredRestaurants.map(restaurant => (
                        <Link
                            to={`/restaurants/${restaurant.id}`}
                            key={restaurant.id}
                            className="block bg-white rounded-xl overflow-hidden shadow-sm hover:shadow-lg transition-shadow border border-gray-100 group"
                        >
                            <div className="h-48 bg-gray-200 relative">
                                {/* Placeholder Image handling */}
                                <img
                                    src={`https://source.unsplash.com/800x600/?restaurant,food,${restaurant.cuisineType}`}
                                    alt={restaurant.name}
                                    className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
                                    onError={(e) => {
                                        e.target.onerror = null;
                                        e.target.src = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800&q=80"; // Fallback
                                    }}
                                />
                                <div className="absolute top-4 right-4 bg-white/90 backdrop-blur-sm px-2 py-1 rounded-md text-xs font-bold shadow-sm">
                                    {restaurant.openingTime} - {restaurant.closingTime}
                                </div>
                                {!restaurant.open && (
                                    <div className="absolute inset-0 bg-black/50 flex items-center justify-center">
                                        <span className="bg-red-600 text-white px-4 py-1 rounded-full text-sm font-bold">CLOSED</span>
                                    </div>
                                )}
                            </div>

                            <div className="p-5">
                                <div className="flex justify-between items-start mb-2">
                                    <h2 className="text-xl font-bold text-gray-800 line-clamp-1">{restaurant.name}</h2>
                                    <div className="flex items-center gap-1 bg-green-50 px-2 py-0.5 rounded text-green-700 text-sm font-bold">
                                        <Star className="w-3 h-3 fill-current" />
                                        4.5
                                    </div>
                                </div>
                                <p className="text-gray-500 text-sm mb-4 line-clamp-2">{restaurant.address} • {restaurant.cuisineType}</p>

                                <div className="flex items-center gap-4 text-sm text-gray-500">
                                    <div className="flex items-center gap-1">
                                        <Clock className="w-4 h-4" />
                                        <span>20-30 min</span>
                                    </div>
                                    <div className="flex items-center gap-1">
                                        <MapPin className="w-4 h-4" />
                                        <span>1.2 km</span>
                                    </div>
                                </div>
                            </div>
                        </Link>
                    ))}
                </div>
            )}

            {!loading && filteredRestaurants.length === 0 && (
                <div className="text-center py-20 bg-gray-50 rounded-xl border border-dashed border-gray-300">
                    <p className="text-gray-500 text-lg">No restaurants found matching your criteria.</p>
                    <button
                        onClick={() => { setSearchTerm(''); setFilterOpen(false) }}
                        className="mt-4 text-blue-600 font-medium hover:underline"
                    >
                        Clear filters
                    </button>
                </div>
            )}
        </div>
    );
}
