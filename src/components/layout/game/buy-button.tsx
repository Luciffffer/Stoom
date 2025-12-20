import { Button } from '@/components/ui/button';
import securityContext from '@/context/security/security-context';
import { ShoppingCart } from 'lucide-react';
import { useContext } from 'react';
import type { Game } from '@/model/game';

interface BuyButtonProps {
  game?: Game;
  isLoadingGame: boolean;
  refetchGame: () => void;
  isOrderDialogOpen: boolean;
  setIsOrderDialogOpen: (isOpen: boolean) => void;
}

function BuyButton({ refetchGame, setIsOrderDialogOpen }: BuyButtonProps) {
  const { isAuthenticated } = useContext(securityContext);

  function handleBuyButtonClicked() {
    // Refetch Game information to display newest data
    refetchGame();
    setIsOrderDialogOpen(true);
  }

  return (
    <>
      <Button
        className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
        size="lg"
        onClick={handleBuyButtonClicked}
        disabled={!isAuthenticated()}
      >
        <ShoppingCart className="w-4 h-4" />
        Buy Now
      </Button>
    </>
  );
}

export { BuyButton };
