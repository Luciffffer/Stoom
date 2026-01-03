import { Skeleton } from '@/components/ui/skeleton.tsx';
import type { Game } from '@/model/game.ts';
import GameCard from '@/components/layout/games/game-card.tsx';
import EmptyStateMessage from '@/components/layout/empty-state-message.tsx';
import { Gamepad2 } from 'lucide-react';
import { useNavigate } from 'react-router';

interface GameGridViewProps {
  games: Game[] | null;
  shouldShowSkeleton: boolean;
  showStoreLink?: boolean;
}

export default function GameGridView({
  games,
  showStoreLink = false,
  shouldShowSkeleton,
}: GameGridViewProps) {
  const navigate = useNavigate();

  return (
    <ul className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-3">
      {shouldShowSkeleton &&
        Array.from({ length: 8 }).map((_, i) => (
          <li key={i}>
            <Skeleton className="bg-muted rounded-lg aspect-video" />
          </li>
        ))}

      {!shouldShowSkeleton && games?.length === 0 && (
        <EmptyStateMessage
          icon={Gamepad2}
          title="No Games Found"
          description="We couldn't find any games matching your criteria."
          fullWidth
          {...(showStoreLink && {
            buttonText: 'Go to Store',
            onButtonClick: () => navigate('/store'),
          })}
        />
      )}

      {!shouldShowSkeleton &&
        games?.map(game => (
          <li key={game.id}>
            <GameCard game={game} />
          </li>
        ))}
    </ul>
  );
}
