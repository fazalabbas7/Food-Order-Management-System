import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useCart } from '../context/CartContext';
import { useAuth } from '../context/AuthContext';
import { useConfig } from '../context/ConfigContext';
import { orderAPI, tableAPI, paymentAPI } from '../services/api';
import Modal from '../components/Modal';
import PaymentForm from '../components/PaymentForm';

const Checkout = () => {
  const { cart, getCartTotal, clearCart } = useCart();
  const { user } = useAuth();
  const { loadingConfig, configError } = useConfig();
  const navigate = useNavigate();

  const [orderType, setOrderType] = useState('DELIVERY');
  const [tables, setTables] = useState([]);
  const [specialInstructions, setSpecialInstructions] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showConfirmationModal, setShowConfirmationModal] = useState(false);
  const [orderSuccess, setOrderSuccess] = useState(false);
  const [successMessage, setSuccessMessage] = useState('');

  // New state for customer contact details for DELIVERY/TAKEOUT
  const [customerFullName, setCustomerFullName] = useState('');
  const [customerEmail, setCustomerEmail] = useState('');
  const [customerPhoneNumber, setCustomerPhoneNumber] = useState('');

  // State for DELIVERY
  const [deliveryAddress, setDeliveryAddress] = useState({
    street: '',
    city: '',
    postalCode: '',
    latitude: null,
    longitude: null,
  });

  // State for TAKEOUT
  const [pickupLocation, setPickupLocation] = useState('Restaurant Address: 123 Food St, City, Country'); // Default restaurant address
  const [estimatedPickupTime, setEstimatedPickupTime] = useState('');

  // State for DINE_IN
  const [reservationDetails, setReservationDetails] = useState({
    tableId: '',
    reservationTime: '',
    numberOfGuests: 1,
    reservationName: user?.fullName || '',
    reservationPhoneNumber: user?.phoneNumber || '',
    reservationEmail: user?.email || '',
    specialRequests: '',
  });

  const [paymentMethod, setPaymentMethod] = useState('CASH');
  const [cardDetails, setCardDetails] = useState(null);

  useEffect(() => {
    if (cart.length === 0) {
      navigate('/menu');
      return;
    }

    if (!user) {
      navigate('/login');
      return;
    }

    // Initialize customer contact details for DELIVERY/TAKEOUT
    setCustomerFullName(user?.fullName || '');
    setCustomerEmail(user?.email || '');
    setCustomerPhoneNumber(user?.phoneNumber || '');

    setReservationDetails(prev => ({
      ...prev,
      reservationName: user?.fullName || '',
      reservationPhoneNumber: user?.phoneNumber || '',
      reservationEmail: user?.email || '',
    }));

    const loadTables = async () => {
      try {
        const response = await tableAPI.getAvailable();
        setTables(response.data.data);
      } catch (error) {
        console.error('Error fetching tables:', error);
        setError('Failed to load available tables.');
      }
    };
    loadTables();
  }, [cart, user, navigate]);

  const handleReservationChange = (e) => {
    const { name, value } = e.target;
    setReservationDetails(prev => ({ ...prev, [name]: value }));
  };

  const validateOrderData = () => {
    if (orderType === 'DELIVERY') {
      if (!customerFullName || !customerEmail || !customerPhoneNumber) {
        setError('Your Name, Email, and Phone Number are required for delivery.');
        return false;
      }
      if (!deliveryAddress.street || !deliveryAddress.city || !deliveryAddress.postalCode) {
        setError('Street, City, and Postal Code are required for delivery.');
        return false;
      }
    } else if (orderType === 'TAKEOUT') {
      if (!customerFullName || !customerEmail || !customerPhoneNumber) {
        setError('Your Name, Email, and Phone Number are required for takeout.');
        return false;
      }
      if (!estimatedPickupTime) {
        setError('Estimated pickup time is required for takeout.');
        return false;
      }
    } else if (orderType === 'DINE_IN') {
      if (!reservationDetails.tableId || !reservationDetails.reservationTime || !reservationDetails.numberOfGuests || !reservationDetails.reservationName || !reservationDetails.reservationPhoneNumber || !reservationDetails.reservationEmail) {
        setError('All reservation details (Table, Time, Guests, Name, Phone, Email) are required for dine-in.');
        return false;
      }
      if (reservationDetails.numberOfGuests < 1) {
        setError('Number of guests must be at least 1.');
        return false;
      }
    }
    if (paymentMethod === 'CREDIT_CARD') {
      if (!cardDetails || !cardDetails.isValid) {
        setError('Please fill in all card details correctly.');
        return false;
      }
    }
    return true;
  };

  const handlePlaceOrderClick = (e) => {
    e.preventDefault();
    setError('');
    if (!validateOrderData()) {
      return;
    }
    setShowConfirmationModal(true);
  };

  const confirmOrder = async () => {
    setShowConfirmationModal(false);
    setLoading(true);

    try {
      const subtotal = getCartTotal();
      const taxAmount = subtotal * 0.1;
      const finalAmount = subtotal + taxAmount;

      const orderData = {
        customerId: user.customerId,
        orderType: orderType,
        totalAmount: subtotal,
        taxAmount: taxAmount,
        discountAmount: 0,
        finalAmount: finalAmount,
        specialInstructions: specialInstructions,
        orderItems: cart.map(item => ({
          menuItemId: item.menuItemId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          totalPrice: item.totalPrice,
          specialInstructions: item.specialInstructions || ''
        }))
      };

      // Add customer contact details to orderData for DELIVERY/TAKEOUT
      if (orderType === 'DELIVERY' || orderType === 'TAKEOUT') {
        orderData.customerFullName = customerFullName;
        orderData.customerEmail = customerEmail;
        orderData.customerPhoneNumber = customerPhoneNumber;
      }

      if (orderType === 'DELIVERY') {
        orderData.deliveryAddress = deliveryAddress;
        orderData.estimatedDeliveryTime = new Date(Date.now() + 30 * 60000).toISOString();
      } else if (orderType === 'TAKEOUT') {
        orderData.pickupLocation = pickupLocation;
        orderData.estimatedPickupTime = new Date(estimatedPickupTime).toISOString();
      } else if (orderType === 'DINE_IN') {
        orderData.reservation = {
          customerId: user.customerId,
          tableId: Number(reservationDetails.tableId),
          reservationTime: new Date(reservationDetails.reservationTime).toISOString(),
          numberOfGuests: Number(reservationDetails.numberOfGuests),
          reservationName: reservationDetails.reservationName,
          reservationPhoneNumber: reservationDetails.reservationPhoneNumber,
          reservationEmail: reservationDetails.reservationEmail,
          specialRequests: reservationDetails.specialRequests,
        };
      }

      const orderResponse = await orderAPI.create(orderData);
      
      if (orderResponse.data.success) {
        const createdOrder = orderResponse.data.data;
        const paymentData = {
          orderId: createdOrder.id,
          amount: finalAmount,
          paymentMethod: paymentMethod,
        };
        if (paymentMethod === 'CREDIT_CARD' && cardDetails) {
          paymentData.cardLastFourDigits = cardDetails.lastFourDigits;
        }
        await paymentAPI.create(paymentData);
        clearCart();
        setOrderSuccess(true);
        setSuccessMessage(paymentMethod === 'CASH'
          ? 'Your order has been placed successfully! Pay with cash upon delivery.'
          : 'Your order has been placed successfully! Your card payment will be processed.');
      }
    } catch (err) {
      console.error('Order creation error:', err);
      setError(err.response?.data?.message || 'Failed to create order. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  const subtotal = getCartTotal();
  const taxAmount = subtotal * 0.1;
  const finalAmount = subtotal + taxAmount;

  // Handle loading and error states for config (still relevant for other config if any)
  if (loadingConfig) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-primary-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading configuration...</p>
        </div>
      </div>
    );
  }

  if (configError) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <p className="text-red-600">Error loading application configuration: {configError}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <h1 className="text-3xl font-bold text-gray-900 mb-8">Checkout</h1>

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Order Form */}
          <div className="bg-white rounded-xl shadow-lg p-6">
            <h2 className="text-xl font-bold text-gray-900 mb-6">Order Details</h2>
            
            <form onSubmit={handlePlaceOrderClick}>
              {/* Order Type */}
              <div className="mb-6">
                <label className="block text-sm font-medium text-gray-700 mb-3">
                  Order Type
                </label>
                <div className="grid grid-cols-3 gap-3">
                  {['DELIVERY', 'TAKEOUT', 'DINE_IN'].map((type) => (
                    <button
                      key={type}
                      type="button"
                      onClick={() => setOrderType(type)}
                      className={`p-4 rounded-lg border-2 transition-colors ${
                        orderType === type
                          ? 'border-primary-600 bg-primary-50 text-primary-600'
                          : 'border-gray-200 hover:border-gray-300'
                      }`}
                    >
                      <div className="text-2xl mb-1">
                        {type === 'DELIVERY' ? '🚗' : type === 'TAKEOUT' ? '🥡' : '🍽️'}
                      </div>
                      <div className="text-sm font-medium">
                        {type.replace('_', ' ')}
                      </div>
                    </button>
                  ))}
                </div>
              </div>

              {/* Conditional Fields based on Order Type */}
              {orderType === 'DELIVERY' && (
                <div className="space-y-4 mb-6">
                  <h3 className="text-lg font-semibold text-gray-800">Delivery Information</h3>
                  {/* User Details for Delivery */}
                  <div className="space-y-4">
                    <div>
                      <label htmlFor="deliveryFullName" className="block text-sm font-medium text-gray-700 mb-1">Your Name</label>
                      <input
                        type="text"
                        id="deliveryFullName"
                        value={customerFullName}
                        onChange={(e) => setCustomerFullName(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="Your Full Name"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="deliveryPhoneNumber" className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                      <input
                        type="tel"
                        id="deliveryPhoneNumber"
                        value={customerPhoneNumber}
                        onChange={(e) => setCustomerPhoneNumber(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., +1234567890"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="deliveryEmail" className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                      <input
                        type="email"
                        id="deliveryEmail"
                        value={customerEmail}
                        onChange={(e) => setCustomerEmail(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., your@example.com"
                        required
                      />
                    </div>
                  </div>
                  {/* End User Details for Delivery */}
                  <div>
                    <label htmlFor="street" className="block text-sm font-medium text-gray-700 mb-1">Street Address</label>
                    <input
                      type="text"
                      id="street"
                      name="street"
                      value={deliveryAddress.street}
                      onChange={(e) => setDeliveryAddress(prev => ({ ...prev, street: e.target.value }))}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      placeholder="e.g., 123 Main St"
                      required
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label htmlFor="city" className="block text-sm font-medium text-gray-700 mb-1">City</label>
                      <input
                        type="text"
                        id="city"
                        name="city"
                        value={deliveryAddress.city}
                        onChange={(e) => setDeliveryAddress(prev => ({ ...prev, city: e.target.value }))}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., New York"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="postalCode" className="block text-sm font-medium text-gray-700 mb-1">Postal Code</label>
                      <input
                        type="text"
                        id="postalCode"
                        name="postalCode"
                        value={deliveryAddress.postalCode}
                        onChange={(e) => setDeliveryAddress(prev => ({ ...prev, postalCode: e.target.value }))}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., 10001"
                        required
                      />
                    </div>
                  </div>
                  <p className="text-sm text-gray-500 text-center mt-2">
                    (Address will be used for delivery. Geocoding functionality has been removed.)
                  </p>
                </div>
              )}

              {orderType === 'TAKEOUT' && (
                <div className="space-y-4 mb-6">
                  <h3 className="text-lg font-semibold text-gray-800">Takeout Information</h3>
                  {/* User Details for Takeout */}
                  <div className="space-y-4">
                    <div>
                      <label htmlFor="takeoutFullName" className="block text-sm font-medium text-gray-700 mb-1">Your Name</label>
                      <input
                        type="text"
                        id="takeoutFullName"
                        value={customerFullName}
                        onChange={(e) => setCustomerFullName(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="Your Full Name"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="takeoutPhoneNumber" className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                      <input
                        type="tel"
                        id="takeoutPhoneNumber"
                        value={customerPhoneNumber}
                        onChange={(e) => setCustomerPhoneNumber(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., +1234567890"
                        required
                      />
                    </div>
                    <div>
                      <label htmlFor="takeoutEmail" className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                      <input
                        type="email"
                        id="takeoutEmail"
                        value={customerEmail}
                        onChange={(e) => setCustomerEmail(e.target.value)}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        placeholder="e.g., your@example.com"
                        required
                      />
                    </div>
                  </div>
                  {/* End User Details for Takeout */}
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Pickup Location</label>
                    <p className="px-4 py-2 bg-gray-100 border border-gray-300 rounded-lg">{pickupLocation}</p>
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">Estimated Pickup Date & Time</label>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                      <input
                        type="date"
                        value={estimatedPickupTime ? estimatedPickupTime.split('T')[0] : ''}
                        onChange={(e) => {
                          const date = e.target.value;
                          const time = estimatedPickupTime?.split('T')[1] || '';
                          setEstimatedPickupTime(time ? `${date}T${time}` : date);
                        }}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        required
                      />
                      <input
                        type="time"
                        value={estimatedPickupTime ? estimatedPickupTime.split('T')[1] || '' : ''}
                        onChange={(e) => {
                          const time = e.target.value;
                          const date = estimatedPickupTime?.split('T')[0] || '';
                          setEstimatedPickupTime(date ? `${date}T${time}` : time);
                        }}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        required
                      />
                    </div>
                  </div>
                  <p className="text-sm text-gray-500 text-center mt-2">
                    (Restaurant location details are available internally.)
                  </p>
                </div>
              )}

              {orderType === 'DINE_IN' && (
                <div className="space-y-4 mb-6">
                  <h3 className="text-lg font-semibold text-gray-800">Dine-In Reservation Details</h3>
                  <div>
                    <label htmlFor="reservationName" className="block text-sm font-medium text-gray-700 mb-1">Reservation Name</label>
                    <input
                      type="text"
                      id="reservationName"
                      name="reservationName"
                      value={reservationDetails.reservationName}
                      onChange={handleReservationChange}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      placeholder="Your Full Name"
                      required
                    />
                  </div>
                  <div>
                    <label htmlFor="reservationPhoneNumber" className="block text-sm font-medium text-gray-700 mb-1">Phone Number</label>
                    <input
                      type="tel"
                      id="reservationPhoneNumber"
                      name="reservationPhoneNumber"
                      value={reservationDetails.reservationPhoneNumber}
                      onChange={handleReservationChange}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      placeholder="e.g., +1234567890"
                      required
                    />
                  </div>
                  <div>
                    <label htmlFor="reservationEmail" className="block text-sm font-medium text-gray-700 mb-1">Email</label>
                    <input
                      type="email"
                      id="reservationEmail"
                      name="reservationEmail"
                      value={reservationDetails.reservationEmail}
                      onChange={handleReservationChange}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      placeholder="e.g., your@example.com"
                      required
                    />
                  </div>
                  <div>
                    <label htmlFor="tableId" className="block text-sm font-medium text-gray-700 mb-1">Select Table</label>
                    <select
                      id="tableId"
                      name="tableId"
                      value={reservationDetails.tableId}
                      onChange={handleReservationChange}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      required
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
                    <label className="block text-sm font-medium text-gray-700 mb-1">Reservation Date & Time</label>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                      <input
                        type="date"
                        value={reservationDetails.reservationTime ? reservationDetails.reservationTime.split('T')[0] : ''}
                        onChange={(e) => {
                          const date = e.target.value;
                          const time = reservationDetails.reservationTime?.split('T')[1] || '';
                          setReservationDetails(prev => ({ ...prev, reservationTime: time ? `${date}T${time}` : date }));
                        }}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        required
                      />
                      <input
                        type="time"
                        value={reservationDetails.reservationTime ? reservationDetails.reservationTime.split('T')[1] || '' : ''}
                        onChange={(e) => {
                          const time = e.target.value;
                          const date = reservationDetails.reservationTime?.split('T')[0] || '';
                          setReservationDetails(prev => ({ ...prev, reservationTime: date ? `${date}T${time}` : time }));
                        }}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                        required
                      />
                    </div>
                  </div>
                  <div>
                    <label htmlFor="numberOfGuests" className="block text-sm font-medium text-gray-700 mb-1">Number of Guests</label>
                    <input
                      type="number"
                      id="numberOfGuests"
                      name="numberOfGuests"
                      value={reservationDetails.numberOfGuests}
                      onChange={handleReservationChange}
                      min="1"
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      required
                    />
                  </div>
                  <div>
                    <label htmlFor="specialRequests" className="block text-sm font-medium text-gray-700 mb-1">Special Requests (Optional)</label>
                    <textarea
                      id="specialRequests"
                      name="specialRequests"
                      value={reservationDetails.specialRequests}
                      onChange={handleReservationChange}
                      rows={2}
                      className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                      placeholder="e.g., window seat, high chair"
                    />
                  </div>
                </div>
              )}

              {/* Payment Method */}
              <div className="mb-6">
                <label className="block text-sm font-medium text-gray-700 mb-3">
                  Payment Method
                </label>
                <div className="grid grid-cols-2 gap-3">
                  <button
                    type="button"
                    onClick={() => setPaymentMethod('CASH')}
                    className={`p-4 rounded-lg border-2 transition-colors ${
                      paymentMethod === 'CASH'
                        ? 'border-primary-600 bg-primary-50 text-primary-600'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <div className="text-2xl mb-1">💵</div>
                    <div className="text-sm font-medium">Cash on Delivery</div>
                  </button>
                  <button
                    type="button"
                    onClick={() => setPaymentMethod('CREDIT_CARD')}
                    className={`p-4 rounded-lg border-2 transition-colors ${
                      paymentMethod === 'CREDIT_CARD'
                        ? 'border-primary-600 bg-primary-50 text-primary-600'
                        : 'border-gray-200 hover:border-gray-300'
                    }`}
                  >
                    <div className="text-2xl mb-1">💳</div>
                    <div className="text-sm font-medium">Credit / Debit Card</div>
                  </button>
                </div>
                {paymentMethod === 'CREDIT_CARD' && (
                  <div className="mt-4">
                    <PaymentForm value={cardDetails} onChange={setCardDetails} />
                  </div>
                )}
              </div>

              {/* Special Instructions (General) */}
              <div className="mb-6">
                <label htmlFor="specialInstructions" className="block text-sm font-medium text-gray-700 mb-2">
                  General Special Instructions (Optional)
                </label>
                <textarea
                  id="specialInstructions"
                  value={specialInstructions}
                  onChange={(e) => setSpecialInstructions(e.target.value)}
                  rows={3}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500"
                  placeholder="Any general special requests for the order..."
                />
              </div>

              <button
                type="submit"
                disabled={loading || cart.length === 0}
                className="w-full px-6 py-3 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
              >
                {loading ? 'Processing...' : 'Proceed to Place Order'}
              </button>
            </form>
          </div>

          {/* Order Summary */}
          <div className="bg-white rounded-xl shadow-lg p-6">
            <h2 className="text-xl font-bold text-gray-900 mb-6">Order Summary</h2>
            
            <div className="space-y-4 mb-6">
              {cart.map((item) => (
                <div key={item.menuItemId} className="flex justify-between items-center">
                  <div>
                    <p className="font-medium text-gray-900">{item.menuItemName}</p>
                    <p className="text-sm text-gray-500">Qty: {item.quantity} × Rs. {item.unitPrice.toFixed(2)}</p>
                  </div>
                  <p className="font-medium text-gray-900">Rs. {item.totalPrice.toFixed(2)}</p>
                </div>
              ))}
            </div>

            <div className="border-t border-gray-200 pt-4 space-y-2">
              <div className="flex justify-between text-gray-600">
                <span>Subtotal</span>
                <span>Rs. {subtotal.toFixed(2)}</span>
              </div>
              <div className="flex justify-between text-gray-600">
                <span>Tax (10%)</span>
                <span>Rs. {taxAmount.toFixed(2)}</span>
              </div>
              <div className="flex justify-between text-xl font-bold text-gray-900 pt-2 border-t border-gray-200">
                <span>Total</span>
                <span className="text-primary-600">Rs. {finalAmount.toFixed(2)}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Confirmation Modal */}
      <Modal show={showConfirmationModal} onClose={() => setShowConfirmationModal(false)}>
        <h2 className="text-2xl font-bold mb-4">Confirm Your Order</h2>
        <p className="text-gray-700 mb-4">Please review your order details before confirming.</p>
        
        <div className="mb-4 p-3 bg-gray-50 rounded-lg">
          <p className="font-semibold">Order Type: <span className="text-primary-600">{orderType.replace('_', ' ')}</span></p>
          {(orderType === 'DELIVERY' || orderType === 'TAKEOUT') && (
            <>
              <p>Name: {customerFullName}</p>
              <p>Phone: {customerPhoneNumber}</p>
              <p>Email: {customerEmail}</p>
            </>
          )}
          {orderType === 'DELIVERY' && (
            <p>Delivery To: {deliveryAddress.street}, {deliveryAddress.city}, {deliveryAddress.postalCode}</p>
          )}
          {orderType === 'TAKEOUT' && (
            <p>Pickup Time: {new Date(estimatedPickupTime).toLocaleString()}</p>
          )}
          {orderType === 'DINE_IN' && (
            <>
              <p>Reservation Name: {reservationDetails.reservationName}</p>
              <p>Table: {tables.find(t => t.id === Number(reservationDetails.tableId))?.tableNumber || 'N/A'}</p>
              <p>Time: {new Date(reservationDetails.reservationTime).toLocaleString()}</p>
              <p>Guests: {reservationDetails.numberOfGuests}</p>
            </>
          )}
          <p className="font-semibold mt-2">Total Amount: <span className="text-primary-600">Rs. {finalAmount.toFixed(2)}</span></p>
          <p className="mt-2">
            Payment Method: <span className="font-semibold text-primary-600">
              {paymentMethod === 'CASH' ? 'Cash on Delivery' : 'Credit / Debit Card'}
            </span>
          </p>
          {paymentMethod === 'CREDIT_CARD' && cardDetails?.lastFourDigits && (
            <p className="text-sm text-gray-500">Card ending in **** {cardDetails.lastFourDigits}</p>
          )}
        </div>

        <div className="flex justify-end space-x-4">
          <button
            onClick={() => setShowConfirmationModal(false)}
            className="px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-100"
          >
            Cancel
          </button>
          <button
            onClick={confirmOrder}
            disabled={loading}
            className="px-4 py-2 bg-primary-600 text-white rounded-lg hover:bg-primary-700 disabled:opacity-50 disabled:cursor-not-allowed"
          >
            {loading ? 'Confirming...' : 'Confirm Order'}
          </button>
        </div>
      </Modal>

      {/* Order Success Modal */}
      <Modal show={orderSuccess} onClose={() => navigate('/orders')}>
        <div className="text-center">
          <div className="text-green-500 text-6xl mb-4">✅</div>
          <h2 className="text-3xl font-bold mb-3">Order Placed!</h2>
          <p className="text-gray-700 mb-6">{successMessage}</p>
          <button
            onClick={() => navigate('/orders')}
            className="px-6 py-3 bg-primary-600 text-white rounded-lg font-medium hover:bg-primary-700"
          >
            Go to My Orders
          </button>
        </div>
      </Modal>
    </div>
  );
};

export default Checkout;