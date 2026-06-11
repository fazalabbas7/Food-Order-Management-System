import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { orderAPI, menuAPI, categoryAPI, reservationAPI, tableAPI } from '../services/api';

const AdminDashboard = () => {
  const { isAdmin } = useAuth();
  const [activeTab, setActiveTab] = useState('orders');
  const [orders, setOrders] = useState([]);
  const [menuItems, setMenuItems] = useState([]);
  const [categories, setCategories] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [tables, setTables] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    try {
      switch (activeTab) {
        case 'orders': {
          const ordersRes = await orderAPI.getAll();
          setOrders(ordersRes.data.data);
          break;
        }
        case 'menu': {
          const menuRes = await menuAPI.getAll();
          setMenuItems(menuRes.data.data);
          const catRes = await categoryAPI.getAll();
          setCategories(catRes.data.data);
          break;
        }
        case 'reservations': {
          const resRes = await reservationAPI.getAll();
          setReservations(resRes.data.data);
          break;
        }
        case 'tables': {
          const tableRes = await tableAPI.getAll();
          setTables(tableRes.data.data);
          break;
        }
      }
    } catch (error) {
      console.error('Error fetching data:', error);
    }
  };

  useEffect(() => {
    if (!isAdmin()) return;
    const init = async () => {
      setLoading(true);
      await fetchData();
      setLoading(false);
    };
    init();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activeTab, isAdmin]);

  const handleOrderStatusUpdate = async (orderId, status) => {
    try {
      await orderAPI.updateStatus(orderId, status);
      fetchData();
    } catch (error) {
      console.error('Error updating order status:', error);
    }
  };

  const handleToggleMenuItemAvailability = async (itemId) => {
    try {
      await menuAPI.toggleAvailability(itemId);
      fetchData();
    } catch (error) {
      console.error('Error toggling menu item availability:', error);
    }
  };

  const handleToggleTableAvailability = async (tableId) => {
    try {
      await tableAPI.toggleAvailability(tableId);
      fetchData();
    } catch (error) {
      console.error('Error toggling table availability:', error);
    }
  };

  if (!isAdmin()) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <p className="text-gray-600">Access denied. Admin only.</p>
          <Link to="/" className="text-primary-600 hover:underline">
            Go to Home
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">Admin Dashboard</h1>

        {/* Tabs */}
        <div className="flex space-x-4 mb-6 border-b border-gray-200">
          {['orders', 'menu', 'reservations', 'tables'].map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-2 font-medium transition-colors ${
                activeTab === tab
                  ? 'text-primary-600 border-b-2 border-primary-600'
                  : 'text-gray-600 hover:text-gray-900'
              }`}
            >
              {tab.charAt(0).toUpperCase() + tab.slice(1)}
            </button>
          ))}
        </div>

        {loading ? (
          <div className="flex items-center justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
          </div>
        ) : (
          <>
            {/* Orders Tab */}
            {activeTab === 'orders' && (
              <div className="bg-white rounded-xl shadow-lg overflow-hidden">
                <div className="p-6">
                  <h2 className="text-xl font-bold text-gray-900 mb-4">All Orders</h2>
                  <div className="space-y-4">
                    {orders.map((order) => (
                      <div key={order.id} className="border border-gray-200 rounded-lg p-4">
                        <div className="flex items-start justify-between mb-3">
                          <div>
                            <p className="font-semibold text-gray-900">Order #{order.orderNumber}</p>
                            <p className="text-sm text-gray-500">
                              {new Date(order.orderTime).toLocaleString()}
                            </p>
                          </div>
                          <select
                            value={order.status}
                            onChange={(e) => handleOrderStatusUpdate(order.id, e.target.value)}
                            className="px-3 py-1 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary-500"
                          >
                            <option value="PENDING">Pending</option>
                            <option value="CONFIRMED">Confirmed</option>
                            <option value="PREPARING">Preparing</option>
                            <option value="READY">Ready</option>
                            <option value="SERVED">Served</option>
                            <option value="COMPLETED">Completed</option>
                            <option value="CANCELLED">Cancelled</option>
                          </select>
                        </div>
                        <div className="mb-2">
                          <p className="text-sm text-gray-600">
                            <span className="font-medium">Customer:</span> {order.customerName}
                          </p>
                          <p className="text-sm text-gray-600">
                            <span className="font-medium">Type:</span> {order.orderType.replace('_', ' ')}
                          </p>
                          <p className="text-sm text-gray-600">
                            <span className="font-medium">Total:</span> Rs. {order.finalAmount.toFixed(2)}
                          </p>
                        </div>
                        <Link
                          to={`/orders/${order.id}`}
                          className="text-primary-600 hover:underline text-sm"
                        >
                          View Details
                        </Link>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {/* Menu Tab */}
            {activeTab === 'menu' && (
              <div className="space-y-6">
                <div className="bg-white rounded-xl shadow-lg p-6">
                  <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold text-gray-900">Menu Items</h2>
                    <Link
                      to="/admin/menu/new"
                      className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
                    >
                      Add New Item
                    </Link>
                  </div>
                  <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                    {menuItems.map((item) => (
                      <div key={item.id} className="border border-gray-200 rounded-lg p-4">
                        <div className="flex items-start justify-between mb-2">
                          <h3 className="font-semibold text-gray-900">{item.name}</h3>
                          <span
                            className={`px-2 py-1 rounded text-xs font-medium ${
                              item.available ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                            }`}
                          >
                            {item.available ? 'Available' : 'Unavailable'}
                          </span>
                        </div>
                        <p className="text-sm text-gray-600 mb-2">{item.description}</p>
                        <p className="font-bold text-primary-600 mb-3">Rs. {item.price.toFixed(2)}</p>
                        <button
                          onClick={() => handleToggleMenuItemAvailability(item.id)}
                          className="w-full px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium hover:bg-gray-50 transition-colors"
                        >
                          Toggle Availability
                        </button>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="bg-white rounded-xl shadow-lg p-6">
                  <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold text-gray-900">Categories</h2>
                    <Link
                      to="/admin/categories/new"
                      className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
                    >
                      Add Category
                    </Link>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    {categories.map((category) => (
                      <div key={category.id} className="border border-gray-200 rounded-lg p-4 text-center">
                        <h3 className="font-semibold text-gray-900">{category.name}</h3>
                        <span
                          className={`inline-block mt-2 px-2 py-1 rounded text-xs font-medium ${
                            category.active ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                          }`}
                        >
                          {category.active ? 'Active' : 'Inactive'}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {/* Reservations Tab */}
            {activeTab === 'reservations' && (
              <div className="bg-white rounded-xl shadow-lg overflow-hidden">
                <div className="p-6">
                  <h2 className="text-xl font-bold text-gray-900 mb-4">All Reservations</h2>
                  <div className="space-y-4">
                    {reservations.map((reservation) => (
                      <div key={reservation.id} className="border border-gray-200 rounded-lg p-4">
                        <div className="flex items-start justify-between mb-3">
                          <div>
                            <p className="font-semibold text-gray-900">
                              Table {reservation.tableNumber}
                            </p>
                            <p className="text-sm text-gray-500">
                              {new Date(reservation.reservationTime).toLocaleString()}
                            </p>
                          </div>
                          <span className="px-3 py-1 rounded-full text-sm font-medium bg-blue-100 text-blue-800">
                            {reservation.status}
                          </span>
                        </div>
                        <div className="mb-2">
                          <p className="text-sm text-gray-600">
                            <span className="font-medium">Customer:</span> {reservation.customerName}
                          </p>
                          <p className="text-sm text-gray-600">
                            <span className="font-medium">Guests:</span> {reservation.numberOfGuests}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}

            {/* Tables Tab */}
            {activeTab === 'tables' && (
              <div className="bg-white rounded-xl shadow-lg overflow-hidden">
                <div className="p-6">
                  <div className="flex items-center justify-between mb-4">
                    <h2 className="text-xl font-bold text-gray-900">All Tables</h2>
                    <Link
                      to="/admin/tables/new" // Changed from button to Link
                      className="px-4 py-2 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
                    >
                      Add Table
                    </Link>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                    {tables.map((table) => (
                      <div key={table.id} className="border border-gray-200 rounded-lg p-4 text-center">
                        <h3 className="text-2xl font-bold text-gray-900 mb-2">{table.tableNumber}</h3>
                        <p className="text-sm text-gray-600 mb-2">Capacity: {table.capacity}</p>
                        <span
                          className={`inline-block px-3 py-1 rounded-full text-sm font-medium ${
                            table.available ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                          }`}
                        >
                          {table.available ? 'Available' : 'Occupied'}
                        </span>
                        <button
                          onClick={() => handleToggleTableAvailability(table.id)}
                          className="w-full mt-3 px-3 py-2 border border-gray-300 rounded-lg text-sm font-medium hover:bg-gray-50 transition-colors"
                        >
                          Toggle Availability
                        </button>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default AdminDashboard;