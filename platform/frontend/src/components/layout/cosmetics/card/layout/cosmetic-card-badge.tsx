import { Check } from 'lucide-react';

interface CosmeticCardBadgeProps {
  isActive?: boolean;
}

export function CosmeticCardBadge({ isActive }: CosmeticCardBadgeProps) {
  if (!isActive) return null;

  return (
    <div className="absolute top-2 right-2 bg-blue-500 text-white px-2 py-1 rounded-md text-[10px] font-bold flex items-center gap-1 z-40">
      <Check className="w-3 h-3" />
      ACTIVE
    </div>
  );
}
