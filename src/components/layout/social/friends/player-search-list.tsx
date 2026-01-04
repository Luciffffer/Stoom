import { SocialPanelSection } from '@/components/layout/social/social-panel-section.tsx';
import { FriendCard } from '@/components/layout/social/friends/friend-card.tsx';
import { useSearchUsers } from '@/hooks/use-search-users';
import { useSendFriendRequest } from '@/hooks/friends/use-friend-requests';
import { Search } from 'lucide-react';

interface PlayerSearchListProps {
    searchQuery: string;
}

export function PlayerSearchList({ searchQuery }: PlayerSearchListProps) {
    const { users, isLoading } = useSearchUsers(searchQuery);
    const sendFriendRequest = useSendFriendRequest();

    const skeletons = Array.from({ length: 4 }).map((_, index) => (
        <FriendCard key={index} variant="invite" shouldShowSkeleton />
    ));

    const handleInvite = (userId: string) => {
        sendFriendRequest.mutate({ receiverId: userId });
    };

    const userCards = users.map(user => (
        <FriendCard
            key={user.id}
            userId={user.id}
            username={user.username}
            avatarUrl={user.profile?.avatarUrl}
            avatarFrameUrl={user.avatarFrameUrl}
            variant="invite"
            shouldShowSkeleton={false}
            onInvite={() => handleInvite(user.id)}
        />
    ));

    const isEmpty = !isLoading && users.length === 0;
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
