import { Link } from 'react-router-dom';
import { ArrowRight, Star, Clock } from 'lucide-react';

export default function HomePage() {
    return (
        <div className="space-y-10">
            {/* Hero Section */}
            <div className="relative rounded-2xl overflow-hidden bg-blue-600 text-white shadow-xl">
                <div className="absolute inset-0 bg-gradient-to-r from-blue-600 to-indigo-600 opacity-90"></div>
                <div className="relative p-10 md:p-16 flex flex-col items-start gap-6">
                    <h1 className="text-4xl md:text-5xl font-extrabold tracking-tight">
                        Delicious Food, <br /> Delivered To You.
                    </h1>
                    <p className="text-blue-100 text-lg max-w-lg">
                        Choose from thousands of menus and get your food delivered fresh and fast.
                    </p>
                    <Link to="/restaurants" className="bg-white text-blue-600 px-8 py-3 rounded-full font-bold shadow-lg hover:bg-blue-50 transition-colors flex items-center gap-2">
                        Order Now <ArrowRight className="h-5 w-5" />
                    </Link>
                </div>
            </div>

            {/* Featured Section */}
            <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-6">Explore Categories</h2>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    {['Burger', 'Pizza', 'Sushi', 'Dessert'].map((item) => (
                        <div key={item} className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 hover:shadow-md transition-shadow cursor-pointer text-center group">
                            <div className="w-16 h-16 bg-blue-50 rounded-full mx-auto mb-4 flex items-center justify-center text-2xl group-hover:scale-110 transition-transform">
                                🍔
                            </div>
                            <h3 className="font-semibold text-gray-700">{item}</h3>
                        </div>
                    ))}
                </div>
            </div>

            {/* Recent Orders Placeholder */}
            <div>
                <h2 className="text-2xl font-bold text-gray-800 mb-6">Recent Activity</h2>
                <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-8 text-center text-gray-500">
                    <Clock className="w-12 h-12 mx-auto mb-3 text-gray-300" />
                    <p>No recent orders found. Start exploring!</p>
                </div>
            </div>
        </div>
    );
}
