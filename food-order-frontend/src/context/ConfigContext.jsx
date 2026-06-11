import React, { createContext, useContext, useState, useEffect } from 'react';

const ConfigContext = createContext(null);

export const ConfigProvider = ({ children }) => {
  // Removed googleMapsApiKey state and fetching logic
  const [loadingConfig, setLoadingConfig] = useState(false); // No config to load now
  const [configError, setConfigError] = useState(null); // No config error possible now

  // No useEffect needed for fetching config if no config is fetched

  return (
    <ConfigContext.Provider value={{ loadingConfig, configError }}>
      {children}
    </ConfigContext.Provider>
  );
};

export const useConfig = () => {
  const context = useContext(ConfigContext);
  if (!context) {
    throw new Error('useConfig must be used within a ConfigProvider');
  }
  return context;
};