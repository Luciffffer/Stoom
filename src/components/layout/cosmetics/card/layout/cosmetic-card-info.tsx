import { Check } from 'lucide-react';

interface CosmeticCardInfo {
  name?: string;
  isActive?: boolean;
  isOwned?: boolean;
  tokenPrice?: number;
}

export function CosmeticCardInfo({
  name,
  isActive,
  isOwned,
  tokenPrice,
}: CosmeticCardInfo) {
  return (
    <div className="absolute bottom-2.5 left-2.5 flex flex-col items-start z-15 gap-1 transition-transform duration-300 ease-in-out group-hover:translate-y-[-20px]">
      <h4 className="text-muted-foreground text-xs">{name}</h4>
      {isActive ? (
        <span className="text-blue-400 font-bold text-xs flex items-center gap-1 group-hover:opacity-0 transition-opacity duration-300">
          <Check className="w-3 h-3" />
          Active
        </span>
      ) : isOwned ? (
        <span className="text-green-500 font-semibold text-xs group-hover:opacity-0 transition-opacity duration-300">
          Owned
        </span>
      ) : (
        <span className="text-accent-foreground font-semibold text-xs flex items-center gap-1 group-hover:opacity-0 transition-opacity duration-300">
          <img src="/img/token.svg" alt="Token" className="w-3 h-3" />
          {tokenPrice}
        </span>
      )}
    </div>
  );
}
