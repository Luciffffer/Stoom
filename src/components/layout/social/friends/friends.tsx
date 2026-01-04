import { FriendsMenu } from '@/components/layout/social/friends/friends-menu.tsx';
import { FriendsList } from '@/components/layout/social/friends/friends/friends-list.tsx';
import { useState } from 'react';
import { FriendRequestList } from '@/components/layout/social/friends/requests/friend-request-list.tsx';
import { PlayerSearchList } from '@/components/layout/social/friends/player-search-list.tsx';

export function Friends() {
  const [activeTab, setActiveTab] = useState<'friends' | 'requests' | 'add'>(
    'friends'
  );
  const [searchQuery, setSearchQuery] = useState('');

  const handleSearch = (query: string) => {
    setSearchQuery(query);
  };

  return (
    <>
      <FriendsMenu
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        friendRequestCount={2}
        onSearch={handleSearch}
      />
      {activeTab === 'friends' && <FriendsList searchQuery={searchQuery} />}
      {activeTab === 'requests' && (
        <FriendRequestList searchQuery={searchQuery} />
      )}
      {activeTab === 'add' && <PlayerSearchList searchQuery={searchQuery} />}
    </>
  );
}
