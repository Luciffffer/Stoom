import { Badge } from '@/components/ui/badge';
import type { Game } from '@/model/game';
import { HeartIcon, WifiOff } from 'lucide-react';
import { Link } from 'react-router';

interface GameCardProps {
  game: Game;
  variant?: 'default' | 'small';
}

function GameCard({ game, variant = 'default' }: GameCardProps) {
  return (
    <Link
      to={`/store/${game.id}`}
      className="group relative overflow-hidden block"
    >
      <img
        src={game.gameSpecs.coverImageUrl}
        alt={game.gameSpecs.title}
        className={`bg-muted rounded-lg aspect-video ${
          !game.online ? 'grayscale' : ''
        }`}
      />
      {!game.online && (
        <Badge className="absolute top-3 right-3" variant="destructive">
          <WifiOff />
          Offline
        </Badge>
      )}
      {game.isFavourite && (
        <>
          <Badge
            className="absolute top-3 left-3 h-7 w-7"
            variant="destructive"
          >
            <HeartIcon className="w-10! h-10!" />
          </Badge>
        </>
      )}
      <div
        className="bg-background/70 absolute w-full h-full top-full left-0 transition-all
          group-hover:top-0 duration-300 delay-75 group-hover:delay-0 rounded-lg"
      ></div>
      <div
        className="absolute w-full h-full top-full left-0 transition-all group-hover:top-0 duration-300
          p-6 group-hover:delay-75"
      >
        <h3 className="text-lg font-bold">{game.gameSpecs.title}</h3>
        <p
          className={`text-sm text-muted-foreground mt-2 ${
            variant === 'small' ? 'line-clamp-1' : 'line-clamp-2'
          }`}
        >
          {game.gameSpecs.description}
        </p>
        <div className={`grid gap-3 mt-4 max-w-full grid-cols-3`}>
          {game.gameSpecs.screenshotUrls.slice(0, 2).map((url, index) => {
            return (
              <img
                key={index}
                src={url}
                alt={`${game.gameSpecs.title} screenshot ${index + 1}`}
                className="bg-muted rounded-lg object-cover aspect-video"
              />
            );
          })}
          <button
            className={`aspect-video bg-muted rounded-lg text-xs text-muted-foreground
            p-2 font-medium`}
          >
            {variant === 'small' ? 'More...' : 'View more...'}
          </button>
        </div>
      </div>
    </Link>
  );
}

export default GameCard;
