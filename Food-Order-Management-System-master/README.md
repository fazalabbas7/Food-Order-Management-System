# Food Order Management System

A comprehensive, full-stack Food Order Management System with a professional Spring Boot backend and modern React frontend. This system provides complete restaurant management capabilities including order management, menu management, table reservations, payment processing, customer management, and a beautiful, responsive user interface.

## 🌟 System Overview

This is a production-ready restaurant management solution that handles:
- **Customer Experience**: Online ordering, table reservations, order tracking
- **Restaurant Operations**: Menu management, order processing, table management
- **Administrative Control**: Dashboard for managing all aspects of the restaurant
- **Multi-Channel Support**: Dine-in, Takeout, and Delivery order types

## 🎯 Key Features

### Customer-Facing Features
- **User Authentication**: Secure login, registration, password reset
- **Menu Browsing**: Search and filter menu items by category
- **Shopping Cart**: Add items, manage quantities, view totals
- **Order Placement**: Choose order type (Dine-in, Takeout, Delivery)
- **Order Tracking**: Real-time order status updates
- **Table Reservations**: Book tables for specific dates and times
- **Order History**: View past orders and details

### Administrative Features
- **Dashboard**: Centralized control panel for all operations
- **Order Management**: View, update status, manage all orders
- **Menu Management**: Create, update, delete menu items and categories
- **Table Management**: Manage restaurant tables and availability
- **Reservation Management**: View and manage all reservations
- **Customer Management**: View customer information and loyalty points

### Technical Features
- **JWT Authentication**: Secure token-based authentication
- **Role-Based Access Control**: Admin, Staff, and Customer roles
- **RESTful API**: Clean, well-documented API endpoints
- **Responsive Design**: Mobile-first, works on all devices
- **State Management**: Efficient cart and auth state management
- **Error Handling**: Comprehensive error handling and validation

## 🛠️ Technology Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 3.2.5** - Application framework
- **Spring Data JPA** - Database operations
- **Spring Security** - Security and authentication
- **MySQL Database** - Production database
- **JWT (JSON Web Tokens)** - Authentication tokens
- **Lombok** - Reduce boilerplate code
- **ModelMapper** - Entity-DTO mapping
- **Spring Validation** - Input validation
- **JavaMail** - Email notifications

### Frontend
- **React 18** - UI library
- **Vite** - Build tool and dev server
- **TailwindCSS** - Utility-first CSS framework
- **React Router** - Client-side routing
- **Axios** - HTTP client for API calls
- **Context API** - State management

## 📁 Project Structure

