import type { Game } from '@/model/game';
import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  Pagination,
  PaginationContent,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from '@/components/ui/pagination';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Bot, Users, History } from 'lucide-react';
import { Skeleton } from '@/components/ui/skeleton';
import { lobbyQueries } from '@/api/queries/lobby';
import LobbyHistoryPlayers from './lobby-history-players';
import { toTitleCase } from '@/lib/strings';
import { formatDate } from '@/lib/dates';
import { useNavigate } from 'react-router';

interface LobbyHistoryProps {
  game: Game;
}

const ITEMS_PER_PAGE = 10;

function LobbyHistory({ game }: LobbyHistoryProps) {
  const [currentPage, setCurrentPage] = useState(1);
  const offset = (currentPage - 1) * ITEMS_PER_PAGE;
  const navigate = useNavigate();

  const {
    data: lobbies,
    isLoading,
    isError,
  } = useQuery(lobbyQueries.ended(game.id, ITEMS_PER_PAGE, offset));

  if (isLoading) {
    return (
      <section className="mt-12">
        <Card className="bg-accent/30">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <History className="w-5 h-5" />
              Match History
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {[...Array(5)].map((_, i) => (
                <div key={i} className="flex items-center gap-4">
                  <Skeleton className="h-10 w-20" />
                  <Skeleton className="h-10 flex-1" />
                  <Skeleton className="h-10 w-32" />
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </section>
    );
  }

  if (isError || !lobbies) {
    return (
      <section className="mt-12">
        <Card className="bg-accent/30">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <History className="w-5 h-5" />
              Match History
            </CardTitle>
          </CardHeader>
          <CardContent className="text-center text-muted-foreground py-8">
            Failed to load match history
          </CardContent>
        </Card>
      </section>
    );
  }

  if (lobbies.length === 0) {
    return (
      <section className="mt-12">
        <Card className="bg-accent/30">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <History className="w-5 h-5" />
              Match History
            </CardTitle>
          </CardHeader>
          <CardContent className="text-center text-muted-foreground py-8">
            No match history yet. Play your first game!
          </CardContent>
        </Card>
      </section>
    );
  }

  // Calculate total pages
  const hasMore = lobbies.length === ITEMS_PER_PAGE;
  const canGoBack = currentPage > 1;

  return (
    <section className="mt-12">
      <Card className="bg-accent/30">
        <CardHeader>
          <CardTitle className="flex items-center gap-3">
            <History className="w-5 h-5" />
            Match History
          </CardTitle>
        </CardHeader>
        <CardContent>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-[100px]">Type</TableHead>
                <TableHead>Players</TableHead>
                <TableHead className="w-[180px]">Date</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {lobbies.map(lobby => (
                <TableRow
                  key={lobby.lobbyId}
                  onClick={() =>
                    navigate(`/games/${game.id}/lobby/${lobby.lobbyId}/review`)
                  }
                  className="cursor-pointer"
                >
                  <TableCell>
                    <div className="flex items-center gap-2 w-fit font-medium font-heading">
                      {lobby.type === 'AI' ? (
                        <>
                          <Bot className="w-5 h-5" />
                          AI
                        </>
                      ) : (
                        <>
                          <Users className="w-5 h-5" />
                          {toTitleCase(lobby.type)}
                        </>
                      )}
                    </div>
                  </TableCell>
                  <TableCell>
                    <LobbyHistoryPlayers
                      lobby={lobby}
                      gameAiBots={game.supportedAiBots}
                    />
                  </TableCell>
                  <TableCell className="text-sm text-muted-foreground">
                    {formatDate(lobby.lastUpdatedAt || new Date())}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>

          {/* Pagination */}
          {(hasMore || canGoBack) && (
            <div className="mt-6">
              <Pagination>
                <PaginationContent>
                  <PaginationItem>
                    <PaginationPrevious
                      onClick={() =>
                        setCurrentPage(prev => Math.max(1, prev - 1))
                      }
                      className={
                        !canGoBack
                          ? 'pointer-events-none opacity-50'
                          : 'cursor-pointer'
                      }
                    />
                  </PaginationItem>

                  <PaginationItem>
                    <PaginationLink isActive className="cursor-default">
                      {currentPage}
                    </PaginationLink>
                  </PaginationItem>

                  <PaginationItem>
                    <PaginationNext
                      onClick={() => setCurrentPage(prev => prev + 1)}
                      className={
                        !hasMore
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

export default LobbyHistory;
