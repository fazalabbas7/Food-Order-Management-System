import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { orderAPI } from '../services/api';
import { useConfig } from '../context/ConfigContext'; // Import useConfig
import GoogleMapComponent from '../components/GoogleMapComponent'; // Import the new map component

const OrderDetails = () => {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const { googleMapsApiKey, loadingConfig, configError } = useConfig(); // Get API key from context

  // Placeholder for restaurant's live location (for Takeout map)
  const restaurantLiveLocation = { lat: 33.6844, lng: 73.0479 }; // Example: Islamabad, Pakistan

  useEffect(() => {
    const loadOrder = async () => {
      try {
        const response = await orderAPI.getById(id);
        setOrder(response.data.data);
      } catch (error) {
        console.error('Error fetching order:', error);
      } finally {
        setLoading(false);
      }
    };
    loadOrder();
  }, [id]);

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING':
        return 'bg-yellow-100 text-yellow-800';
      case 'CONFIRMED':
        return 'bg-blue-100 text-blue-800';
      case 'PREPARING':
        return 'bg-orange-100 text-orange-800';
      case 'READY':
        return 'bg-green-100 text-green-800';
      case 'SERVED':
        return 'bg-purple-100 text-purple-800';
      case 'COMPLETED':
        return 'bg-gray-100 text-gray-800';
      case 'CANCELLED':
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  const getOrderTypeIcon = (type) => {
    switch (type) {
      case 'DINE_IN':
        return '🍽️';
      case 'TAKEOUT':
        return '🥡';
      case 'DELIVERY':
        return '🚗';
      default:
        return '📦';
    }
  };

  // Handle loading and error states for config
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

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-primary-600 mx-auto"></div>
          <p className="mt-4 text-gray-600">Loading order details...</p>
        </div>
      </div>
    );
  }

  if (!order) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <p className="text-gray-600">Order not found</p>
          <Link to="/orders" className="text-primary-600 hover:underline">
            Back to Orders
          </Link>
        </div>
      </div>
    );
  }

  const deliveryMapCenter = order.deliveryAddress?.latitude && order.deliveryAddress?.longitude ?
    { lat: order.deliveryAddress.latitude, lng: order.deliveryAddress.longitude } :
    null;

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        <Link to="/orders" className="inline-flex items-center text-primary-600 hover:text-primary-700 mb-6">
          <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
          </svg>
          Back to Orders
        </Link>

        <div className="bg-white rounded-xl shadow-lg overflow-hidden">
          {/* Order Header */}
          <div className="bg-gradient-to-r from-primary-600 to-orange-500 text-white p-6">
            <div className="flex items-center justify-between">
              <div>
                <div className="flex items-center gap-3 mb-2">
                  <span className="text-3xl">{getOrderTypeIcon(order.orderType)}</span>
                  <h1 className="text-2xl font-bold">Order #{order.orderNumber}</h1>
                </div>
                <p className="text-orange-100">
                  Placed on {new Date(order.orderTime).toLocaleString()}
                </p>
              </div>
              <span className={`px-4 py-2 rounded-full text-sm font-bold ${getStatusColor(order.status)}`}>
                {order.status}
              </span>
            </div>
          </div>

          <div className="p-6">
            {/* Order Info */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
              <div>
                <h3 className="text-lg font-semibold text-gray-900 mb-3">Order Information</h3>
                <div className="space-y-2">
                  <div className="flex justify-between">
                    <span className="text-gray-600">Order Type:</span>
                    <span className="font-medium">{order.orderType.replace('_', ' ')}</span>
                  </div>

                  {order.orderType === 'DELIVERY' && order.deliveryAddress && (
                    <>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Delivery Address:</span>
                        <span className="font-medium">
                          {order.deliveryAddress.street}, {order.deliveryAddress.city}, {order.deliveryAddress.postalCode}
                        </span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Coordinates:</span>
                        <span className="font-medium">
                          Lat: {order.deliveryAddress.latitude?.toFixed(4)}, Lng: {order.deliveryAddress.longitude?.toFixed(4)}
                        </span>
                      </div>
                      {order.estimatedDeliveryTime && (
                        <div className="flex justify-between">
                          <span className="text-gray-600">Estimated Delivery:</span>
                          <span className="font-medium">
                            {new Date(order.estimatedDeliveryTime).toLocaleString()}
                          </span>
                        </div>
                      )}
                      {order.actualDeliveryTime && (
                        <div className="flex justify-between">
                          <span className="text-gray-600">Actual Delivery:</span>
                          <span className="font-medium">
                            {new Date(order.actualDeliveryTime).toLocaleString()}
                          </span>
                        </div>
                      )}
                      {/* Google Map for Delivery Location */}
                      {googleMapsApiKey && deliveryMapCenter && (
                        <GoogleMapComponent
                          apiKey={googleMapsApiKey}
                          center={deliveryMapCenter}
                          markerPosition={deliveryMapCenter}
                        />
                      )}
                    </>
                  )}

                  {order.orderType === 'TAKEOUT' && (
                    <>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Pickup Location:</span>
                        <span className="font-medium">{order.pickupLocation || 'Restaurant Address'}</span>
                      </div>
                      {order.estimatedPickupTime && (
                        <div className="flex justify-between">
                          <span className="text-gray-600">Estimated Pickup:</span>
                          <span className="font-medium">
                            {new Date(order.estimatedPickupTime).toLocaleString()}
                          </span>
                        </div>
                      )}
                      {/* Google Map for Restaurant Location */}
                      {googleMapsApiKey && (
                        <GoogleMapComponent
                          apiKey={googleMapsApiKey}
                          center={restaurantLiveLocation}
                          markerPosition={restaurantLiveLocation}
                        />
                      )}
                    </>
                  )}

                  {order.orderType === 'DINE_IN' && order.reservation && (
                    <>
                      <h4 className="text-md font-semibold text-gray-800 mt-4 mb-2">Reservation Details</h4>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Reserved By:</span>
                        <span className="font-medium">{order.reservation.reservationName}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Phone:</span>
                        <span className="font-medium">{order.reservation.reservationPhoneNumber}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Email:</span>
                        <span className="font-medium">{order.reservation.reservationEmail}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Table:</span>
                        <span className="font-medium">{order.reservation.tableNumber || 'N/A'}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Reservation Time:</span>
                        <span className="font-medium">
                          {new Date(order.reservation.reservationTime).toLocaleString()}
                        </span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-gray-600">Number of Guests:</span>
                        <span className="font-medium">{order.reservation.numberOfGuests}</span>
                      </div>
                      {order.reservation.specialRequests && (
                        <div className="flex justify-between">
                          <span className="text-gray-600">Special Requests:</span>
                          <span className="font-medium">{order.reservation.specialRequests}</span>
                        </div>
                      )}
                    </>
                  )}
                </div>
              </div>

              <div>
                <h3 className="text-lg font-semibold text-gray-900 mb-3">Payment Summary</h3>
                <div className="space-y-2">
                  <div className="flex justify-between">
                    <span className="text-gray-600">Subtotal:</span>
                    <span className="font-medium">Rs. {order.totalAmount.toFixed(2)}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-600">Tax (10%):</span>
                    <span className="font-medium">Rs. {order.taxAmount.toFixed(2)}</span>
                  </div>
                  {order.discountAmount > 0 && (
                    <div className="flex justify-between">
                      <span className="text-gray-600">Discount:</span>
                      <span className="font-medium text-green-600">
                        -Rs. {order.discountAmount.toFixed(2)}
                      </span>
                    </div>
                  )}
                  <div className="flex justify-between pt-2 border-t border-gray-200">
                    <span className="text-lg font-bold text-gray-900">Total:</span>
                    <span className="text-lg font-bold text-primary-600">
                      Rs. {order.finalAmount.toFixed(2)}
                    </span>
                  </div>
                </div>
              </div>
            </div>

            {/* Order Items */}
            <div className="mb-6">
              <h3 className="text-lg font-semibold text-gray-900 mb-3">Order Items</h3>
              <div className="bg-gray-50 rounded-lg p-4">
                {order.orderItems?.map((item, index) => (
                  <div
                    key={index}
                    className="flex justify-between items-center py-3 border-b border-gray-200 last:border-0"
                  >
                    <div>
                      <p className="font-medium text-gray-900">{item.menuItemName}</p>
                      <p className="text-sm text-gray-500">
                        Qty: {item.quantity} × Rs. {item.unitPrice.toFixed(2)}
                      </p>
                      {item.specialInstructions && (
                        <p className="text-sm text-gray-500 italic">
                          Note: {item.specialInstructions}
                        </p>
                      )}
                    </div>
                    <p className="font-semibold text-gray-900">Rs. {item.totalPrice.toFixed(2)}</p>
                  </div>
                ))}
              </div>
            </div>

            {/* Special Instructions */}
            {order.specialInstructions && (
              <div className="mb-6">
                <h3 className="text-lg font-semibold text-gray-900 mb-3">General Instructions</h3>
                <p className="text-gray-600 bg-gray-50 rounded-lg p-4">{order.specialInstructions}</p>
              </div>
            )}

            {/* Payment Info */}
            {order.payment && (
              <div>
                <h3 className="text-lg font-semibold text-gray-900 mb-3">Payment Details</h3>
                <div className="bg-gray-50 rounded-lg p-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <p className="text-sm text-gray-600">Payment Method:</p>
                      <p className="font-medium">{order.payment.paymentMethod}</p>
                    </div>
                    <div>
                      <p className="text-sm text-gray-600">Status:</p>
                      <p className="font-medium">{order.payment.status}</p>
                    </div>
                    {order.payment.transactionId && (
                      <div>
                        <p className="text-sm text-gray-600">Transaction ID:</p>
                        <p className="font-medium">{order.payment.transactionId}</p>
                      </div>
                    )}
                    {order.payment.cardLastFourDigits && (
                      <div>
                        <p className="text-sm text-gray-600">Card:</p>
                        <p className="font-medium">**** {order.payment.cardLastFourDigits}</p>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default OrderDetails;