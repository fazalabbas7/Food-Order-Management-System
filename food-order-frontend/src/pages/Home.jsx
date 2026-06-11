
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Home = () => {
  const { user } = useAuth();

  return (
    <div className="min-h-screen">
      {/* Hero Section */}
      <div className="relative min-h-[70vh] flex items-center bg-cover bg-center" style={{ backgroundImage: "url('/images/backgrounds/hero-bg.jpg')" }}>
        <div className="absolute inset-0 bg-black/55"></div>
        <div className="relative z-10 max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 sm:py-32 text-center text-white">
          <h1 className="text-4xl sm:text-5xl md:text-6xl font-extrabold tracking-tight drop-shadow-lg">
            Delicious Food Delivered to Your Door
          </h1>
          <p className="mt-4 text-xl sm:text-2xl text-orange-100 drop-shadow-md">
            Order from our extensive menu and enjoy restaurant-quality meals at home
          </p>
          <div className="mt-8 flex justify-center gap-4">
            <Link
              to="/menu"
              className="px-8 py-3 bg-white text-primary-600 rounded-lg font-semibold hover:bg-gray-100 transition-colors shadow-lg"
            >
              View Menu
            </Link>
            {!user && (
              <Link
                to="/register"
                className="px-8 py-3 bg-primary-700 text-white rounded-lg font-semibold hover:bg-primary-800 transition-colors shadow-lg"
              >
                Get Started
              </Link>
            )}
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <h2 className="text-3xl font-bold text-center text-gray-900 mb-12">
          Why Choose Us?
        </h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="bg-white p-6 rounded-xl shadow-lg hover:shadow-xl transition-shadow">
            <div className="text-primary-600 text-4xl mb-4">🚀</div>
            <h3 className="text-xl font-semibold text-gray-900 mb-2">Fast Delivery</h3>
            <p className="text-gray-600">
              Get your food delivered quickly and fresh to your doorstep
            </p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-lg hover:shadow-xl transition-shadow">
            <div className="text-primary-600 text-4xl mb-4">🍽️</div>
            <h3 className="text-xl font-semibold text-gray-900 mb-2">Fresh Ingredients</h3>
            <p className="text-gray-600">
              We use only the freshest ingredients in all our dishes
            </p>
          </div>
          <div className="bg-white p-6 rounded-xl shadow-lg hover:shadow-xl transition-shadow">
            <div className="text-primary-600 text-4xl mb-4">⭐</div>
            <h3 className="text-xl font-semibold text-gray-900 mb-2">Best Quality</h3>
            <p className="text-gray-600">
              Experience restaurant-quality food in the comfort of your home
            </p>
          </div>
        </div>
      </div>

      {/* Order Types Section */}
      <div className="bg-gray-50 py-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <h2 className="text-3xl font-bold text-center text-gray-900 mb-12">
            Order Your Way
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="bg-white p-8 rounded-xl shadow-lg text-center hover:shadow-xl transition-shadow">
              <div className="text-5xl mb-4">🍽️</div>
              <h3 className="text-xl font-semibold text-gray-900 mb-2">Dine In</h3>
              <p className="text-gray-600 mb-4">
                Reserve a table and enjoy your meal at our restaurant
              </p>
              <Link
                to="/reservations"
                className="inline-block px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
              >
                Reserve Table
              </Link>
            </div>
            <div className="bg-white p-8 rounded-xl shadow-lg text-center hover:shadow-xl transition-shadow">
              <div className="text-5xl mb-4">🥡</div>
              <h3 className="text-xl font-semibold text-gray-900 mb-2">Takeout</h3>
              <p className="text-gray-600 mb-4">
                Order online and pick up your food at your convenience
              </p>
              <Link
                to="/menu"
                className="inline-block px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
              >
                Order Now
              </Link>
            </div>
            <div className="bg-white p-8 rounded-xl shadow-lg text-center hover:shadow-xl transition-shadow">
              <div className="text-5xl mb-4">🚗</div>
              <h3 className="text-xl font-semibold text-gray-900 mb-2">Delivery</h3>
              <p className="text-gray-600 mb-4">
                Get your food delivered straight to your door
              </p>
              <Link
                to="/menu"
                className="inline-block px-6 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
              >
                Order Now
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* CTA Section */}
      <div className="bg-primary-600 py-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center">
          <h2 className="text-3xl font-bold text-white mb-4">
            Ready to Order?
          </h2>
          <p className="text-xl text-orange-100 mb-8">
            Browse our menu and place your order now
          </p>
          <Link
            to="/menu"
            className="inline-block px-8 py-3 bg-white text-primary-600 rounded-lg font-semibold hover:bg-gray-100 transition-colors shadow-lg"
          >
            View Menu
          </Link>
        </div>
      </div>
    </div>
  );
};

export default Home;
