import { Button } from '@/components/ui/button';
import securityContext from '@/context/security/security-context';
import { ShoppingCart, TagIcon } from 'lucide-react';
import { useContext } from 'react';
import type { Game } from '@/model/game';

interface BuyButtonProps {
  game?: Game;
  isLoadingGame: boolean;
  refetchGame: () => void;
  isOrderDialogOpen: boolean;
  setIsOrderDialogOpen: (isOpen: boolean) => void;
}

function BuyButton({
  refetchGame,
  setIsOrderDialogOpen,
  game,
}: BuyButtonProps) {
  const { isAuthenticated } = useContext(securityContext);

  function handleBuyButtonClicked() {
    // Refetch Game information to display newest data
    refetchGame();
    setIsOrderDialogOpen(true);
  }

  return (
    <>
      <div className="flex items-center gap-2 w-full">
        <div className="h-12 px-4 text-base font-medium text-nowrap flex items-center gap-2 rounded-md border border-input bg-background text-primary">
          <TagIcon className="w-4 h-4" />
          {game?.gameSpecs?.price} €
        </div>
        <Button
          className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto shrink"
          size="lg"
          onClick={handleBuyButtonClicked}
          disabled={!isAuthenticated()}
        >
          <ShoppingCart className="w-4 h-4" />
          Buy Now
        </Button>
      </div>
    </>
  );
}

export { BuyButton };