### Backend Structure
```
src/main/java/org/abbas/ordermgmt/
├── config/
│   ├── CorsConfig.java              # CORS configuration for frontend access
│   ├── DataInitializer.java        # Sample data initialization on startup
│   ├── ModelMapperConfig.java      # ModelMapper bean configuration
│   └── SecurityConfig.java        # Spring Security and JWT configuration
├── controller/
│   ├── AuthController.java         # Authentication endpoints (login, register, password reset)
│   ├── CategoryController.java     # Category CRUD endpoints
│   ├── CustomerController.java     # Customer CRUD endpoints
│   ├── MenuItemController.java     # Menu item CRUD endpoints
│   ├── OrderController.java        # Order management endpoints
│   ├── PaymentController.java      # Payment processing endpoints
│   ├── ReservationController.java  # Reservation management endpoints
│   └── TableController.java        # Table management endpoints
├── dto/
│   ├── ApiResponse.java            # Standard API response wrapper
│   ├── AuthResponse.java           # Authentication response with token
│   ├── CategoryDTO.java            # Category data transfer object
│   ├── CustomerDTO.java            # Customer data transfer object
│   ├── ForgotPasswordRequest.java  # Password reset request
│   ├── LoginRequest.java           # Login request
│   ├── MenuItemDTO.java            # Menu item data transfer object
│   ├── OrderDTO.java               # Order data transfer object
│   ├── OrderItemDTO.java           # Order item data transfer object
│   ├── PaymentDTO.java             # Payment data transfer object
│   ├── RegisterRequest.java        # Registration request
│   ├── ReservationDTO.java         # Reservation data transfer object
│   ├── ResetPasswordRequest.java   # Password reset confirmation
│   └── TableDTO.java               # Table data transfer object
├── exception/
│   ├── GlobalExceptionHandler.java # Global exception handling
│   └── ResourceNotFoundException.java # Custom exception for not found resources
├── model/
│   ├── Category.java               # Category entity
│   ├── Customer.java               # Customer entity
│   ├── MenuItem.java               # Menu item entity
│   ├── OrderEntity.java            # Order entity with status enum
│   ├── OrderItem.java              # Order item entity
│   ├── PasswordResetToken.java     # Password reset token entity
│   ├── Payment.java                # Payment entity with status enum
│   ├── Reservation.java            # Reservation entity with status enum
│   ├── Role.java                   # User role entity
│   ├── TableEntity.java            # Table entity
│   └── User.java                   # User entity for authentication
├── repository/
│   ├── CategoryRepository.java     # Category JPA repository
│   ├── CustomerRepository.java     # Customer JPA repository
│   ├── MenuItemRepository.java     # Menu item JPA repository
│   ├── OrderEntityRepository.java  # Order JPA repository
│   ├── OrderItemRepository.java    # Order item JPA repository
│   ├── PasswordResetTokenRepository.java # Password reset tokens
│   ├── PaymentRepository.java      # Payment JPA repository
│   ├── ReservationRepository.java  # Reservation JPA repository
│   ├── RoleRepository.java         # Role JPA repository
│   ├── TableRepository.java        # Table JPA repository
│   └── UserRepository.java         # User JPA repository
├── service/
│   ├── AuthService.java            # Authentication business logic
│   ├── CategoryService.java        # Category business logic
│   ├── CustomerService.java        # Customer business logic
│   ├── MenuItemService.java        # Menu item business logic
│   ├── OrderService.java           # Order business logic
│   ├── PaymentService.java         # Payment business logic
│   ├── ReservationService.java    # Reservation business logic
│   └── TableService.java           # Table business logic
└── FoodOrderManagementApplication.java # Main Spring Boot application
```

### Frontend Structure
```
food-order-frontend/
├── src/
│   ├── components/                  # Reusable UI components
│   │   ├── Navbar.jsx             # Navigation bar with cart indicator
│   │   └── Footer.jsx             # Footer component
│   ├── context/                    # React Context providers
│   │   ├── AuthContext.jsx        # Authentication state management
│   │   └── CartContext.jsx        # Shopping cart state management
│   ├── pages/                      # Page components
│   │   ├── Home.jsx               # Landing page
│   │   ├── Login.jsx              # User login page
│   │   ├── Register.jsx           # User registration page
│   │   ├── Menu.jsx               # Menu browsing page
│   │   ├── Cart.jsx               # Shopping cart page
│   │   ├── Checkout.jsx           # Order checkout page
│   │   ├── Orders.jsx             # Order history page
│   │   ├── OrderDetails.jsx       # Individual order details
│   │   ├── Reservations.jsx       # Table reservations page
│   │   └── AdminDashboard.jsx     # Admin dashboard
│   ├── services/                   # API service layer
│   │   └── api.js                 # Centralized API calls with Axios
│   ├── App.jsx                     # Main app with routing
│   ├── main.jsx                    # Application entry point
│   └── index.css                   # Global styles with Tailwind
├── public/                         # Static assets
├── tailwind.config.js              # TailwindCSS configuration
├── postcss.config.js               # PostCSS configuration
├── vite.config.js                 # Vite configuration
└── package.json                   # Dependencies and scripts
```

## 🔌 API Endpoints

