import { type ReactNode } from 'react';

interface CosmeticCardWrapperProps {
  isActive?: boolean;
  isOwned?: boolean;
  children: ReactNode;
  className?: string;
}

export function CosmeticCardWrapper({
  isActive,
  isOwned,
  children,
  className = '',
}: CosmeticCardWrapperProps) {
  const getCardStyles = () => {
    if (isActive) {
      return 'border-blue-500 hover:border-blue-400 shadow-lg shadow-blue-500/30';
    }
    if (isOwned) {
      return 'border-green-500/50 bg-green-500/5 hover:border-green-500';
    }
    return 'border-cosmetic-card-border hover:border-cosmetic-card-border-hover';
  };

  const getBackgroundStyle = () => {
    if (isActive) {
      return {
        background:
          'linear-gradient(135deg, rgba(30, 64, 175, 0.15) 0%, rgba(59, 130, 246, 0.25) 50%, rgba(96, 165, 250, 0.15) 100%)',
        backgroundColor: 'var(--cosmetic-card-bg, #1a1a1a)',
        backgroundSize: '200% 200%',
        animation: 'shimmer 4s ease-in-out infinite',
      };
    }
    if (isOwned) {
      return {
        backgroundColor: 'rgba(34, 197, 94, 0.05)',
      };
    }
    return {
      background: 'var(--cosmetic-card-bg, #1a1a1a)',
    };
  };

  return (
    <>
      <style>{`
        @keyframes shimmer {
          0%, 100% {
            background-position: 0% 50%;
          }
          50% {
            background-position: 100% 50%;
          }
        }
      `}</style>
      <div
        style={getBackgroundStyle()}
        className={`group p-4 pt-8 rounded-lg cursor-pointer flex flex-col items-center text-center border-2 transition-all duration-400 overflow-hidden relative ${getCardStyles()} ${className}`}
      >
        {isActive && (
          <div className="absolute inset-0 pointer-events-none opacity-40" />
        )}
        {children}
      </div>
    </>
  );
}
