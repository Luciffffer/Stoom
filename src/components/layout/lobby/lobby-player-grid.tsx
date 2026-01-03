import { Skeleton } from '@/components/ui/skeleton.tsx';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';
import { useLobby } from '@/hooks/use-lobby.ts';
import { LoadingLobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card-loading.tsx';
import { useQuery } from '@tanstack/react-query';
import { gameQueries } from '@/api/queries/game.ts';

interface LobbyPlayerGridProps {
  gameId: string;
}

export function LobbyPlayerGrid({ gameId }: LobbyPlayerGridProps) {
  const { lobby, isLoading } = useLobby(gameId, true);
  const { data: game } = useQuery(gameQueries.byId(gameId));

  const maxPlayers = lobby?.maxPlayers ?? 0;
  const filledCount =
    (lobby?.humanPlayers?.length || 0) + (lobby?.aiPlayers?.length || 0);
  const emptySlots = Math.max(0, maxPlayers - filledCount);
  const aiPlayers = lobby?.aiPlayers ?? [];

  if (isLoading || !lobby) {
    return (
      <div className="flex flex-wrap items-center justify-center gap-8 py-8 mt-6">
        <Skeleton className="h-68 w-44" />
        <Skeleton className="h-68 w-44" />
        <Skeleton className="h-68 w-44" />
      </div>
    );
  }

  return (
    <div className="flex flex-wrap items-center justify-center gap-8 py-8 mt-6">
      {lobby.humanPlayers?.map(player => (
        <LobbyPlayerCard
          key={player.playerId}
          imageUrl={player.avatarUrl}
          avatarFrameUrl={player.avatarFrameUrl}
          name={player.username}
          ready={player.isReady}
        />
      ))}

      {aiPlayers?.map(player => {
        const aiBot = game?.supportedAiBots.find(
          bot => bot.id === player.aiTypeId
        );
        return (
          <LobbyPlayerCard
            key={player.playerId}
            imageUrl={aiBot?.iconUrl ?? '/img/robot.jpg'}
            name={aiBot?.difficultyLevel ?? 'AI'}
            ready={true}
          />
        );
      })}

      {Array.from({ length: emptySlots }, (_, i) => (
        <LoadingLobbyPlayerCard key={`empty-${i}`} />
      ))}
    </div>
  );
}