### Authentication Endpoints
- `POST /api/auth/login` - User login with email and password
- `POST /api/auth/register` - New user registration
- `POST /api/auth/forgot-password` - Request password reset link
- `POST /api/auth/reset-password` - Reset password with token

### Customer Management
- `POST /api/customers` - Create a new customer
- `GET /api/customers/{id}` - Get customer by ID
- `GET /api/customers/email/{email}` - Get customer by email
- `GET /api/customers` - Get all customers
- `PUT /api/customers/{id}` - Update customer information
- `DELETE /api/customers/{id}` - Delete customer
- `POST /api/customers/{id}/loyalty-points` - Add loyalty points to customer

### Category Management
- `POST /api/categories` - Create a new category (Admin only)
- `GET /api/categories/{id}` - Get category by ID
- `GET /api/categories` - Get all categories
- `GET /api/categories/active` - Get only active categories
- `PUT /api/categories/{id}` - Update category (Admin only)
- `DELETE /api/categories/{id}` - Delete category (Admin only)

### Menu Item Management
- `POST /api/menu-items` - Create a new menu item (Admin only)
- `GET /api/menu-items/{id}` - Get menu item by ID
- `GET /api/menu-items` - Get all menu items
- `GET /api/menu-items/available` - Get only available menu items
- `GET /api/menu-items/category/{categoryId}` - Get menu items by category
- `GET /api/menu-items/category/{categoryId}/available` - Get available items by category
- `PUT /api/menu-items/{id}` - Update menu item (Admin only)
- `PATCH /api/menu-items/{id}/availability` - Toggle menu item availability (Admin only)
- `DELETE /api/menu-items/{id}` - Delete menu item (Admin only)

### Table Management
- `POST /api/tables` - Create a new table (Admin only)
- `GET /api/tables/{id}` - Get table by ID
- `GET /api/tables/number/{tableNumber}` - Get table by number
- `GET /api/tables` - Get all tables
- `GET /api/tables/available` - Get only available tables
- `GET /api/tables/capacity/{minCapacity}` - Get tables by minimum capacity
- `PUT /api/tables/{id}` - Update table (Admin only)
- `PATCH /api/tables/{id}/availability` - Toggle table availability (Admin only)
- `DELETE /api/tables/{id}` - Delete table (Admin only)

### Order Management
- `POST /api/orders` - Create a new order
- `GET /api/orders/{id}` - Get order by ID
- `GET /api/orders/number/{orderNumber}` - Get order by order number
- `GET /api/orders` - Get all orders (Admin/Staff only)
- `GET /api/orders/customer/{customerId}` - Get orders by customer
- `GET /api/orders/status/{status}` - Get orders by status (Admin/Staff only)
- `PUT /api/orders/{id}/status` - Update order status (Admin/Staff only)
- `POST /api/orders/{id}/items` - Add item to existing order
- `DELETE /api/orders/{orderId}/items/{orderItemId}` - Remove item from order
- `DELETE /api/orders/{id}` - Delete order

### Payment Management
- `POST /api/payments` - Create a new payment
- `GET /api/payments/{id}` - Get payment by ID
- `GET /api/payments/order/{orderId}` - Get payment by order ID
- `POST /api/payments/{id}/process` - Process payment (Admin/Staff only)
- `POST /api/payments/{id}/refund` - Refund payment (Admin only)

### Reservation Management
- `POST /api/reservations` - Create a new reservation
- `GET /api/reservations/{id}` - Get reservation by ID
- `GET /api/reservations` - Get all reservations
- `GET /api/reservations/customer/{customerId}` - Get reservations by customer
- `GET /api/reservations/table/{tableId}` - Get reservations by table
- `GET /api/reservations/customer/{customerId}/upcoming` - Get upcoming reservations by customer
- `PUT /api/reservations/{id}` - Update reservation
- `POST /api/reservations/{id}/cancel` - Cancel reservation
- `DELETE /api/reservations/{id}` - Delete reservation

## 🚀 Getting Started

