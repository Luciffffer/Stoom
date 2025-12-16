import { Button } from '@/components/ui/button';
import securityContext from '@/context/security/security-context';
import { ShoppingCart } from 'lucide-react';
import { useContext, useState } from 'react';
import { useSearchParams } from 'react-router';
import { OrderConfirmationDialog } from '../order/order-confirmation-dialog.tsx';
import type { Game } from '@/model/game';

interface BuyButtonProps {
  game?: Game;
  isLoadingGame: boolean;
  refetchGame: () => void;
}

function BuyButton({ game, isLoadingGame, refetchGame }: BuyButtonProps) {
  const [searchParams] = useSearchParams();
  const { isAuthenticated, loggedInUser } = useContext(securityContext);

  const orderId = searchParams.get('orderId');
  const [isOrderDialogOpen, setIsOrderDialogOpen] = useState(orderId != null);

  function handleBuyButtonClicked() {
    // Refetch Game information to display newest data
    refetchGame();
    setIsOrderDialogOpen(true);
  }

  const canShowDialog = loggedInUser && game;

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
      {canShowDialog && (
        <OrderConfirmationDialog
          isOpen={isOrderDialogOpen}
          setIsOpen={setIsOrderDialogOpen}
          loggedInUser={loggedInUser}
          game={game}
          orderId={orderId ?? undefined}
          shouldShowSkeleton={isLoadingGame}
        />
      )}
    </>
  );
}

export { BuyButton };
