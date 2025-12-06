import { FriendsMenu } from '@/components/layout/social/friends/friends-menu.tsx';
import { FriendsList } from '@/components/layout/social/friends/friends/friends-list.tsx';
import { useState } from 'react';
import { FriendRequestList } from '@/components/layout/social/friends/requests/friend-request-list.tsx';

interface FriendsProps {
  onOpenNewConversation: (conversationId: string) => void;
}

export function Friends({ onOpenNewConversation }: FriendsProps) {
  const [activeTab, setActiveTab] = useState<'friends' | 'requests' | 'add'>(
    'friends'
  );

  return (
    <>
      <FriendsMenu
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        friendRequestCount={2}
      />
      {activeTab === 'friends' && (
        <FriendsList onOpenNewConversation={onOpenNewConversation} />
      )}
      {activeTab === 'requests' && <FriendRequestList />}
      {activeTab === 'add' && <div>TODO: Add friends UI</div>}
    </>
  );
}