### Prerequisites

**Backend:**
- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- Node.js 16+ and npm (for frontend)

**Frontend:**
- Node.js 16 or higher
- npm or yarn package manager

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Food-Order-Management-System-master
   ```

2. **Configure MySQL Database**
   - Create a MySQL database named `foodorder_db`
   - Update database credentials in `src/main/resources/application.properties`:
     ```properties
     spring.datasource.url=jdbc:mysql://localhost:3306/foodorder_db
     spring.datasource.username=root
     spring.datasource.password=your_password
     ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the backend application**
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to the frontend directory**
   ```bash
   cd food-order-frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Configure API URL**
   - The API base URL is configured in `src/services/api.js`
   - Default: `http://localhost:8080/api`
   - Update if your backend runs on a different URL

4. **Start the development server**
   ```bash
   npm run dev
   ```

   The frontend will be available at `http://localhost:5173`

### Running the Complete System

1. Start the MySQL database
2. Start the backend server (`mvn spring-boot:run`)
3. Start the frontend server (`npm run dev`)
4. Open `http://localhost:5173` in your browser

## 🗄️ Database Configuration

### MySQL Database Schema

The application uses MySQL with the following main tables:

- **users** - User authentication and roles
- **customers** - Customer information and loyalty points
- **categories** - Menu categories
- **menu_items** - Menu items with pricing and availability
- **tables** - Restaurant tables with capacity
- **orders** - Customer orders with status tracking
- **order_items** - Individual items within orders
- **payments** - Payment information
- **reservations** - Table reservations
- **password_reset_tokens** - Password reset tokens

### Sample Data Initialization

The application automatically initializes with sample data on startup:
- **Categories**: Appetizers, Main Course, Desserts, Beverages
- **Menu Items**: 9 items across all categories with prices
- **Tables**: 10 tables (5 in Main Hall, 5 in Private Room)
- **Sample Customer**: 1 test customer account

## 📊 Order Workflow

### Order Status Flow

```
PENDING → CONFIRMED → PREPARING → READY → SERVED → COMPLETED
                                    ↓
                                 CANCELLED
```

**Status Descriptions:**
- **PENDING**: Order placed, awaiting confirmation
- **CONFIRMED**: Order confirmed by restaurant staff
- **PREPARING**: Food is being prepared in the kitchen
- **READY**: Food ready for pickup/delivery/service
- **SERVED**: Order served to customer (dine-in)
- **COMPLETED**: Order completed and closed
- **CANCELLED**: Order cancelled by customer or staff

### Order Types

- **DINE_IN**: Customer eats at the restaurant (requires table selection)
- **TAKEOUT**: Customer picks up the order
- **DELIVERY**: Order delivered to customer's address

## 🔐 Authentication & Authorization

### JWT Authentication Flow

1. **Login**: User submits credentials to `/api/auth/login`
2. **Token Generation**: Backend validates credentials and generates JWT token
3. **Token Storage**: Frontend stores token in localStorage
4. **Token Usage**: Frontend includes token in Authorization header for protected requests
5. **Token Validation**: Backend validates token on each protected endpoint

### Role-Based Access Control

- **CUSTOMER**: Can place orders, make reservations, view own data
- **STAFF**: Can view all orders, update order status, process payments
- **ADMIN**: Full access to all features including menu/table management

### Protected Routes

**Frontend Protected Routes:**
- `/cart` - Requires authentication
- `/checkout` - Requires authentication
- `/orders` - Requires authentication
- `/orders/:id` - Requires authentication
- `/reservations` - Requires authentication
- `/admin` - Requires admin role

**Backend Protected Endpoints:**
- Admin-only endpoints are marked with `@PreAuthorize("hasRole('ADMIN')")`
- Staff/Admin endpoints are marked with `@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")`

## 🎨 Frontend Pages & Features

