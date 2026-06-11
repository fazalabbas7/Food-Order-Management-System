# Food Order Management System - Frontend

A modern, responsive frontend application for the Food Order Management System built with React, TailwindCSS, and Vite.

## Features

- **User Authentication**: Login, Register, Forgot Password, Reset Password
- **Menu Management**: Browse menu items, filter by category, search functionality
- **Shopping Cart**: Add items, update quantities, remove items
- **Order Management**: Place orders, track order status, view order history
- **Reservations**: Book tables, manage reservations
- **Admin Dashboard**: Manage orders, menu items, categories, tables, and reservations
- **Responsive Design**: Mobile-first design that works on all devices

## Tech Stack

- **React 18** - UI library
- **Vite** - Build tool and dev server
- **TailwindCSS** - Utility-first CSS framework
- **React Router** - Client-side routing
- **Axios** - HTTP client for API calls
- **Context API** - State management

## Prerequisites

- Node.js 16+ and npm
- Backend API running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
```bash
cd food-order-frontend
```

2. Install dependencies:
```bash
npm install
```

## Configuration

The API base URL is configured in `src/services/api.js`. By default, it points to:
```
http://localhost:8080/api
```

If your backend is running on a different port or URL, update the `API_BASE_URL` constant in `src/services/api.js`.

## Running the Application

Start the development server:
```bash
npm run dev
```

The application will be available at `http://localhost:5173`

## Building for Production

Create an optimized production build:
```bash
npm run build
```

Preview the production build:
```bash
npm run preview
```

## Project Structure

```
src/
├── components/          # Reusable components
│   ├── Navbar.jsx
│   └── Footer.jsx
├── context/            # Context providers for state management
│   ├── AuthContext.jsx
│   └── CartContext.jsx
├── pages/              # Page components
│   ├── Home.jsx
│   ├── Login.jsx
│   ├── Register.jsx
│   ├── Menu.jsx
│   ├── Cart.jsx
│   ├── Checkout.jsx
│   ├── Orders.jsx
│   ├── OrderDetails.jsx
│   ├── Reservations.jsx
│   └── AdminDashboard.jsx
├── services/           # API service layer
│   └── api.js
├── App.jsx             # Main app component with routing
├── main.jsx            # Entry point
└── index.css           # Global styles with Tailwind directives
```

## API Integration

The frontend connects to the backend API using Axios. All API calls are centralized in `src/services/api.js`:

- `authAPI` - Authentication endpoints
- `menuAPI` - Menu items and categories
- `orderAPI` - Order management
- `customerAPI` - Customer operations
- `reservationAPI` - Reservation management
- `tableAPI` - Table management
- `paymentAPI` - Payment processing

## Authentication

The application uses JWT tokens for authentication. Tokens are stored in localStorage and automatically included in API requests via an Axios interceptor.

## State Management

- **AuthContext** - Manages user authentication state and methods
- **CartContext** - Manages shopping cart state and operations

## Responsive Design

The application is fully responsive with breakpoints:
- Mobile: < 768px
- Tablet: 768px - 1024px
- Desktop: > 1024px

## Pages

### Public Pages
- **Home** - Landing page with features and CTA
- **Login** - User login form
- **Register** - User registration form
- **Menu** - Browse menu items with filtering

### Protected Pages (require authentication)
- **Cart** - Shopping cart management
- **Checkout** - Order placement
- **Orders** - Order history
- **Order Details** - Individual order details
- **Reservations** - Table reservations

### Admin Pages (require admin role)
- **Admin Dashboard** - Manage all aspects of the system

## Order Types

- **Dine In** - Reserve a table and eat at the restaurant
- **Takeout** - Order online and pick up
- **Delivery** - Get food delivered to your address

## Order Status Flow

1. PENDING → Order placed, awaiting confirmation
2. CONFIRMED → Order confirmed by staff
3. PREPARING → Food is being prepared
4. READY → Food ready for pickup/delivery
5. SERVED → Order served (for dine-in)
6. COMPLETED → Order completed
7. CANCELLED → Order cancelled

## Development

The project uses ESLint for code quality. Run the linter:
```bash
npm run lint
```

## License

This project is part of the Food Order Management System.
