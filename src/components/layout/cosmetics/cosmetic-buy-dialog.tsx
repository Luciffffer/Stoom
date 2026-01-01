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

interface CosmeticBuyDialogProps {
  cosmetic: Cosmetic;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onConfirm: () => void;
}

export function CosmeticBuyDialog({
  cosmetic,
  open,
  onOpenChange,
  onConfirm,
}: CosmeticBuyDialogProps) {
  const handleConfirm = () => {
    onConfirm();
    onOpenChange(false);
  };

  return (
    <AlertDialog open={open} onOpenChange={onOpenChange}>
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Purchase Cosmetic</AlertDialogTitle>
          <AlertDialogDescription>
            Are you sure you want to buy <strong>{cosmetic.name}</strong> for{' '}
            <span className="inline-flex items-center gap-1 mr-1">
              <strong>{cosmetic.tokenPrice}</strong>
              <img src="/img/token.svg" alt="Token" className="w-3 h-3" />
            </span>
            ? This action cannot be undone.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel>Cancel</AlertDialogCancel>
          <AlertDialogAction onClick={handleConfirm}>
            Confirm Purchase
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  );
}