### Public Pages
- **Home** (`/`) - Landing page with hero section, features, and CTAs
- **Login** (`/login`) - User authentication form
- **Register** (`/register`) - User registration with validation
- **Menu** (`/menu`) - Browse menu items with category filtering and search

### Protected Pages
- **Cart** (`/cart`) - Shopping cart with quantity management
- **Checkout** (`/checkout`) - Order placement with order type selection
- **Orders** (`/orders`) - Order history with status tracking
- **Order Details** (`/orders/:id`) - Detailed view of individual orders
- **Reservations** (`/reservations`) - Table booking and management

### Admin Pages
- **Admin Dashboard** (`/admin`) - Centralized management interface with tabs for:
  - Orders management
  - Menu items and categories
  - Reservations
  - Tables

## 📱 Responsive Design

The frontend is fully responsive with the following breakpoints:
- **Mobile**: < 768px (bottom navigation, stacked layouts)
- **Tablet**: 768px - 1024px (adjusted grid layouts)
- **Desktop**: > 1024px (full navigation, multi-column layouts)

## 📨 Email Notifications

The system includes email notification capabilities:
- **Order Confirmation**: Sent when order is placed
- **Password Reset**: Sent when password reset is requested
- **Reservation Confirmation**: Sent when reservation is made

Email configuration in `application.properties`:
```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

## 📝 API Response Format

All API responses follow a standard format:

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2024-05-15T12:00:00"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error message",
  "data": null,
  "timestamp": "2024-05-15T12:00:00"
}
```

## ⚠️ Error Handling

The application uses global exception handling to provide consistent error responses:

- **ResourceNotFoundException**: When a requested resource is not found
- **ValidationException**: When input validation fails
- **AuthenticationException**: When authentication fails
- **AuthorizationException**: When user lacks required permissions

## 🔧 Configuration

### Backend Configuration

Key configuration files:
- `application.properties` - Database, JWT, email settings
- `SecurityConfig.java` - Security rules and JWT configuration
- `CorsConfig.java` - CORS settings for frontend access

### Frontend Configuration

Key configuration files:
- `src/services/api.js` - API base URL and endpoints
- `tailwind.config.js` - TailwindCSS customization
- `vite.config.js` - Vite build configuration

## 🧪 Testing

### Backend Testing
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=OrderServiceTest
```

### Frontend Testing
```bash
# Run tests (if configured)
npm test

# Build for production
npm run build

