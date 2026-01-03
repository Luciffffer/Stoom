import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import GameListCard from '@/components/layout/games/game-list-card.tsx';
import EmptyStateMessage from '@/components/layout/empty-state-message.tsx';
import { Gamepad2 } from 'lucide-react';
import { useNavigate } from 'react-router';

interface GameListViewProps {
  games: Game[] | null;
  shouldShowSkeleton: boolean;
  showStoreLink?: boolean;
}

export default function GameListView({
  games,
  showStoreLink = false,
  shouldShowSkeleton,
}: GameListViewProps) {
  const navigate = useNavigate();

  return (
    <ul className="flex flex-col gap-3">
      {shouldShowSkeleton &&
        Array.from({ length: 6 }).map((_, i) => (
          <li key={i}>
            <Skeleton className="bg-muted rounded-lg w-full h-23" />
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
            <GameListCard game={game} />
          </li>
        ))}
    </ul>
  );
}
