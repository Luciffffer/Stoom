import { Button } from '@/components/ui/button';
import { UserPlus, UserCheck, Loader2 } from 'lucide-react';
import { AnimatePresence, motion } from 'framer-motion';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import { useFriends } from '@/hooks/friends/use-friends.ts';
import {
  useCancelFriendRequest,
  useSendFriendRequest,
  useSentFriendRequests,
} from '@/hooks/friends/use-friend-requests.ts';
import { useUnfriend } from '@/hooks/friends/use-unfriend.ts';

interface FriendButtonProps {
  targetUserId: string;
}

type FriendStatus = 'not-friends' | 'requested' | 'friends';

function useFriendStatus(targetUserId: string): {
  status: FriendStatus;
  requestId: string | null;
  friendshipId: string | null;
  isLoading: boolean;
} {
  const { friends, isLoading: friendsLoading } = useFriends();
  const { requests: sentRequests, isLoading: requestsLoading } =
    useSentFriendRequests();

  const isLoading = friendsLoading || requestsLoading;

  // Check if already friends
  const friendship = friends?.find(f => f.userId === targetUserId);
  if (friendship) {
    return {
      status: 'friends',
      requestId: null,
      friendshipId: friendship.friendshipId,
      isLoading,
    };
  }

  // Check if request already sent
  const pendingRequest = sentRequests?.find(
    r => r.receiverId === targetUserId && r.status === 'PENDING'
  );
  if (pendingRequest) {
    return {
      status: 'requested',
      requestId: pendingRequest.requestId,
      friendshipId: null,
      isLoading,
    };
  }

  return {
    status: 'not-friends',
    requestId: null,
    friendshipId: null,
    isLoading,
  };
}

export default function FriendButton({ targetUserId }: FriendButtonProps) {
  const { status, requestId, friendshipId, isLoading } =
    useFriendStatus(targetUserId);

  const sendRequest = useSendFriendRequest();
  const cancelRequest = useCancelFriendRequest();
  const unfriend = useUnfriend();

  const isMutating =
    sendRequest.isPending || cancelRequest.isPending || unfriend.isPending;

  const handleClick = () => {
    if (status === 'not-friends') {
      sendRequest.mutate({ receiverId: targetUserId });
    } else if (status === 'requested' && requestId) {
      cancelRequest.mutate({ requestId });
    } else if (status === 'friends' && friendshipId) {
      unfriend.mutate({ friendshipId });
    }
  };

  const variant = status === 'not-friends' ? 'default' : 'secondary';

  const tooltipText =
    status === 'requested'
      ? 'Click to cancel request'
      : status === 'friends'
        ? 'Remove friend'
        : null;

  if (isLoading) {
    return (
      <Button variant="secondary" disabled className="relative overflow-hidden">
        <Loader2 className="mr-2 h-4 w-4 animate-spin" />
        Loading...
      </Button>
    );
  }

  return (
    <TooltipProvider disableHoverableContent={false}>
      <Tooltip>
        <TooltipTrigger asChild>
          <motion.div
            layout
            transition={{ duration: 0.25 }}
            className="inline-block"
          >
            <Button
              onClick={handleClick}
              variant={variant}
              disabled={isMutating}
              className="relative overflow-hidden"
            >
              <AnimatePresence mode="wait" initial={false}>
                {isMutating && (
                  <motion.div
                    key="loading"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Loading...
                  </motion.div>
                )}

                {!isMutating && status === 'not-friends' && (
                  <motion.div
                    key="not-friends"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserPlus className="mr-2 h-4 w-4" />
                    Add Friend
                  </motion.div>
                )}

                {!isMutating && status === 'requested' && (
                  <motion.div
                    key="requested"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserPlus className="mr-2 h-4 w-4" />
                    Request Sent
                  </motion.div>
                )}

                {!isMutating && status === 'friends' && (
                  <motion.div
                    key="friends"
                    initial={{ opacity: 0, y: 8 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, y: -8 }}
                    transition={{ duration: 0.25 }}
                    className="flex items-center"
                  >
                    <UserCheck className="mr-2 h-4 w-4" />
                    Friends
                  </motion.div>
                )}
              </AnimatePresence>
            </Button>
          </motion.div>
        </TooltipTrigger>

        {tooltipText && (
          <TooltipContent side="bottom">{tooltipText}</TooltipContent>
        )}
      </Tooltip>
    </TooltipProvider>
  );
}