# Preview production build
npm run preview
```

## 📦 Building for Production

### Backend
```bash
mvn clean package
java -jar target/FoodOrderManagementSystem-0.0.1-SNAPSHOT.jar
```

### Frontend
```bash
cd food-order-frontend
npm run build
# The build output will be in the 'dist' directory
```

## 🚧 Future Enhancements

- **Payment Gateway Integration**: Stripe, PayPal integration
- **Real-time Updates**: WebSocket for live order status
- **Advanced Analytics**: Sales reports, customer insights
- **Inventory Management**: Track ingredient stock
- **Kitchen Display System**: Digital order display for kitchen staff
- **Mobile App**: Native iOS and Android applications
- **Multi-restaurant Support**: Chain restaurant management
- **Loyalty Program**: Advanced rewards and discounts
- **Review System**: Customer reviews and ratings
- **Delivery Tracking**: Real-time delivery tracking

## 🖼️ Image Gallery

### Admin Dashboard Add New Category page
![Admin Dashboard Add New Category page](src/main/FoodOrder%20images%20Gallery/Admin%20Dashboard%20Add%20New%20Category%20page.png)

### Admin Dashboard Add New Menue Items Page
![Admin Dashboard Add New Menue Items Page](src/main/FoodOrder%20images%20Gallery/Admin%20Dashboard%20Add%20New%20Menue%20Items%20Page.png)

### Admin Dashboard Add New Table
![Admin Dashboard Add New Table](src/main/FoodOrder%20images%20Gallery/Admin%20Dashboard%20Add%20New%20Table.png)

### Admin Dashboard Tables
![Admin Dashboard Tables](src/main/FoodOrder%20images%20Gallery/Admin%20Dashboard%20Tables.png)

### Admin Dashboar Reservations page
![Admin Dashboar Reservations page](src/main/FoodOrder%20images%20Gallery/Admin%20Dashboar%20Reservations%20page.png)

### Admin Dashbord Menu page
![Admin Dashbord Menu page](src/main/FoodOrder%20images%20Gallery/Admin%20Dashbord%20Menu%20page.png)

### Admin Login Role base page
![Admin Login Role base page](src/main/FoodOrder%20images%20Gallery/Admin%20Login%20Role%20base%20page.png)

### Cart page
![Cart page](src/main/FoodOrder%20images%20Gallery/Cart%20page.png)

### Delete Admin PostMan page
![Delete Admin PostMan page](src/main/FoodOrder%20images%20Gallery/Delete%20Admin%20PostMan%20page.png)

### Delete Register User PostMan page
![Delete Register User PostMan page](src/main/FoodOrder%20images%20Gallery/Delete%20Register%20User%20PostMan%20page.png)

### Forgot Password page
![Forgot Password page](src/main/FoodOrder%20images%20Gallery/Forgot%20Password%20page.png)

### Home page
![Home page](src/main/FoodOrder%20images%20Gallery/Home%20page.png)

### Login page
![Login page](src/main/FoodOrder%20images%20Gallery/Login%20page.png)

### Menu page
![Menu page](src/main/FoodOrder%20images%20Gallery/Menu%20page.png)

### My Order details
![My Order details](src/main/FoodOrder%20images%20Gallery/My%20Order%20details.png)

### My Orders page
![My Orders page](src/main/FoodOrder%20images%20Gallery/My%20Orders%20page.png)

### New Reservation New functionality added page
![New Reservation New functionality added page](src/main/FoodOrder%20images%20Gallery/New%20Reservation%20New%20functionality%20added%20page.png)

### New Reservation page
![New Reservation page](src/main/FoodOrder%20images%20Gallery/New%20Reservation%20page.png)

### Order Confirmed Email page
![Order Confirmed Email page](src/main/FoodOrder%20images%20Gallery/Order%20Confirmed%20Email%20page.png)

### Order Confirmation Email page
![Order Confirmation Email page](src/main/FoodOrder%20images%20Gallery/Order%20Confirmation%20Email%20page.png)

### Order details page
![Order details page](src/main/FoodOrder%20images%20Gallery/Order%20details%20page.png)

### PasswordForget Email Page
![PasswordForget Email Page](src/main/FoodOrder%20images%20Gallery/PasswordForget%20Email%20Page.png)

### PostMan Admin Create Manually page
![PostMan Admin Create Manually page](src/main/FoodOrder%20images%20Gallery/PostMan%20Admin%20Create%20Manually%20page.png)

### Proceed to Place Order new functionality added page
![Proceed to Place Order new functionality added page](src/main/FoodOrder%20images%20Gallery/Proceed%20to%20Place%20Order%20new%20functionality%20added%20page.png)

### Proceed to Place Order page
![Proceed to Place Order page](src/main/FoodOrder%20images%20Gallery/Proceed%20to%20Place%20Order%20page.png)

### Reservation page
![Reservation page](src/main/FoodOrder%20images%20Gallery/Reservation%20page.png)

### Sign up page
![Sign up page](src/main/FoodOrder%20images%20Gallery/Sign%20up%20page.png)

## 🤝 Contributing

Contributions are welcome! Please follow these steps:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is for educational purposes.

## 👥 Team

- **Backend Developer**: Fazal Abbas
- **Frontend Developer**: Fazal Abbas
- **Project Manager**: Fazal Abbas

## 📞 Support

For support and questions:
- Email: support@foodorder.com
- GitHub Issues: [Repository Issues]

---

**Built with ❤️ using Spring Boot and React**