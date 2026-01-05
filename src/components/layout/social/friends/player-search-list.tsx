import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { useSearchUsers } from '@/hooks/use-search-users';
import {
    useSendFriendRequest,
    useCancelFriendRequest,
    useRespondFriendRequest,
} from '@/hooks/friends/use-friend-requests';
import { Search } from 'lucide-react';
import type { SearchUser } from '@/model/user';
import { useQueryClient } from '@tanstack/react-query';
import { userKeys } from '@/api/keys/user';

interface PlayerSearchListProps {
    searchQuery: string;
}

export function PlayerSearchList({ searchQuery }: PlayerSearchListProps) {
    const queryClient = useQueryClient();
    const { users, isLoading } = useSearchUsers(searchQuery);
    const sendFriendRequest = useSendFriendRequest();
    const cancelFriendRequest = useCancelFriendRequest();
    const respondFriendRequest = useRespondFriendRequest();

    const invalidateSearch = () => {
        queryClient.invalidateQueries({ queryKey: userKeys.search(searchQuery) });
    };

    const skeletons = Array.from({ length: 4 }).map((_, index) => (
        <FriendCard key={index} variant="invite" shouldShowSkeleton />
    ));

    const getVariant = (status: SearchUser['relationshipStatus']) => {
        switch (status) {
            case 'REQUEST_SENT':
                return 'sent-request';
            case 'REQUEST_RECEIVED':
                return 'received-request';
            case 'FRIEND':
                return 'default';
            default:
                return 'invite';
        }
    };

    const userCards = users
        .filter(user => user.relationshipStatus !== 'FRIEND')
        .map(user => (
            <FriendCard
                key={user.id}
                userId={user.id}
                username={user.username}
                avatarUrl={user.avatarUrl}
                avatarFrameUrl={user.avatarFrameUrl}
                variant={getVariant(user.relationshipStatus)}
                shouldShowSkeleton={false}
                onInvite={() => sendFriendRequest.mutate(
                    { receiverId: user.id },
                    { onSuccess: invalidateSearch }
                )}
                onCancel={() => user.friendRequestId && cancelFriendRequest.mutate(
                    { requestId: user.friendRequestId },
                    { onSuccess: invalidateSearch }
                )}
                onAccept={() => user.friendRequestId && respondFriendRequest.mutate(
                    { requestId: user.friendRequestId, status: 'ACCEPTED' },
                    { onSuccess: invalidateSearch }
                )}
                onDecline={() => user.friendRequestId && respondFriendRequest.mutate(
                    { requestId: user.friendRequestId, status: 'REJECTED' },
                    { onSuccess: invalidateSearch }
                )}
            />
        ));

    const isEmpty = !isLoading && userCards.length === 0;
    const showPrompt = searchQuery.length < 2;

    return (
        <SocialPanelSection title="Search Players">
            {showPrompt ? (
                <div className="flex flex-col items-center justify-center py-8 text-muted-foreground">
                    <Search className="w-8 h-8 mb-2" />
                    <p className="text-sm">Type at least 2 characters to search</p>
                </div>
            ) : isLoading ? (
                skeletons
            ) : isEmpty ? (
                <p className="text-sm text-muted-foreground">No players found.</p>
            ) : (
                userCards
            )}
        </SocialPanelSection>
    );
}
