import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { CartProvider } from './context/CartContext';
import { ConfigProvider } from './context/ConfigContext'; // Import ConfigProvider
import Navbar from './components/Navbar';
import Footer from './components/Footer';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import Menu from './pages/Menu';
import Cart from './pages/Cart';
import Checkout from './pages/Checkout';
import Orders from './pages/Orders';
import OrderDetails from './pages/OrderDetails';
import Reservations from './pages/Reservations';
import AdminDashboard from './pages/AdminDashboard';
import AddMenuItem from './pages/AddMenuItem';
import AddCategory from './pages/AddCategory';
import AddTable from './pages/AddTable';
import ForgotPassword from './pages/ForgotPassword';
import ResetPassword from './pages/ResetPassword';
import AddToCartSuccessModal from './components/AddToCartSuccessModal'; // Import the new modal

const ProtectedRoute = ({ children }) => {
  const { user } = useAuth();
  if (!user) {
    return <Navigate to="/login" />;
  }
  return children;
};

const AdminRoute = ({ children }) => {
  const { isAdmin } = useAuth();
  if (!isAdmin()) {
    return <Navigate to="/" />;
  }
  return children;
};

function App() {
  return (
    <ConfigProvider> {/* Wrap with ConfigProvider */}
      <AuthProvider>
        <CartProvider>
          <Router>
            <div className="flex flex-col min-h-screen">
              <Navbar />
              <main className="flex-grow">
                <Routes>
                  <Route path="/" element={<Home />} />
                  <Route path="/login" element={<Login />} />
                  <Route path="/register" element={<Register />} />
                  <Route path="/forgot-password" element={<ForgotPassword />} />
                  <Route path="/reset-password" element={<ResetPassword />} />
                  <Route path="/menu" element={<Menu />} />
                  <Route 
                    path="/cart" 
                    element={
                      <ProtectedRoute>
                        <Cart />
                      </ProtectedRoute>
                    } 
                  />
                  <Route 
                    path="/checkout" 
                    element={
                      <ProtectedRoute>
                        <Checkout />
                      </ProtectedRoute>
                    } 
                  />
                  <Route 
                    path="/orders" 
                    element={
                      <ProtectedRoute>
                        <Orders />
                      </ProtectedRoute>
                    } 
                  />
                  <Route 
                    path="/orders/:id" 
                    element={
                      <ProtectedRoute>
                        <OrderDetails />
                      </ProtectedRoute>
                    } 
                  />
                  <Route 
                    path="/reservations" 
                    element={
                      <ProtectedRoute>
                        <Reservations />
                      </ProtectedRoute>
                    } 
                  />
                  <Route 
                    path="/admin" 
                    element={
                      <AdminRoute>
                        <AdminDashboard />
                      </AdminRoute>
                    } 
                  />
                  {/* Admin Routes for Add functionality */}
                  <Route 
                    path="/admin/menu/new" 
                    element={
                      <AdminRoute>
                        <AddMenuItem />
                      </AdminRoute>
                    } 
                  />
                  <Route 
                    path="/admin/categories/new" 
                    element={
                      <AdminRoute>
                        <AddCategory />
                      </AdminRoute>
                    } 
                  />
                  <Route 
                    path="/admin/tables/new" 
                    element={
                      <AdminRoute>
                        <AddTable />
                      </AdminRoute>
                    } 
                  />
                </Routes>
              </main>
              <Footer />
              <AddToCartSuccessModal /> {/* Render the success modal globally */}
            </div>
          </Router>
        </CartProvider>
      </AuthProvider>
    </ConfigProvider>
  );
}

export default App;