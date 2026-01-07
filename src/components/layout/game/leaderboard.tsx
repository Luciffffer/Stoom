import { gameQueries } from '@/api/queries/game';
import type { Game } from '@/model/game';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import {
  Pagination,
  PaginationContent,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from '@/components/ui/pagination';
import UserAvatar from '@/components/layout/user-avatar';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Trophy } from 'lucide-react';
import { Skeleton } from '@/components/ui/skeleton';
import LeaderboardTable from './leaderboard-table';
import { toTitleCase } from '@/lib/strings';

interface LeaderboardProps {
  game: Game;
}

const ITEMS_PER_PAGE = 10;

function Leaderboard({ game }: LeaderboardProps) {
  const [currentPage, setCurrentPage] = useState(1);
  const offset = (currentPage - 1) * ITEMS_PER_PAGE;

  const {
    data: leaderboard,
    isLoading,
    isError,
  } = useQuery(
    gameQueries.Leaderboard(game.id, { limit: ITEMS_PER_PAGE, offset })
  );

  const totalPages = leaderboard
    ? Math.ceil(leaderboard.totalCount / ITEMS_PER_PAGE)
    : 0;

  if (isLoading) {
    return (
      <Card className="mt-12 py-6 bg-accent/30">
        <CardHeader className="-mb-3">
          <CardTitle>Leaderboard</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="space-y-3">
            {[...Array(5)].map((_, i) => (
              <div key={i} className="flex items-center gap-4">
                <Skeleton className="h-12 w-12 rounded-full" />
                <div className="flex-1 space-y-2">
                  <Skeleton className="h-4 w-32" />
                  <Skeleton className="h-3 w-20" />
                </div>
                <Skeleton className="h-4 w-16" />
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    );
  }

  if (isError || !leaderboard) {
    return (
      <Card className="mt-12 py-6 bg-accent/30">
        <CardContent className="text-center text-muted-foreground py-8">
          Failed to load leaderboard
        </CardContent>
      </Card>
    );
  }

  if (leaderboard.totalCount === 0) {
    return (
      <Card className="mt-12 py-6 bg-accent/30">
        <CardHeader className="-mb-3">
          <CardTitle>Leaderboard</CardTitle>
        </CardHeader>
        <CardContent className="text-center text-muted-foreground py-8">
          No leaderboard data available yet. Be the first to play!
        </CardContent>
      </Card>
    );
  }

  return (
    <section className="mt-12">
      <Card className="py-6 bg-accent/30">
        <CardHeader className="-mb-3">
          <CardTitle className="flex items-center gap-3">
            <Trophy className="w-6 h-6" />
            Leaderboard
          </CardTitle>
        </CardHeader>
        <CardContent>
          {/* Requesting user's rank (if not in current page) */}
          {leaderboard.requestingUser &&
            !leaderboard.users.some(
              entry => entry.user.id === leaderboard.requestingUser?.user.id
            ) && (
              <div className="mb-6">
                <h3 className="text-sm font-medium text-muted-foreground mb-2">
                  Your Rank
                </h3>
                <div className="border rounded-lg p-4 bg-primary/5">
                  <div className="flex items-center gap-4">
                    <div className="flex items-center gap-3 min-w-[60px]">
                      <span className="text-lg font-bold">
                        #{leaderboard.requestingUser.rank}
                      </span>
                    </div>
                    <UserAvatar
                      username={leaderboard.requestingUser.user.username}
                      avatarUrl={
                        leaderboard.requestingUser.user.profile?.avatarUrl
                      }
                      avatarFrameUrl={
                        leaderboard.requestingUser.user.avatarFrameUrl
                      }
                      size="sm"
                    />
                    <div className="flex flex-1 flex-col">
                      <span className="font-medium">
                        {toTitleCase(leaderboard.requestingUser.user.firstName)}{' '}
                        {toTitleCase(leaderboard.requestingUser.user.lastName)}
                      </span>
                      <span className="text-sm text-muted-foreground">
                        @{leaderboard.requestingUser.user.username}
                      </span>
                    </div>
                    <div className="text-right">
                      <p className="text-lg font-bold">
                        {leaderboard.requestingUser.score.toLocaleString()}
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            )}

          {/* Leaderboard Table */}
          <LeaderboardTable leaderboard={leaderboard} />

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="mt-6">
              <Pagination>
                <PaginationContent>
                  <PaginationItem>
                    <PaginationPrevious
                      onClick={() =>
                        setCurrentPage(prev => Math.max(1, prev - 1))
                      }
                      className={
                        currentPage === 1
                          ? 'pointer-events-none opacity-50'
                          : 'cursor-pointer'
                      }
                    />
                  </PaginationItem>

                  {/* Page numbers */}
                  {[...Array(totalPages)].map((_, i) => {
                    const pageNum = i + 1;
                    // Show first page, last page, current page, and pages around current
                    if (
                      pageNum === 1 ||
                      pageNum === totalPages ||
                      (pageNum >= currentPage - 1 && pageNum <= currentPage + 1)
                    ) {
                      return (
                        <PaginationItem key={pageNum}>
                          <PaginationLink
                            onClick={() => setCurrentPage(pageNum)}
                            isActive={currentPage === pageNum}
                            className="cursor-pointer"
                          >
                            {pageNum}
                          </PaginationLink>
                        </PaginationItem>
                      );
                    } else if (
                      pageNum === currentPage - 2 ||
                      pageNum === currentPage + 2
                    ) {
                      return (
                        <PaginationItem key={pageNum}>
                          <span className="px-2">...</span>
                        </PaginationItem>
                      );
                    }
                    return null;
                  })}

                  <PaginationItem>
                    <PaginationNext
                      onClick={() =>
                        setCurrentPage(prev => Math.min(totalPages, prev + 1))
                      }
                      className={
                        currentPage === totalPages
                          ? 'pointer-events-none opacity-50'
                          : 'cursor-pointer'
                      }
                    />
                  </PaginationItem>
                </PaginationContent>
              </Pagination>
            </div>
          )}
        </CardContent>
      </Card>
    </section>
  );
}

export default Leaderboard;
