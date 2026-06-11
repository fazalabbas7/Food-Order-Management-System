import { useState, useEffect, useRef, useCallback } from 'react';

const CARD_BG_COUNT = 25;

const getCardType = (number) => {
  if (/^4/.test(number)) return 'visa';
  if (/^(34|37)/.test(number)) return 'amex';
  if (/^5[1-5]/.test(number)) return 'mastercard';
  if (/^6011/.test(number)) return 'discover';
  if (/^9792/.test(number)) return 'troy';
  return '';
};

const formatCardNumber = (value, type) => {
  const digits = value.replace(/\D/g, '');
  if (type === 'amex') {
    const parts = [digits.slice(0, 4), digits.slice(4, 10), digits.slice(10, 15)];
    return parts.filter(p => p).join(' ');
  }
  const parts = [digits.slice(0, 4), digits.slice(4, 8), digits.slice(8, 12), digits.slice(12, 16)];
  return parts.filter(p => p).join(' ');
};

const PaymentForm = ({ value, onChange }) => {
  const [cardNumber, setCardNumber] = useState(value?.cardNumber || '');
  const [cardName, setCardName] = useState(value?.cardName || '');
  const [cardMonth, setCardMonth] = useState(value?.cardMonth || '');
  const [cardYear, setCardYear] = useState(value?.cardYear || '');
  const [cardCvv, setCardCvv] = useState(value?.cardCvv || '');
  const [isFlipped, setIsFlipped] = useState(false);
  const [focusStyle, setFocusStyle] = useState(null);
  const [isFocused, setIsFocused] = useState(false);
  const [bgImage] = useState(() => Math.floor(Math.random() * CARD_BG_COUNT) + 1);

  const focusRef = useRef(null);
  const inputRefs = useRef({});
  const minCardYear = new Date().getFullYear();
  const cardType = getCardType(cardNumber.replace(/\s/g, ''));
  const isAmex = cardType === 'amex';
  const maxCvvLength = isAmex ? 4 : 3;

  useEffect(() => {
    onChange({
      cardNumber: cardNumber.replace(/\s/g, ''),
      cardName,
      cardMonth,
      cardYear,
      cardCvv,
      cardType: cardType || 'unknown',
      lastFourDigits: cardNumber.replace(/\s/g, '').slice(-4),
      isValid: cardNumber.replace(/\s/g, '').length >= (isAmex ? 15 : 16) && cardName.length > 0 && cardMonth && cardYear && cardCvv.length >= 3,
    });
  }, [cardNumber, cardName, cardMonth, cardYear, cardCvv, cardType, isAmex]);

  const handleNumberChange = (e) => {
    const raw = e.target.value.replace(/\D/g, '');
    const maxLen = isAmex ? 15 : 16;
    const truncated = raw.slice(0, maxLen);
    setCardNumber(formatCardNumber(truncated, cardType));
  };

  const minCardMonth = cardYear === String(minCardYear) ? new Date().getMonth() + 1 : 1;

  useEffect(() => {
    if (cardMonth && Number(cardMonth) < minCardMonth) {
      setCardMonth('');
    }
  }, [cardYear]);

  const focusInput = useCallback((refName) => {
    setIsFocused(true);
    const target = inputRefs.current[refName];
    if (target && focusRef.current) {
      setFocusStyle({
        width: `${target.offsetWidth}px`,
        height: `${target.offsetHeight}px`,
        transform: `translateX(${target.offsetLeft}px) translateY(${target.offsetTop}px)`,
      });
    }
  }, []);

  const blurInput = useCallback(() => {
    setTimeout(() => {
      if (!isFocused) setFocusStyle(null);
    }, 300);
  }, [isFocused]);

  return (
    <div className="max-w-lg mx-auto w-full">
      <style>{`
        .card-item__numberItem { width: 16px; display: inline-block; }
        .card-item__numberItem.-active { width: 30px; }
        .card-item__nameItem { display: inline-block; min-width: 8px; position: relative; }
        .card-item__dateItem span { width: 22px; display: inline-block; }
        @media (max-width: 480px) {
          .card-item__numberItem { width: 13px; }
          .card-item__numberItem.-active { width: 16px; }
        }
        @media (max-width: 360px) {
          .card-item__numberItem { width: 12px; }
          .card-item__numberItem.-active { width: 8px; }
        }
        .slide-fade-up-enter-active { transition: all 0.25s ease-in-out; transition-delay: 0.1s; position: relative; }
        .slide-fade-up-leave-active { transition: all 0.25s ease-in-out; position: absolute; }
        .slide-fade-up-enter { opacity: 0; transform: translateY(15px); pointer-events: none; }
        .slide-fade-up-leave-to { opacity: 0; transform: translateY(-15px); pointer-events: none; }
        .slide-fade-right-enter-active { transition: all 0.25s ease-in-out; transition-delay: 0.1s; position: relative; }
        .slide-fade-right-leave-active { transition: all 0.25s ease-in-out; position: absolute; }
        .slide-fade-right-enter { opacity: 0; transform: translateX(10px) rotate(45deg); pointer-events: none; }
        .slide-fade-right-leave-to { opacity: 0; transform: translateX(-10px) rotate(45deg); pointer-events: none; }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(8px); } to { opacity: 1; transform: translateY(0); } }
        .animate-fadeIn { animation: fadeIn 0.25s ease-in-out; }
      `}</style>

      {/* Card Preview */}
      <div className="relative" style={{ perspective: '1000px', marginBottom: '-130px' }}>
        <div className={`relative w-full max-w-[430px] h-[270px] mx-auto z-10 transition-all duration-800 ${isFlipped ? '-active' : ''}`}
          style={{ transformStyle: 'preserve-3d', transition: 'all 0.8s cubic-bezier(0.71, 0.03, 0.56, 0.85)' }}>
          
          {/* Focus overlay */}
          {focusStyle && (
            <div ref={focusRef}
              className="absolute z-10 rounded-lg pointer-events-none overflow-hidden border-2 border-white/65"
              style={{ ...focusStyle, opacity: 1, transition: 'all 0.35s cubic-bezier(0.71, 0.03, 0.56, 0.85)' }}>
              <div className="absolute inset-0 bg-[#08142f] opacity-50 rounded-lg" style={{ filter: 'blur(25px)' }}></div>
            </div>
          )}

          {/* Front Side */}
          <div className={`rounded-[15px] overflow-hidden shadow-2xl h-full w-full absolute inset-0 transition-all duration-800 ${isFlipped ? 'backface-hidden' : ''}`}
            style={{ transform: isFlipped ? 'perspective(2000px) rotateY(180deg) rotateX(0deg) rotateZ(0deg)' : 'perspective(2000px) rotateY(0deg)', backfaceVisibility: 'hidden', transformStyle: 'preserve-3d' }}>
            <img src={`/images/payments/${bgImage}.jpeg`} alt="" className="absolute inset-0 w-full h-full object-cover" />
            <div className="absolute inset-0" style={{ background: 'rgba(6, 2, 29, 0.45)' }}></div>
            <div className="relative z-10 p-6 h-full flex flex-col font-['Source_Code_Pro',monospace] text-white" style={{ textShadow: '7px 6px 10px rgba(14, 42, 90, 0.8)' }}>
              <div className="flex items-start justify-between mb-8">
                <img src="/images/payments/chip.png" alt="chip" className="w-[60px]" />
                {cardType && (
                  <img src={`/images/payments/${cardType}.png`} alt={cardType} className="h-[45px] max-w-[100px] object-contain" />
                )}
              </div>
              <div className="text-[27px] font-medium mb-6 tracking-wider cursor-pointer">
                {isAmex ? (
                  <span>
                    {['####', '######', '#####'].flatMap((mask, idx) => {
                      const parts = cardNumber.split(' ');
                      const val = parts[idx] || '';
                      return [...Array(mask.length)].map((_, i) => {
                        const charIdx = parts.slice(0, idx).join('').length + i;
                        return (
                          <span key={`n-${idx}-${i}`} className="card-item__numberItem">
                            {val[i] ? (charIdx > 4 && charIdx < 14 ? '*' : val[i]) : mask[i]}
                          </span>
                        );
                      });
                    })}
                  </span>
                ) : (
                  <span>
                    {['####', '####', '####', '####'].flatMap((mask, idx) => {
                      const parts = cardNumber.split(' ');
                      const val = parts[idx] || '';
                      return [...Array(mask.length)].map((_, i) => {
                        const charIdx = parts.slice(0, idx).join('').length + i;
                        return (
                          <span key={`n-${idx}-${i}`} className="card-item__numberItem">
                            {val[i] ? (charIdx > 4 && charIdx < 15 ? '*' : val[i]) : mask[i]}
                          </span>
                        );
                      });
                    })}
                  </span>
                )}
              </div>
              <div className="flex items-start mt-auto">
                <div className="flex-1">
                  <div className="text-[13px] opacity-70 mb-1">Card Holder</div>
                  <div className="text-lg uppercase whitespace-nowrap overflow-hidden text-ellipsis">
                    {cardName || 'Full Name'}
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-[13px] opacity-70 mb-1">Expires</div>
                  <div className="text-lg">
                    <span>{cardMonth || 'MM'}</span>/<span>{cardYear ? cardYear.slice(2, 4) : 'YY'}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Back Side */}
          <div className="rounded-[15px] overflow-hidden shadow-2xl h-full w-full absolute inset-0 transition-all duration-800"
            style={{ transform: isFlipped ? 'perspective(2000px) rotateY(0deg)' : 'perspective(2000px) rotateY(180deg)', backfaceVisibility: 'hidden', transformStyle: 'preserve-3d' }}>
            <img src={`/images/payments/${bgImage}.jpeg`} alt="" className="absolute inset-0 w-full h-full object-cover" />
            <div className="absolute inset-0" style={{ background: 'rgba(6, 2, 29, 0.45)' }}></div>
            <div className="relative z-10 h-full flex flex-col">
              <div className="h-[50px] mt-8" style={{ background: 'rgba(0, 0, 19, 0.8)' }}></div>
              <div className="px-4 py-3">
                <div className="text-right text-white">
                  <div className="text-[15px] font-medium mb-2">CVV</div>
                  <div className="h-[45px] bg-white rounded flex items-center justify-end px-3 text-[#1a3b5d] text-lg" style={{ boxShadow: '0px 10px 20px -7px rgba(32, 56, 117, 0.35)' }}>
                    <span>{cardCvv.replace(/./g, '*') || '•••'}</span>
                  </div>
                </div>
                {cardType && (
                  <div className="flex justify-end mt-3">
                    <img src={`/images/payments/${cardType}.png`} alt={cardType} className="h-[30px] opacity-70" />
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Card Form */}
      <div className="bg-white rounded-xl shadow-2xl px-8 pt-[180px] pb-8">
        <div className="space-y-5">
          <div>
            <label className="block text-sm font-medium text-[#1a3b5d] mb-1">Card Number</label>
            <input
              ref={(el) => { inputRefs.current.cardNumber = el; }}
              type="text"
              value={cardNumber}
              onChange={handleNumberChange}
              onFocus={() => focusInput('cardNumber')}
              onBlur={() => { setIsFocused(false); blurInput(); }}
              placeholder="#### #### #### ####"
              className="w-full h-[50px] px-4 border border-[#ced6e0] rounded-lg text-lg text-[#1a3b5d] focus:border-[#3d9cff] focus:shadow-[0px_10px_20px_-13px_rgba(32,56,117,0.35)] focus:outline-none transition-all"
              autoComplete="off"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-[#1a3b5d] mb-1">Card Holder</label>
            <input
              ref={(el) => { inputRefs.current.cardName = el; }}
              type="text"
              value={cardName}
              onChange={(e) => setCardName(e.target.value.toUpperCase())}
              onFocus={() => focusInput('cardName')}
              onBlur={() => { setIsFocused(false); blurInput(); }}
              placeholder="Full Name"
              className="w-full h-[50px] px-4 border border-[#ced6e0] rounded-lg text-lg text-[#1a3b5d] focus:border-[#3d9cff] focus:shadow-[0px_10px_20px_-13px_rgba(32,56,117,0.35)] focus:outline-none transition-all"
              autoComplete="off"
            />
          </div>

          <div className="flex gap-4">
            <div className="flex-1">
              <label className="block text-sm font-medium text-[#1a3b5d] mb-1">Expiration Date</label>
              <div className="flex gap-2">
                <select
                  ref={(el) => { inputRefs.current.cardDate = el; }}
                  value={cardMonth}
                  onChange={(e) => setCardMonth(e.target.value)}
                  onFocus={() => focusInput('cardDate')}
                  onBlur={() => { setIsFocused(false); blurInput(); }}
                  className="flex-1 h-[50px] px-4 border border-[#ced6e0] rounded-lg text-lg text-[#1a3b5d] focus:border-[#3d9cff] focus:shadow-[0px_10px_20px_-13px_rgba(32,56,117,0.35)] focus:outline-none transition-all appearance-none bg-white"
                  style={{ backgroundImage: `url(/images/payments/dropdown.png)`, backgroundSize: '12px', backgroundPosition: '90% center', backgroundRepeat: 'no-repeat' }}
                >
                  <option value="">Month</option>
                  {Array.from({ length: 12 }, (_, i) => i + 1).map((n) => (
                    <option key={n} value={n < 10 ? `0${n}` : String(n)} disabled={n < minCardMonth}>
                      {n < 10 ? `0${n}` : n}
                    </option>
                  ))}
                </select>
                <select
                  value={cardYear}
                  onChange={(e) => setCardYear(e.target.value)}
                  onFocus={() => focusInput('cardDate')}
                  onBlur={() => { setIsFocused(false); blurInput(); }}
                  className="flex-1 h-[50px] px-4 border border-[#ced6e0] rounded-lg text-lg text-[#1a3b5d] focus:border-[#3d9cff] focus:shadow-[0px_10px_20px_-13px_rgba(32,56,117,0.35)] focus:outline-none transition-all appearance-none bg-white"
                  style={{ backgroundImage: `url(/images/payments/dropdown.png)`, backgroundSize: '12px', backgroundPosition: '90% center', backgroundRepeat: 'no-repeat' }}
                >
                  <option value="">Year</option>
                  {Array.from({ length: 12 }, (_, i) => minCardYear + i).map((y) => (
                    <option key={y} value={String(y)}>{y}</option>
                  ))}
                </select>
              </div>
            </div>
            <div className="w-[150px]">
              <label className="block text-sm font-medium text-[#1a3b5d] mb-1">CVV</label>
              <input
                ref={(el) => { inputRefs.current.cardCvv = el; }}
                type="text"
                maxLength={maxCvvLength}
                value={cardCvv}
                onChange={(e) => setCardCvv(e.target.value.replace(/\D/g, '').slice(0, maxCvvLength))}
                onFocus={() => { setIsFocused(true); setIsFlipped(true); focusInput('cardCvv'); }}
                onBlur={() => { setIsFocused(false); setIsFlipped(false); blurInput(); }}
                placeholder="•••"
                className="w-full h-[50px] px-4 border border-[#ced6e0] rounded-lg text-lg text-[#1a3b5d] focus:border-[#3d9cff] focus:shadow-[0px_10px_20px_-13px_rgba(32,56,117,0.35)] focus:outline-none transition-all"
                autoComplete="off"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PaymentForm;
