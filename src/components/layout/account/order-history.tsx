import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useOrders } from '@/hooks/order/use-orders.tsx';
import { toast } from 'sonner';
import OrderCard from '@/components/layout/account/order-card.tsx';
import { OrderConfirmationDialog } from '@/components/layout/order/order-confirmation-dialog.tsx';
import { useQuery } from '@tanstack/react-query';
import { gameQueries } from '@/api/queries/game.ts';
import type { Order } from '@/model/order.ts';

export default function OrderHistory() {
  const { loggedInUser, isInitialised } = useContext(SecurityContext);
  const { orders, isLoading, isError } = useOrders(isInitialised);
  const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
  const [isOrderDialogOpen, setIsOrderDialogOpen] = useState(false);

  const {
    data: game,
    isLoading: isLoadingGame,
    isError: isErrorGame,
  } = useQuery({
    ...gameQueries.byId(selectedOrder?.gameId ?? '', isInitialised),
    enabled: !!selectedOrder?.gameId && isInitialised,
  });

  if (isError) {
    toast.error('Failed to load orders.');
  }

  if (isErrorGame) {
    toast.error('Failed to load game details for the selected order.');
  }

  const handleOrderClick = (order: Order) => {
    console.log('clicked order', order);
    setSelectedOrder(order);
    setIsOrderDialogOpen(true);
  };

  const handleCloseDialog = () => {
    setIsOrderDialogOpen(false);
    // Clear selected order after dialog close animation
    setTimeout(() => setSelectedOrder(null), 300);
  };

  if (isLoading) {
    return <p className="text-muted-foreground">Loading orders…</p>;
  }

  return (
    <>
      <div className="flex flex-col gap-4">
        {isLoading || isError
          ? Array.from({ length: 10 }).map((_, index) => (
              <OrderCard key={index} shouldShowSkeleton={true} />
            ))
          : orders?.map(order => (
              <OrderCard
                key={order.orderId}
                order={order}
                onClick={() => handleOrderClick(order)}
                shouldShowSkeleton={false}
              />
            ))}
      </div>
      {selectedOrder && (
        <OrderConfirmationDialog
          isOpen={isOrderDialogOpen}
          setIsOpen={handleCloseDialog}
          loggedInUser={loggedInUser}
          game={game!}
          orderId={selectedOrder.orderId}
          shouldShowSkeleton={isLoadingGame || isErrorGame}
        />
      )}
    </>
  );
}
