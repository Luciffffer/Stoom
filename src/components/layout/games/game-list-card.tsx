import { Badge } from '@/components/ui/badge';
import type { Game } from '@/model/game';
import { ChevronRight, HeartIcon, Wifi, WifiOff } from 'lucide-react';
import { Link } from 'react-router';

interface GameCardProps {
  game: Game;
}

function GameListCard({ game }: GameCardProps) {
  return (
    <Link
      to={`/store/${game.id}`}
      className="group relative flex gap-4 bg-sidebar rounded-lg hover:shadow-md transition-shadow p-3 w-full"
    >
      {/* Thumbnail */}
      <div className="relative flex-shrink-0">
        <img
          src={game.gameSpecs.coverImageUrl}
          alt={game.gameSpecs.title}
          className={`w-24 h-17 object-cover rounded-md ${
            !game.online ? 'grayscale' : ''
          }`}
        />
      </div>

      {/* Content */}
      <div className="flex-1 flex justify-between items-center min-w-0">
        <div>
          <h3 className="font-semibold text-muted-foreground text-sm truncate ">
            {game.gameSpecs.title}
          </h3>
        </div>

        {/* Status Badge */}
        <div className="col-span-3 flex items-center gap-4">
          {!game.online ? (
            <Badge variant="destructive" className="flex items-center gap-1">
              <WifiOff className="w-3 h-3" />
              Offline
            </Badge>
          ) : (
            <Badge
              variant="default"
              className="flex items-center gap-1 bg-green-500"
            >
              <Wifi className="w-3 h-3" />
              Online
            </Badge>
          )}
          {game.isFavourite && (
            <>
              <Badge className=" h-7 w-7" variant="destructive">
                <HeartIcon className="w-10! h-10!" />
              </Badge>
            </>
          )}
        </div>
      </div>

      {/* Arrow indicator */}
      <div className="flex-shrink-0 flex items-center">
        <ChevronRight className="w-5 h-5 text-muted-foreground group-hover:text-primary transition-colors" />
      </div>
    </Link>
  );
}

export default GameListCard;
