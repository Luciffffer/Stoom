import { Skeleton } from '@/components/ui/skeleton.tsx';
import type { CosmeticCardProps } from '@/components/layout/cosmetics/cosmetic-list.tsx';
import { Button } from '@/components/ui/button.tsx';
import { Spinner } from '@/components/ui/spinner.tsx';

export default function CosmeticGameFrameCard({
  cosmetic,
  onBuy,
  isLoadingPurchase,
  shouldShowSkeleton,
}: CosmeticCardProps) {
  if (shouldShowSkeleton) {
    return <Skeleton className="bg-muted rounded-lg aspect-[6/5]  " />;
  }

  return (
    <div
      style={{ background: 'var(--cosmetic-card-bg, #1a1a1a)' }}
      className="group p-4 pt-8 aspect-[6/5] rounded-lg cursor-pointer flex flex-col items-center text-center border-2 border-cosmetic-card-border  hover:border-cosmetic-card-border-hover transition-all duration-400  overflow-hidden relative"
    >
      <div className="w-[70%] aspect-[6/5] relative z-0 transition-transform duration-400 ease-in-out group-hover:translate-y-[-8px]">
        <div className="bg-accent w-full h-full rounded-lg overflow-hidden opacity-0 group-hover:opacity-50 transition-opacity duration-400">
          <img
            src="/img/game-preview.png"
            className="object-cover w-full h-full"
          />
        </div>
        <div className="bg-accent w-full h-full rounded-lg group-hover:opacity-0 transition-opacity duration-400 absolute inset-0"></div>
      </div>

      <img
        src={cosmetic?.previewImageUrl}
        alt="Cosmetic preview"
        className="w-[70%] aspect-[6/5] object-cover rounded-full transition-all duration-400 ease-in-out group-hover:translate-y-[-8px] absolute group-hover:opacity-0 z-10 pointer-events-none"
      />

      <img
        src={cosmetic?.imageUrl}
        alt="Cosmetic"
        className="w-[70%] aspect-[6/5] object-cover rounded-full transition-all duration-400 ease-in-out opacity-0 group-hover:opacity-100 group-hover:translate-y-[-8px] absolute z-20 pointer-events-none"
      />

      <div className="absolute bottom-2.5 left-2.5 flex flex-col items-start gap-1 transition-transform duration-300 ease-in-out group-hover:translate-y-[-20px]">
        <h4 className="text-muted-foreground text-xs">{cosmetic?.name}</h4>
        <span className="text-accent-foreground font-semibold text-xs flex items-center gap-1 group-hover:opacity-0 transition-opacity duration-300">
          <img src="/img/token.svg" alt="Token" className="w-3 h-3" />
          {cosmetic?.tokenPrice}
        </span>
      </div>

      <div className="absolute bottom-2.5 left-2.5 right-2.5 translate-y-full opacity-0 group-hover:translate-y-0 group-hover:opacity-100 transition-all duration-300 ease-in-out z-30">
        <Button
          size="sm"
          className="w-full text-xs flex items-center justify-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity duration-300"
          onClick={onBuy}
        >
          {isLoadingPurchase ? (
            <Spinner />
          ) : (
            <>
              Buy for {cosmetic?.tokenPrice}
              <img src="/img/token.svg" alt="Token" className="w-3 h-3 ml-1" />
            </>
          )}
        </Button>
      </div>
    </div>
  );
}
