import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import OrderSummary from '@/components/layout/order/order-summary.tsx';
import OrderBillingInformation from '@/components/layout/order/order-billing-information.tsx';
import type { Game } from '@/model/game.ts';
import type { User } from '@/model/user.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import OrderConfirmationMessage from '@/components/layout/order/order-confirmation-message.tsx';
import { VisuallyHidden } from '@radix-ui/react-visually-hidden';
import { useQuery } from '@tanstack/react-query';
import { orderQueries } from '@/api/queries/order.ts';
import { toast } from 'sonner';
import { useCreateOrder } from '@/hooks/order/use-create-order.ts';
import { useSearchParams } from 'react-router';
import { useEffect } from 'react';

interface OrderConfirmationDialogProps {
  isOpen: boolean;
  setIsOpen: (isOpen: boolean) => void;
  loggedInUser?: User;
  game: Game;
  orderId?: string;
  shouldShowSkeleton: boolean;
  removeOrderIdFromUrl?: () => void;
}

export function OrderConfirmationDialog({
  isOpen,
  setIsOpen,
  loggedInUser,
  game,
  orderId,
  shouldShowSkeleton,
  removeOrderIdFromUrl,
}: OrderConfirmationDialogProps) {
  const {
    data: order,
    isLoading: isLoadingOrder,
    isError: isErrorOrder,
  } = useQuery(orderQueries.byId(orderId!));

  const [, setSearchParams] = useSearchParams();

  const disableCheckout = !!order;

  // if (order && order.status != 'PENDING') {
  //   disableCheckout = true;
  // }

  // Open checkout URL automatically if status is PENDING
  useEffect(() => {
    if (order?.status === 'PENDING' && order.checkoutSession) {
      window.open(order.checkoutSession, '_blank', 'noopener,noreferrer');
    }
  }, [order]);

  const onClose = () => {
    setIsOpen(false);
    console.log('closed dialog, order status:', order?.status);
    if (order?.status === 'PAID') {
      if (removeOrderIdFromUrl) {
        removeOrderIdFromUrl();
      }
    }
  };

  const {
    createOrder,
    isError: isErrorCreateOrder,
    isPending: isLoadingCreateOrder,
  } = useCreateOrder();

  if (isErrorOrder) {
    toast.error('Failed to load order details. Please try again later.');
  }
  if (isErrorCreateOrder) {
    toast.error('Failed to checkout, please try again later.');
  }

  if (!loggedInUser) {
    return null;
  }

  function handleCheckout() {
    createOrder(game.id, {
      onSuccess: createdOrder => {
        // Update URL with the created order ID only if it exists
        if (createdOrder.orderId) {
          setSearchParams({ orderId: createdOrder.orderId });
        }
      },
    });
  }

  if (shouldShowSkeleton || isLoadingOrder || isErrorOrder) {
    return (
      <Dialog open={isOpen} onOpenChange={onClose}>
        <VisuallyHidden>
          <DialogHeader>
            <DialogTitle>Order summmary</DialogTitle>
          </DialogHeader>
        </VisuallyHidden>
        <DialogContent className="w-full max-w-[calc(100%-2rem)] sm:max-w-md md:max-w-md lg:max-w-240 xl:max-w-300 overflow-y-scroll max-h-screen">
          <div className="grid grid-cols-12 gap-6 p-6">
            <div className="col-span-full space-y-8 p-6 md:col-span-12 lg:col-span-8">
              <h2 className="text-2xl font-semibold">Order summary</h2>
              <Skeleton className="h-28 w-full bg-muted rounded-lg" />
              <Skeleton className="h-25 w-full bg-muted rounded-lg" />
            </div>
            <div className="col-span-full space-y-8 p-6 md:col-span-12 lg:col-span-4">
              <h2 className="text-2xl font-semibold">Billing Information</h2>
              <div className="space-y-3">
                <Skeleton className="h-4 w-full bg-muted rounded" />
                <Skeleton className="h-4 w-3/4 bg-muted rounded" />
                <Skeleton className="h-4 w-1/2 bg-muted rounded" />
              </div>
              <Skeleton className="h-10 w-full bg-muted rounded" />
              <Skeleton className="h-10 w-full bg-muted rounded" />
            </div>
          </div>
        </DialogContent>
      </Dialog>
    );
  }
  return (
    <Dialog open={isOpen} onOpenChange={onClose}>
      <form>
        <DialogContent className="w-full max-w-[calc(100%-2rem)] sm:max-w-md md:max-w-200 lg:max-w-240 xl:max-w-300 overflow-y-scroll max-h-screen ">
          {order?.status && (
            <OrderConfirmationMessage
              status={order?.status}
              checkoutUrl={order.checkoutSession}
            />
          )}
          <div className="grid grid-cols-12 gap-6 ">
            <div className="col-span-full space-y-8 p-6 md:col-span-12 lg:col-span-8">
              <OrderSummary game={game} order={order} />
            </div>
            <div className="col-span-full space-y-8 p-6 md:col-span-12 lg:col-span-4">
              <OrderBillingInformation
                user={loggedInUser}
                total={game.gameSpecs.price}
                discount={0}
                subTotal={game.gameSpecs.price}
                disableCheckout={disableCheckout}
                onCheckout={() => handleCheckout()}
                onCancel={() => setIsOpen(false)}
                isLoadingCreateOrder={isLoadingCreateOrder}
              />
            </div>
          </div>
        </DialogContent>
      </form>
    </Dialog>
  );
}
