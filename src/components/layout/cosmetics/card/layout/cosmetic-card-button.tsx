import { Button } from '@/components/ui/button.tsx';
import { Spinner } from '@/components/ui/spinner.tsx';
import { Check } from 'lucide-react';

interface CosmeticCardButtonProps {
  isActive?: boolean;
  isOwned?: boolean;
  isLoading?: boolean;
  tokenPrice?: number;
  onClick?: () => void;
}

export function CosmeticCardButton({
  isActive,
  isOwned,
  isLoading,
  tokenPrice,
  onClick,
}: CosmeticCardButtonProps) {
  const getButtonContent = () => {
    if (isLoading) {
      return <Spinner />;
    }
    if (isActive) {
      return (
        <>
          <Check className="w-3 h-3" />
          Deactivate
        </>
      );
    }
    if (isOwned) {
      return 'Activate';
    }
    return (
      <>
        Buy for {tokenPrice}
        <img src="/img/token.svg" alt="Token" className="w-3 h-3 ml-1" />
      </>
    );
  };

  return (
    <div className="absolute bottom-2.5 left-2.5 right-2.5 translate-y-full opacity-0 group-hover:translate-y-0 group-hover:opacity-100 transition-all duration-300 ease-in-out z-30">
      <Button
        size="sm"
        className={`w-full text-xs flex items-center justify-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity duration-300 ${
          isActive ? 'bg-blue-600 hover:bg-blue-700' : ''
        }`}
        onClick={onClick}
        disabled={isLoading}
      >
        {getButtonContent()}
      </Button>
    </div>
  );
}
