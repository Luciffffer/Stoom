import type { Lobby } from '@/model/lobby';
import UserAvatar from '../user-avatar';
import type { AiBot } from '@/model/game';

interface LobbyHistoryPlayersProps {
  lobby: Lobby;
  gameAiBots: AiBot[];
}

function LobbyHistoryPlayers({ lobby, gameAiBots }: LobbyHistoryPlayersProps) {
  const players = lobby.humanPlayers;
  const aiPlayers = gameAiBots.filter(aiBot =>
    lobby.aiPlayers.some(aiPlayer => aiPlayer.aiTypeId === aiBot.id)
  );

  if (players.length === 0 && aiPlayers.length === 0) {
    return <span className="text-muted-foreground text-sm">No players</span>;
  }

  return (
    <div className="flex items-center justify-start gap-6 flex-wrap">
      {players.map((player, index) => (
        <>
          <div className="flex items-center gap-2">
            <UserAvatar
              username={player.username}
              avatarUrl={player.avatarUrl}
              avatarFrameUrl={player.avatarFrameUrl}
              size="xs"
            />
            <div className="flex flex-col">
              <span className="font-medium">@{player.username}</span>
            </div>
          </div>
          {index < players.length - 1 || aiPlayers.length > 0 ? (
            <span className="text-muted-foreground text-xs font-semibold">
              VS
            </span>
          ) : null}
        </>
      ))}
      {aiPlayers.map((aiPlayer, index) => (
        <>
          <div className="flex items-center gap-2">
            <div className="rounded-full overflow-hidden w-8 h-8">
              <img
                src={aiPlayer.iconUrl}
                alt={aiPlayer.difficultyLevel}
                className="w-8 h-8"
              />
            </div>
            <span className="text-sm font-medium">
              {aiPlayer.difficultyLevel}
            </span>
          </div>
          {index < aiPlayers.length - 1 ? (
            <span className="text-muted-foreground text-xs font-semibold">
              VS
            </span>
          ) : null}
        </>
      ))}
    </div>
  );
}

export default LobbyHistoryPlayers;
