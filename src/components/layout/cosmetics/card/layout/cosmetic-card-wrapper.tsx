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
      return 'border-blue-500 bg-blue-500/20 hover:border-blue-400 shadow-lg shadow-blue-500/30';
    }
    if (isOwned) {
      return 'border-green-500/50 bg-green-500/5 hover:border-green-500';
    }
    return 'border-cosmetic-card-border hover:border-cosmetic-card-border-hover';
  };

  return (
    <div
      style={{ background: 'var(--cosmetic-card-bg, #1a1a1a)' }}
      className={`group p-4 pt-8 rounded-lg cursor-pointer flex flex-col items-center text-center border-2 transition-all duration-400 overflow-hidden relative ${getCardStyles()} ${className}`}
    >
      {children}
    </div>
  );
}
