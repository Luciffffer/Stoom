import { useState } from 'react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog.tsx';
import { Button } from '@/components/ui/button.tsx';
import { UserPlusIcon } from 'lucide-react';
import { SocialSearchBar } from '@/components/layout/social/social-searchbar.tsx';
import { useFriends } from '@/hooks/friends/use-friends.ts';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { useInviteFriend } from '@/hooks/use-lobby.ts';
import { toast } from 'sonner';
import { ScrollArea } from '@/components/ui/scroll-area.tsx';

interface LobbyInviteFriendDialogProps {
  gameId: string;
}

export function LobbyInviteFriendDialog({ gameId }: LobbyInviteFriendDialogProps) {
  const [searchQuery, setSearchQuery] = useState('');
  const { friends, isLoading, isError } = useFriends();
  const { inviteFriendMutation } = useInviteFriend(gameId);

  const filteredFriends = friends?.filter((friend) =>
    friend.username.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const handleInvite = (friendId: string, username: string) => {
    inviteFriendMutation(friendId, {
      onSuccess: () => {
        toast.success(`Invite sent to ${username}`);
      },
      onError: () => {
        toast.error(`Failed to send invite to ${username}`);
      },
    });
  };

  return (
    <Dialog>
      <DialogTrigger asChild>
        <Button variant="secondary" className="w-full sm:w-auto">
          <UserPlusIcon className="w-4 h-4 mr-2" />
          Invite Friends
        </Button>
      </DialogTrigger>
      <DialogContent className="sm:max-w-[425px]">
        <DialogHeader>
          <DialogTitle>Invite Friends</DialogTitle>
        </DialogHeader>
        <div className="py-4 space-y-4">
          <SocialSearchBar
            placeholder="Search friends..."
            onSearch={setSearchQuery}
          />
          <ScrollArea className="h-[300px] pr-4">
            <div className="space-y-2">
              {isLoading ? (
                Array.from({ length: 5 }).map((_, i) => (
                  <FriendCard key={i} shouldShowSkeleton={true} variant="invite" />
                ))
              ) : isError ? (
                <p className="text-center text-sm text-destructive">
                  Failed to load friends.
                </p>
              ) : filteredFriends && filteredFriends.length > 0 ? (
                filteredFriends.map((friend) => (
                  <FriendCard
                    key={friend.userId}
                    userId={friend.userId}
                    username={friend.username}
                    avatarUrl={friend.avatarUrl}
                    avatarFrameUrl={friend.avatarFrameUrl}
                    shouldShowSkeleton={false}
                    variant="invite"
                    onInvite={() => handleInvite(friend.userId, friend.username)}
                  />
                ))
              ) : (
                <p className="text-center text-sm text-muted-foreground">
                  No friends found.
                </p>
              )}
            </div>
          </ScrollArea>
        </div>
      </DialogContent>
    </Dialog>
  );
}