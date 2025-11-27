import { FriendsMenu } from '@/components/layout/social/friends/friends-menu.tsx';
import { FriendsList } from '@/components/layout/social/friends/friends/friends-list.tsx';
import { useState } from 'react';

export function Friends() {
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
      {activeTab === 'friends' && <FriendsList />}
      {activeTab === 'add' && <div>TODO: Add friends UI</div>}
    </>
  );
}
