import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog.tsx';
import OrderSummary from '@/components/layout/order/OrderSummary.tsx';
import OrderBillingInformation from '@/components/layout/order/OrderBillingInformation.tsx';
import type { Game } from '@/model/game.ts';
import type { User } from '@/model/user.ts';
import type { Order } from '@/model/order.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import OrderConfirmationMessage from '@/components/layout/order/OrderConfirmationMessage.tsx';
import { VisuallyHidden } from '@radix-ui/react-visually-hidden';

interface OrderConfirmationDialogProps {
  isOpen: boolean;
  setIsOpen: (isOpen: boolean) => void;
  loggedInUser: User;
  game: Game;
  order?: Order;
  shouldShowSkeleton: boolean;
}

export function OrderConfirmationDialog({
  isOpen,
  setIsOpen,
  loggedInUser,
  game,
  order,
  shouldShowSkeleton,
}: OrderConfirmationDialogProps) {
  let disableCheckout = false;
  if (order && order.status != 'PENDING') {
    disableCheckout = true;
  }

  if (shouldShowSkeleton) {
    return (
      <Dialog open={isOpen} onOpenChange={setIsOpen}>
        <VisuallyHidden>
          <DialogHeader>
            <DialogTitle>Order summmary</DialogTitle>
          </DialogHeader>
        </VisuallyHidden>
        <DialogContent className="w-full max-w-[calc(100%-2rem)] sm:max-w-md md:max-w-200 lg:max-w-240 xl:max-w-300 overflow-y-scroll max-h-screen">
          <div className="grid grid-cols-8 gap-6 p-6">
            {/* LEFT SIDE — SUMMARY */}
            <div className="col-span-full lg:col-span-5 space-y-6">
              <Skeleton className="h-6 w-40 bg-muted rounded" />
              <Skeleton className="h-4 w-60 bg-muted rounded" />

              <Skeleton className="h-32 w-full bg-muted rounded-lg" />

              <div className="space-y-2">
                <Skeleton className="h-4 w-full bg-muted rounded" />
                <Skeleton className="h-4 w-4/5 bg-muted rounded" />
                <Skeleton className="h-4 w-3/5 bg-muted rounded" />
              </div>
            </div>

            {/* RIGHT SIDE — BILLING INFO */}
            <div className="col-span-full lg:col-span-3 space-y-6">
              <Skeleton className="h-6 w-48 bg-muted rounded" />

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
    <Dialog open={isOpen} onOpenChange={setIsOpen}>
      <form>
        <DialogContent className="w-full max-w-[calc(100%-2rem)] sm:max-w-md md:max-w-200 lg:max-w-240 xl:max-w-300 overflow-y-scroll max-h-screen ">
          {order?.status && <OrderConfirmationMessage status={order?.status} />}
          <div className="grid grid-cols-8 gap-6 ">
            <div className="col-span-full space-y-8 p-6 md:col-span-8 lg:col-span-5">
              <OrderSummary game={game} order={order} />
            </div>
            <div className="col-span-full space-y-8 p-6 md:col-span-8 lg:col-span-3">
              <OrderBillingInformation
                user={loggedInUser}
                total={game.gameSpecs.price}
                discount={0}
                subTotal={game.gameSpecs.price}
                disableCheckout={disableCheckout}
                onCheckout={() => console.log('Checkout')}
                onCancel={() => setIsOpen(false)}
              />
            </div>
          </div>
        </DialogContent>
      </form>
    </Dialog>
  );
}
