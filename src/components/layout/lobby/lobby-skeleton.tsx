import { Skeleton } from '@/components/ui/skeleton';

export function LobbySkeleton() {
  return (
    <div className="animate-pulse">
      {/* Header */}
      <div className="mb-4">
        <Skeleton className="h-6 w-1/3 mb-2" />
        <Skeleton className="h-4 w-2/3" />
      </div>

      {/* Player Cards */}
      <div className="flex items-center justify-center gap-8 py-8">
        {/* Player 1 */}
        <div className="flex flex-col items-center gap-2">
          <Skeleton className="w-24 h-24 rounded-full" />
          <Skeleton className="h-4 w-16 mt-2" />
        </div>

        <div className="text-4xl font-bold text-primary-foreground animate-pulse">
          VS
        </div>

        {/* Player 2 */}
        <div className="flex flex-col items-center gap-2">
          <Skeleton className="w-24 h-24 rounded-full" />
          <Skeleton className="h-4 w-16 mt-2" />
        </div>
      </div>

      {/* Leave Lobby Button */}
      <div className="flex justify-between gap-2 mt-4">
        <Skeleton className="flex-1 h-10 rounded" />
      </div>
    </div>
  );
}
