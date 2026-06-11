import { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { reservationAPI, tableAPI, customerAPI } from '../services/api';

const Reservations = () => {
  const { user } = useAuth();
  const [reservations, setReservations] = useState([]);
  const [tables, setTables] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [formData, setFormData] = useState({
    tableId: '',
    reservationTime: '',
    numberOfGuests: '',
    reservationName: '',
    reservationPhoneNumber: '',
    reservationEmail: '',
    specialRequests: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    if (!user || !user.customerId) { // Ensure customerId exists
      setLoading(false);
      return;
    }
    const loadData = async () => {
      try {
        const [resRes, tableRes] = await Promise.all([
          reservationAPI.getUpcomingByCustomer(user.customerId),
          tableAPI.getAvailable()
        ]);
        setReservations(resRes.data.data);
        setTables(tableRes.data.data);

        // Populate form data with user's details if available
        if (user.customerId) {
          const custRes = await customerAPI.getById(user.customerId);
          const customer = custRes.data.data;
          setFormData(prev => ({
            ...prev,
            reservationName: customer.customerDisplayName || user.fullName || '',
            reservationPhoneNumber: customer.customerPhoneNumber || user.phoneNumber || '',
            reservationEmail: customer.email || user.email || '', // Corrected from customer.user.email to customer.email
          }));
        }
      } catch (error) {
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false);
      }
    };
    loadData();
  }, [user]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    try {
      const reservationData = {
        customerId: user.customerId,
        reservationName: formData.reservationName,
        reservationPhoneNumber: formData.reservationPhoneNumber,
        reservationEmail: formData.reservationEmail,
        tableId: Number(formData.tableId),
        reservationTime: new Date(formData.reservationTime).toISOString(),
        numberOfGuests: Number(formData.numberOfGuests),
        specialRequests: formData.specialRequests,
      };

      const response = await reservationAPI.create(reservationData);
      
      if (response.data.success) {
        setSuccess('Reservation created successfully!');
        setShowForm(false);
        setFormData({
          tableId: '',
          reservationTime: '',
          numberOfGuests: '',
          reservationName: user.fullName || '',
          reservationPhoneNumber: user.phoneNumber || '',
          reservationEmail: user.email || '',
          specialRequests: '',
        });
        fetchReservations(); // Refresh the list of reservations
      }
    } catch (error) {
      setError(error.response?.data?.message || 'Failed to create reservation');
    }
  };

  const fetchReservations = async () => {
    try {
      const response = await reservationAPI.getUpcomingByCustomer(user.customerId);
      setReservations(response.data.data);
    } catch (error) {
      console.error('Error fetching reservations:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (id) => {
    if (!window.confirm('Are you sure you want to cancel this reservation?')) {
      return;
    }

    try {
      await reservationAPI.cancel(id);
      fetchReservations(); // Refresh the list after cancellation
    } catch (error) {
      console.error('Error cancelling reservation:', error);
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING':
        return 'bg-yellow-100 text-yellow-800';
      case 'CONFIRMED':
        return 'bg-green-100 text-green-800';
      case 'CANCELLED':
        return 'bg-red-100 text-red-800';
      case 'COMPLETED':
        return 'bg-gray-100 text-gray-800';
      case 'NO_SHOW':
        return 'bg-orange-100 text-orange-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-primary-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading reservations...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between mb-8">
          <h1 className="text-3xl font-bold text-gray-900">My Reservations</h1>
          <button
            onClick={() => setShowForm(!showForm)}
            className="px-6 py-3 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
          >
            {showForm ? 'Cancel' : 'New Reservation'}
          </button>
        </div>

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
            {error}
          </div>
        )}

        {success && (
          <div className="bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded-lg mb-6">
            {success}
          </div>
        )}

        {/* Reservation Form */}
        {showForm && (
          <div className="bg-white rounded-xl shadow-lg p-6 mb-8">
            <h2 className="text-xl font-bold text-gray-900 mb-6">Create Reservation</h2>
            <form onSubmit={handleSubmit}>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Select Table
                  </label>
                  <select
                    required
                    value={formData.tableId}
                    onChange={(e) => setFormData({ ...formData, tableId: e.target.value })}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  >
                    <option value="">Choose a table</option>
                    {tables.map((table) => (
                      <option key={table.id} value={table.id}>
                        Table {table.tableNumber} (Capacity: {table.capacity})
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Number of Guests
                  </label>
                  <input
                    type="number"
                    required
                    min="1"
                    value={formData.numberOfGuests}
                    onChange={(e) => setFormData({ ...formData, numberOfGuests: e.target.value })}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    placeholder="Enter number of guests"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Your Name
                  </label>
                  <input
                    type="text"
                    required
                    value={formData.reservationName}
                    onChange={(e) => setFormData({ ...formData, reservationName: e.target.value })}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    placeholder="Enter your name"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Phone Number
                  </label>
                  <input
                    type="tel"
                    required
                    value={formData.reservationPhoneNumber}
                    onChange={(e) => setFormData({ ...formData, reservationPhoneNumber: e.target.value })}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    placeholder="Enter your phone number"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Email Address
                  </label>
                  <input
                    type="email"
                    required
                    value={formData.reservationEmail}
                    onChange={(e) => setFormData({ ...formData, reservationEmail: e.target.value })}
                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    placeholder="Enter your email"
                  />
                </div>

                <div className="md:col-span-2">
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Reservation Date & Time
                  </label>
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <input
                      type="date"
                      required
                      value={formData.reservationTime ? formData.reservationTime.split('T')[0] : ''}
                      onChange={(e) => {
                        const date = e.target.value;
                        const time = formData.reservationTime?.split('T')[1] || '';
                        setFormData({ ...formData, reservationTime: time ? `${date}T${time}` : date });
                      }}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    />
                    <input
                      type="time"
                      required
                      value={formData.reservationTime ? formData.reservationTime.split('T')[1] || '' : ''}
                      onChange={(e) => {
                        const time = e.target.value;
                        const date = formData.reservationTime?.split('T')[0] || '';
                        setFormData({ ...formData, reservationTime: date ? `${date}T${time}` : time });
                      }}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                    />
                  </div>
                </div>
              </div>

              <div className="mb-4">
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Special Requests (Optional)
                </label>
                <textarea
                  value={formData.specialRequests}
                  onChange={(e) => setFormData({ ...formData, specialRequests: e.target.value })}
                  rows={3}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Any special requests..."
                />
              </div>

              <button
                type="submit"
                className="w-full px-6 py-3 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 transition-colors"
              >
                Create Reservation
              </button>
            </form>
          </div>
        )}

        {/* Reservations List */}
        {reservations.length === 0 ? (
          <div className="bg-white rounded-xl shadow-lg p-8 text-center">
            <div className="text-6xl mb-4">📅</div>
            <h2 className="text-xl font-semibold text-gray-900 mb-2">No reservations yet</h2>
            <p className="text-gray-600 mb-6">Book a table to enjoy dining with us</p>
          </div>
        ) : (
          <div className="space-y-4">
            {reservations.map((reservation) => (
              <div key={reservation.id} className="bg-white rounded-xl shadow-lg p-6">
                <div className="flex items-start justify-between mb-4">
                  <div>
                    <div className="flex items-center gap-2 mb-2">
                      <span className="text-2xl">🍽️</span>
                      <h3 className="text-lg font-semibold text-gray-900">
                        Table {reservation.tableNumber}
                      </h3>
                    </div>
                    <p className="text-sm text-gray-500">
                      {new Date(reservation.reservationTime).toLocaleString()}
                    </p>
                  </div>
                  <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(reservation.status)}`}>
                    {reservation.status}
                  </span>
                </div>

                <div className="mb-4 space-y-1">
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Name:</span> {reservation.reservationName}
                  </p>
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Phone:</span> {reservation.reservationPhoneNumber}
                  </p>
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Email:</span> {reservation.reservationEmail}
                  </p>
                  <p className="text-sm text-gray-600">
                    <span className="font-medium">Guests:</span> {reservation.numberOfGuests}
                  </p>
                  {reservation.specialRequests && (
                    <p className="text-sm text-gray-600 mt-1">
                      <span className="font-medium">Special Requests:</span> {reservation.specialRequests}
                    </p>
                  )}
                </div>

                {reservation.status === 'CONFIRMED' && (
                  <button
                    onClick={() => handleCancel(reservation.id)}
                    className="px-4 py-2 bg-red-100 text-red-700 rounded-lg font-medium hover:bg-red-200 transition-colors"
                  >
                    Cancel Reservation
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default Reservations;