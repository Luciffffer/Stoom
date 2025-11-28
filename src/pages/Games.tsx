import GamesContent from '@/components/layout/games/games-content';
import { GameFilterProvider } from '@/context/game-filter';

function Games() {
  return (
    <GameFilterProvider>
      <GamesContent />
    </GameFilterProvider>
  );
}

export default Games;
