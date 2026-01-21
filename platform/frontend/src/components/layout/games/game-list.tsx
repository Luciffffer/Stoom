import type { Game } from '@/model/game';
import { Columns3 } from 'lucide-react';
import { useGameFilter } from '@/context/game-filter';
import { Button } from '@/components/ui/button';
import GameSort from './game-sort';
import GameToggleView from '@/components/layout/games/game-toggle-view.tsx';
import { useState } from 'react';
import GameGridView from '@/components/layout/games/game-grid-view.tsx';
import GameListView from '@/components/layout/games/game-list-view.tsx';

interface GameListProps {
  allGames: Game[] | null;
  showViewToggle?: boolean;
  showStoreLink?: boolean;
  shouldShowSkeleton: boolean;
}

function GameList({
  allGames: games,
  showViewToggle = false,
  showStoreLink = false,
  shouldShowSkeleton,
}: GameListProps) {
  const { searchQuery, selectedCategories, clearFilters } = useGameFilter();

  const [view, setView] = useState<'grid' | 'list'>('grid');

  return (
    <section className="max-w-7xl mx-auto">
      <div className="flex justify-between items-center mb-3">
        <div className="flex gap-3 items-center text-muted-foreground uppercase font-medium">
          <Columns3 className="aspect-square w-5" />
          <h1>
            {searchQuery ? `Search Results for "${searchQuery}"` : 'All Games'}
          </h1>
        </div>
        <div className="flex items-center gap-3">
          {(selectedCategories.length > 0 || searchQuery) && (
            <Button variant="link" onClick={clearFilters}>
              Clear Filters
            </Button>
          )}

          <div className="flex gap-4">
            {showViewToggle && <GameToggleView view={view} setView={setView} />}
            <GameSort />
          </div>
        </div>
      </div>

      {view === 'grid' ? (
        <GameGridView
          games={games}
          shouldShowSkeleton={shouldShowSkeleton}
          showStoreLink={showStoreLink}
        />
      ) : (
        <GameListView
          games={games}
          shouldShowSkeleton={shouldShowSkeleton}
          showStoreLink={showStoreLink}
        />
      )}
    </section>
  );
}

export default GameList;
