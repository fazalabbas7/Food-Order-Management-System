import React from 'react';
import { GoogleMap, useJsApiLoader, Marker } from '@react-google-maps/api';

const containerStyle = {
  width: '100%',
  height: '300px',
  borderRadius: '0.5rem',
};

const libraries = ['places']; // Required for some advanced features, good to include

const GoogleMapComponent = ({ center, zoom = 15, markerPosition, apiKey }) => {
  const { isLoaded, loadError } = useJsApiLoader({
    id: 'google-map-script',
    googleMapsApiKey: apiKey,
    libraries,
  });

  if (loadError) {
    return <div className="text-red-500 text-center p-4">Error loading Google Maps: {loadError.message}</div>;
  }

  if (!isLoaded) {
    return <div className="text-gray-500 text-center p-4">Loading Map...</div>;
  }

  return (
    <GoogleMap
      mapContainerStyle={containerStyle}
      center={center}
      zoom={zoom}
      options={{
        disableDefaultUI: false, // Enable/disable default UI controls
        zoomControl: true,
        streetViewControl: false,
        mapTypeControl: false,
        fullscreenControl: false,
      }}
    >
      {markerPosition && <Marker position={markerPosition} />}
    </GoogleMap>
  );
};

export default GoogleMapComponent;
