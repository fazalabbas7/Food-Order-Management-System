import { useEffect } from 'react';
import { useCart } from '../context/CartContext';

const AddToCartSuccessModal = () => {
  const { addToCartMessage, clearAddToCartMessage } = useCart();

  useEffect(() => {
    if (addToCartMessage) {
      const timer = setTimeout(() => {
        clearAddToCartMessage();
      }, 3000);
      return () => clearTimeout(timer);
    }
  }, [addToCartMessage, clearAddToCartMessage]);

  if (!addToCartMessage) return null;

  return (
    <div className="fixed top-4 right-4 z-[9999] animate-slide-in-right">
      <div className="bg-white rounded-xl shadow-2xl border border-green-100 px-5 py-4 flex items-center gap-3 min-w-[300px] max-w-sm">
        <div className="flex-shrink-0 w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
          <svg className="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
          </svg>
        </div>
        <div className="flex-1 min-w-0">
          <p className="text-sm font-semibold text-gray-900">Added to Cart</p>
          <p className="text-sm text-gray-500 truncate">{addToCartMessage}</p>
        </div>
        <button
          onClick={clearAddToCartMessage}
          className="flex-shrink-0 w-6 h-6 rounded-full hover:bg-gray-100 flex items-center justify-center transition-colors"
        >
          <svg className="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>
    </div>
  );
};

export default AddToCartSuccessModal;
