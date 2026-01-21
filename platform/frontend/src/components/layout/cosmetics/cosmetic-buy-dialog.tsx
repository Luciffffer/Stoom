import type { Cosmetic } from '@/model/cosmetic.ts';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { Wallet } from 'lucide-react';

interface CosmeticBuyDialogProps {
  cosmetic: Cosmetic;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onConfirm: () => void;
  userTokenBalance?: number;
}

export function CosmeticBuyDialog({
  cosmetic,
  open,
  onOpenChange,
  onConfirm,
  userTokenBalance,
}: CosmeticBuyDialogProps) {
  const actualBalance = userTokenBalance ?? 0;
  const hasInsufficientBalance = actualBalance < cosmetic.tokenPrice;
  const balanceAfterPurchase = actualBalance - cosmetic.tokenPrice;

  const handleConfirm = () => {
    onConfirm();
    onOpenChange(false);
  };

  return (
    <AlertDialog open={open} onOpenChange={onOpenChange}>
      <AlertDialogContent className="max-w-md">
        <AlertDialogHeader>
          <div className="flex items-center gap-2 mb-2">
            <AlertDialogTitle className="text-xl">
              Confirm Purchase
            </AlertDialogTitle>
          </div>
          <AlertDialogDescription asChild>
            <div className="space-y-4 pt-2">
              {/* Cosmetic Preview */}
              <div className="flex items-center gap-4 p-4 rounded-lg bg-muted/50 border">
                <img
                  src={cosmetic.previewImageUrl}
                  alt={cosmetic.name}
                  className="w-16 h-16 object-contain"
                />
                <div className="flex-1">
                  <h3 className="font-semibold text-foreground">
                    {cosmetic.name}
                  </h3>
                  <div className="flex items-center gap-1.5 mt-1">
                    <img src="/img/token.svg" alt="Token" className="w-4 h-4" />
                    <span className="text-sm font-medium text-foreground">
                      {cosmetic.tokenPrice} tokens
                    </span>
                  </div>
                </div>
              </div>

              {/* Balance Information */}
              <div className="space-y-3 p-4 rounded-lg border bg-card">
                <div className="flex items-center gap-2 text-muted-foreground">
                  <Wallet className="w-4 h-4" />
                  <span className="text-sm font-medium">Your Balance</span>
                </div>

                <div className="space-y-2">
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-muted-foreground">
                      Current tokens
                    </span>
                    <div className="flex items-center gap-1.5 font-medium">
                      <img
                        src="/img/token.svg"
                        alt="Token"
                        className="w-3.5 h-3.5"
                      />
                      <span>{actualBalance}</span>
                    </div>
                  </div>

                  {!hasInsufficientBalance && (
                    <>
                      <div className="flex items-center justify-between text-sm">
                        <span className="text-muted-foreground">Cost</span>
                        <div className="flex items-center gap-1.5 font-medium">
                          <img
                            src="/img/token.svg"
                            alt="Token"
                            className="w-3.5 h-3.5"
                          />
                          <span>-{cosmetic.tokenPrice}</span>
                        </div>
                      </div>

                      <div className="h-px bg-border" />

                      <div className="flex items-center justify-between text-sm pt-1">
                        <span className="font-medium text-foreground">
                          Balance after purchase
                        </span>
                        <div className="flex items-center gap-1.5 font-semibold text-green-500">
                          <img
                            src="/img/token.svg"
                            alt="Token"
                            className="w-3.5 h-3.5"
                          />
                          <span>{balanceAfterPurchase}</span>
                        </div>
                      </div>
                    </>
                  )}
                </div>

                {/* Insufficient Balance Message */}
                {hasInsufficientBalance && (
                  <div className="mt-3 p-3 rounded-md bg-destructive/10 border border-destructive/20">
                    <p className="text-sm font-medium text-destructive">
                      Insufficient balance
                    </p>
                    <p className="text-xs text-muted-foreground mt-1">
                      You need{' '}
                      <span className="font-semibold text-foreground">
                        {cosmetic.tokenPrice - actualBalance} more tokens
                      </span>{' '}
                      to complete this purchase.
                    </p>
                  </div>
                )}
              </div>
            </div>
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Cancel</AlertDialogCancel>
          <AlertDialogAction
            onClick={handleConfirm}
            disabled={hasInsufficientBalance}
          >
            {hasInsufficientBalance
              ? 'Insufficient Balance'
              : 'Confirm Purchase'}
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  );
}
