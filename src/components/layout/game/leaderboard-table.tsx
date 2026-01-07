import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { cn } from '@/lib/utils';
import type { Leaderboard } from '@/model/leaderboard';
import { Award, Medal, Trophy } from 'lucide-react';
import UserAvatar from '../user-avatar';
import { toTitleCase } from '@/lib/strings';
import { Link } from 'react-router';

interface LeaderboardTableProps {
  leaderboard: Leaderboard;
}

const getRankIcon = (rank: number) => {
  switch (rank) {
    case 1:
      return <Trophy className="w-5 h-5 text-yellow-500" />;
    case 2:
      return <Medal className="w-5 h-5 text-gray-400" />;
    case 3:
      return <Award className="w-5 h-5 text-amber-600" />;
    default:
      return null;
  }
};

const getRankStyle = (rank: number) => {
  switch (rank) {
    case 1:
      return 'bg-yellow-500/10 border-yellow-500/20 hover:bg-yellow-500/10';
    case 2:
      return 'bg-gray-400/10 border-gray-400/20 hover:bg-gray-400/10';
    case 3:
      return 'bg-amber-600/10 border-amber-600/20 hover:bg-amber-600/10';
    default:
      return '';
  }
};

function LeaderboardTable({ leaderboard }: LeaderboardTableProps) {
  return (
    <Table>
      <TableHeader>
        <TableRow className="hover:bg-transparent border-none">
          <TableHead className="w-20">Rank</TableHead>
          <TableHead>Player</TableHead>
          <TableHead className="text-right">Score</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {leaderboard.users.map((entry, index) => (
          <TableRow key={entry.user.id} className={cn('hover:bg-transparent')}>
            <TableCell
              className={cn(
                index == 0
                  ? `rounded-tl-xl`
                  : index == leaderboard.users.length - 1
                    ? `rounded-tr-xl`
                    : ``,
                getRankStyle(entry.rank)
              )}
            >
              <div className="flex items-center justify-end gap-2">
                {getRankIcon(entry.rank)}
                <span className="font-medium text-lg font-heading">
                  #{entry.rank}
                </span>
              </div>
            </TableCell>
            <TableCell className={getRankStyle(entry.rank)}>
              <Link key={entry.user.id} to={`/profile/${entry.user.id}`}>
                <div className="flex items-center gap-3">
                  <UserAvatar
                    username={entry.user.username}
                    avatarUrl={entry.user.profile?.avatarUrl}
                    avatarFrameUrl={entry.user.avatarFrameUrl}
                    size="sm"
                  />
                  <div className="flex flex-col">
                    <span className="font-medium">
                      {toTitleCase(entry.user.firstName)}{' '}
                      {toTitleCase(entry.user.lastName)}
                    </span>
                    <span className="text-sm text-muted-foreground">
                      @{entry.user.username}
                    </span>
                  </div>
                </div>
              </Link>
            </TableCell>
            <TableCell
              className={cn(
                index == 0
                  ? `rounded-tr-xl`
                  : index == leaderboard.users.length - 1
                    ? `rounded-tr-xl`
                    : ``,
                getRankStyle(entry.rank),
                'text-right'
              )}
            >
              <p className="text-lg font-bold">
                {entry.score.toLocaleString()}
              </p>
            </TableCell>
          </TableRow>
        ))}
      </TableBody>
    </Table>
  );
}

export default LeaderboardTable;
