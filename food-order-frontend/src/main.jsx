import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import { ConfigProvider } from './context/ConfigContext'; // Import ConfigProvider

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <ConfigProvider> {/* Wrap App with ConfigProvider */}
      <App />
    </ConfigProvider>
  </StrictMode>,
)