import type { User } from '@/model/user.ts';
import { Button } from '@/components/ui/button.tsx';
import { Spinner } from '@/components/ui/spinner.tsx';

interface OrderBillingInformationProps {
  user: User;
  subTotal: number;
  discount: number;
  total: number;
  disableCheckout: boolean;
  onCheckout: () => void;
  onCancel: () => void;
  isLoadingCreateOrder: boolean;
}

export default function OrderBillingInformation({
  user,
  subTotal,
  discount,
  total,
  disableCheckout,
  onCheckout,
  onCancel,
  isLoadingCreateOrder,
}: OrderBillingInformationProps) {
  return (
    <>
      {/* Header */}
      <div className="flex flex-col gap-2 text-center sm:text-left">
        <h2 className="text-2xl font-semibold">Billing Information</h2>
      </div>

      <div className="space-y-5">
        <div className="space-y-1">
          <p className="text-muted-foreground">Name</p>
          <p className="font-semibold">
            {user.firstName} {user.lastName}
          </p>
        </div>

        <div className="space-y-1">
          <p className="text-muted-foreground">Email Address</p>
          <p className="font-semibold">{user.email}</p>
        </div>

        <div className="bg-border h-px w-full" />

        <div className="flex items-center justify-between gap-2.5">
          <p className="text-muted-foreground">Subtotal</p>
          <p className="text-md font-semibold">€{subTotal}</p>
        </div>

        <div className="flex items-center justify-between gap-2.5">
          <p className="text-muted-foreground">Discount</p>
          <p className="text-md font-semibold">- €{discount}</p>
        </div>

        <div className="bg-border h-px p-0 w-full" />

        <div className="flex items-center justify-between gap-2.5 text-lg font-semibold">
          <h5 className="grow">Total</h5>
          <span className="text-lg font-semibold">€{total}</span>
        </div>

        {!disableCheckout && (
          <>
            <Button
              className="mt-3 mb-2 w-full h-10 text-base"
              onClick={onCheckout}
              disabled={isLoadingCreateOrder}
            >
              {isLoadingCreateOrder ? (
                <>
                  <Spinner className="mr-2" />
                  Checking out...
                </>
              ) : (
                'Checkout'
              )}
            </Button>
            <Button
              variant="outline"
              className=" w-full h-10 text-base"
              onClick={onCancel}
              disabled={isLoadingCreateOrder}
            >
              Cancel
            </Button>
          </>
        )}
      </div>
    </>
  );
}
