import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import type { CosmeticCardProps } from '@/components/layout/cosmetics/cosmetic-list.tsx';
import { Button } from '@/components/ui/button';
import { Spinner } from '@/components/ui/spinner.tsx';
import { CosmeticBuyDialog } from '@/components/layout/cosmetics/cosmetic-buy-dialog.tsx';
import { Check } from 'lucide-react';
import { useState } from 'react';

export default function CosmeticAvatarFrameCard({
  cosmetic,
  onBuy,
  isLoadingPurchase,
  isLoadingActivate,
  shouldShowSkeleton,
  onActivate,
  loggedInUser,
}: CosmeticCardProps) {
  const [showBuyDialog, setShowBuyDialog] = useState(false);

  if (shouldShowSkeleton) {
    return (
      <div className="aspect-square rounded-lg border-2 border-cosmetic-card-border">
        <Skeleton className="w-full h-full rounded-lg" />
      </div>
    );
  }

  const getCardStyles = () => {
    if (cosmetic?.active) {
      return 'border-blue-500 bg-blue-500/20 hover:border-blue-400 shadow-lg shadow-blue-500/30';
    }
    if (cosmetic?.owned) {
      return 'border-green-500/50 bg-green-500/5 hover:border-green-500';
    }
    return 'border-cosmetic-card-border hover:border-cosmetic-card-border-hover';
  };

  const handleButtonClick = () => {
    if (cosmetic?.owned) {
      onActivate?.();
    } else {
      setShowBuyDialog(true);
    }
  };

  return (
    <>
      <div
        style={{ background: 'var(--cosmetic-card-bg, #1a1a1a)' }}
        className={`group p-4 pt-8 aspect-square rounded-lg cursor-pointer flex flex-col items-center text-center border-2 transition-all duration-400 overflow-hidden relative ${getCardStyles()}`}
      >
        {/* EQUIPPED badge for active cosmetics */}
        {cosmetic?.active && (
          <div className="absolute top-2 right-2 bg-blue-500 text-white px-2 py-1 rounded-md text-[10px] font-bold flex items-center gap-1 z-40">
            <Check className="w-3 h-3" />
            ACTIVE
          </div>
        )}

        <div className="flex items-center justify-center relative transition-transform duration-400 ease-in-out group-hover:translate-y-[-8px] w-[156px] h-[156px]">
          <div className="w-[130px] h-[130px] relative z-0">
            <Avatar className="w-full h-full rounded-full bg-muted group-hover:opacity-0 transition-opacity duration-400">
              <AvatarImage />
              <AvatarFallback></AvatarFallback>
            </Avatar>
            <Avatar className="w-full h-full opacity-0 group-hover:opacity-100 transition-opacity duration-400 absolute inset-0">
              <AvatarImage
                src={loggedInUser?.profile?.avatarUrl}
                alt={`${loggedInUser?.username} avatar`}
              />
              <AvatarFallback></AvatarFallback>
            </Avatar>
          </div>

          <img
            src={cosmetic?.previewImageUrl}
            alt="Cosmetic preview"
            className="w-[156px] h-[156px] object-contain transition-opacity duration-400 absolute group-hover:opacity-0 z-10 pointer-events-none"
          />

          <img
            src={cosmetic?.imageUrl}
            alt="Cosmetic"
            className="w-[156px] h-[156px] object-contain transition-opacity duration-400 opacity-0 group-hover:opacity-100 absolute z-20 pointer-events-none"
          />
        </div>

        <div className="absolute bottom-2.5 left-2.5 flex flex-col items-start gap-1 transition-transform duration-300 ease-in-out group-hover:translate-y-[-20px]">
          <h4 className="text-muted-foreground text-xs">{cosmetic?.name}</h4>
          {cosmetic?.active ? (
            <span className="text-blue-400 font-bold text-xs flex items-center gap-1 group-hover:opacity-0 transition-opacity duration-300">
              <Check className="w-3 h-3" />
              Active
            </span>
          ) : cosmetic?.owned ? (
            <span className="text-green-500 font-semibold text-xs group-hover:opacity-0 transition-opacity duration-300">
              Owned
            </span>
          ) : (
            <span className="text-accent-foreground font-semibold text-xs flex items-center gap-1 group-hover:opacity-0 transition-opacity duration-300">
              <img src="/img/token.svg" alt="Token" className="w-3 h-3" />
              {cosmetic?.tokenPrice}
            </span>
          )}
        </div>

        <div className="absolute bottom-2.5 left-2.5 right-2.5 translate-y-full opacity-0 group-hover:translate-y-0 group-hover:opacity-100 transition-all duration-300 ease-in-out z-30">
          <Button
            size="sm"
            className={`w-full text-xs flex items-center justify-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity duration-300 ${
              cosmetic?.active ? 'bg-blue-600 hover:bg-blue-700' : ''
            }`}
            onClick={handleButtonClick}
            disabled={isLoadingPurchase || isLoadingActivate}
          >
            {isLoadingPurchase || isLoadingActivate ? (
              <Spinner />
            ) : cosmetic?.active ? (
              <>
                <Check className="w-3 h-3" />
                Deactivate
              </>
            ) : cosmetic?.owned ? (
              'Activate'
            ) : (
              <>
                Buy for {cosmetic?.tokenPrice}
                <img
                  src="/img/token.svg"
                  alt="Token"
                  className="w-3 h-3 ml-1"
                />
              </>
            )}
          </Button>
        </div>
      </div>

      {cosmetic && (
        <CosmeticBuyDialog
          cosmetic={cosmetic}
          open={showBuyDialog}
          onOpenChange={setShowBuyDialog}
          onConfirm={() => onBuy?.()}
          userTokenBalance={loggedInUser?.tokenBalance}
        />
      )}
    </>
  );
}
