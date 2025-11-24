import { gameQueries } from '@/api/queries/game';
import { useQuery } from '@tanstack/react-query';

function Games() {
  const { data: games } = useQuery(gameQueries.all());

  console.log(games);

  return <div>Games Page</div>;
}

export default Games;
